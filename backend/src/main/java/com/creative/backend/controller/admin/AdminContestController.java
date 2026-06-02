package com.creative.backend.controller.admin;

import com.creative.backend.controller.contest.param.SaveContestParam;
import com.creative.backend.controller.contest.vo.ContestAccountImportVO;
import com.creative.backend.controller.contest.vo.ContestAccountVO;
import com.creative.backend.controller.contest.vo.ContestVO;
import com.creative.backend.pojo.ResponseResult;
import com.creative.backend.service.ContestService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequiredArgsConstructor
@RequestMapping("/admin/contests")
public class AdminContestController {

    private final ContestService contestService;

    @GetMapping
    public ResponseResult<List<ContestVO>> listContests() {
        return ResponseResult.success(contestService.listContests(true));
    }

    @PostMapping
    public ResponseResult<ContestVO> createContest(@Valid @RequestBody SaveContestParam param) {
        return ResponseResult.success(contestService.saveContest(param));
    }

    @PutMapping("/{id}")
    public ResponseResult<ContestVO> updateContest(@PathVariable Long id, @Valid @RequestBody SaveContestParam param) {
        SaveContestParam merged = new SaveContestParam(
                id,
                param.title(),
                param.description(),
                param.type(),
                param.startTime(),
                param.endTime(),
                param.status(),
                param.problemIds());
        return ResponseResult.success(contestService.saveContest(merged));
    }

    @GetMapping("/{id}/accounts")
    public ResponseResult<List<ContestAccountVO>> listAccounts(@PathVariable Long id) {
        return ResponseResult.success(contestService.listAccounts(id));
    }

    @PostMapping("/{id}/accounts/import")
    public ResponseResult<ContestAccountImportVO> importAccounts(
            @PathVariable Long id,
            @RequestPart("file") MultipartFile file) {
        return ResponseResult.success(contestService.importAccounts(id, file));
    }

    @PutMapping("/{id}/accounts/{accountId}/password")
    public ResponseResult<ContestAccountVO> resetAccountPassword(@PathVariable Long id, @PathVariable Long accountId) {
        return ResponseResult.success(contestService.resetAccountPassword(id, accountId));
    }
}
