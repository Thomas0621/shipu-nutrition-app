package com.shipu.service;

import com.shipu.dao.NutritionStandardDAO;
import com.shipu.model.NutritionStandard;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class NutritionService {
    private final NutritionStandardDAO nutritionStandardDAO = new NutritionStandardDAO();

    // 获取所有营养推荐标准
    public Map<String, Object> getAllNutritionStandards() {
        Map<String, Object> result = new HashMap<>();

        try {
            List<NutritionStandard> standards = nutritionStandardDAO.getAllStandards();
            result.put("success", true);
            result.put("message", "获取成功");
            result.put("data", standards);
        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "获取失败，请稍后重试");
        }

        return result;
    }

    // 根据人群、性别和年龄段获取营养推荐标准
    public Map<String, Object> getNutritionStandard(String group, String gender, String ageRange) {
        Map<String, Object> result = new HashMap<>();

        // 验证参数
        if (group == null || group.isEmpty()) {
            result.put("success", false);
            result.put("message", "人群类型不能为空");
            return result;
        }

        if (gender == null || gender.isEmpty()) {
            result.put("success", false);
            result.put("message", "性别不能为空");
            return result;
        }

        if (ageRange == null || ageRange.isEmpty()) {
            result.put("success", false);
            result.put("message", "年龄段不能为空");
            return result;
        }

        try {
            NutritionStandard standard = nutritionStandardDAO.getStandardByGroupGenderAge(group, gender, ageRange);
            if (standard == null) {
                result.put("success", false);
                result.put("message", "未找到对应的营养推荐标准");
                return result;
            }

            result.put("success", true);
            result.put("message", "获取成功");
            result.put("data", standard);
        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "获取失败，请稍后重试");
        }

        return result;
    }
}