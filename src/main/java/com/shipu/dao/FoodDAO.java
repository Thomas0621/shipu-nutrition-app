package com.shipu.dao;

import com.shipu.config.DatabaseConfig;
import com.shipu.model.Food;
import com.google.gson.Gson;

import java.sql.*;
import java.util.*;

public class FoodDAO {
    private static final Gson gson = new Gson();

    // 搜索食物
    public List<Food> searchFoods(String keyword, int page, int pageSize) {
        List<Food> foods = new ArrayList<>();
        int offset = (page - 1) * pageSize;
        String sql = "SELECT * FROM foods WHERE name LIKE ? OR JSON_CONTAINS(keywords, ?) ORDER BY name LIMIT ? OFFSET ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            String likeKeyword = "%" + keyword + "%";
            String jsonKeyword = "[\"" + keyword + "]";
            
            pstmt.setString(1, likeKeyword);
            pstmt.setString(2, jsonKeyword);
            pstmt.setInt(3, pageSize);
            pstmt.setInt(4, offset);
            
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                foods.add(mapResultSetToFood(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return foods;
    }

    // 获取搜索结果总数
    public int getTotalSearchResults(String keyword) {
        String sql = "SELECT COUNT(*) FROM foods WHERE name LIKE ? OR JSON_CONTAINS(keywords, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            String likeKeyword = "%" + keyword + "%";
            String jsonKeyword = "[\"" + keyword + "]";
            
            pstmt.setString(1, likeKeyword);
            pstmt.setString(2, jsonKeyword);
            
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // 根据ID获取食物详情
    public Food getFoodById(String foodId) {
        String sql = "SELECT * FROM foods WHERE food_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, foodId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToFood(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // 将ResultSet映射到Food对象
    private Food mapResultSetToFood(ResultSet rs) throws SQLException {
        Food food = new Food();
        food.setFoodId(rs.getString("food_id"));
        food.setName(rs.getString("name"));
        food.setDefaultUnit(rs.getString("default_unit"));
        
        // 解析JSON字段
        String keywordsJson = rs.getString("keywords");
        String[] keywordsArray = gson.fromJson(keywordsJson, String[].class);
        food.setKeywords(Arrays.asList(keywordsArray));
        
        String nutritionJson = rs.getString("nutrition");
        Map<String, Double> nutrition = gson.fromJson(nutritionJson, Map.class);
        food.setNutrition(nutrition);
        
        return food;
    }
}