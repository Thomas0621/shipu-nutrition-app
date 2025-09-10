package com.shipu.util;

import com.google.gson.Gson;

import java.util.HashMap;
import java.util.Map;

public class ResponseUtil {
    private static final Gson gson = new Gson();

    // 成功响应
    public static <T> String success(T data) {
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("message", "操作成功");
        response.put("data", data);
        return gson.toJson(response);
    }

    // 成功响应，可以自定义消息
    public static <T> String successWithMessage(T data, String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("message", message);
        response.put("data", data);
        return gson.toJson(response);
    }

    // 失败响应
    public static String error(int code, String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("code", code);
        response.put("message", message);
        return gson.toJson(response);
    }

    // 分页数据响应
    public static <T> String paginatedResponse(int total, int page, int pageSize, T records) {
        Map<String, Object> data = new HashMap<>();
        data.put("total", total);
        data.put("page", page);
        data.put("pageSize", pageSize);
        data.put("records", records);
        return success(data);
    }

    // 分页食谱响应
    public static <T> String paginatedRecipeResponse(int total, int page, int pageSize, T recipes) {
        Map<String, Object> data = new HashMap<>();
        data.put("total", total);
        data.put("page", page);
        data.put("pageSize", pageSize);
        data.put("recipes", recipes);
        return success(data);
    }

    // 分页食物响应
    public static <T> String paginatedFoodResponse(int total, int page, int pageSize, T foods) {
        Map<String, Object> data = new HashMap<>();
        data.put("total", total);
        data.put("page", page);
        data.put("pageSize", pageSize);
        data.put("foods", foods);
        return success(data);
    }
}