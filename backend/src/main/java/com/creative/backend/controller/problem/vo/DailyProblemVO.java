package com.creative.backend.controller.problem.vo;

import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DailyProblemVO {

    private LocalDate date;

    private Long id;

    private String customId;

    private String title;

    private Integer difficulty;
}
