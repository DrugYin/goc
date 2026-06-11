package com.creative.backend.service;

import com.creative.backend.controller.contest.param.ContestAccountLoginParam;
import com.creative.backend.controller.contest.param.ContestSubmissionParam;
import com.creative.backend.controller.contest.param.QueryContestSubmissionsParam;
import com.creative.backend.controller.contest.param.SaveContestParam;
import com.creative.backend.controller.contest.vo.ContestAccountImportVO;
import com.creative.backend.controller.contest.vo.ContestAccountVO;
import com.creative.backend.controller.contest.vo.ContestLoginVO;
import com.creative.backend.controller.contest.vo.ContestProblemVO;
import com.creative.backend.controller.contest.vo.ContestRankingRowVO;
import com.creative.backend.controller.contest.vo.ContestSubmissionVO;
import com.creative.backend.controller.contest.vo.ContestVO;
import com.creative.backend.domain.SysContestSubmission;
import java.util.List;
import org.springframework.web.multipart.MultipartFile;

public interface ContestService {

    ContestVO saveContest(SaveContestParam param);

    List<ContestVO> listContests(boolean admin);

    ContestVO getContest(Long contestId);

    List<ContestProblemVO> listProblems(Long contestId);

    ContestAccountImportVO importAccounts(Long contestId, MultipartFile file);

    List<ContestAccountVO> listAccounts(Long contestId);

    ContestAccountVO resetAccountPassword(Long contestId, Long accountId);

    ContestLoginVO loginContestAccount(Long contestId, ContestAccountLoginParam param);

    void joinPublicContest(Long contestId);

    SysContestSubmission submit(Long contestId, ContestSubmissionParam param, String contestToken);

    SysContestSubmission latestSubmission(Long contestId, Long problemId, String contestToken);

    List<ContestSubmissionVO> listSubmissions(Long contestId, QueryContestSubmissionsParam param);

    List<ContestRankingRowVO> ranking(Long contestId);
}
