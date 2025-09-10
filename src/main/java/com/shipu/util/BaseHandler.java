package com.shipu.util;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.google.gson.Gson;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public abstract class BaseHandler implements HttpHandler {
    protected static final Gson gson = new Gson();

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            String method = exchange.getRequestMethod();
            String path = exchange.getRequestURI().getPath();
            Map<String, String> queryParams = parseQueryParams(exchange.getRequestURI().getQuery());

            switch (method) {
                case "GET":
                    handleGet(exchange, path, queryParams);
                    break;
                case "POST":
                    handlePost(exchange, path, readRequestBody(exchange));
                    break;
                case "PUT":
                    handlePut(exchange, path, readRequestBody(exchange));
                    break;
                case "DELETE":
                    handleDelete(exchange, path, queryParams);
                    break;
                default:
                    sendResponse(exchange, 405, ResponseUtil.error(405, "不支持的请求方法"));
            }
        } catch (Exception e) {
            e.printStackTrace();
            sendResponse(exchange, 500, ResponseUtil.error(500, "服务器内部错误"));
        }
    }

    // 处理GET请求
    protected abstract void handleGet(HttpExchange exchange, String path, Map<String, String> queryParams) throws IOException;

    // 处理POST请求
    protected abstract void handlePost(HttpExchange exchange, String path, String requestBody) throws IOException;

    // 处理PUT请求
    protected abstract void handlePut(HttpExchange exchange, String path, String requestBody) throws IOException;

    // 处理DELETE请求
    protected abstract void handleDelete(HttpExchange exchange, String path, Map<String, String> queryParams) throws IOException;

    // 读取请求体
    protected String readRequestBody(HttpExchange exchange) throws IOException {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                exchange.getRequestBody(), StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            return sb.toString();
        }
    }

    // 解析查询参数
    protected Map<String, String> parseQueryParams(String query) {
        Map<String, String> params = new HashMap<>();
        if (query != null) {
            String[] pairs = query.split("&");
            for (String pair : pairs) {
                String[] keyValue = pair.split("=");
                if (keyValue.length > 1) {
                    params.put(keyValue[0], keyValue[1]);
                } else if (keyValue.length == 1) {
                    params.put(keyValue[0], "");
                }
            }
        }
        return params;
    }

    // 发送响应
    protected void sendResponse(HttpExchange exchange, int statusCode, String response) throws IOException {
        byte[] responseBytes = response.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(statusCode, responseBytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(responseBytes);
        }
    }

    // 处理带路径参数的请求
    public void handleWithPathParams(HttpExchange exchange, Map<String, String> pathParams) throws IOException {
        try {
            String method = exchange.getRequestMethod();
            String path = exchange.getRequestURI().getPath();
            Map<String, String> queryParams = parseQueryParams(exchange.getRequestURI().getQuery());

            switch (method) {
                case "GET":
                    handleGet(exchange, path, queryParams);
                    break;
                case "POST":
                    handlePost(exchange, path, readRequestBody(exchange));
                    break;
                case "PUT":
                    handlePut(exchange, path, readRequestBody(exchange));
                    break;
                case "DELETE":
                    handleDelete(exchange, path, queryParams);
                    break;
                default:
                    sendResponse(exchange, 405, ResponseUtil.error(405, "不支持的请求方法"));
            }
        } catch (Exception e) {
            e.printStackTrace();
            sendResponse(exchange, 500, ResponseUtil.error(500, "服务器内部错误"));
        }
    }

    // 从路径中提取参数
    protected String extractPathParam(String path, String basePath) {
        if (path.startsWith(basePath)) {
            String param = path.substring(basePath.length());
            if (param.startsWith("/")) {
                param = param.substring(1);
            }
            return param;
        }
        return null;
    }

    // 验证请求头中的JWT令牌
    protected String validateToken(HttpExchange exchange) {
        String authorization = exchange.getRequestHeaders().getFirst("Authorization");
        if (authorization == null) {
            return null;
        }
        String token = JWTUtil.extractTokenFromHeader(authorization);
        if (token == null) {
            return null;
        }
        try {
            // 验证令牌是否有效（实际应用中可能需要更复杂的验证逻辑）
            if (JWTUtil.isTokenExpired(token)) {
                return null;
            }
            return JWTUtil.getUserIdFromToken(token);
        } catch (Exception e) {
            return null;
        }
    }
}