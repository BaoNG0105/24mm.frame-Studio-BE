package com.studio24mm.repository;

import com.studio24mm.entity.StudioService;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface ServiceRepository extends JpaRepository<StudioService, UUID> {

    Page<StudioService> findByActiveTrue(Pageable pageable);

    Optional<StudioService> findByIdAndActiveTrue(UUID id);

    @Query("""
            select s from StudioService s
            where (locate(lower(coalesce(:search, '')), lower(s.name)) > 0
                or locate(lower(coalesce(:search, '')), lower(coalesce(s.description, ''))) > 0)
              and s.active = coalesce(:active, s.active)
              and (cast(:minPrice as Long) is null or s.price >= :minPrice)
              and (cast(:maxPrice as Long) is null or s.price <= :maxPrice)
            """)
    Page<StudioService> searchForAdmin(
            @Param("search") String search,
            @Param("active") Boolean active,
            @Param("minPrice") Long minPrice,
            @Param("maxPrice") Long maxPrice,
            Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from StudioService s where s.id = :serviceId")
    Optional<StudioService> findByIdForUpdate(@Param("serviceId") UUID serviceId);
}
