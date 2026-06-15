package com.quranhifd.backend.quran.domain.repository;

import com.quranhifd.backend.quran.domain.model.Reciter;
import com.quranhifd.backend.quran.domain.values.ReciterId;

import java.util.List;
import java.util.Optional;

public interface ReciterRepository {
    List<Reciter> saveAll(List<Reciter> reciters);
    Optional<Reciter> findById(ReciterId reciterId);
    List<Reciter> findAll();
}
