package com.studio24mm.service.interfaces;

import com.studio24mm.dto.request.UpdateStaffProfileRequest;
import com.studio24mm.dto.response.StaffProfileResponse;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.UUID;

public interface StaffProfileService {

    Page<StaffProfileResponse> getStaff(int page, int size);

    StaffProfileResponse getStaffById(UUID staffId);

    @PreAuthorize("hasRole('STAFF') and #p0.toString() == authentication.name")
    StaffProfileResponse updateProfile(UUID staffId, UpdateStaffProfileRequest request);
}
