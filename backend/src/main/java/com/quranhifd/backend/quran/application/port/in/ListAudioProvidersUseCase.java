package com.quranhifd.backend.quran.application.port.in;

import com.quranhifd.backend.quran.application.dto.AudioProviderResult;
import java.util.List;

public interface ListAudioProvidersUseCase {
    List<AudioProviderResult> execute();
}
