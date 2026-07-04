package com.quranhifd.backend.memorization.domain.exception;

public class SaveRejectedException extends RuntimeException {
    private final int surahRank;

    public SaveRejectedException(int surahRank) {
        super("Cannot save surah " + surahRank + ": it already contains MEMORIZED ayahs");
        this.surahRank = surahRank;
    }

    public int getSurahRank() { return surahRank; }
}
