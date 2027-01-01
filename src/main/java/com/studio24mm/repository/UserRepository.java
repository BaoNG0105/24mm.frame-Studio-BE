package com.studio24mm.repository;

import com.studio24mm.entity.User;
import com.studio24mm.enums.RoleType;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByEmail(String email);

    Optional<User> findByPhone(String phone);

    @Query("""
            select u from User u
            where (locate(lower(:search), lower(u.email)) > 0
                or locate(lower(:search), lower(u.fullName)) > 0
                or locate(:search, u.phone) > 0
                or (u.phone like '+84%' and locate(:search, concat('0', substring(u.phone, 4))) > 0))
              and u.role = coalesce(:role, u.role)
              and u.enabled = coalesce(:enabled, u.enabled)
            """)
    Page<User> searchUsers(
            @Param("search") String search,
            @Param("role") RoleType role,
            @Param("enabled") Boolean enabled,
            Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from User u where u.id = :userId")
    Optional<User> findByIdForUpdate(@Param("userId") UUID userId);
}
