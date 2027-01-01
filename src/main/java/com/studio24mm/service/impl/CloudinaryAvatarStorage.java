package com.studio24mm.service.impl;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

import static com.studio24mm.service.impl.CloudinaryImageStorage.ImageKind.AVATAR;

@Component
public class CloudinaryAvatarStorage {

    private final CloudinaryImageStorage imageStorage;
    private final String avatarPrefix;

    public CloudinaryAvatarStorage(
            CloudinaryImageStorage imageStorage,
            @Value("${STUDIO_CLOUDINARY_AVATAR_PREFIX:studio/avatars}") String avatarPrefix) {
        this.imageStorage = imageStorage;
        this.avatarPrefix = avatarPrefix;
    }

    public String upload(UUID userId, MultipartFile file) {
        byte[] image = imageStorage.readImage(file, AVATAR);
        return imageStorage.upload(image, avatarPublicId(userId), true, AVATAR);
    }

    public void delete(UUID userId) {
        imageStorage.deleteAvatar(avatarPublicId(userId));
    }

    private String avatarPublicId(UUID userId) {
        return avatarPrefix + "/" + userId;
    }
}
