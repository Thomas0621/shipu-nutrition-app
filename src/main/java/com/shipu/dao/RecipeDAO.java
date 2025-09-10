package com.shipu.dao;

import com.shipu.config.DatabaseConfig;
import com.shipu.model.Recipe;
import com.shipu.model.RecipeCategory;
import com.shipu.model.RecipeItem;
import com.google.gson.Gson;

import java.sql.*;
import java.util.*;

public class RecipeDAO {
    private static final Gson gson = new Gson();

    // 获取所有食谱分类
    public List<RecipeCategory> getAllCategories() {
        List<RecipeCategory> categories = new ArrayList<>();
        String sql = "SELECT * FROM recipe_categories";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                RecipeCategory category = new RecipeCategory();
                category.setCategoryId(rs.getString("category_id"));
                category.setCategoryName(rs.getString("category_name"));
                category.setRecipeCount(rs.getInt("recipe_count"));
                categories.add(category);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return categories;
    }

    // 根据分类ID获取食谱列表（分页）
    public List<Recipe> getRecipesByCategory(String categoryId, int page, int pageSize) {
        List<Recipe> recipes = new ArrayList<>();
        int offset = (page - 1) * pageSize;
        String sql = "SELECT * FROM recipes WHERE category_id = ? ORDER BY rating DESC LIMIT ? OFFSET ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, categoryId);
            pstmt.setInt(2, pageSize);
            pstmt.setInt(3, offset);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                recipes.add(mapResultSetToRecipe(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return recipes;
    }

    // 根据分类ID获取食谱总数
    public int getTotalRecipesByCategory(String categoryId) {
        String sql = "SELECT COUNT(*) FROM recipes WHERE category_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, categoryId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // 根据ID获取食谱详情
    public Recipe getRecipeById(String recipeId) {
        String sql = "SELECT * FROM recipes WHERE recipe_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, recipeId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToRecipe(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // 搜索食谱（支持关键词、分类、热量范围）
    public List<Recipe> searchRecipes(String keyword, String categoryId, Double minCalories, Double maxCalories, int page, int pageSize) {
        List<Recipe> recipes = new ArrayList<>();
        int offset = (page - 1) * pageSize;
        StringBuilder sqlBuilder = new StringBuilder("SELECT * FROM recipes WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.isEmpty()) {
            sqlBuilder.append(" AND (recipe_name LIKE ? OR description LIKE ?)");
            params.add("%" + keyword + "%");
            params.add("%" + keyword + "%");
        }

        if (categoryId != null && !categoryId.isEmpty()) {
            sqlBuilder.append(" AND category_id = ?");
            params.add(categoryId);
        }

        if (minCalories != null) {
            sqlBuilder.append(" AND JSON_EXTRACT(nutrition, '$.\"热量(kcal)\"') >= ?");
            params.add(minCalories);
        }

        if (maxCalories != null) {
            sqlBuilder.append(" AND JSON_EXTRACT(nutrition, '$.\"热量(kcal)\"') <= ?");
            params.add(maxCalories);
        }

        sqlBuilder.append(" ORDER BY rating DESC LIMIT ? OFFSET ?");
        params.add(pageSize);
        params.add(offset);

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sqlBuilder.toString())) {
            
            // 设置参数
            for (int i = 0; i < params.size(); i++) {
                pstmt.setObject(i + 1, params.get(i));
            }

            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                recipes.add(mapResultSetToRecipe(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return recipes;
    }

    // 获取搜索结果总数
    public int getTotalSearchResults(String keyword, String categoryId, Double minCalories, Double maxCalories) {
        StringBuilder sqlBuilder = new StringBuilder("SELECT COUNT(*) FROM recipes WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.isEmpty()) {
            sqlBuilder.append(" AND (recipe_name LIKE ? OR description LIKE ?)");
            params.add("%" + keyword + "%");
            params.add("%" + keyword + "%");
        }

        if (categoryId != null && !categoryId.isEmpty()) {
            sqlBuilder.append(" AND category_id = ?");
            params.add(categoryId);
        }

        if (minCalories != null) {
            sqlBuilder.append(" AND JSON_EXTRACT(nutrition, '$.\"热量(kcal)\"') >= ?");
            params.add(minCalories);
        }

        if (maxCalories != null) {
            sqlBuilder.append(" AND JSON_EXTRACT(nutrition, '$.\"热量(kcal)\"') <= ?");
            params.add(maxCalories);
        }

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sqlBuilder.toString())) {
            
            // 设置参数
            for (int i = 0; i < params.size(); i++) {
                pstmt.setObject(i + 1, params.get(i));
            }

            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // 将ResultSet映射到Recipe对象
    private Recipe mapResultSetToRecipe(ResultSet rs) throws SQLException {
        Recipe recipe = new Recipe();
        recipe.setRecipeId(rs.getString("recipe_id"));
        recipe.setRecipeName(rs.getString("recipe_name"));
        recipe.setDescription(rs.getString("description"));
        recipe.setCategoryId(rs.getString("category_id"));
        recipe.setCategoryName(rs.getString("category_name"));
        recipe.setImageUrl(rs.getString("image_url"));
        recipe.setCoverImageUrl(rs.getString("cover_image_url"));
        recipe.setRating(rs.getDouble("rating"));
        recipe.setPrepTime(rs.getInt("prep_time"));
        recipe.setCookTime(rs.getInt("cook_time"));
        recipe.setDifficulty(rs.getString("difficulty"));
        recipe.setServings(rs.getInt("servings"));
        
        // 解析JSON字段
        String ingredientsJson = rs.getString("ingredients");
        RecipeItem[] ingredientsArray = gson.fromJson(ingredientsJson, RecipeItem[].class);
        recipe.setIngredients(Arrays.asList(ingredientsArray));
        
        String instructionsJson = rs.getString("instructions");
        String[] instructionsArray = gson.fromJson(instructionsJson, String[].class);
        recipe.setInstructions(Arrays.asList(instructionsArray));
        
        String nutritionJson = rs.getString("nutrition");
        Map<String, Double> nutrition = gson.fromJson(nutritionJson, Map.class);
        recipe.setNutrition(nutrition);
        
        return recipe;
    }
}