package com.creative.backend.controller.contest.vo;

import java.time.LocalDateTime;
import java.util.List;

public record ContestVO(
        Long id,
        String title,
        String description,
        String type,
        LocalDateTime startTime,
        LocalDateTime endTime,
        Integer status,
        List<Long> problemIds,
        Boolean joined
) {
}
