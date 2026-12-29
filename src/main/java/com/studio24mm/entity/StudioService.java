package com.studio24mm.entity;

import jakarta.persistence.CheckConstraint;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import lombok.Getter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@Entity
@Table(name = "studio_services", check = {
        @CheckConstraint(name = "ck_studio_services_price", constraint = "price_vnd >= 0"),
        @CheckConstraint(name = "ck_studio_services_duration", constraint = "duration_minutes > 0")
})
public class StudioService {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(length = 4000)
    private String description;

    @ElementCollection
    @CollectionTable(name = "studio_service_images", joinColumns = @JoinColumn(name = "service_id"))
    @OrderColumn(name = "position", nullable = false, columnDefinition = "integer check (position between 0 and 2)")
    @Column(name = "image_url", nullable = false, length = 2048)
    private List<String> imageUrls = new ArrayList<>();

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
        return List.copyOf(imageUrls);
    }

    public void updateDetails(
            String name, String description, List<String> imageUrls, long price, String note, Integer durationMinutes) {
        this.name = name.strip();
        this.description = description;
        this.imageUrls.clear();
        this.imageUrls.addAll(imageUrls);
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
