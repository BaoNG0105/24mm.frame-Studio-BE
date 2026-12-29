package com.studio24mm.service.interfaces;

import com.studio24mm.dto.request.StudioServiceRequest;
import com.studio24mm.dto.response.StudioServiceResponse;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

public interface ServiceCatalogService {

    Page<StudioServiceResponse> getActiveServices(int page, int size);

    StudioServiceResponse getActiveService(UUID serviceId);

    @PreAuthorize("hasRole('ADMIN')")
    Page<StudioServiceResponse> getAllServices(
            String search, Boolean active, Long minPrice, Long maxPrice, int page, int size);

    @PreAuthorize("hasRole('ADMIN')")
    StudioServiceResponse getServiceForAdmin(UUID serviceId);

    @PreAuthorize("hasRole('ADMIN')")
    StudioServiceResponse createService(StudioServiceRequest request, List<MultipartFile> files);

    @PreAuthorize("hasRole('ADMIN')")
    StudioServiceResponse updateService(UUID serviceId, StudioServiceRequest request);

    @PreAuthorize("hasRole('ADMIN')")
    StudioServiceResponse updateServiceImages(UUID serviceId, List<MultipartFile> files);

    @PreAuthorize("hasRole('ADMIN')")
    void updateServiceStatus(UUID serviceId, boolean active);

    @PreAuthorize("hasRole('ADMIN')")
    void deleteService(UUID serviceId);
}
