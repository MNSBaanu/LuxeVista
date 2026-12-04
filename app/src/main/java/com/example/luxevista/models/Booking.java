package com.example.luxevista.models;

import java.io.Serializable;
import java.util.Date;

public class Booking implements Serializable {
    public static final String STATUS_PENDING = "pending";
    public static final String STATUS_APPROVED = "approved";
    public static final String STATUS_REJECTED = "rejected";
    public static final String STATUS_CANCELLED = "cancelled";
    /** Checked out by an admin: the stay or service is over and the item is free again. */
    public static final String STATUS_COMPLETED = "completed";
    /** Legacy value written by older app versions; treated the same as approved. */
    public static final String STATUS_CONFIRMED = "confirmed";

    public static final String TYPE_ROOM = "room";
    public static final String TYPE_SERVICE = "service";

    private String id;
    private String userId;
    private String itemId; // Can be roomId or serviceId
    private String itemType; // "room" or "service"
    private String itemName;
    private Date startDate;
    private Date endDate;
    private double totalPrice;
    private String status; // "pending", "approved", "rejected", "cancelled", "completed" (legacy: "confirmed")
    private Date createdAt;

    // Required empty constructor for Firebase
    public Booking() {
    }

    public Booking(String id, String userId, String itemId, String itemType, String itemName,
                  Date startDate, Date endDate, double totalPrice, String status) {
        this.id = id;
        this.userId = userId;
        this.itemId = itemId;
        this.itemType = itemType;
        this.itemName = itemName;
        this.startDate = startDate;
        this.endDate = endDate;
        this.totalPrice = totalPrice;
        this.status = status;
        this.createdAt = new Date();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getItemId() {
        return itemId;
    }

    public void setItemId(String itemId) {
        this.itemId = itemId;
    }

    public String getItemType() {
        return itemType;
    }

    public void setItemType(String itemType) {
        this.itemType = itemType;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public Date getStartDate() {
        return startDate;
    }

    public void setStartDate(Date startDate) {
        this.startDate = startDate;
    }

    public Date getEndDate() {
        return endDate;
    }

    public void setEndDate(Date endDate) {
        this.endDate = endDate;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(double totalPrice) {
        this.totalPrice = totalPrice;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }
}
