package com.smartcommunity.platform.integration;

import com.smartcommunity.platform.common.api.ApiResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class StorageController {

    private final StorageService storageService;

    public StorageController(StorageService storageService) {
        this.storageService = storageService;
    }

    @GetMapping("/api/common/upload/policy")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<UploadPolicyResponse> policy(@RequestParam(defaultValue = "attachments") String module) {
        return ApiResponse.success(storageService.createUploadPolicy(module));
    }
}

