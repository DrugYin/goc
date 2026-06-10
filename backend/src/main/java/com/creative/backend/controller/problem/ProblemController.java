package com.creative.backend.controller.problem;

import com.creative.backend.controller.problem.vo.DailyProblemVO;
import com.creative.backend.controller.problem.param.QueryProblemsParam;
import com.creative.backend.controller.problem.param.SaveProblemScoreParam;
import com.creative.backend.pojo.ResponseResult;
import com.creative.backend.security.SecurityUtils;
import com.creative.backend.service.ProblemScoreService;
import com.creative.backend.service.SysProblemService;
import com.creative.backend.service.impl.ProblemProxyService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Validated
@RequiredArgsConstructor
@RequestMapping("/problem")
@Slf4j(topic = "ProblemController")
public class ProblemController {

    private final SysProblemService problemService;
    private final ProblemProxyService problemProxyService;
    private final ProblemScoreService problemScoreService;

    @GetMapping
    public ResponseResult<?> queryProblem(@Valid QueryProblemsParam param) {
        return ResponseResult.success(problemService.getProblemList(param));
    }

    @GetMapping("/getUrl/{id}")
    public ResponseResult<?> queryProblemUrl(
            @PathVariable
            @NotNull(message = "题目ID不能为空")
            @Min(value = 1, message = "题目ID必须大于0") Long id
    ) {
        return ResponseResult.success(problemService.getProblemUrl(id));
    }

    @GetMapping("/random")
    public ResponseResult<?> getRandomProblem() {
        return ResponseResult.success(problemService.getRandomProblem());
    }

    @GetMapping("/daily")
    public ResponseResult<?> getDailyProblem() {
        return ResponseResult.success(problemService.getDailyProblem());
    }

    @GetMapping("/daily/ranking")
    public ResponseResult<?> getDailyRanking(
            @RequestParam(required = false) LocalDate date,
            @RequestParam(required = false) Long problemId,
            @RequestParam(defaultValue = "8")
            @Min(value = 1, message = "排行榜数量必须大于0")
            @Max(value = 100, message = "排行榜数量不能超过100") Integer limit
    ) {
        DailyProblemVO dailyProblem = problemService.getDailyProblem();
        LocalDate effectiveDate = date != null ? date : dailyProblem.getDate();
        Long effectiveProblemId = problemId != null ? problemId : dailyProblem.getId();
        return ResponseResult.success(problemScoreService.listDailyRanking(effectiveDate, effectiveProblemId, limit));
    }

    @GetMapping("/ranking")
    public ResponseResult<?> getRanking(
            @RequestParam(defaultValue = "50")
            @Min(value = 1, message = "排行榜数量必须大于0")
            @Max(value = 100, message = "排行榜数量不能超过100") Integer limit
    ) {
        return ResponseResult.success(problemScoreService.listRanking(limit));
    }

    @GetMapping("/proxy/view/{id}")
    public ResponseEntity<byte[]> proxyProblemPage(
            @PathVariable
            @NotNull(message = "题目ID不能为空")
            @Min(value = 1, message = "题目ID必须大于0") Long id
    ) {
        return problemProxyService.proxyProblemPage(id);
    }

    @GetMapping("/proxy/remote/**")
    public ResponseEntity<byte[]> proxyRemote(HttpServletRequest request) {
        String marker = "/problem/proxy/remote";
        String requestUri = request.getRequestURI();
        String remotePath = requestUri.substring(requestUri.indexOf(marker) + marker.length());
        return problemProxyService.proxyRemote(remotePath, request.getQueryString());
    }

    @PostMapping("/score")
    public ResponseResult<?> saveScore(@Valid @RequestBody SaveProblemScoreParam param) {
        return ResponseResult.success(problemScoreService.saveScore(param, SecurityUtils.currentUser()));
    }

    @GetMapping("/score/latest/{id}")
    public ResponseResult<?> getLatestScore(
            @PathVariable
            @NotNull(message = "题目ID不能为空")
            @Min(value = 1, message = "题目ID必须大于0") Long id
    ) {
        return ResponseResult.success(problemScoreService.getLatestScore(id, SecurityUtils.currentUser()));
    }

    @GetMapping("/score/heatmap")
    public ResponseResult<?> getHeatmap(
            @RequestParam(defaultValue = "112")
            @Min(value = 1, message = "热力图天数必须大于0")
            @Max(value = 366, message = "热力图天数不能超过366") Integer days
    ) {
        return ResponseResult.success(problemScoreService.getHeatmap(SecurityUtils.currentUser(), days));
    }
}
