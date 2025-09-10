package com.shipu;

import com.shipu.controller.AuthController;
import com.shipu.controller.AnalysisController;
import com.shipu.controller.FoodController;
import com.shipu.controller.NutritionController;
import com.shipu.controller.RecipeController;
import com.shipu.util.BaseHandler;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Main {
    private static final int PORT = 8080;

    public static void main(String[] args) {
        try {
            // 创建HTTP服务器
            HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
            System.out.println("服务器启动在端口: " + PORT);

            // 注册所有控制器
            registerControllers(server);

            // 启动服务器
            server.start();
            System.out.println("服务器启动成功，等待请求...");
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("服务器启动失败: " + e.getMessage());
        }
    }

    private static void registerControllers(HttpServer server) {
        // 注册认证控制器
        server.createContext("/api/auth/register", httpExchange -> {
            handleRequest(new AuthController(), httpExchange);
        });
        server.createContext("/api/auth/login", httpExchange -> {
            handleRequest(new AuthController(), httpExchange);
        });
        server.createContext("/api/auth/me", httpExchange -> {
            handleRequest(new AuthController(), httpExchange);
        });

        // 注册食谱控制器
        server.createContext("/api/recipes/categories", httpExchange -> {
            handleRequest(new RecipeController(), httpExchange);
        });
        server.createContext("/api/recipes/category/", httpExchange -> {
            handleRequestWithPathParams(new RecipeController(), httpExchange, "/api/recipes/category/([^/]+)", "categoryId");
        });
        server.createContext("/api/recipes/detail/", httpExchange -> {
            handleRequestWithPathParams(new RecipeController(), httpExchange, "/api/recipes/detail/([^/]+)", "recipeId");
        });
        server.createContext("/api/recipes/search", httpExchange -> {
            handleRequest(new RecipeController(), httpExchange);
        });

        // 注册食物控制器
        server.createContext("/api/foods/search", httpExchange -> {
            handleRequest(new FoodController(), httpExchange);
        });
        server.createContext("/api/foods/detail/", httpExchange -> {
            handleRequestWithPathParams(new FoodController(), httpExchange, "/api/foods/detail/([^/]+)", "foodId");
        });

        // 注册分析控制器
        server.createContext("/api/analysis/analyze", httpExchange -> {
            handleRequest(new AnalysisController(), httpExchange);
        });
        server.createContext("/api/analysis/history", httpExchange -> {
            handleRequest(new AnalysisController(), httpExchange);
        });
        server.createContext("/api/analysis/detail/", httpExchange -> {
            handleRequestWithPathParams(new AnalysisController(), httpExchange, "/api/analysis/detail/([^/]+)", "recordId");
        });
        server.createContext("/api/analysis/delete/", httpExchange -> {
            handleRequestWithPathParams(new AnalysisController(), httpExchange, "/api/analysis/delete/([^/]+)", "recordId");
        });

        // 注册营养控制器
        server.createContext("/api/nutrition/standards", httpExchange -> {
            handleRequest(new NutritionController(), httpExchange);
        });
        server.createContext("/api/nutrition/standard", httpExchange -> {
            handleRequest(new NutritionController(), httpExchange);
        });
    }

    private static void handleRequest(BaseHandler handler, com.sun.net.httpserver.HttpExchange httpExchange) {
        try {
            handler.handle(httpExchange);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void handleRequestWithPathParams(BaseHandler handler, com.sun.net.httpserver.HttpExchange httpExchange, String regex, String paramName) {
        try {
            String path = httpExchange.getRequestURI().getPath();
            Pattern pattern = Pattern.compile(regex);
            Matcher matcher = pattern.matcher(path);
            Map<String, String> pathParams = new HashMap<>();

            if (matcher.find()) {
                pathParams.put(paramName, matcher.group(1));
            }

            handler.handleWithPathParams(httpExchange, pathParams);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}