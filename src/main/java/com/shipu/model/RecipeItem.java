package com.shipu.model;

import java.util.Map;

public class RecipeItem {
    private String name;
    private double amount;
    private String unit;
    private Map<String, Double> nutrition;

    // 构造函数
    public RecipeItem() {
    }

    public RecipeItem(String name, double amount, String unit) {
        this.name = name;
        this.amount = amount;
        this.unit = unit;
    }

    // Getter和Setter方法
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public Map<String, Double> getNutrition() {
        return nutrition;
    }

    public void setNutrition(Map<String, Double> nutrition) {
        this.nutrition = nutrition;
    }
}