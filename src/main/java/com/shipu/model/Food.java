package com.shipu.model;

import java.util.List;
import java.util.Map;

public class Food {
    private String foodId;
    private String name;
    private List<String> keywords;
    private Map<String, Double> nutrition;
    private String defaultUnit;

    // 构造函数
    public Food() {
    }

    public Food(String foodId, String name) {
        this.foodId = foodId;
        this.name = name;
    }

    // Getter和Setter方法
    public String getFoodId() {
        return foodId;
    }

    public void setFoodId(String foodId) {
        this.foodId = foodId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<String> getKeywords() {
        return keywords;
    }

    public void setKeywords(List<String> keywords) {
        this.keywords = keywords;
    }

    public Map<String, Double> getNutrition() {
        return nutrition;
    }

    public void setNutrition(Map<String, Double> nutrition) {
        this.nutrition = nutrition;
    }

    public String getDefaultUnit() {
        return defaultUnit;
    }

    public void setDefaultUnit(String defaultUnit) {
        this.defaultUnit = defaultUnit;
    }
}