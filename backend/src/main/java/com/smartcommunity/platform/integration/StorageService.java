package com.smartcommunity.platform.integration;

import com.smartcommunity.platform.config.AppProperties;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class StorageService {

    private final AppProperties appProperties;

    public UploadPolicyResponse createUploadPolicy(String module) {
        return new UploadPolicyResponse(
            appProperties.getStorage().getBucket(),
            appProperties.getStorage().getUploadUrl(),
            "community/" + module + "/",
            20,
            LocalDateTime.now().plusMinutes(30)
        );
    }
}

