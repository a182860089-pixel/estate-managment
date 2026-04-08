package com.smartcommunity.platform.property;

import com.smartcommunity.platform.billing.BillRepository;
import com.smartcommunity.platform.common.exception.BusinessException;
import com.smartcommunity.platform.property.dto.PropertyUnitUpsertRequest;
import com.smartcommunity.platform.property.dto.PublicPropertyOptionResponse;
import com.smartcommunity.platform.property.dto.ResidentProfileUpsertRequest;
import com.smartcommunity.platform.property.dto.StaffOwnerInfoResponse;
import com.smartcommunity.platform.workorder.WorkOrderRepository;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PropertyService {

    private final PropertyUnitRepository propertyUnitRepository;
    private final ResidentProfileRepository residentProfileRepository;
    private final BillRepository billRepository;
    private final WorkOrderRepository workOrderRepository;

    public List<PropertyUnit> listProperties() {
        return propertyUnitRepository.findAll()
            .stream()
            .sorted(
                Comparator.comparing(PropertyUnit::getBuildingName)
                    .thenComparing(PropertyUnit::getUnitNo)
                    .thenComparing(PropertyUnit::getRoomNo)
            )
            .collect(Collectors.toList());
    }

    public List<ResidentProfile> listResidents() {
        return residentProfileRepository.findAll()
            .stream()
            .sorted(
                Comparator.comparing(ResidentProfile::getPropertyCode)
                    .thenComparing(ResidentProfile::getResidentName)
            )
            .collect(Collectors.toList());
    }

    public List<PublicPropertyOptionResponse> listPublicPropertyOptions() {
        return listProperties()
            .stream()
            .map(property -> new PublicPropertyOptionResponse(
                property.getPropertyCode(),
                property.getBuildingName() + " " + property.getUnitNo() + " " + property.getRoomNo(),
                property.getBuildingName(),
                property.getUnitNo(),
                property.getRoomNo(),
                property.getOwnerName(),
                property.getStatus().name()
            ))
            .collect(Collectors.toList());
    }

    public PropertyUnit getByCode(String propertyCode) {
        return propertyUnitRepository.findByPropertyCode(propertyCode).orElse(null);
    }

    public List<ResidentProfile> listResidentsByProperty(String propertyCode) {
        return residentProfileRepository.findByPropertyCodeOrderByCreatedAtDesc(propertyCode);
    }

    public StaffOwnerInfoResponse getStaffOwnerInfo(String propertyCode) {
        PropertyUnit property = propertyUnitRepository.findByPropertyCode(propertyCode)
            .orElseThrow(() -> new BusinessException("房屋不存在"));

        return new StaffOwnerInfoResponse(
            property,
            residentProfileRepository.findByPropertyCodeOrderByCreatedAtDesc(propertyCode)
        );
    }

    @Transactional
    public PropertyUnit createProperty(PropertyUnitUpsertRequest request) {
        if (propertyUnitRepository.existsByPropertyCode(request.getPropertyCode())) {
            throw new BusinessException("房屋编码已存在");
        }
        return propertyUnitRepository.save(toPropertyEntity(null, request));
    }

    @Transactional
    public PropertyUnit updateProperty(Long id, PropertyUnitUpsertRequest request) {
        PropertyUnit existing = propertyUnitRepository.findById(id)
            .orElseThrow(() -> new BusinessException("房屋不存在"));
        if (propertyUnitRepository.existsByPropertyCodeAndIdNot(request.getPropertyCode(), id)) {
            throw new BusinessException("房屋编码已存在");
        }
        return propertyUnitRepository.save(toPropertyEntity(existing, request));
    }

    @Transactional
    public void deleteProperty(Long id) {
        PropertyUnit existing = propertyUnitRepository.findById(id)
            .orElseThrow(() -> new BusinessException("房屋不存在"));

        if (residentProfileRepository.countByPropertyCode(existing.getPropertyCode()) > 0) {
            throw new BusinessException("该房屋下仍有关联住户，不能删除");
        }
        if (billRepository.countByPropertyCode(existing.getPropertyCode()) > 0) {
            throw new BusinessException("该房屋下仍有关联账单，不能删除");
        }
        if (workOrderRepository.countByPropertyCode(existing.getPropertyCode()) > 0) {
            throw new BusinessException("该房屋下仍有关联工单，不能删除");
        }

        propertyUnitRepository.delete(existing);
    }

    @Transactional
    public ResidentProfile createResident(ResidentProfileUpsertRequest request) {
        ensurePropertyExists(request.getPropertyCode());
        ResidentProfile saved = residentProfileRepository.save(toResidentEntity(null, request));
        syncPropertyStatus(request.getPropertyCode());
        return saved;
    }

    @Transactional
    public ResidentProfile updateResident(Long id, ResidentProfileUpsertRequest request) {
        ResidentProfile existing = residentProfileRepository.findById(id)
            .orElseThrow(() -> new BusinessException("住户不存在"));
        ensurePropertyExists(request.getPropertyCode());
        String originalPropertyCode = existing.getPropertyCode();
        ResidentProfile saved = residentProfileRepository.save(toResidentEntity(existing, request));
        syncPropertyStatus(originalPropertyCode);
        if (!originalPropertyCode.equals(request.getPropertyCode())) {
            syncPropertyStatus(request.getPropertyCode());
        }
        return saved;
    }

    @Transactional
    public void deleteResident(Long id) {
        ResidentProfile existing = residentProfileRepository.findById(id)
            .orElseThrow(() -> new BusinessException("住户不存在"));
        String propertyCode = existing.getPropertyCode();
        residentProfileRepository.delete(existing);
        syncPropertyStatus(propertyCode);
    }

    @Transactional
    public void syncPropertyStatus(String propertyCode) {
        PropertyUnit propertyUnit = propertyUnitRepository.findByPropertyCode(propertyCode).orElse(null);
        if (propertyUnit == null) {
            return;
        }

        LocalDate today = LocalDate.now();
        List<ResidentProfile> residents = residentProfileRepository.findByPropertyCode(propertyCode);

        boolean hasActiveTenant = residents.stream().anyMatch(resident ->
            resident.getResidentType() == ResidentType.TENANT && isActiveResident(resident, today)
        );
        boolean hasActiveOccupant = residents.stream().anyMatch(resident ->
            (resident.getResidentType() == ResidentType.OWNER || resident.getResidentType() == ResidentType.FAMILY)
                && isActiveResident(resident, today)
        );

        if (hasActiveTenant) {
            propertyUnit.setStatus(PropertyStatus.RENTED);
        } else if (hasActiveOccupant) {
            propertyUnit.setStatus(PropertyStatus.OCCUPIED);
        } else {
            propertyUnit.setStatus(PropertyStatus.VACANT);
        }

        propertyUnitRepository.save(propertyUnit);
    }

    private boolean isActiveResident(ResidentProfile resident, LocalDate today) {
        return resident.getMoveOutDate() == null || !resident.getMoveOutDate().isBefore(today);
    }

    private void ensurePropertyExists(String propertyCode) {
        if (!propertyUnitRepository.findByPropertyCode(propertyCode).isPresent()) {
            throw new BusinessException("关联房屋不存在");
        }
    }

    private PropertyUnit toPropertyEntity(PropertyUnit target, PropertyUnitUpsertRequest request) {
        PropertyUnit property = target == null ? new PropertyUnit() : target;
        property.setPropertyCode(request.getPropertyCode());
        property.setBuildingName(request.getBuildingName());
        property.setUnitNo(request.getUnitNo());
        property.setRoomNo(request.getRoomNo());
        property.setArea(request.getArea());
        property.setOwnerName(request.getOwnerName());
        property.setOwnerPhone(request.getOwnerPhone());
        property.setStatus(request.getStatus());
        return property;
    }

    private ResidentProfile toResidentEntity(ResidentProfile target, ResidentProfileUpsertRequest request) {
        ResidentProfile resident = target == null ? new ResidentProfile() : target;
        resident.setPropertyCode(request.getPropertyCode());
        resident.setResidentName(request.getResidentName());
        resident.setPhone(request.getPhone());
        resident.setResidentType(request.getResidentType());
        resident.setMoveInDate(request.getMoveInDate());
        resident.setMoveOutDate(request.getMoveOutDate());
        resident.setEmergencyContact(request.getEmergencyContact());
        resident.setEmergencyPhone(request.getEmergencyPhone());
        return resident;
    }
}
