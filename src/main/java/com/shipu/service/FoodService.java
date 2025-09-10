package com.shipu.service;

import com.shipu.dao.FoodDAO;
import com.shipu.model.Food;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FoodService {
    private final FoodDAO foodDAO = new FoodDAO();

    // 搜索食物数据库
    public Map<String, Object> searchFoods(String keyword, int page, int pageSize) {
        Map<String, Object> result = new HashMap<>();

        // 验证参数
        if (keyword == null || keyword.isEmpty()) {
            result.put("success", false);
            result.put("message", "搜索关键词不能为空");
            return result;
        }

        if (page < 1) page = 1;
        if (pageSize < 1) pageSize = 10;
        if (pageSize > 100) pageSize = 100;

        try {
            List<Food> foods = foodDAO.searchFoods(keyword, page, pageSize);
            int total = foodDAO.getTotalSearchResults(keyword);

            // 构建分页数据
            Map<String, Object> data = new HashMap<>();
            data.put("total", total);
            data.put("page", page);
            data.put("pageSize", pageSize);
            data.put("foods", foods);

            result.put("success", true);
            result.put("message", "搜索成功");
            result.put("data", data);
        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "搜索失败，请稍后重试");
        }

        return result;
    }

    // 获取食物详情
    public Map<String, Object> getFoodDetail(String foodId) {
        Map<String, Object> result = new HashMap<>();

        // 验证参数
        if (foodId == null || foodId.isEmpty()) {
            result.put("success", false);
            result.put("message", "食物ID不能为空");
            return result;
        }

        try {
            Food food = foodDAO.getFoodById(foodId);
            if (food == null) {
                result.put("success", false);
                result.put("message", "食物不存在");
                return result;
            }

            result.put("success", true);
            result.put("message", "获取成功");
            result.put("data", food);
        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "获取失败，请稍后重试");
        }

        return result;
    }
}