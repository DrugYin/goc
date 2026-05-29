package com.creative.backend.controller.problem.param;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class SaveProblemScoreParam {

    @NotNull(message = "题目ID不能为空")
    @Min(value = 1, message = "题目ID必须大于0")
    private Long problemId;

    @NotNull(message = "得分不能为空")
    @Min(value = 0, message = "得分不能小于0")
    @Max(value = 100, message = "得分不能大于100")
    private Integer score;

    @NotBlank(message = "测评详情不能为空")
    @Size(max = 255, message = "测评详情不能超过255个字符")
    private String detail;

    @NotBlank(message = "原始测评结果不能为空")
    @Size(max = 2000, message = "原始测评结果不能超过2000个字符")
    private String rawText;
}
