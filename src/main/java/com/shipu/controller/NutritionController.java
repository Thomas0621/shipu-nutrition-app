package com.shipu.controller;

import com.shipu.service.NutritionService;
import com.shipu.util.BaseHandler;
import com.shipu.util.JWTUtil;
import com.shipu.util.ResponseUtil;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.util.Map;

public class NutritionController extends BaseHandler {
    private final NutritionService nutritionService = new NutritionService();

    @Override
    protected void handleGet(HttpExchange exchange, String path, Map<String, String> queryParams) throws IOException {
        // 处理GET请求，主要用于获取营养推荐标准
        String token = extractTokenFromHeader(exchange.getRequestHeaders().getFirst("Authorization"));
        if (token == null) {
            sendResponse(exchange, 401, ResponseUtil.error(401, "未提供token"));
            return;
        }

        try {
            // 从token中获取用户信息
            String userId = JWTUtil.getUserIdFromToken(token);
            String username = JWTUtil.getUsernameFromToken(token);
            
            // 使用获取到的用户信息验证token
            if (!JWTUtil.validateToken(token, userId, username)) {
                sendResponse(exchange, 401, ResponseUtil.error(401, "无效的token"));
                return;
            }

            if (path.contains("/standards")) {
                // 获取所有营养推荐标准
                Map<String, Object> result = nutritionService.getAllNutritionStandards();
                if ((boolean) result.get("success")) {
                    sendResponse(exchange, 200, ResponseUtil.success(result.get("data")));
                } else {
                    sendResponse(exchange, 400, ResponseUtil.error(400, (String) result.get("message")));
                }
            } else if (path.contains("/standard")) {
                // 根据条件获取特定营养推荐标准
                String group = queryParams.get("group");
                String gender = queryParams.get("gender");
                String ageRange = queryParams.get("ageRange");

                Map<String, Object> result = nutritionService.getNutritionStandard(group, gender, ageRange);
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
}