package com.quranhifd.backend.quran.domain.values;

import java.util.Objects;

public record AyahContent(String value) {
    public AyahContent {
        Objects.requireNonNull(value,"AyahContent value must not be null");
        if(value.isEmpty()){
            throw new IllegalArgumentException("AyahContent value must not be empty");
        }
    }
}
