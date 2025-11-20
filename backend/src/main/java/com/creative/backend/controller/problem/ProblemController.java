package com.creative.backend.controller.problem;

import com.creative.backend.controller.problem.param.QueryProblemsParam;
import com.creative.backend.pojo.ResponseResult;
import com.creative.backend.service.SysProblemService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * @author LiChongWei
 * @date 2025/11/12 16:08
 * @description
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/problem")
@Slf4j(topic = "ProblemController")
@Validated
public class ProblemController {

    private final SysProblemService problemService;
    @GetMapping
    public ResponseResult<?> queryProblem(@Valid QueryProblemsParam param) {
        return ResponseResult.success(problemService.getProblemList(param));
    }

    @GetMapping("/getUrl/{id}")
    public ResponseResult<?> queryProblemUrl(@PathVariable @NotNull(message = "题目ID不能为空") @Min(value = 1, message = "题目ID必须大于0") Long id) {
        return ResponseResult.success(problemService.getProblemUrl(id));
    }

    @GetMapping("/random")
    public ResponseResult<?> getRandomProblem() {
        return ResponseResult.success(problemService.getRandomProblem());
    }

}
