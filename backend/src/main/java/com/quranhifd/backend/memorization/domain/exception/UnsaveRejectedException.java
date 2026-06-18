package com.quranhifd.backend.memorization.domain.exception;

public class UnsaveRejectedException extends RuntimeException {
    private final int surahRank;

    public UnsaveRejectedException(int surahRank) {
        super("Cannot unsave surah " + surahRank + ": it contains ayahs that were MEMORIZED through sessions");
        this.surahRank = surahRank;
    }

    public int getSurahRank() { return surahRank; }
}
