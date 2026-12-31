package com.studio24mm.entity;

import com.studio24mm.enums.RoleType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.util.UUID;

@Getter
@Entity
@Table(name = "staff_profiles")
public class StaffProfile {

    @Id
    @Column(name = "user_id")
    private UUID userId;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, foreignKey = @ForeignKey(name = "fk_staff_profiles_user"))
    @OnDelete(action = OnDeleteAction.CASCADE)
    private User user;

    @Column(name = "job_title", length = 120)
    private String jobTitle;

    @Column(length = 2000)
    private String bio;

    @Column(name = "facebook_url", length = 2048)
    private String facebookUrl;

    @Column(name = "instagram_url", length = 2048)
    private String instagramUrl;

    @Column(name = "tiktok_url", length = 2048)
    private String tiktokUrl;

    protected StaffProfile() {
    }

    public static StaffProfile create(User user) {
        if (user.getRole() != RoleType.STAFF) {
            throw new IllegalArgumentException("Only staff accounts can have a staff profile.");
        }

        StaffProfile profile = new StaffProfile();
        profile.user = user;
        return profile;
    }

    public void updateDetails(
            String jobTitle, String bio, String facebookUrl, String instagramUrl, String tiktokUrl) {
        this.jobTitle = jobTitle;
        this.bio = bio;
        this.facebookUrl = facebookUrl;
        this.instagramUrl = instagramUrl;
        this.tiktokUrl = tiktokUrl;
    }
}
