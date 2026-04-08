package com.smartcommunity.platform.property;

import com.smartcommunity.platform.common.api.ApiResponse;
import com.smartcommunity.platform.property.dto.PropertyUnitUpsertRequest;
import com.smartcommunity.platform.property.dto.PublicPropertyOptionResponse;
import com.smartcommunity.platform.property.dto.ResidentProfileUpsertRequest;
import com.smartcommunity.platform.property.dto.StaffOwnerInfoResponse;
import java.util.List;
import javax.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class PropertyController {

    private final PropertyService propertyService;

    @GetMapping("/api/admin/properties")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<List<PropertyUnit>> adminProperties() {
        return ApiResponse.success(propertyService.listProperties());
    }

    @GetMapping("/api/staff/properties")
    @PreAuthorize("hasAnyRole('STAFF','ADMIN')")
    public ApiResponse<List<PropertyUnit>> staffProperties() {
        return ApiResponse.success(propertyService.listProperties());
    }

    @GetMapping("/api/common/property-options")
    public ApiResponse<List<PublicPropertyOptionResponse>> publicPropertyOptions() {
        return ApiResponse.success(propertyService.listPublicPropertyOptions());
    }

    @PostMapping("/api/admin/properties")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<PropertyUnit> createProperty(@Valid @RequestBody PropertyUnitUpsertRequest request) {
        return ApiResponse.success("房屋创建成功", propertyService.createProperty(request));
    }

    @PutMapping("/api/admin/properties/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<PropertyUnit> updateProperty(
        @PathVariable Long id,
        @Valid @RequestBody PropertyUnitUpsertRequest request
    ) {
        return ApiResponse.success("房屋更新成功", propertyService.updateProperty(id, request));
    }

    @DeleteMapping("/api/admin/properties/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> deleteProperty(@PathVariable Long id) {
        propertyService.deleteProperty(id);
        return ApiResponse.success("房屋删除成功", null);
    }

    @GetMapping("/api/admin/residents")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<List<ResidentProfile>> adminResidents() {
        return ApiResponse.success(propertyService.listResidents());
    }

    @GetMapping("/api/staff/properties/{propertyCode}/owner-info")
    @PreAuthorize("hasAnyRole('STAFF','ADMIN')")
    public ApiResponse<StaffOwnerInfoResponse> staffOwnerInfo(@PathVariable String propertyCode) {
        return ApiResponse.success(propertyService.getStaffOwnerInfo(propertyCode));
    }

    @PostMapping("/api/admin/residents")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<ResidentProfile> createResident(@Valid @RequestBody ResidentProfileUpsertRequest request) {
        return ApiResponse.success("住户创建成功", propertyService.createResident(request));
    }

    @PutMapping("/api/admin/residents/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<ResidentProfile> updateResident(
        @PathVariable Long id,
        @Valid @RequestBody ResidentProfileUpsertRequest request
    ) {
        return ApiResponse.success("住户更新成功", propertyService.updateResident(id, request));
    }

    @DeleteMapping("/api/admin/residents/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> deleteResident(@PathVariable Long id) {
        propertyService.deleteResident(id);
        return ApiResponse.success("住户删除成功", null);
    }
}
