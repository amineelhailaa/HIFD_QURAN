package com.quranhifd.backend.quran.domain.model;

import com.quranhifd.backend.quran.domain.values.ReciterId;

public class Reciter {
    private ReciterId reciterId;
    private String reciterName;
    private String reciterPseudo;

    public Reciter(ReciterId reciterId, String reciterName, String reciterPseudo) {
        this.reciterId = reciterId;
        this.reciterName = reciterName;
        this.reciterPseudo = reciterPseudo;
    }

    public ReciterId getReciterId() { return reciterId; }
    public String getReciterName() { return reciterName; }
    public String getReciterPseudo() { return reciterPseudo; }
}
