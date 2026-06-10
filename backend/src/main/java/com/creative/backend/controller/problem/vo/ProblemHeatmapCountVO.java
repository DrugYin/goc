package com.creative.backend.controller.problem.vo;

import java.time.LocalDate;
import lombok.Data;

@Data
public class ProblemHeatmapCountVO {

    private LocalDate submitDate;

    private Integer submitCount;

    private Integer completedCount;
}
