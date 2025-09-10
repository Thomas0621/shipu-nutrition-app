package com.shipu.dao;

import com.shipu.config.DatabaseConfig;
import com.shipu.model.AnalysisRecord;
import com.shipu.model.RecipeItem;
import com.google.gson.Gson;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;

public class AnalysisRecordDAO {
    private static final Gson gson = new Gson();

    // 保存分析记录
    public boolean saveAnalysisRecord(AnalysisRecord record) {
        String sql = "INSERT INTO analysis_records (analysis_id, user_id, timestamp, items, total_nutrition, recommendations) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            String analysisId = UUID.randomUUID().toString();
            record.setAnalysisId(analysisId);
            if (record.getTimestamp() == null) {
                record.setTimestamp(LocalDateTime.now());
            }

            pstmt.setString(1, analysisId);
            pstmt.setString(2, record.getUserId() != null ? record.getUserId() : "");
            pstmt.setTimestamp(3, Timestamp.valueOf(record.getTimestamp()));
            pstmt.setString(4, gson.toJson(record.getItems()));
            pstmt.setString(5, gson.toJson(record.getTotalNutrition()));
            pstmt.setString(6, gson.toJson(record.getRecommendations()));

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 根据用户ID获取分析记录列表（分页）
    public List<AnalysisRecord> getRecordsByUserId(String userId, int page, int pageSize) {
        List<AnalysisRecord> records = new ArrayList<>();
        int offset = (page - 1) * pageSize;
        String sql = "SELECT * FROM analysis_records WHERE user_id = ? ORDER BY timestamp DESC LIMIT ? OFFSET ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, userId);
            pstmt.setInt(2, pageSize);
            pstmt.setInt(3, offset);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                records.add(mapResultSetToRecord(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return records;
    }

    // 获取分析记录总数
    public int getTotalRecordsByUserId(String userId) {
        String sql = "SELECT COUNT(*) FROM analysis_records WHERE user_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, userId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // 根据ID获取分析记录详情
    public AnalysisRecord getRecordById(String analysisId) {
        String sql = "SELECT * FROM analysis_records WHERE analysis_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, analysisId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToRecord(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // 删除分析记录
    public boolean deleteRecord(String analysisId) {
        String sql = "DELETE FROM analysis_records WHERE analysis_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, analysisId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // 将ResultSet映射到AnalysisRecord对象
    private AnalysisRecord mapResultSetToRecord(ResultSet rs) throws SQLException {
        AnalysisRecord record = new AnalysisRecord();
        record.setAnalysisId(rs.getString("analysis_id"));
        record.setUserId(rs.getString("user_id"));
        record.setTimestamp(rs.getTimestamp("timestamp").toLocalDateTime());
        
        // 解析JSON字段
        String itemsJson = rs.getString("items");
        RecipeItem[] itemsArray = gson.fromJson(itemsJson, RecipeItem[].class);
        record.setItems(Arrays.asList(itemsArray));
        
        String totalNutritionJson = rs.getString("total_nutrition");
        Map<String, Double> totalNutrition = gson.fromJson(totalNutritionJson, Map.class);
        record.setTotalNutrition(totalNutrition);
        
        String recommendationsJson = rs.getString("recommendations");
        String[] recommendationsArray = gson.fromJson(recommendationsJson, String[].class);
        record.setRecommendations(Arrays.asList(recommendationsArray));
        
        return record;
    }
}