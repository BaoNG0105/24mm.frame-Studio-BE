package com.studio24mm.repository;

import com.studio24mm.dto.response.StaffProfileResponse;
import com.studio24mm.entity.StaffProfile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface StaffProfileRepository extends JpaRepository<StaffProfile, UUID> {

    String PUBLIC_PROFILE_QUERY = """
            select new com.studio24mm.dto.response.StaffProfileResponse(
                u.id, u.fullName, u.avatarUrl, p.jobTitle, p.bio, p.facebookUrl, p.instagramUrl, p.tiktokUrl)
            from User u
            left join StaffProfile p on p.userId = u.id
            where u.role = com.studio24mm.enums.RoleType.STAFF and u.enabled = true
            """;

    @Query(value = PUBLIC_PROFILE_QUERY + " order by u.fullName, u.id", countQuery = """
            select count(u) from User u
            where u.role = com.studio24mm.enums.RoleType.STAFF and u.enabled = true
            """)
    Page<StaffProfileResponse> findPublicProfiles(Pageable pageable);

    @Query(PUBLIC_PROFILE_QUERY + " and u.id = :staffId")
    Optional<StaffProfileResponse> findPublicProfile(@Param("staffId") UUID staffId);
}
