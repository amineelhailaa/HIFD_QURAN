package com.quranhifd.backend.quran.application.port.out;

import java.util.UUID;

public interface ReciterLookupPort {
    boolean existsById(UUID reciterId);
}
