package org.paddleproject.paddle.entity;

import lombok.Data;
import java.util.List;

@Data
public class Dialog {
    int id;
    String text;
    String location;           // 保持向后兼容，单个城市
    List<String> locations;    // 新增：支持多个城市
    int minSalary;
    int maxSalary;

    public Dialog(int id,String text,String location,int minSalary,int maxSalary) {
        this.id = id;
        this.text = text;
        this.location=location;
        this.minSalary=minSalary;
        this.maxSalary=maxSalary;
    }
    
    // 新增构造函数支持多城市
    public Dialog(int id, String text, List<String> locations, int minSalary, int maxSalary) {
        this.id = id;
        this.text = text;
        this.locations = locations;
        this.minSalary = minSalary;
        this.maxSalary = maxSalary;
    }
    
    // 获取所有期望城市的方法
    public List<String> getAllLocations() {
        if (locations != null && !locations.isEmpty()) {
            return locations;
        } else if (location != null && !location.trim().isEmpty()) {
            return List.of(location.trim());
        }
        return List.of();
    }
}
