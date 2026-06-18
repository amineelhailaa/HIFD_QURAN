package com.quranhifd.backend.quran.domain.model;

import com.quranhifd.backend.quran.domain.values.ReciterId;

public class Reciter {
    private final ReciterId reciterId;
    private final String reciterName;
    private final String reciterDisplayName;

    public Reciter(ReciterId reciterId, String reciterName, String reciterDisplayName) {
        this.reciterId = reciterId;
        this.reciterName = reciterName;
        this.reciterDisplayName = reciterDisplayName;
    }

    public ReciterId getReciterId() { return reciterId; }
    public String getReciterName() { return reciterName; }
    public String getReciterDisplayName() { return reciterDisplayName; }
}
