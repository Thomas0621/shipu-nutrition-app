package com.shipu.service;

import com.shipu.dao.AnalysisRecordDAO;
import com.shipu.model.AnalysisRecord;
import com.shipu.model.RecipeItem;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class AnalysisService {
    private final AnalysisRecordDAO recordDAO = new AnalysisRecordDAO();

    // 分析食谱营养成分
    public Map<String, Object> analyzeRecipe(List<RecipeItem> recipeItems, String userId, boolean saveResult) {
        Map<String, Object> result = new HashMap<>();

        // 验证参数
        if (recipeItems == null || recipeItems.isEmpty()) {
            result.put("success", false);
            result.put("message", "食谱不能为空");
            return result;
        }

        try {
            // 计算每种食材的营养成分
            for (RecipeItem item : recipeItems) {
                Map<String, Double> nutrition = calculateNutrition(item);
                item.setNutrition(nutrition);
            }

            // 计算总营养成分
            Map<String, Double> totalNutrition = calculateTotalNutrition(recipeItems);

            // 生成营养建议
            List<String> recommendations = generateRecommendations(totalNutrition);

            // 创建分析记录
            AnalysisRecord record = new AnalysisRecord();
            record.setUserId(userId);
            record.setTimestamp(LocalDateTime.now());
            record.setItems(recipeItems);
            record.setTotalNutrition(totalNutrition);
            record.setRecommendations(recommendations);

            // 保存记录（如果需要）
            if (saveResult && userId != null && !userId.isEmpty()) {
                recordDAO.saveAnalysisRecord(record);
            }

            // 构建返回数据
            Map<String, Object> data = new HashMap<>();
            data.put("analysisId", record.getAnalysisId());
            data.put("timestamp", record.getTimestamp().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            data.put("items", recipeItems);
            data.put("totalNutrition", totalNutrition);
            data.put("recommendations", recommendations);

            result.put("success", true);
            result.put("message", "分析成功");
            result.put("data", data);

        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "分析失败，请稍后重试");
        }

        return result;
    }

    // 获取用户历史分析记录
    public Map<String, Object> getHistoryRecords(String userId, int page, int pageSize) {
        Map<String, Object> result = new HashMap<>();

        // 验证参数
        if (userId == null || userId.isEmpty()) {
            result.put("success", false);
            result.put("message", "用户ID不能为空");
            return result;
        }

        if (page < 1) page = 1;
        if (pageSize < 1) pageSize = 10;
        if (pageSize > 100) pageSize = 100;

        try {
            // 获取记录列表
            List<AnalysisRecord> records = recordDAO.getRecordsByUserId(userId, page, pageSize);
            int total = recordDAO.getTotalRecordsByUserId(userId);

            // 处理记录数据，只返回必要的字段
            List<Map<String, Object>> processedRecords = new ArrayList<>();
            for (AnalysisRecord record : records) {
                Map<String, Object> processedRecord = new HashMap<>();
                processedRecord.put("analysisId", record.getAnalysisId());
                processedRecord.put("timestamp", record.getTimestamp().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
                processedRecord.put("totalNutrition", record.getTotalNutrition());
                processedRecord.put("itemCount", record.getItems().size());
                processedRecords.add(processedRecord);
            }

            // 构建分页数据
            Map<String, Object> data = new HashMap<>();
            data.put("total", total);
            data.put("page", page);
            data.put("pageSize", pageSize);
            data.put("records", processedRecords);

            result.put("success", true);
            result.put("message", "获取成功");
            result.put("data", data);

        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "获取失败，请稍后重试");
        }

        return result;
    }

    // 获取分析记录详情
    public Map<String, Object> getRecordDetail(String analysisId, String userId) {
        Map<String, Object> result = new HashMap<>();

        // 验证参数
        if (analysisId == null || analysisId.isEmpty()) {
            result.put("success", false);
            result.put("message", "记录ID不能为空");
            return result;
        }

        try {
            // 获取记录详情
            AnalysisRecord record = recordDAO.getRecordById(analysisId);
            if (record == null) {
                result.put("success", false);
                result.put("message", "记录不存在");
                return result;
            }

            // 验证用户权限
            if (userId != null && !userId.isEmpty() && !userId.equals(record.getUserId())) {
                result.put("success", false);
                result.put("message", "无权访问此记录");
                return result;
            }

            // 构建返回数据
            Map<String, Object> data = new HashMap<>();
            data.put("analysisId", record.getAnalysisId());
            data.put("timestamp", record.getTimestamp().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            data.put("items", record.getItems());
            data.put("totalNutrition", record.getTotalNutrition());
            data.put("recommendations", record.getRecommendations());

            result.put("success", true);
            result.put("message", "获取成功");
            result.put("data", data);

        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "获取失败，请稍后重试");
        }

        return result;
    }

    // 删除分析记录
    public Map<String, Object> deleteRecord(String analysisId, String userId) {
        Map<String, Object> result = new HashMap<>();

        // 验证参数
        if (analysisId == null || analysisId.isEmpty()) {
            result.put("success", false);
            result.put("message", "记录ID不能为空");
            return result;
        }

        try {
            // 检查记录是否存在
            AnalysisRecord record = recordDAO.getRecordById(analysisId);
            if (record == null) {
                result.put("success", false);
                result.put("message", "记录不存在");
                return result;
            }

            // 验证用户权限
            if (userId != null && !userId.isEmpty() && !userId.equals(record.getUserId())) {
                result.put("success", false);
                result.put("message", "无权删除此记录");
                return result;
            }

            // 删除记录
            if (recordDAO.deleteRecord(analysisId)) {
                result.put("success", true);
                result.put("message", "删除成功");
            } else {
                result.put("success", false);
                result.put("message", "删除失败，请稍后重试");
            }

        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "删除失败，请稍后重试");
        }

        return result;
    }

    // 计算单种食材的营养成分（模拟实现，实际应用中应该从食物数据库获取）
    private Map<String, Double> calculateNutrition(RecipeItem item) {
        Map<String, Double> nutrition = new HashMap<>();
        // 这里只是简单的模拟，实际应用中应该从食物数据库获取准确的营养数据
        // 并根据食材的数量进行计算
        String name = item.getName().toLowerCase();
        double amount = item.getAmount();

        // 模拟一些常见食材的营养数据（每100g）
        if (name.contains("米饭")) {
            nutrition.put("热量(kcal)", amount * 130 / 100);
            nutrition.put("蛋白质(g)", amount * 2.7 / 100);
            nutrition.put("脂肪(g)", amount * 0.3 / 100);
            nutrition.put("碳水化合物(g)", amount * 28.0 / 100);
        } else if (name.contains("鸡肉")) {
            nutrition.put("热量(kcal)", amount * 165 / 100);
            nutrition.put("蛋白质(g)", amount * 31.0 / 100);
            nutrition.put("脂肪(g)", amount * 3.6 / 100);
            nutrition.put("碳水化合物(g)", amount * 0 / 100);
        } else if (name.contains("牛肉")) {
            nutrition.put("热量(kcal)", amount * 250 / 100);
            nutrition.put("蛋白质(g)", amount * 26.0 / 100);
            nutrition.put("脂肪(g)", amount * 15.0 / 100);
            nutrition.put("碳水化合物(g)", amount * 0 / 100);
        } else if (name.contains("蔬菜") || name.contains("青菜") || name.contains("白菜")) {
            nutrition.put("热量(kcal)", amount * 15 / 100);
            nutrition.put("蛋白质(g)", amount * 1.5 / 100);
            nutrition.put("脂肪(g)", amount * 0.2 / 100);
            nutrition.put("碳水化合物(g)", amount * 3.0 / 100);
        } else if (name.contains("鸡蛋")) {
            nutrition.put("热量(kcal)", amount * 155 / 100);
            nutrition.put("蛋白质(g)", amount * 13.0 / 100);
            nutrition.put("脂肪(g)", amount * 11.0 / 100);
            nutrition.put("碳水化合物(g)", amount * 1.1 / 100);
        } else if (name.contains("牛奶")) {
            nutrition.put("热量(kcal)", amount * 42 / 100);
            nutrition.put("蛋白质(g)", amount * 3.4 / 100);
            nutrition.put("脂肪(g)", amount * 1.0 / 100);
            nutrition.put("碳水化合物(g)", amount * 5.0 / 100);
        } else {
            // 默认营养数据
            nutrition.put("热量(kcal)", amount * 50 / 100);
            nutrition.put("蛋白质(g)", amount * 2.0 / 100);
            nutrition.put("脂肪(g)", amount * 1.0 / 100);
            nutrition.put("碳水化合物(g)", amount * 10.0 / 100);
        }

        return nutrition;
    }

    // 计算总营养成分
    private Map<String, Double> calculateTotalNutrition(List<RecipeItem> items) {
        Map<String, Double> totalNutrition = new HashMap<>();

        for (RecipeItem item : items) {
            Map<String, Double> nutrition = item.getNutrition();
            if (nutrition != null) {
                for (Map.Entry<String, Double> entry : nutrition.entrySet()) {
                    String nutrient = entry.getKey();
                    double value = entry.getValue();
                    totalNutrition.put(nutrient, totalNutrition.getOrDefault(nutrient, 0.0) + value);
                }
            }
        }

        return totalNutrition;
    }

    // 生成营养建议
    private List<String> generateRecommendations(Map<String, Double> totalNutrition) {
        List<String> recommendations = new ArrayList<>();

        // 根据总营养成分生成建议（这里只是简单的示例）
        double calories = totalNutrition.getOrDefault("热量(kcal)", 0.0);
        double protein = totalNutrition.getOrDefault("蛋白质(g)", 0.0);
        double fat = totalNutrition.getOrDefault("脂肪(g)", 0.0);
        double carbs = totalNutrition.getOrDefault("碳水化合物(g)", 0.0);

        // 成年人一顿饭的推荐摄入量（示例值）
        double recommendedCalories = 500.0;
        double recommendedProtein = 25.0;
        double recommendedFat = 15.0;
        double recommendedCarbs = 70.0;

        if (calories > recommendedCalories * 1.5) {
            recommendations.add("热量摄入过高，建议减少主食和油脂摄入");
        } else if (calories < recommendedCalories * 0.7) {
            recommendations.add("热量摄入过低，建议增加主食摄入");
        }

        if (protein > recommendedProtein * 1.5) {
            recommendations.add("蛋白质摄入过高，建议适量减少");
        } else if (protein < recommendedProtein * 0.7) {
            recommendations.add("蛋白质摄入不足，建议增加瘦肉、鸡蛋、豆制品等富含蛋白质的食物");
        }

        if (fat > recommendedFat * 1.5) {
            recommendations.add("脂肪摄入过高，建议减少油脂和高脂食物摄入");
        }

        if (carbs > recommendedCarbs * 1.5) {
            recommendations.add("碳水化合物摄入过高，建议减少精制谷物摄入，增加粗粮比例");
        } else if (carbs < recommendedCarbs * 0.7) {
            recommendations.add("碳水化合物摄入不足，建议适量增加主食");
        }

        if (recommendations.isEmpty()) {
            recommendations.add("营养摄入均衡，继续保持");
        }

        return recommendations;
    }
}