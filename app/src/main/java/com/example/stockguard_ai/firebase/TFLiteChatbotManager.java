package com.example.stockguard_ai.firebase;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.util.Log;

import com.example.stockguard_ai.models.Order;
import com.example.stockguard_ai.utils.SessionManager;
import org.json.JSONArray;
import org.json.JSONObject;
import org.tensorflow.lite.DataType;
import org.tensorflow.lite.Interpreter;

import java.io.FileInputStream;
import java.io.InputStream;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class TFLiteChatbotManager {

    private static final String TAG = "TFLiteChatbotManager";
    private static final int MAX_SEQ_LEN = 32;

    private static TFLiteChatbotManager instance;
    private final Context context;
    private final FirestoreManager firestoreManager;
    private final FirestoreTools firestoreTools;
    private final SessionManager sessionManager;

    private Interpreter tfliteInterpreter;
    private Map<String, Integer> vocabMap;
    private List<String> labelsList;
    private boolean isInitialized = false;

    public TFLiteChatbotManager(Context context) {
        this.context = context.getApplicationContext();
        this.firestoreManager = FirestoreManager.getInstance(context);
        this.firestoreTools = new FirestoreTools(context);
        this.sessionManager = SessionManager.getInstance(context);
        initModelAndVocab();
    }

    public static synchronized TFLiteChatbotManager getInstance(Context context) {
        if (instance == null) {
            instance = new TFLiteChatbotManager(context);
        }
        return instance;
    }

    private void initModelAndVocab() {
        new Thread(() -> {
            try {
                // 1. Load TFLite Model
                MappedByteBuffer modelBuffer = loadModelFile("chatbot_intent.tflite");
                if (modelBuffer != null) {
                    Interpreter.Options options = new Interpreter.Options();
                    tfliteInterpreter = new Interpreter(modelBuffer, options);
                    Log.d(TAG, "TFLite model loaded successfully!");
                }

                // 2. Load Vocab JSON
                vocabMap = new HashMap<>();
                String vocabJsonStr = loadJsonFromAsset("vocab.json");
                if (vocabJsonStr != null) {
                    JSONObject jsonObject = new JSONObject(vocabJsonStr);
                    Iterator<String> keys = jsonObject.keys();
                    while (keys.hasNext()) {
                        String key = keys.next();
                        int val = jsonObject.getInt(key);
                        vocabMap.put(key.toLowerCase(Locale.US), val);
                    }
                    Log.d(TAG, "Vocab loaded with size: " + vocabMap.size());
                }

                // 3. Load Labels JSON
                labelsList = new ArrayList<>();
                String labelsJsonStr = loadJsonFromAsset("labels.json");
                if (labelsJsonStr != null) {
                    JSONArray jsonArray = new JSONArray(labelsJsonStr);
                    for (int i = 0; i < jsonArray.length(); i++) {
                        labelsList.add(jsonArray.getString(i));
                    }
                    Log.d(TAG, "Labels loaded: " + labelsList);
                }

                isInitialized = (tfliteInterpreter != null && vocabMap != null && !vocabMap.isEmpty() && labelsList != null && !labelsList.isEmpty());
            } catch (Throwable e) {
                Log.e(TAG, "Error initializing TFLite Chatbot: " + e.getMessage(), e);
                isInitialized = false;
            }
        }).start();
    }

    private MappedByteBuffer loadModelFile(String filename) {
        try (AssetFileDescriptor fileDescriptor = context.getAssets().openFd(filename);
             FileInputStream inputStream = new FileInputStream(fileDescriptor.getFileDescriptor())) {
            FileChannel fileChannel = inputStream.getChannel();
            long startOffset = fileDescriptor.getStartOffset();
            long declaredLength = fileDescriptor.getDeclaredLength();
            return fileChannel.map(FileChannel.MapMode.READ_ONLY, startOffset, declaredLength);
        } catch (Exception e) {
            Log.e(TAG, "Failed to load TFLite model asset: " + e.getMessage());
            return null;
        }
    }

    private String loadJsonFromAsset(String filename) {
        try (InputStream is = context.getAssets().open(filename)) {
            int size = is.available();
            byte[] buffer = new byte[size];
            int readBytes = is.read(buffer);
            if (readBytes > 0) {
                return new String(buffer, 0, readBytes, StandardCharsets.UTF_8);
            }
            return new String(buffer, StandardCharsets.UTF_8);
        } catch (Exception e) {
            Log.e(TAG, "Failed to load JSON asset " + filename + ": " + e.getMessage());
            return null;
        }
    }

    public boolean isInitialized() {
        return isInitialized;
    }

    public String classifyAndRespond(String query) {
        if (query == null || query.trim().isEmpty()) {
            return "🤖 Hello! I am your StockGuard AI Chatbot. How can I help you today?";
        }

        if (!isInitialized) {
            Log.w(TAG, "TFLite model not initialized. Using fallback rules.");
            return generateFallbackResponse(query);
        }

        try {
            // Preprocess text to matching tensor type (INT32 or FLOAT32)
            Object inputTensor = preprocessQuery(query);
            float[][] outputTensor = new float[1][labelsList != null ? labelsList.size() : 6];

            // Run TFLite inference
            tfliteInterpreter.run(inputTensor, outputTensor);

            // Find max probability index & label
            int predictedIdx = 0;
            float maxProb = -1f;
            for (int i = 0; i < outputTensor[0].length; i++) {
                if (outputTensor[0][i] > maxProb) {
                    maxProb = outputTensor[0][i];
                    predictedIdx = i;
                }
            }

            String predictedLabel = (labelsList != null && predictedIdx >= 0 && predictedIdx < labelsList.size()) ? labelsList.get(predictedIdx) : "HELP";
            Log.d(TAG, "TFLite Intent Predicted: " + predictedLabel + " (Confidence: " + maxProb + ")");

            return generateResponseForIntent(predictedLabel, query);
        } catch (Exception e) {
            Log.e(TAG, "Error executing TFLite model: " + e.getMessage(), e);
            return generateFallbackResponse(query);
        }
    }

    private Object preprocessQuery(String query) {
        boolean isIntTensor = false;
        try {
            if (tfliteInterpreter != null && tfliteInterpreter.getInputTensor(0) != null) {
                isIntTensor = (tfliteInterpreter.getInputTensor(0).dataType() == DataType.INT32);
            }
        } catch (Exception ignored) {}

        String cleaned = query.toLowerCase(Locale.US).replaceAll("[^a-zA-Z0-9\\s]", " ").trim();
        String[] tokens = cleaned.split("\\s+");

        int[] intTokens = new int[MAX_SEQ_LEN];
        float[] floatTokens = new float[MAX_SEQ_LEN];

        int idx = 0;
        for (String token : tokens) {
            if (token.isEmpty()) continue;
            if (idx >= MAX_SEQ_LEN) break;

            int wordId = 1; // Default <unk>
            if (token.matches("\\d+")) {
                wordId = vocabMap != null ? vocabMap.getOrDefault("<num>", 2) : 2;
            } else if (vocabMap != null && vocabMap.containsKey(token)) {
                wordId = vocabMap.get(token);
            }

            intTokens[idx] = wordId;
            floatTokens[idx] = (float) wordId;
            idx++;
        }

        if (isIntTensor) {
            return new int[][]{ intTokens };
        } else {
            return new float[][]{ floatTokens };
        }
    }

    private String generateResponseForIntent(String intent, String rawQuery) {
        String qLower = rawQuery.toLowerCase(Locale.US);

        switch (intent) {
            case "GREETING":
                return "🤖 Assalam-o-Alaikum! Hello! Welcome to StockGuard AI.\n\n" +
                        "I can help you:\n" +
                        "• Find products & check prices\n" +
                        "• Check low stock items & availability\n" +
                        "• Browse categories (Electronics, Grocery, Fashion, Home)\n" +
                        "• Track your active orders";

            case "CATEGORY_BROWSE": {
                String category = extractCategory(qLower);
                String results = firestoreTools.getProductsByCategoryAndPrice(category, 100000.0);
                if (category.isEmpty()) {
                    return "🤖 StockGuard Available Categories:\n\n" +
                            "1. ⚡ Electronics (Earbuds, Smart Watches, Smart TVs)\n" +
                            "2. 🍎 Grocery (Fresh Milk, Wheat Bread, Basmati Rice, Olive Oil)\n" +
                            "3. 👕 Fashion (Cotton T-Shirts, Sports Shoes)\n" +
                            "4. 🏠 Home & Kitchen (Water Bottles, Fry Pans)\n\n" +
                            "Matching Products:\n" + results;
                }
                return "🤖 " + category + " Products Available:\n\n" + results;
            }

            case "SEARCH_BUDGET": {
                double maxPrice = 100000.0;
                String digits = extractNumber(qLower);
                if (!digits.isEmpty()) {
                    try {
                        maxPrice = Double.parseDouble(digits);
                    } catch (Exception ignored) {}
                }

                String category = extractCategory(qLower);
                String results = firestoreTools.getProductsByCategoryAndPrice(category, maxPrice);
                return String.format(Locale.US, "🤖 Products under PKR %.0f:\n\n%s", maxPrice, results);
            }

            case "STOCK_CHECK": {
                String lowStock = firestoreTools.getLowStockProducts();
                return "🤖 StockGuard AI Live Inventory Report:\n\n" + lowStock;
            }

            case "ORDER_STATUS": {
                String currentUserId = sessionManager.getUserId();
                List<Order> myOrders = firestoreManager.getOrdersByCustomer(currentUserId);
                if (myOrders == null || myOrders.isEmpty()) {
                    myOrders = firestoreManager.getOrders();
                }

                if (myOrders != null && !myOrders.isEmpty()) {
                    Order latest = myOrders.get(myOrders.size() - 1);
                    return String.format(Locale.US, "🤖 Your Latest Order Status:\n\n• Order ID: %s\n• Shop: %s\n• Status: %s\n• Total: PKR %.2f",
                            latest.getId(), latest.getShopName(), latest.getStatus(), latest.getTotalAmount());
                }
                return "🤖 You don't have any active orders right now. Browse products to place your first order!";
            }

            case "HELP":
            default:
                return generateFallbackResponse(rawQuery);
        }
    }

    public String generateFallbackResponse(String query) {
        if (query == null || query.trim().isEmpty()) {
            return "🤖 Hello! I am your StockGuard AI Chatbot. How can I help you today?";
        }
        String qLower = query.toLowerCase(Locale.US).trim();

        if (qLower.contains("low stock") || qLower.contains("stock") || qLower.contains("alert")) {
            return "🤖 StockGuard AI Live Inventory Report:\n\n" + firestoreTools.getLowStockProducts();
        }

        if (qLower.contains("order")) {
            String currentUserId = sessionManager.getUserId();
            List<Order> myOrders = firestoreManager.getOrdersByCustomer(currentUserId);
            if (myOrders == null || myOrders.isEmpty()) {
                myOrders = firestoreManager.getOrders();
            }
            if (myOrders != null && !myOrders.isEmpty()) {
                Order latest = myOrders.get(myOrders.size() - 1);
                return String.format(Locale.US, "🤖 Your Latest Order Status:\n\n• Order ID: %s\n• Shop: %s\n• Status: %s\n• Total: PKR %.2f",
                        latest.getId(), latest.getShopName(), latest.getStatus(), latest.getTotalAmount());
            }
            return "🤖 You don't have any active orders right now. Browse products to place your first order!";
        }

        double maxPrice = 100000.0;
        if (qLower.contains("under") || qLower.contains("below") || qLower.contains("rs") || qLower.contains("pkr")) {
            String digits = extractNumber(qLower);
            if (!digits.isEmpty()) {
                try {
                    maxPrice = Double.parseDouble(digits);
                } catch (Exception ignored) {}
            }
        }

        String category = extractCategory(qLower);
        String results = firestoreTools.getProductsByCategoryAndPrice(category, maxPrice);

        return "🤖 StockGuard AI Assistant Search Results:\n\n" + results + "\n\nTap on any item to view details!";
    }

    private String extractCategory(String queryLower) {
        if (queryLower.contains("electronics") || queryLower.contains("gadget")) return "Electronics";
        if (queryLower.contains("grocery") || queryLower.contains("kirana") || queryLower.contains("ration")) return "Grocery";
        if (queryLower.contains("fashion") || queryLower.contains("cloth") || queryLower.contains("kapray") || queryLower.contains("shoes")) return "Fashion";
        if (queryLower.contains("home") || queryLower.contains("kitchen") || queryLower.contains("bartan")) return "Home & Kitchen";
        return "";
    }

    private String extractNumber(String query) {
        StringBuilder sb = new StringBuilder();
        boolean foundNumber = false;
        for (int i = 0; i < query.length(); i++) {
            char c = query.charAt(i);
            if (Character.isDigit(c)) {
                sb.append(c);
                foundNumber = true;
            } else if (foundNumber) {
                break;
            }
        }
        return sb.toString();
    }
}
