package com.shipu.controller;

import com.shipu.service.FoodService;
import com.shipu.util.BaseHandler;
import com.shipu.util.JWTUtil;
import com.shipu.util.ResponseUtil;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.util.Map;

public class FoodController extends BaseHandler {
    private final FoodService foodService = new FoodService();

    @Override
    protected void handleGet(HttpExchange exchange, String path, Map<String, String> queryParams) throws IOException {
        String token = extractTokenFromHeader(exchange.getRequestHeaders().getFirst("Authorization"));

        // 验证token
        if (!validateToken(token, exchange)) {
            return;
        }

        try {
            if (path.contains("/search")) {
                // 搜索食物
                String keyword = queryParams.get("keyword");
                int page = Integer.parseInt(queryParams.getOrDefault("page", "1"));
                int pageSize = Integer.parseInt(queryParams.getOrDefault("pageSize", "10"));

                Map<String, Object> result = foodService.searchFoods(keyword, page, pageSize);
                if ((boolean) result.get("success")) {
                    sendResponse(exchange, 200, ResponseUtil.success(result.get("data")));
                } else {
                    sendResponse(exchange, 400, ResponseUtil.error(400, (String) result.get("message")));
                }
            } else if (path.contains("/detail/")) {
                // 获取食物详情
                String foodId = extractIdFromPath(path);

                Map<String, Object> result = foodService.getFoodDetail(foodId);
                if ((boolean) result.get("success")) {
                    sendResponse(exchange, 200, ResponseUtil.success(result.get("data")));
                } else if (result.get("message").equals("食物不存在")) {
                    sendResponse(exchange, 404, ResponseUtil.error(404, (String) result.get("message")));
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