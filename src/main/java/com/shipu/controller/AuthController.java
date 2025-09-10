package com.shipu.controller;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.shipu.service.AuthService;
import com.shipu.util.BaseHandler;
import com.shipu.util.JWTUtil;
import com.shipu.util.ResponseUtil;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Map;

public class AuthController extends BaseHandler {
    private final AuthService authService = new AuthService();

    @Override
    protected void handleGet(HttpExchange exchange, String path, Map<String, String> queryParams) throws IOException {
        // 处理GET请求，主要用于检查token有效性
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

            Map<String, Object> userInfo = authService.getUserInfo(userId);
            if ((boolean) userInfo.get("success")) {
                sendResponse(exchange, 200, ResponseUtil.success(userInfo.get("data")));
            } else {
                sendResponse(exchange, 404, ResponseUtil.error(404, (String) userInfo.get("message")));
            }
        } catch (Exception e) {
            e.printStackTrace();
            sendResponse(exchange, 500, ResponseUtil.error(500, "服务器内部错误"));
        }
    }

    @Override
    protected void handlePost(HttpExchange exchange, String path, String requestBody) throws IOException {
        // 处理POST请求，包括注册和登录
        try {
            JsonObject requestData = JsonParser.parseString(requestBody).getAsJsonObject();
            
            if (path.contains("/register")) {
                // 用户注册
                String username = requestData.get("username").getAsString();
                String password = requestData.get("password").getAsString();
                String email = requestData.get("email").getAsString();
                
                Map<String, Object> result = authService.register(username, password, email);
                if ((boolean) result.get("success")) {
                    sendResponse(exchange, 200, ResponseUtil.success(result.get("data")));
                } else {
                    sendResponse(exchange, 400, ResponseUtil.error(400, (String) result.get("message")));
                }
            } else if (path.contains("/login")) {
                // 用户登录
                String username = requestData.get("username").getAsString();
                String password = requestData.get("password").getAsString();
                
                Map<String, Object> result = authService.login(username, password);
                if ((boolean) result.get("success")) {
                    sendResponse(exchange, 200, ResponseUtil.success(result.get("data")));
                } else {
                    sendResponse(exchange, 401, ResponseUtil.error(401, (String) result.get("message")));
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