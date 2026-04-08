package com.smartcommunity.platform.integration;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UploadPolicyResponse {

    private String bucket;
    private String uploadUrl;
    private String directory;
    private Integer maxSizeMb;
    private LocalDateTime expireAt;
}
