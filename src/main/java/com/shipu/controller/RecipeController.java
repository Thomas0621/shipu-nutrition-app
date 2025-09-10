package com.shipu.controller;

import com.shipu.service.RecipeService;
import com.shipu.util.BaseHandler;
import com.shipu.util.JWTUtil;
import com.shipu.util.ResponseUtil;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.util.Map;

public class RecipeController extends BaseHandler {
    private final RecipeService recipeService = new RecipeService();

    @Override
    protected void handleGet(HttpExchange exchange, String path, Map<String, String> queryParams) throws IOException {
        String token = extractTokenFromHeader(exchange.getRequestHeaders().getFirst("Authorization"));

        // 验证token
        if (!validateToken(token, exchange)) {
            return;
        }

        try {
            if (path.contains("/categories")) {
                // 获取所有食谱分类
                Map<String, Object> result = recipeService.getAllCategories();
                if ((boolean) result.get("success")) {
                    sendResponse(exchange, 200, ResponseUtil.success(result.get("data")));
                } else {
                    sendResponse(exchange, 500, ResponseUtil.error(500, (String) result.get("message")));
                }
            } else if (path.contains("/category/")) {
                // 获取特定分类的食谱列表
                String categoryId = extractIdFromPath(path);
                int page = Integer.parseInt(queryParams.getOrDefault("page", "1"));
                int pageSize = Integer.parseInt(queryParams.getOrDefault("pageSize", "10"));

                Map<String, Object> result = recipeService.getRecipesByCategory(categoryId, page, pageSize);
                if ((boolean) result.get("success")) {
                    sendResponse(exchange, 200, ResponseUtil.success(result.get("data")));
                } else {
                    sendResponse(exchange, 400, ResponseUtil.error(400, (String) result.get("message")));
                }
            } else if (path.contains("/detail/")) {
                // 获取食谱详情
                String recipeId = extractIdFromPath(path);

                Map<String, Object> result = recipeService.getRecipeDetail(recipeId);
                if ((boolean) result.get("success")) {
                    sendResponse(exchange, 200, ResponseUtil.success(result.get("data")));
                } else if (result.get("message").equals("食谱不存在")) {
                    sendResponse(exchange, 404, ResponseUtil.error(404, (String) result.get("message")));
                } else {
                    sendResponse(exchange, 400, ResponseUtil.error(400, (String) result.get("message")));
                }
            } else if (path.contains("/search")) {
                // 搜索食谱
                String keyword = queryParams.get("keyword");
                String categoryId = queryParams.get("categoryId");
                Double minCalories = queryParams.containsKey("minCalories") ? Double.parseDouble(queryParams.get("minCalories")) : null;
                Double maxCalories = queryParams.containsKey("maxCalories") ? Double.parseDouble(queryParams.get("maxCalories")) : null;
                int page = Integer.parseInt(queryParams.getOrDefault("page", "1"));
                int pageSize = Integer.parseInt(queryParams.getOrDefault("pageSize", "10"));

                Map<String, Object> result = recipeService.searchRecipes(keyword, categoryId, minCalories, maxCalories, page, pageSize);
                if ((boolean) result.get("success")) {
                    sendResponse(exchange, 200, ResponseUtil.success(result.get("data")));
                } else {
                    sendResponse(exchange, 400, ResponseUtil.error(400, (String) result.get("message")));
                }
            } else {
                sendResponse(exchange, 404, ResponseUtil.error(404, "路径不存在"));
            }
        } catch (Exception e) {
            e.printStackTrace();
            sendResponse(exchange, 500, ResponseUtil.error(500, "服务器内部错误"));
        }
    }

    @Override
    protected void handlePost(HttpExchange exchange, String path, String requestBody) throws IOException {
        sendResponse(exchange, 405, ResponseUtil.error(405, "不支持POST方法"));
    }

    @Override
    protected void handlePut(HttpExchange exchange, String path, String requestBody) throws IOException {
        sendResponse(exchange, 405, ResponseUtil.error(405, "不支持PUT方法"));
    }

    @Override
    protected void handleDelete(HttpExchange exchange, String path, Map<String, String> queryParams) throws IOException {
        sendResponse(exchange, 405, ResponseUtil.error(405, "不支持DELETE方法"));
    }

    // 从Authorization头中提取token
    private String extractTokenFromHeader(String authorizationHeader) {
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            return authorizationHeader.substring(7);
        }
        return null;
    }

    // 验证token，如果无效则发送错误响应并返回false
    private boolean validateToken(String token, HttpExchange exchange) throws IOException {
        if (token == null) {
            sendResponse(exchange, 401, ResponseUtil.error(401, "未提供token"));
            return false;
        }

        try {
            // 从token中获取用户信息
            String userId = JWTUtil.getUserIdFromToken(token);
            String username = JWTUtil.getUsernameFromToken(token);
            
            // 使用获取到的用户信息验证token
            if (!JWTUtil.validateToken(token, userId, username)) {
                sendResponse(exchange, 401, ResponseUtil.error(401, "无效的token"));
                return false;
            }
            
            return true;
        } catch (Exception e) {
            sendResponse(exchange, 401, ResponseUtil.error(401, "无效的token"));
            return false;
        }
    }

    // 从路径中提取ID
    private String extractIdFromPath(String path) {
        String[] parts = path.split("/");
        return parts[parts.length - 1];
    }
}