package com.quranhifd.backend.quran.domain.values;

public record PageNumber(int value) {
    public PageNumber{
        if (value < 0)
            throw new IllegalArgumentException("Quran have page Start from 0");
        if(value > 604)
            throw new IllegalArgumentException("Quran max page is 604");
    }
}
