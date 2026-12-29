package com.studio24mm.service.impl;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static com.studio24mm.service.impl.CloudinaryImageStorage.ImageKind.SERVICE;

@Component
class CloudinaryServiceImageStorage {

    private final CloudinaryImageStorage imageStorage;
    private final String servicePrefix;

    CloudinaryServiceImageStorage(
            CloudinaryImageStorage imageStorage,
            @Value("${STUDIO_CLOUDINARY_SERVICE_PREFIX:studio/services}") String servicePrefix) {
        this.imageStorage = imageStorage;
        this.servicePrefix = servicePrefix;
    }

    List<String> upload(UUID serviceId, List<MultipartFile> files) {
        if (files.isEmpty() || files.size() > 3) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Service requires one to three images.");
        }

        List<byte[]> images = files.stream()
                .map(file -> imageStorage.readImage(file, SERVICE))
                .toList();

        String batchPrefix = servicePrefix + "/" + serviceId + "/" + UUID.randomUUID();
        List<String> attemptedUploads = new ArrayList<>(images.size());
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (status == STATUS_ROLLED_BACK) {
                    attemptedUploads.forEach(imageStorage::removeIncompleteUpload);
                }
            }
        });

        List<String> urls = new ArrayList<>(images.size());
        for (int index = 0; index < images.size(); index++) {
            String publicId = batchPrefix + "/" + (index + 1);
            attemptedUploads.add(publicId);
            urls.add(imageStorage.upload(images.get(index), publicId, false, SERVICE));
        }
        return urls;
    }
}
