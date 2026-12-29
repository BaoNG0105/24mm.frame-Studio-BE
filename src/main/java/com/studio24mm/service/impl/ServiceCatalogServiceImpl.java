package com.studio24mm.service.impl;

import com.studio24mm.dto.request.StudioServiceRequest;
import com.studio24mm.dto.response.StudioServiceResponse;
import com.studio24mm.entity.StudioService;
import com.studio24mm.repository.ServiceRepository;
import com.studio24mm.service.interfaces.ServiceCatalogService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ServiceCatalogServiceImpl implements ServiceCatalogService {

    private static final Sort SERVICE_SORT = Sort.by(Sort.Order.desc("createdAt"), Sort.Order.asc("id"));

    private final ServiceRepository serviceRepository;
    private final CloudinaryServiceImageStorage serviceImageStorage;

    @Override
    public Page<StudioServiceResponse> getActiveServices(int page, int size) {
        return serviceRepository.findByActiveTrue(PageRequest.of(page, size, SERVICE_SORT))
                .map(ServiceCatalogServiceImpl::toResponse);
    }

    @Override
    public StudioServiceResponse getActiveService(UUID serviceId) {
        StudioService service = serviceRepository.findByIdAndActiveTrue(serviceId)
                .orElseThrow(ServiceCatalogServiceImpl::serviceNotFound);
        return toResponse(service);
    }

    @Override
    public Page<StudioServiceResponse> getAllServices(
            String search, Boolean active, Long minPrice, Long maxPrice, int page, int size) {
        if (minPrice != null && maxPrice != null && minPrice > maxPrice) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Minimum price exceeds maximum price.");
        }

        String keyword = search == null ? null : search.strip();
        return serviceRepository.searchForAdmin(keyword, active, minPrice, maxPrice,
                        PageRequest.of(page, size, SERVICE_SORT))
                .map(ServiceCatalogServiceImpl::toResponse);
    }

    @Override
    public StudioServiceResponse getServiceForAdmin(UUID serviceId) {
        return serviceRepository.findById(serviceId)
                .map(ServiceCatalogServiceImpl::toResponse)
                .orElseThrow(ServiceCatalogServiceImpl::serviceNotFound);
    }

    @Override
    @Transactional
    public StudioServiceResponse createService(StudioServiceRequest request, List<MultipartFile> files) {
        StudioService service = serviceRepository.save(
                StudioService.create(request.name(), request.description(), request.price(), request.note()));
        service.updateImages(serviceImageStorage.upload(service.getId(), files));
        return toResponse(service);
    }

    @Override
    @Transactional
    public StudioServiceResponse updateService(UUID serviceId, StudioServiceRequest request) {
        StudioService service = serviceRepository.findByIdForUpdate(serviceId)
                .orElseThrow(ServiceCatalogServiceImpl::serviceNotFound);
        service.updateDetails(request.name(), request.description(), request.price(), request.note());
        return toResponse(service);
    }

    @Override
    @Transactional
    public StudioServiceResponse updateServiceImages(UUID serviceId, List<MultipartFile> files) {
        StudioService service = serviceRepository.findByIdForUpdate(serviceId)
                .orElseThrow(ServiceCatalogServiceImpl::serviceNotFound);
        service.updateImages(serviceImageStorage.upload(serviceId, files));
        return toResponse(service);
    }

    @Override
    @Transactional
    public void updateServiceStatus(UUID serviceId, boolean active) {
        StudioService service = serviceRepository.findByIdForUpdate(serviceId)
                .orElseThrow(ServiceCatalogServiceImpl::serviceNotFound);
        service.updateStatus(active);
    }

    @Override
    @Transactional
    public void deleteService(UUID serviceId) {
        StudioService service = serviceRepository.findByIdForUpdate(serviceId)
                .orElseThrow(ServiceCatalogServiceImpl::serviceNotFound);
        serviceRepository.delete(service);
    }

    private static StudioServiceResponse toResponse(StudioService service) {
        return new StudioServiceResponse(service.getId(), service.getName(), service.getDescription(),
                service.getImageUrls(), service.getPrice(), service.getNote(),
                service.isActive(), service.getCreatedAt(), service.getUpdatedAt());
    }

    private static ResponseStatusException serviceNotFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Studio service not found.");
    }
}
