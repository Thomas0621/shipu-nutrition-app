package com.shipu.dao;

import com.shipu.config.DatabaseConfig;
import com.shipu.model.NutritionStandard;
import com.google.gson.Gson;

import java.sql.*;
import java.util.*;

public class NutritionStandardDAO {
    private static final Gson gson = new Gson();

    // 获取所有营养标准
    public List<NutritionStandard> getAllStandards() {
        List<NutritionStandard> standards = new ArrayList<>();
        String sql = "SELECT * FROM nutrition_standards";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                NutritionStandard standard = new NutritionStandard();
                standard.setGroup(rs.getString("group"));
                standard.setGender(rs.getString("gender"));
                standard.setAgeRange(rs.getString("age_range"));
                
                // 解析营养标准JSON
                String nutritionJson = rs.getString("nutrition");
                Map<String, Map<String, Object>> nutritionMap = gson.fromJson(nutritionJson, Map.class);
                Map<String, NutritionStandard.NutritionRange> nutrition = new HashMap<>();
                
                for (Map.Entry<String, Map<String, Object>> entry : nutritionMap.entrySet()) {
                    String nutrientName = entry.getKey();
                    Map<String, Object> rangeData = entry.getValue();
                    
                    NutritionStandard.NutritionRange range = new NutritionStandard.NutritionRange();
                    range.setMin(Double.parseDouble(rangeData.get("min").toString()));
                    range.setMax(Double.parseDouble(rangeData.get("max").toString()));
                    range.setUnit(rangeData.get("unit").toString());
                    
                    nutrition.put(nutrientName, range);
                }
                
                standard.setNutrition(nutrition);
                standards.add(standard);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return standards;
    }

    // 根据人群组、性别和年龄范围获取营养标准
    public NutritionStandard getStandardByGroupGenderAge(String group, String gender, String ageRange) {
        String sql = "SELECT * FROM nutrition_standards WHERE `group` = ? AND gender = ? AND age_range = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, group);
            pstmt.setString(2, gender);
            pstmt.setString(3, ageRange);
            
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                NutritionStandard standard = new NutritionStandard();
                standard.setGroup(rs.getString("group"));
                standard.setGender(rs.getString("gender"));
                standard.setAgeRange(rs.getString("age_range"));
                
                // 解析营养标准JSON
                String nutritionJson = rs.getString("nutrition");
                Map<String, Map<String, Object>> nutritionMap = gson.fromJson(nutritionJson, Map.class);
                Map<String, NutritionStandard.NutritionRange> nutrition = new HashMap<>();
                
                for (Map.Entry<String, Map<String, Object>> entry : nutritionMap.entrySet()) {
                    String nutrientName = entry.getKey();
                    Map<String, Object> rangeData = entry.getValue();
                    
                    NutritionStandard.NutritionRange range = new NutritionStandard.NutritionRange();
                    range.setMin(Double.parseDouble(rangeData.get("min").toString()));
                    range.setMax(Double.parseDouble(rangeData.get("max").toString()));
                    range.setUnit(rangeData.get("unit").toString());
                    
                    nutrition.put(nutrientName, range);
                }
                
                standard.setNutrition(nutrition);
                return standard;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}