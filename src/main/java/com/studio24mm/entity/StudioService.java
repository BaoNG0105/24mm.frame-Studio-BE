package com.studio24mm.entity;

import jakarta.persistence.CheckConstraint;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Getter
@Entity
@Table(name = "services", check = {
        @CheckConstraint(name = "ck_studio_services_price", constraint = "price_vnd >= 0"),
        @CheckConstraint(name = "ck_studio_services_duration", constraint = "duration_minutes > 0"),
        @CheckConstraint(name = "ck_services_image_urls",
                constraint = "cardinality(image_urls) <= 3 AND array_position(image_urls, NULL) IS NULL")
})
public class StudioService {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(length = 4000)
    private String description;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "image_urls", nullable = false, columnDefinition = "varchar(2048)[]")
    private String[] imageUrls = new String[0];

    @Column(name = "price_vnd", nullable = false)
    private long price;

    @Column(length = 1000)
    private String note;

    @Column(name = "duration_minutes")
    private Integer durationMinutes;

    @Column(nullable = false)
    private boolean active;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected StudioService() {
    }

    public static StudioService create(
            String name, String description, List<String> imageUrls, long price, String note, Integer durationMinutes) {
        StudioService studioService = new StudioService();
        studioService.updateDetails(name, description, imageUrls, price, note, durationMinutes);
        studioService.active = true;
        studioService.createdAt = studioService.updatedAt;
        return studioService;
    }

    public List<String> getImageUrls() {
        return List.of(imageUrls);
    }

    public void updateDetails(
            String name, String description, List<String> imageUrls, long price, String note, Integer durationMinutes) {
        this.name = name.strip();
        this.description = description;
        this.imageUrls = imageUrls.toArray(String[]::new);
        this.price = price;
        this.note = note;
        this.durationMinutes = durationMinutes;
        this.updatedAt = Instant.now();
    }

    public void updateStatus(boolean active) {
        this.active = active;
        this.updatedAt = Instant.now();
    }
}
