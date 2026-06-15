package com.quranhifd.backend.quran.application.port.out;

import com.quranhifd.backend.quran.application.port.out.model.ReciterAudioMappingData;

import java.util.List;

public interface ReciterAudioMappingRepository {
    void saveAll(List<ReciterAudioMappingData> mappings);
}
