package com.smartcommunity.platform.notice.dto;

import com.smartcommunity.platform.user.UserRole;
import java.time.LocalDateTime;
import javax.validation.constraints.Future;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateNoticeRequest {

    @NotBlank(message = "公告标题不能为空")
    private String title;

    @NotBlank(message = "公告内容不能为空")
    private String content;

    @NotNull(message = "目标角色不能为空")
    private UserRole targetRole;

    @NotNull(message = "有效期不能为空")
    @Future(message = "有效期必须晚于当前时间")
    private LocalDateTime expireAt;

    private Boolean pinned;
    private String attachmentUrl;
}
