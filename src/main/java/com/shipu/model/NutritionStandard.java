package com.shipu.model;

import java.util.Map;

public class NutritionStandard {
    private String group;
    private String gender;
    private String ageRange;
    private Map<String, NutritionRange> nutrition;

    // 内部类，表示营养成分的范围值
    public static class NutritionRange {
        private double min;
        private double max;
        private String unit;

        // 构造函数
        public NutritionRange() {
        }

        public NutritionRange(double min, double max, String unit) {
            this.min = min;
            this.max = max;
            this.unit = unit;
        }

        // Getter和Setter方法
        public double getMin() {
            return min;
        }

        public void setMin(double min) {
            this.min = min;
        }

        public double getMax() {
            return max;
        }

        public void setMax(double max) {
            this.max = max;
        }

        public String getUnit() {
            return unit;
        }

        public void setUnit(String unit) {
            this.unit = unit;
        }
    }

    // 构造函数
    public NutritionStandard() {
    }

    // Getter和Setter方法
    public String getGroup() {
        return group;
    }

    public void setGroup(String group) {
        this.group = group;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getAgeRange() {
        return ageRange;
    }

    public void setAgeRange(String ageRange) {
        this.ageRange = ageRange;
    }

    public Map<String, NutritionRange> getNutrition() {
        return nutrition;
    }

    public void setNutrition(Map<String, NutritionRange> nutrition) {
        this.nutrition = nutrition;
    }
}