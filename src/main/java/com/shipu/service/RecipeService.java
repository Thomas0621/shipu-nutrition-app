package com.shipu.service;

import com.shipu.dao.RecipeDAO;
import com.shipu.model.Recipe;
import com.shipu.model.RecipeCategory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RecipeService {
    private final RecipeDAO recipeDAO = new RecipeDAO();

    // 获取所有食谱分类
    public Map<String, Object> getAllCategories() {
        Map<String, Object> result = new HashMap<>();

        try {
            List<RecipeCategory> categories = recipeDAO.getAllCategories();
            result.put("success", true);
            result.put("message", "获取成功");
            result.put("data", categories);
        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "获取失败，请稍后重试");
        }

        return result;
    }

    // 获取特定分类的食谱列表（分页）
    public Map<String, Object> getRecipesByCategory(String categoryId, int page, int pageSize) {
        Map<String, Object> result = new HashMap<>();

        // 验证参数
        if (categoryId == null || categoryId.isEmpty()) {
            result.put("success", false);
            result.put("message", "分类ID不能为空");
            return result;
        }

        if (page < 1) page = 1;
        if (pageSize < 1) pageSize = 10;
        if (pageSize > 100) pageSize = 100;

        try {
            List<Recipe> recipes = recipeDAO.getRecipesByCategory(categoryId, page, pageSize);
            int total = recipeDAO.getTotalRecipesByCategory(categoryId);

            // 构建分页数据
            Map<String, Object> data = new HashMap<>();
            data.put("total", total);
            data.put("page", page);
            data.put("pageSize", pageSize);
            data.put("recipes", recipes);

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

    // 获取食谱详情
    public Map<String, Object> getRecipeDetail(String recipeId) {
        Map<String, Object> result = new HashMap<>();

        // 验证参数
        if (recipeId == null || recipeId.isEmpty()) {
            result.put("success", false);
            result.put("message", "食谱ID不能为空");
            return result;
        }

        try {
            Recipe recipe = recipeDAO.getRecipeById(recipeId);
            if (recipe == null) {
                result.put("success", false);
                result.put("message", "食谱不存在");
                return result;
            }

            result.put("success", true);
            result.put("message", "获取成功");
            result.put("data", recipe);
        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "获取失败，请稍后重试");
        }

        return result;
    }

    // 搜索食谱
    public Map<String, Object> searchRecipes(String keyword, String categoryId, Double minCalories, Double maxCalories, int page, int pageSize) {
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
            List<Recipe> recipes = recipeDAO.searchRecipes(keyword, categoryId, minCalories, maxCalories, page, pageSize);
            int total = recipeDAO.getTotalSearchResults(keyword, categoryId, minCalories, maxCalories);

            // 构建分页数据
            Map<String, Object> data = new HashMap<>();
            data.put("total", total);
            data.put("page", page);
            data.put("pageSize", pageSize);
            data.put("recipes", recipes);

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
}