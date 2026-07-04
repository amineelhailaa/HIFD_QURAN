package com.quranhifd.backend.quran.infrastructure.out.persistence.jpa;

import com.quranhifd.backend.quran.infrastructure.out.persistence.entity.AyahEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AyahJpaRepository extends JpaRepository<AyahEntity, UUID> {
    List<AyahEntity> findBySurahIdOrderByRankInSurahAsc(UUID surahId);

    List<AyahEntity> findByPageNumberOrderBySurahIdAscRankInSurahAsc(int pageNumber);

    @Query("""
            select a from AyahEntity a, SurahEntity s
            where a.surahId = s.id and s.rank = :surahRank and a.rankInSurah = :rankInSurah
            """)
    Optional<AyahEntity> findBySurahRankAndRankInSurah(
            @Param("surahRank") int surahRank,
            @Param("rankInSurah") int rankInSurah
    );

    @Query("""
            select a from AyahEntity a
            where lower(a.content) like lower(concat('%', :query, '%'))
            order by a.surahId asc, a.rankInSurah asc
            """)
    List<AyahEntity> searchByContent(@Param("query") String query, Pageable pageable);

    @Query("select count(a) from AyahEntity a where lower(a.content) like lower(concat('%', :query, '%'))")
    long countByContent(@Param("query") String query);

    @Query("""
            select a from AyahEntity a, SurahEntity s
            where a.surahId = s.id and s.rank = :surahRank
            and lower(a.content) like lower(concat('%', :query, '%'))
            order by a.rankInSurah asc
            """)
    List<AyahEntity> searchByContentAndSurahRank(
            @Param("query") String query,
            @Param("surahRank") int surahRank,
            Pageable pageable
    );

    @Query("""
            select count(a) from AyahEntity a, SurahEntity s
            where a.surahId = s.id and s.rank = :surahRank
            and lower(a.content) like lower(concat('%', :query, '%'))
            """)
    long countByContentAndSurahRank(@Param("query") String query, @Param("surahRank") int surahRank);
}
