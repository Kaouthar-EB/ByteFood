package com.warmth.restaurant.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class Order {
    @SerializedName("order_id")
    private int orderId;
    
    @SerializedName("total_amount")
    private double totalAmount;
    
    @SerializedName("status")
    private String status;
    
    @SerializedName("delivery_address")
    private String deliveryAddress;
    
    @SerializedName("created_at")
    private String createdAt;
    
    @SerializedName("items")
    private List<OrderItem> items;

    public int getOrderId() {
        return orderId;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public String getStatus() {
        return status;
    }
    
    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public String getCreatedAt() {
        return createdAt;
    }
    
    public List<OrderItem> getItems() {
        return items;
    }

    public static class OrderItem {
        @SerializedName("name")
        private String name;
        
        @SerializedName("quantity")
        private int quantity;
        
        @SerializedName("price")
        private double price;
        
        public String getName() {
            return name;
        }
        
        public int getQuantity() {
            return quantity;
        }
        
        public double getPrice() {
            return price;
        }
    }
}
