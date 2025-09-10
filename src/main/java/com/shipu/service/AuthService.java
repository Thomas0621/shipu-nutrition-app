package com.shipu.service;

import com.shipu.dao.UserDAO;
import com.shipu.model.User;
import com.shipu.util.JWTUtil;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

public class AuthService {
    private final UserDAO userDAO = new UserDAO();

    // 用户注册
    public Map<String, Object> register(String username, String password, String confirmPassword) {
        Map<String, Object> result = new HashMap<>();

        // 验证参数
        if (username == null || username.isEmpty() || password == null || password.isEmpty()) {
            result.put("success", false);
            result.put("message", "用户名和密码不能为空");
            return result;
        }

        if (!password.equals(confirmPassword)) {
            result.put("success", false);
            result.put("message", "两次输入的密码不一致");
            return result;
        }

        // 检查用户名是否已存在
        if (userDAO.existsByUsername(username)) {
            result.put("success", false);
            result.put("message", "用户名已存在");
            return result;
        }

        // 创建新用户
        User user = new User();
        user.setUsername(username);
        user.setPassword(password); // 实际应用中应该加密存储密码

        if (userDAO.addUser(user)) {
            Map<String, Object> data = new HashMap<>();
            data.put("userId", user.getUserId());
            data.put("username", user.getUsername());
            
            result.put("success", true);
            result.put("message", "注册成功");
            result.put("data", data);
        } else {
            result.put("success", false);
            result.put("message", "注册失败，请稍后重试");
        }

        return result;
    }

    // 用户登录
    public Map<String, Object> login(String username, String password) {
        Map<String, Object> result = new HashMap<>();

        // 验证参数
        if (username == null || username.isEmpty() || password == null || password.isEmpty()) {
            result.put("success", false);
            result.put("message", "用户名和密码不能为空");
            return result;
        }

        // 查找用户
        User user = userDAO.findByUsername(username);
        if (user == null || !user.getPassword().equals(password)) { // 实际应用中应该使用加密密码进行验证
            result.put("success", false);
            result.put("message", "用户名或密码错误");
            return result;
        }

        // 生成JWT令牌
        String token = JWTUtil.generateToken(user.getUserId(), user.getUsername());
        LocalDateTime expireTime = LocalDateTime.now().plusDays(1);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        Map<String, Object> data = new HashMap<>();
        data.put("userId", user.getUserId());
        data.put("username", user.getUsername());
        data.put("token", token);
        data.put("expireTime", expireTime.format(formatter));

        result.put("success", true);
        result.put("message", "登录成功");
        result.put("data", data);

        return result;
    }

    // 获取用户信息
    public Map<String, Object> getUserInfo(String userId) {
        Map<String, Object> result = new HashMap<>();

        // 查找用户
        User user = userDAO.findById(userId);
        if (user == null) {
            result.put("success", false);
            result.put("message", "用户不存在");
            return result;
        }

        Map<String, Object> data = new HashMap<>();
        data.put("userId", user.getUserId());
        data.put("username", user.getUsername());
        data.put("nickname", user.getNickname());
        data.put("avatar", user.getAvatar());
        data.put("createdAt", user.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));

        result.put("success", true);
        result.put("message", "获取成功");
        result.put("data", data);

        return result;
    }
}