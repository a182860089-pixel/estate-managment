package com.smartcommunity.platform.inspection;

import com.smartcommunity.platform.common.api.ApiResponse;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/staff/inspections")
@RequiredArgsConstructor
public class InspectionController {

    private final InspectionTaskRepository inspectionTaskRepository;

    @GetMapping
    @PreAuthorize("hasAnyRole('STAFF','ADMIN')")
    public ApiResponse<List<InspectionTask>> list() {
        List<InspectionTask> tasks = inspectionTaskRepository.findAll()
            .stream()
            .sorted(Comparator.comparing(InspectionTask::getScheduledAt).reversed())
            .collect(Collectors.toList());
        return ApiResponse.success(tasks);
    }
}

