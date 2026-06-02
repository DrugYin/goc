package com.creative.backend.controller.contest.param;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;

public record SaveContestParam(
        Long id,
        @NotBlank(message = "比赛标题不能为空") String title,
        String description,
        @NotBlank(message = "比赛类型不能为空") String type,
        @NotNull(message = "开始时间不能为空") LocalDateTime startTime,
        @NotNull(message = "结束时间不能为空") LocalDateTime endTime,
        Integer status,
        @NotEmpty(message = "比赛题目不能为空") List<Long> problemIds
) {
    public SaveContestParam withId(Long id) {
        return new SaveContestParam(id, title, description, type, startTime, endTime, status, problemIds);
    }
}
