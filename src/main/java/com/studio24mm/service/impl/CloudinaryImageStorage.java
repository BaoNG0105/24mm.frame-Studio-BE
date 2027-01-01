package com.studio24mm.service.impl;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Slf4j
@Component
public class CloudinaryImageStorage {

    private static final byte[] JPEG_SIGNATURE = {(byte) 0xff, (byte) 0xd8, (byte) 0xff};
    private static final byte[] PNG_SIGNATURE = {(byte) 0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a};

    private final @Nullable Cloudinary cloudinary;

    public CloudinaryImageStorage(@Value("${CLOUDINARY_URL:}") String cloudinaryUrl) {
        try {
            this.cloudinary = cloudinaryUrl.isBlank() ? null : new Cloudinary(cloudinaryUrl.strip());
        } catch (RuntimeException exception) {
            throw new IllegalStateException("CLOUDINARY_URL không hợp lệ.");
        }
    }

    byte[] readImage(MultipartFile file, ImageKind kind) {
        if (file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, kind.label + " file is empty.");
        }

        byte[] image;
        try {
            image = file.getBytes();
        } catch (IOException exception) {
            throw uploadFailed(kind);
        }

        if (!isSupportedImage(image)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Unsupported " + kind.label.toLowerCase(Locale.ROOT) + " image format.");
        }
        return image;
    }

    String upload(byte[] image, String publicId, boolean overwrite, ImageKind kind) {
        Cloudinary client = cloudinary;
        if (client == null) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    kind.label + " storage is not configured.");
        }

        Map<?, ?> uploaded;
        try {
            uploaded = client.uploader().upload(image, ObjectUtils.asMap(
                    "public_id", publicId,
                    "resource_type", "image",
                    "allowed_formats", List.of("jpg", "jpeg", "png", "webp"),
                    "overwrite", overwrite));
        } catch (IOException | RuntimeException exception) {
            throw uploadFailed(kind);
        }

        if (uploaded.get("secure_url") instanceof String url && url.startsWith("https://") && url.length() <= 2048) {
            return url;
        }
        throw uploadFailed(kind);
    }

    void deleteAvatar(String publicId) {
        Cloudinary client = cloudinary;
        if (client == null) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Avatar storage is not configured.");
        }

        Object result;
        try {
            result = client.uploader().destroy(publicId, ObjectUtils.asMap(
                    "resource_type", "image", "invalidate", true)).get("result");
        } catch (IOException | RuntimeException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Avatar deletion failed.");
        }

        if (!"ok".equals(result) && !"not found".equals(result)) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Avatar deletion failed.");
        }
    }

    void removeIncompleteUpload(String publicId) {
        Cloudinary client = cloudinary;
        if (client != null) {
            try {
                client.uploader().destroy(publicId, ObjectUtils.asMap("resource_type", "image"));
            } catch (IOException | RuntimeException exception) {
                log.warn("Không thể dọn ảnh tải lên chưa hoàn tất trên Cloudinary: {}", publicId);
            }
        }
    }

    private static boolean isSupportedImage(byte[] image) {
        return startsWith(image, JPEG_SIGNATURE)
                || startsWith(image, PNG_SIGNATURE)
                || (image.length >= 12
                        && "RIFF".equals(new String(image, 0, 4, StandardCharsets.US_ASCII))
                        && "WEBP".equals(new String(image, 8, 4, StandardCharsets.US_ASCII)));
    }

    private static boolean startsWith(byte[] image, byte[] prefix) {
        return image.length >= prefix.length && Arrays.equals(image, 0, prefix.length, prefix, 0, prefix.length);
    }

    private static ResponseStatusException uploadFailed(ImageKind kind) {
        return new ResponseStatusException(HttpStatus.BAD_GATEWAY, kind.label + " upload failed.");
    }

    enum ImageKind {
        AVATAR("Avatar"),
        SERVICE("Service");

        private final String label;

        ImageKind(String label) {
            this.label = label;
        }
    }
}
