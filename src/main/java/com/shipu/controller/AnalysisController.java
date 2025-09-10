package com.shipu.controller;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.shipu.model.RecipeItem;
import com.shipu.service.AnalysisService;
import com.shipu.util.BaseHandler;
import com.shipu.util.JWTUtil;
import com.shipu.util.ResponseUtil;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class AnalysisController extends BaseHandler {
    private final AnalysisService analysisService = new AnalysisService();

    @Override
    protected void handleGet(HttpExchange exchange, String path, Map<String, String> queryParams) throws IOException {
        String token = extractTokenFromHeader(exchange.getRequestHeaders().getFirst("Authorization"));

        // 验证token
        if (!validateToken(token, exchange)) {
            return;
        }

        try {
            String userId = JWTUtil.getUserIdFromToken(token);

            if (path.contains("/history")) {
                // 获取历史分析记录
                int page = Integer.parseInt(queryParams.getOrDefault("page", "1"));
                int pageSize = Integer.parseInt(queryParams.getOrDefault("pageSize", "10"));

                Map<String, Object> result = analysisService.getHistoryRecords(userId, page, pageSize);
                if ((boolean) result.get("success")) {
                    sendResponse(exchange, 200, ResponseUtil.success(result.get("data")));
                } else {
                    sendResponse(exchange, 500, ResponseUtil.error(500, (String) result.get("message")));
                }
            } else if (path.contains("/detail/")) {
                // 获取分析记录详情
                String recordId = extractRecordIdFromPath(path);

                Map<String, Object> result = analysisService.getRecordDetail(userId, recordId);
                if ((boolean) result.get("success")) {
                    sendResponse(exchange, 200, ResponseUtil.success(result.get("data")));
                } else if (result.get("message").equals("记录不存在")) {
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
        String token = extractTokenFromHeader(exchange.getRequestHeaders().getFirst("Authorization"));

        // 验证token
        if (!validateToken(token, exchange)) {
            return;
        }

        try {
            String userId = JWTUtil.getUserIdFromToken(token);
            JsonObject requestJson = JsonParser.parseString(requestBody).getAsJsonObject();

            if (path.contains("/analyze")) {
                // 分析食谱
                JsonArray ingredientsArray = requestJson.getAsJsonArray("ingredients");
                List<RecipeItem> ingredients = new ArrayList<>();

                for (int i = 0; i < ingredientsArray.size(); i++) {
                    JsonObject itemJson = ingredientsArray.get(i).getAsJsonObject();
                    RecipeItem item = new RecipeItem(
                            itemJson.get("name").getAsString(),
                            itemJson.get("amount").getAsDouble(),
                            itemJson.get("unit").getAsString()
                    );
                    ingredients.add(item);
                }

                Map<String, Object> result = analysisService.analyzeRecipe(ingredients, userId, true);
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
    protected void handlePut(HttpExchange exchange, String path, String requestBody) throws IOException {
        sendResponse(exchange, 405, ResponseUtil.error(405, "不支持PUT方法"));
    }

    @Override
    protected void handleDelete(HttpExchange exchange, String path, Map<String, String> queryParams) throws IOException {
        String token = extractTokenFromHeader(exchange.getRequestHeaders().getFirst("Authorization"));

        // 验证token
        if (!validateToken(token, exchange)) {
            return;
        }

        try {
            String userId = JWTUtil.getUserIdFromToken(token);

            if (path.contains("/delete/")) {
                // 删除分析记录
                String recordId = extractRecordIdFromPath(path);

                Map<String, Object> result = analysisService.deleteRecord(userId, recordId);
                if ((boolean) result.get("success")) {
                    sendResponse(exchange, 200, ResponseUtil.success(null));
                } else if (result.get("message").equals("记录不存在")) {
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

    // 从路径中提取记录ID
    private String extractRecordIdFromPath(String path) {
        String[] parts = path.split("/");
        return parts[parts.length - 1];
    }
}