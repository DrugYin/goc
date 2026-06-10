package com.creative.backend.controller.problem.vo;

import java.time.LocalDate;

public record ProblemHeatmapDayVO(
        LocalDate date,
        Integer submitCount,
        Integer completedCount
) {
}
