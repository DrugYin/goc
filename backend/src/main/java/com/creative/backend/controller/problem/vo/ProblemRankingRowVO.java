package com.creative.backend.controller.problem.vo;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProblemRankingRowVO {

    private Integer rank;

    private Long userId;

    private String username;

    private String nickname;

    private String displayName;

    private Integer completedCount;

    private LocalDateTime lastCompletedAt;
}
