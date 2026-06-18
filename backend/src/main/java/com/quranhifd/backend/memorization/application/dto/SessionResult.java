package com.quranhifd.backend.memorization.application.dto;

import com.quranhifd.backend.memorization.application.port.out.model.AyahView;
import com.quranhifd.backend.memorization.domain.values.SessionStatus;

import java.util.List;
import java.util.UUID;

public record SessionResult(UUID sessionId, UUID planId, SessionStatus status, List<BlockResult> blocks) { }
