package com.example.stockguard_ai.models;

public class InventoryEvent {
    private String id;
    private String productId;
    private String shopId;
    private String eventType; // "RESTOCK", "SALE", "RESERVATION", "CANCEL_RESERVATION", "ADJUSTMENT"
    private int quantityChange;
    private long timestamp;
    private String note;

    public InventoryEvent() {
    }

    public InventoryEvent(String id, String productId, String shopId, String eventType,
                          int quantityChange, long timestamp, String note) {
        this.id = id;
        this.productId = productId;
        this.shopId = shopId;
        this.eventType = eventType;
        this.quantityChange = quantityChange;
        this.timestamp = timestamp;
        this.note = note;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getShopId() {
        return shopId;
    }

    public void setShopId(String shopId) {
        this.shopId = shopId;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public int getQuantityChange() {
        return quantityChange;
    }

    public void setQuantityChange(int quantityChange) {
        this.quantityChange = quantityChange;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
