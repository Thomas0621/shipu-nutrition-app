package com.shipu.model;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class AnalysisRecord {
    private String analysisId;
    private String userId;
    private LocalDateTime timestamp;
    private List<RecipeItem> items;
    private Map<String, Double> totalNutrition;
    private List<String> recommendations;

    // 构造函数
    public AnalysisRecord() {
    }

    // Getter和Setter方法
    public String getAnalysisId() {
        return analysisId;
    }

    public void setAnalysisId(String analysisId) {
        this.analysisId = analysisId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public List<RecipeItem> getItems() {
        return items;
    }

    public void setItems(List<RecipeItem> items) {
        this.items = items;
    }

    public Map<String, Double> getTotalNutrition() {
        return totalNutrition;
    }

    public void setTotalNutrition(Map<String, Double> totalNutrition) {
        this.totalNutrition = totalNutrition;
    }

    public List<String> getRecommendations() {
        return recommendations;
    }

    public void setRecommendations(List<String> recommendations) {
        this.recommendations = recommendations;
    }
}