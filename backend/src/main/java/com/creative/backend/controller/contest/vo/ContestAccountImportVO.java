package com.creative.backend.controller.contest.vo;

import java.util.List;

public record ContestAccountImportVO(
        Integer imported,
        List<ContestAccountVO> accounts
) {
}
