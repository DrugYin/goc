package com.creative.backend.controller.contest;

import com.creative.backend.controller.contest.param.ContestAccountLoginParam;
import com.creative.backend.controller.contest.param.ContestSubmissionParam;
import com.creative.backend.controller.contest.param.QueryContestSubmissionsParam;
import com.creative.backend.pojo.ResponseResult;
import com.creative.backend.service.ContestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/contests")
public class ContestController {

    private final ContestService contestService;

    @GetMapping
    public ResponseResult<?> listContests() {
        return ResponseResult.success(contestService.listContests(false));
    }

    @GetMapping("/{id}")
    public ResponseResult<?> getContest(@PathVariable Long id) {
        return ResponseResult.success(contestService.getContest(id));
    }

    @GetMapping("/{id}/problems")
    public ResponseResult<?> listProblems(@PathVariable Long id) {
        return ResponseResult.success(contestService.listProblems(id));
    }

    @PostMapping("/{id}/join")
    public ResponseResult<?> joinPublicContest(@PathVariable Long id) {
        contestService.joinPublicContest(id);
        return ResponseResult.success();
    }

    @PostMapping("/{id}/account-login")
    public ResponseResult<?> loginContestAccount(@PathVariable Long id, @Valid @RequestBody ContestAccountLoginParam param) {
        return ResponseResult.success(contestService.loginContestAccount(id, param));
    }

    @PostMapping("/{id}/submissions")
    public ResponseResult<?> submit(
            @PathVariable Long id,
            @Valid @RequestBody ContestSubmissionParam param,
            @RequestHeader(value = "X-GoC-Contest-Token", required = false) String contestToken) {
        return ResponseResult.success(contestService.submit(id, param, contestToken));
    }

    @GetMapping("/{id}/submissions/latest/{problemId}")
    public ResponseResult<?> latestSubmission(
            @PathVariable Long id,
            @PathVariable Long problemId,
            @RequestHeader(value = "X-GoC-Contest-Token", required = false) String contestToken) {
        return ResponseResult.success(contestService.latestSubmission(id, problemId, contestToken));
    }

    @GetMapping("/{id}/submissions")
    public ResponseResult<?> listSubmissions(@PathVariable Long id, QueryContestSubmissionsParam param) {
        return ResponseResult.success(contestService.listSubmissions(id, param));
    }

    @GetMapping("/{id}/ranking")
    public ResponseResult<?> ranking(@PathVariable Long id) {
        return ResponseResult.success(contestService.ranking(id));
    }
}
