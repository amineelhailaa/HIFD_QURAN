package com.quranhifd.backend.memorization.application.dto;

import com.quranhifd.backend.memorization.application.port.out.model.AyahView;
import com.quranhifd.backend.memorization.domain.values.BlockPhase;

import java.util.List;
import java.util.UUID;

public record BlockResult(UUID blockId, List<AyahView> ayahViews, BlockPhase phase, int order, boolean isLastBlock) { }
