package com.studio24mm.service.impl;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
public class CloudinaryAvatarStorage {

    private static final byte[] JPEG_SIGNATURE = {(byte) 0xff, (byte) 0xd8, (byte) 0xff};
    private static final byte[] PNG_SIGNATURE = {(byte) 0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a};

    private final @Nullable Cloudinary cloudinary;
    private final String avatarPrefix;

    public CloudinaryAvatarStorage(
            @Value("${CLOUDINARY_URL:}") String cloudinaryUrl,
            @Value("${STUDIO_CLOUDINARY_AVATAR_PREFIX:studio/avatars}") String avatarPrefix) {
        this.avatarPrefix = avatarPrefix;
        try {
            this.cloudinary = cloudinaryUrl.isBlank() ? null : new Cloudinary(cloudinaryUrl.strip());
        } catch (RuntimeException exception) {
            throw new IllegalStateException("CLOUDINARY_URL không hợp lệ.");
        }
    }

    public String upload(UUID userId, MultipartFile file) {
        if (file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Avatar file is empty.");
        }

        try (var image = new BufferedInputStream(file.getInputStream())) {
            image.mark(12);
            byte[] signature = image.readNBytes(12);
            image.reset();

            if (!isSupportedImage(signature)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unsupported avatar image format.");
            }

            Cloudinary client = cloudinary;
            if (client == null) {
                throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Avatar storage is not configured.");
            }
            return uploadImage(client, userId, image.readAllBytes());
        } catch (IOException exception) {
            throw uploadFailed();
        }
    }

    private String uploadImage(Cloudinary client, UUID userId, byte[] image) throws IOException {
        Map<?, ?> uploaded;
        try {
            uploaded = client.uploader().upload(image, ObjectUtils.asMap(
                    "public_id", avatarPrefix + "/" + userId,
                    "resource_type", "image",
                    "allowed_formats", List.of("jpg", "jpeg", "png", "webp"),
                    "overwrite", true));
        } catch (RuntimeException exception) {
            throw uploadFailed();
        }

        if (uploaded.get("secure_url") instanceof String url && url.startsWith("https://") && url.length() <= 2048) {
            return url;
        }
        throw uploadFailed();
    }

    private static boolean isSupportedImage(byte[] signature) {
        return startsWith(signature, JPEG_SIGNATURE)
                || startsWith(signature, PNG_SIGNATURE)
                || (signature.length == 12
                        && "RIFF".equals(new String(signature, 0, 4, StandardCharsets.US_ASCII))
                        && "WEBP".equals(new String(signature, 8, 4, StandardCharsets.US_ASCII)));
    }

    private static boolean startsWith(byte[] signature, byte[] prefix) {
        return signature.length >= prefix.length
                && Arrays.equals(signature, 0, prefix.length, prefix, 0, prefix.length);
    }

    private static ResponseStatusException uploadFailed() {
        return new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Avatar upload failed.");
    }
}
