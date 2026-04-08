package com.smartcommunity.platform.common.web;

import com.smartcommunity.platform.common.api.ApiResponse;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PublicController {

    @GetMapping("/")
    public ApiResponse<Map<String, Object>> index() {
        Map<String, Object> data = new LinkedHashMap<String, Object>();
        data.put("name", "smart-community-backend");
        data.put("status", "UP");
        data.put("login", "/api/auth/login");
        data.put("health", "/api/health");
        return ApiResponse.success("服务运行中", data);
    }

    @GetMapping("/api/health")
    public ApiResponse<Map<String, Object>> health() {
        Map<String, Object> data = new LinkedHashMap<String, Object>();
        data.put("status", "UP");
        data.put("service", "smart-community-backend");
        return ApiResponse.success("服务健康", data);
    }
}
