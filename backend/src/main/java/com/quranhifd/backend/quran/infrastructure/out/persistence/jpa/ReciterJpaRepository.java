package com.quranhifd.backend.quran.infrastructure.out.persistence.jpa;

import com.quranhifd.backend.quran.infrastructure.out.persistence.entity.ReciterEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ReciterJpaRepository extends JpaRepository<ReciterEntity, UUID> {
    List<ReciterEntity> findAllByOrderByNameAsc();
}
