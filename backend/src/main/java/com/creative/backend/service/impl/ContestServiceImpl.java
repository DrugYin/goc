package com.creative.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.creative.backend.controller.contest.param.ContestAccountLoginParam;
import com.creative.backend.controller.contest.param.ContestSubmissionParam;
import com.creative.backend.controller.contest.param.QueryContestSubmissionsParam;
import com.creative.backend.controller.contest.param.SaveContestParam;
import com.creative.backend.controller.contest.vo.ContestAccountImportVO;
import com.creative.backend.controller.contest.vo.ContestAccountVO;
import com.creative.backend.controller.contest.vo.ContestLoginVO;
import com.creative.backend.controller.contest.vo.ContestProblemScoreVO;
import com.creative.backend.controller.contest.vo.ContestProblemVO;
import com.creative.backend.controller.contest.vo.ContestRankingRowVO;
import com.creative.backend.controller.contest.vo.ContestSubmissionVO;
import com.creative.backend.controller.contest.vo.ContestVO;
import com.creative.backend.domain.SysContest;
import com.creative.backend.domain.SysContestAccount;
import com.creative.backend.domain.SysContestParticipant;
import com.creative.backend.domain.SysContestProblem;
import com.creative.backend.domain.SysContestSubmission;
import com.creative.backend.domain.SysProblem;
import com.creative.backend.domain.SysUser;
import com.creative.backend.exception.BusinessException;
import com.creative.backend.mapper.SysContestAccountMapper;
import com.creative.backend.mapper.SysContestMapper;
import com.creative.backend.mapper.SysContestParticipantMapper;
import com.creative.backend.mapper.SysContestProblemMapper;
import com.creative.backend.mapper.SysContestSubmissionMapper;
import com.creative.backend.mapper.SysProblemMapper;
import com.creative.backend.mapper.SysUserMapper;
import com.creative.backend.security.CurrentUser;
import com.creative.backend.security.JwtService;
import com.creative.backend.security.SecurityUtils;
import com.creative.backend.security.vo.TokenClaims;
import com.creative.backend.service.ContestService;
import com.creative.backend.utils.DateTimeUtils;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class ContestServiceImpl implements ContestService {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String PASSWORD_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789";
    private static final int FULL_SCORE = 100;

    private final SysContestMapper contestMapper;
    private final SysContestProblemMapper contestProblemMapper;
    private final SysContestAccountMapper contestAccountMapper;
    private final SysContestParticipantMapper contestParticipantMapper;
    private final SysContestSubmissionMapper contestSubmissionMapper;
    private final SysProblemMapper problemMapper;
    private final SysUserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Override
    @Transactional
    public ContestVO saveContest(SaveContestParam param) {
        validateContest(param);
        SysContest contest = param.id() == null ? new SysContest() : contestMapper.selectById(param.id());
        BusinessException.throwIfNull(contest, "比赛不存在");
        contest.setTitle(param.title().trim());
        contest.setDescription(trimToNull(param.description()));
        contest.setType(param.type().trim());
        contest.setStartTime(param.startTime());
        contest.setEndTime(param.endTime());
        contest.setStatus(param.status() == null ? SysContest.ENABLED : param.status());
        if (contest.getId() == null) {
            contestMapper.insert(contest);
        } else {
            contestMapper.updateById(contest);
            contestProblemMapper.delete(new LambdaQueryWrapper<SysContestProblem>()
                    .eq(SysContestProblem::getContestId, contest.getId()));
        }
        saveContestProblems(contest.getId(), param.problemIds());
        return toContestVO(contest, param.problemIds(), false);
    }

    @Override
    public List<ContestVO> listContests(boolean admin) {
        LambdaQueryWrapper<SysContest> wrapper = new LambdaQueryWrapper<SysContest>()
                .orderByDesc(SysContest::getStartTime)
                .orderByDesc(SysContest::getId);
        if (!admin) {
            wrapper.eq(SysContest::getStatus, SysContest.ENABLED);
        }
        List<SysContest> contests = contestMapper.selectList(wrapper);
        if (contests.isEmpty()) {
            return List.of();
        }
        List<Long> contestIds = contests.stream().map(SysContest::getId).toList();

        Map<Long, List<Long>> problemIdsMap = contestProblemMapper.selectList(
                        new LambdaQueryWrapper<SysContestProblem>()
                                .in(SysContestProblem::getContestId, contestIds)
                                .orderByAsc(SysContestProblem::getSortOrder))
                .stream()
                .collect(java.util.stream.Collectors.groupingBy(
                        SysContestProblem::getContestId,
                        java.util.stream.Collectors.mapping(SysContestProblem::getProblemId, java.util.stream.Collectors.toList())));

        Set<Long> joinedContestIds = new HashSet<>();
        CurrentUser currentUser = SecurityUtils.currentUserOrNull();
        if (currentUser != null) {
            joinedContestIds = contestParticipantMapper.selectList(
                            new LambdaQueryWrapper<SysContestParticipant>()
                                    .in(SysContestParticipant::getContestId, contestIds)
                                    .eq(SysContestParticipant::getUserId, currentUser.id())
                                    .select(SysContestParticipant::getContestId))
                    .stream()
                    .map(SysContestParticipant::getContestId)
                    .collect(java.util.stream.Collectors.toSet());
        }

        Set<Long> finalJoinedContestIds = joinedContestIds;
        return contests.stream()
                .map(contest -> toContestVO(contest,
                        problemIdsMap.getOrDefault(contest.getId(), List.of()),
                        finalJoinedContestIds.contains(contest.getId())))
                .toList();
    }

    @Override
    public ContestVO getContest(Long contestId) {
        SysContest contest = requireContest(contestId);
        List<Long> problemIds = listProblemIds(contestId);
        boolean joined = isCurrentUserJoined(contest);
        return toContestVO(contest, problemIds, joined);
    }

    @Override
    public List<ContestProblemVO> listProblems(Long contestId) {
        requireContest(contestId);
        List<SysContestProblem> links = contestProblemMapper.selectList(new LambdaQueryWrapper<SysContestProblem>()
                .eq(SysContestProblem::getContestId, contestId)
                .orderByAsc(SysContestProblem::getSortOrder));
        if (links.isEmpty()) {
            return List.of();
        }
        Map<Long, Integer> orderByProblemId = new LinkedHashMap<>();
        for (SysContestProblem link : links) {
            orderByProblemId.put(link.getProblemId(), link.getSortOrder());
        }
        Map<Long, SysProblem> problems = problemMapper.selectBatchIds(orderByProblemId.keySet()).stream()
                .collect(java.util.stream.Collectors.toMap(SysProblem::getId, item -> item));
        List<ContestProblemVO> result = new ArrayList<>();
        for (Long problemId : orderByProblemId.keySet()) {
            SysProblem problem = problems.get(problemId);
            if (problem != null && problem.getStatus() != null && problem.getStatus() == 1) {
                result.add(new ContestProblemVO(
                        problem.getId(),
                        problem.getCustomId(),
                        problem.getTitle(),
                        problem.getUrl(),
                        problem.getDifficulty(),
                        orderByProblemId.get(problemId)));
            }
        }
        return result;
    }

    @Override
    @Transactional
    public ContestAccountImportVO importAccounts(Long contestId, MultipartFile file) {
        SysContest contest = requireContest(contestId);
        BusinessException.throwIf(!SysContest.TYPE_ACCOUNT.equals(contest.getType()), "只有账号赛可以导入比赛账号");
        List<AccountRow> rows = parseAccountRows(file);
        Set<String> seen = new HashSet<>();
        List<ContestAccountVO> imported = new ArrayList<>();
        int index = 1;
        for (AccountRow row : rows) {
            BusinessException.throwIf(!StringUtils.hasText(row.realName()), "姓名不能为空");
            String username = StringUtils.hasText(row.username())
                    ? row.username().trim()
                    : generateUsername(contestId, index);
            String plainPassword = StringUtils.hasText(row.password())
                    ? row.password().trim()
                    : generatePassword();
            BusinessException.throwIf(!seen.add(username), "导入文件中存在重复账号：" + username);
            BusinessException.throwIf(accountExists(contestId, username), "比赛账号已存在：" + username);

            SysContestAccount account = new SysContestAccount();
            account.setContestId(contestId);
            account.setRealName(row.realName().trim());
            account.setGrade(trimToNull(row.grade()));
            account.setClassName(trimToNull(row.className()));
            account.setUsername(username);
            account.setPassword(passwordEncoder.encode(plainPassword));
            account.setStatus(SysContest.ENABLED);
            contestAccountMapper.insert(account);
            ensureAccountParticipant(contestId, account);
            imported.add(toAccountVO(account, plainPassword));
            index++;
        }
        return new ContestAccountImportVO(imported.size(), imported);
    }

    @Override
    public List<ContestAccountVO> listAccounts(Long contestId) {
        requireContest(contestId);
        return contestAccountMapper.selectList(new LambdaQueryWrapper<SysContestAccount>()
                        .eq(SysContestAccount::getContestId, contestId)
                        .orderByAsc(SysContestAccount::getId))
                .stream()
                .map(account -> toAccountVO(account, null))
                .toList();
    }

    @Override
    public ContestAccountVO resetAccountPassword(Long contestId, Long accountId) {
        requireContest(contestId);
        SysContestAccount account = contestAccountMapper.selectById(accountId);
        BusinessException.throwIf(account == null || !contestId.equals(account.getContestId()), "比赛账号不存在");
        String plainPassword = generatePassword();
        account.setPassword(passwordEncoder.encode(plainPassword));
        contestAccountMapper.updateById(account);
        return toAccountVO(account, plainPassword);
    }

    @Override
    @Transactional
    public ContestLoginVO loginContestAccount(Long contestId, ContestAccountLoginParam param) {
        SysContest contest = requireContest(contestId);
        BusinessException.throwIf(!SysContest.TYPE_ACCOUNT.equals(contest.getType()), "当前比赛不是账号赛");
        SysContestAccount account = contestAccountMapper.selectOne(new LambdaQueryWrapper<SysContestAccount>()
                .eq(SysContestAccount::getContestId, contestId)
                .eq(SysContestAccount::getUsername, param.username().trim())
                .last("LIMIT 1"));
        BusinessException.throwIf(account == null || !passwordEncoder.matches(param.password(), account.getPassword()), "比赛账号或密码错误");
        BusinessException.throwIf(account.getStatus() == null || account.getStatus() != SysContest.ENABLED, "比赛账号已禁用");
        ensureAccountParticipant(contestId, account);
        return new ContestLoginVO(
                jwtService.createContestToken(account.getId(), account.getUsername()),
                account.getId(),
                account.getRealName(),
                account.getGrade(),
                account.getClassName());
    }

    @Override
    @Transactional
    public void joinPublicContest(Long contestId) {
        SysContest contest = requireContest(contestId);
        BusinessException.throwIf(!SysContest.TYPE_PUBLIC.equals(contest.getType()), "当前比赛不是公开赛");
        ensureUserParticipant(contestId, SecurityUtils.currentUser());
    }

    @Override
    @Transactional
    public SysContestSubmission submit(Long contestId, ContestSubmissionParam param, String contestToken) {
        SysContest contest = requireContest(contestId);
        LocalDateTime now = DateTimeUtils.shanghaiNow();
        BusinessException.throwIf(now.isBefore(contest.getStartTime()), "比赛尚未开始");
        BusinessException.throwIf(!contestProblemExists(contestId, param.problemId()), "题目不属于当前比赛");
        SysContestParticipant participant = resolveParticipant(contest, contestToken);

        SysContestSubmission submission = new SysContestSubmission();
        submission.setContestId(contestId);
        submission.setParticipantId(participant.getId());
        submission.setProblemId(param.problemId());
        submission.setScore(param.score());
        submission.setDetail(param.detail());
        submission.setRawText(param.rawText());
        submission.setSubmitTime(now);
        contestSubmissionMapper.insert(submission);
        return submission;
    }

    @Override
    public SysContestSubmission latestSubmission(Long contestId, Long problemId, String contestToken) {
        SysContest contest = requireContest(contestId);
        BusinessException.throwIf(!contestProblemExists(contestId, problemId), "题目不属于当前比赛");
        SysContestParticipant participant = resolveParticipant(contest, contestToken);
        return contestSubmissionMapper.selectOne(new LambdaQueryWrapper<SysContestSubmission>()
                .eq(SysContestSubmission::getContestId, contestId)
                .eq(SysContestSubmission::getParticipantId, participant.getId())
                .eq(SysContestSubmission::getProblemId, problemId)
                .orderByDesc(SysContestSubmission::getSubmitTime)
                .orderByDesc(SysContestSubmission::getId)
                .last("LIMIT 1"));
    }

    @Override
    public List<ContestSubmissionVO> listSubmissions(Long contestId, QueryContestSubmissionsParam param) {
        requireContest(contestId);
        QueryContestSubmissionsParam query = param == null ? new QueryContestSubmissionsParam(null, null, null) : param;

        LambdaQueryWrapper<SysContestSubmission> wrapper = new LambdaQueryWrapper<SysContestSubmission>()
                .eq(SysContestSubmission::getContestId, contestId);
        if (query.problemId() != null) {
            wrapper.eq(SysContestSubmission::getProblemId, query.problemId());
        }
        if (StringUtils.hasText(query.userKeyword())) {
            Set<Long> matchedParticipantIds = findMatchedParticipantIds(contestId, query.userKeyword());
            if (matchedParticipantIds.isEmpty()) {
                return List.of();
            }
            wrapper.in(SysContestSubmission::getParticipantId, matchedParticipantIds);
        }
        applySubmissionStatusFilter(wrapper, query.status());
        wrapper.orderByDesc(SysContestSubmission::getSubmitTime)
                .orderByDesc(SysContestSubmission::getId);

        List<SysContestSubmission> submissions = contestSubmissionMapper.selectList(
                wrapper);
        if (submissions.isEmpty()) {
            return List.of();
        }

        Set<Long> participantIds = new HashSet<>();
        Set<Long> problemIds = new HashSet<>();
        for (SysContestSubmission submission : submissions) {
            participantIds.add(submission.getParticipantId());
            problemIds.add(submission.getProblemId());
        }

        Map<Long, SysContestParticipant> participantById = new HashMap<>();
        for (SysContestParticipant participant : contestParticipantMapper.selectBatchIds(participantIds)) {
            participantById.put(participant.getId(), participant);
        }
        Map<Long, SysProblem> problemById = new HashMap<>();
        for (SysProblem problem : problemMapper.selectBatchIds(problemIds)) {
            problemById.put(problem.getId(), problem);
        }

        return submissions.stream()
                .map(submission -> {
                    SysContestParticipant participant = participantById.get(submission.getParticipantId());
                    SysProblem problem = problemById.get(submission.getProblemId());
                    return new ContestSubmissionVO(
                            submission.getId(),
                            submission.getParticipantId(),
                            participant == null ? "未知参赛者" : participant.getParticipantName(),
                            submission.getProblemId(),
                            problem == null ? "" : problem.getCustomId(),
                            problem == null ? "未知题目" : problem.getTitle(),
                            submission.getScore(),
                            submission.getDetail(),
                            submission.getSubmitTime());
                })
                .toList();
    }

    private void applySubmissionStatusFilter(LambdaQueryWrapper<SysContestSubmission> wrapper, String status) {
        if (!StringUtils.hasText(status)) {
            return;
        }
        String normalizedStatus = status.trim();
        if ("accepted".equalsIgnoreCase(normalizedStatus)) {
            wrapper.ge(SysContestSubmission::getScore, FULL_SCORE);
            return;
        }
        if ("failed".equalsIgnoreCase(normalizedStatus)) {
            wrapper.lt(SysContestSubmission::getScore, FULL_SCORE);
            return;
        }
        BusinessException.throwException("提交状态筛选仅支持 accepted 或 failed");
    }

    private Set<Long> findMatchedParticipantIds(Long contestId, String userKeyword) {
        if (!StringUtils.hasText(userKeyword)) {
            return Set.of();
        }
        String keyword = userKeyword.trim();
        return contestParticipantMapper.selectList(new LambdaQueryWrapper<SysContestParticipant>()
                        .eq(SysContestParticipant::getContestId, contestId)
                        .and(wrapper -> wrapper
                                .like(SysContestParticipant::getParticipantName, keyword)
                                .or()
                                .like(SysContestParticipant::getGrade, keyword)
                                .or()
                                .like(SysContestParticipant::getClassName, keyword)))
                .stream()
                .map(SysContestParticipant::getId)
                .collect(java.util.stream.Collectors.toSet());
    }

    @Override
    public List<ContestRankingRowVO> ranking(Long contestId) {
        SysContest contest = requireContest(contestId);
        List<SysContestProblem> links = contestProblemMapper.selectList(new LambdaQueryWrapper<SysContestProblem>()
                .eq(SysContestProblem::getContestId, contestId)
                .orderByAsc(SysContestProblem::getSortOrder));
        List<Long> problemIds = links.stream().map(SysContestProblem::getProblemId).toList();
        List<SysContestParticipant> participants = contestParticipantMapper.selectList(
                new LambdaQueryWrapper<SysContestParticipant>()
                        .eq(SysContestParticipant::getContestId, contestId)
                        .orderByAsc(SysContestParticipant::getId));
        List<SysContestSubmission> submissions = contestSubmissionMapper.selectList(
                new LambdaQueryWrapper<SysContestSubmission>()
                        .eq(SysContestSubmission::getContestId, contestId)
                        .le(SysContestSubmission::getSubmitTime, contest.getEndTime())
                        .orderByAsc(SysContestSubmission::getSubmitTime));

        Map<Long, Map<Long, BestScore>> bestByParticipant = new HashMap<>();
        for (SysContestSubmission submission : submissions) {
            Map<Long, BestScore> bestByProblem = bestByParticipant.computeIfAbsent(
                    submission.getParticipantId(), key -> new HashMap<>());
            BestScore current = bestByProblem.get(submission.getProblemId());
            int submissionScore = scoreOf(submission);
            if (current == null
                    || submissionScore > current.score()
                    || (submissionScore == current.score()
                    && submission.getSubmitTime().isBefore(current.submitTime()))) {
                bestByProblem.put(submission.getProblemId(),
                        new BestScore(submissionScore, submission.getSubmitTime()));
            }
        }

        return participants.stream()
                .map(participant -> buildRankingRow(participant, problemIds, bestByParticipant.getOrDefault(participant.getId(), Map.of())))
                .sorted(rankingComparator())
                .toList();
    }

    private void validateContest(SaveContestParam param) {
        BusinessException.throwIf(!SysContest.TYPE_PUBLIC.equals(param.type()) && !SysContest.TYPE_ACCOUNT.equals(param.type()),
                "比赛类型必须为 PUBLIC 或 ACCOUNT");
        BusinessException.throwIf(!param.endTime().isAfter(param.startTime()), "结束时间必须晚于开始时间");
        BusinessException.throwIf(param.status() != null && param.status() != 0 && param.status() != 1, "状态值必须为 0 或 1");
        List<Long> problemIds = param.problemIds().stream().distinct().toList();
        BusinessException.throwIf(problemIds.size() != param.problemIds().size(), "比赛题目不能重复");
        BusinessException.throwIf(problemMapper.selectBatchIds(problemIds).size() != problemIds.size(), "包含不存在的题目");
    }

    private void saveContestProblems(Long contestId, List<Long> problemIds) {
        int order = 1;
        for (Long problemId : problemIds) {
            SysContestProblem link = new SysContestProblem();
            link.setContestId(contestId);
            link.setProblemId(problemId);
            link.setSortOrder(order++);
            contestProblemMapper.insert(link);
        }
    }

    private SysContest requireContest(Long contestId) {
        SysContest contest = contestMapper.selectById(contestId);
        BusinessException.throwIfNull(contest, "比赛不存在");
        BusinessException.throwIf(contest.getStatus() == null || contest.getStatus() != SysContest.ENABLED, "比赛已禁用");
        return contest;
    }

    private boolean contestProblemExists(Long contestId, Long problemId) {
        return contestProblemMapper.selectCount(new LambdaQueryWrapper<SysContestProblem>()
                .eq(SysContestProblem::getContestId, contestId)
                .eq(SysContestProblem::getProblemId, problemId)) > 0;
    }

    private List<Long> listProblemIds(Long contestId) {
        return contestProblemMapper.selectList(new LambdaQueryWrapper<SysContestProblem>()
                        .eq(SysContestProblem::getContestId, contestId)
                        .orderByAsc(SysContestProblem::getSortOrder))
                .stream()
                .map(SysContestProblem::getProblemId)
                .toList();
    }

    private SysContestParticipant resolveParticipant(SysContest contest, String contestToken) {
        if (StringUtils.hasText(contestToken)) {
            BusinessException.throwIf(!SysContest.TYPE_ACCOUNT.equals(contest.getType()), "公开赛不能使用比赛账号提交");
            TokenClaims claims = jwtService.parseToken(contestToken);
            BusinessException.throwIf(!"contest".equals(claims.tokenType()), "比赛令牌无效");
            SysContestAccount account = contestAccountMapper.selectById(claims.userId());
            BusinessException.throwIf(account == null || !contest.getId().equals(account.getContestId()), "比赛令牌无效");
            BusinessException.throwIf(account.getStatus() == null || account.getStatus() != SysContest.ENABLED, "比赛账号已禁用");
            return ensureAccountParticipant(contest.getId(), account);
        }
        BusinessException.throwIf(!SysContest.TYPE_PUBLIC.equals(contest.getType()), "账号赛需要使用比赛账号提交");
        CurrentUser currentUser = SecurityUtils.currentUserOrNull();
        BusinessException.throwIfNull(currentUser, "请先登录");
        return ensureUserParticipant(contest.getId(), currentUser);
    }

    private SysContestParticipant ensureUserParticipant(Long contestId, CurrentUser currentUser) {
        SysContestParticipant existing = contestParticipantMapper.selectOne(new LambdaQueryWrapper<SysContestParticipant>()
                .eq(SysContestParticipant::getContestId, contestId)
                .eq(SysContestParticipant::getUserId, currentUser.id())
                .last("LIMIT 1"));
        if (existing != null) {
            return existing;
        }
        SysUser user = userMapper.selectById(currentUser.id());
        BusinessException.throwIfNull(user, "用户不存在");
        SysContestParticipant participant = new SysContestParticipant();
        participant.setContestId(contestId);
        participant.setParticipantType(SysContestParticipant.TYPE_USER);
        participant.setUserId(user.getId());
        participant.setParticipantName(StringUtils.hasText(user.getNickname()) ? user.getNickname() : user.getUsername());
        participant.setGmtCreate(DateTimeUtils.shanghaiNow());
        contestParticipantMapper.insert(participant);
        return participant;
    }

    private SysContestParticipant ensureAccountParticipant(Long contestId, SysContestAccount account) {
        SysContestParticipant existing = contestParticipantMapper.selectOne(new LambdaQueryWrapper<SysContestParticipant>()
                .eq(SysContestParticipant::getContestId, contestId)
                .eq(SysContestParticipant::getAccountId, account.getId())
                .last("LIMIT 1"));
        if (existing != null) {
            return existing;
        }
        SysContestParticipant participant = new SysContestParticipant();
        participant.setContestId(contestId);
        participant.setParticipantType(SysContestParticipant.TYPE_ACCOUNT);
        participant.setAccountId(account.getId());
        participant.setParticipantName(account.getRealName());
        participant.setGrade(account.getGrade());
        participant.setClassName(account.getClassName());
        participant.setGmtCreate(DateTimeUtils.shanghaiNow());
        contestParticipantMapper.insert(participant);
        return participant;
    }

    private ContestRankingRowVO buildRankingRow(SysContestParticipant participant, List<Long> problemIds, Map<Long, BestScore> bestByProblem) {
        List<ContestProblemScoreVO> problemScores = new ArrayList<>();
        int total = 0;
        LocalDateTime finishTime = null;
        for (Long problemId : problemIds) {
            BestScore best = bestByProblem.get(problemId);
            if (best == null) {
                problemScores.add(new ContestProblemScoreVO(problemId, 0, null));
            } else {
                total += best.score();
                if (best.score() >= FULL_SCORE && (finishTime == null || best.submitTime().isAfter(finishTime))) {
                    finishTime = best.submitTime();
                }
                problemScores.add(new ContestProblemScoreVO(problemId, best.score(), best.submitTime()));
            }
        }
        return new ContestRankingRowVO(
                participant.getId(),
                participant.getParticipantName(),
                participant.getGrade(),
                participant.getClassName(),
                total,
                finishTime,
                problemScores);
    }

    private Comparator<ContestRankingRowVO> rankingComparator() {
        return Comparator
                .comparing(ContestRankingRowVO::totalScore, Comparator.reverseOrder())
                .thenComparing(row -> row.finishTime() == null ? LocalDateTime.MAX : row.finishTime())
                .thenComparing(ContestRankingRowVO::participantId);
    }

    private int scoreOf(SysContestSubmission submission) {
        return submission.getScore() == null ? 0 : submission.getScore();
    }

    private List<AccountRow> parseAccountRows(MultipartFile file) {
        BusinessException.throwIf(file == null || file.isEmpty(), "导入文件不能为空");
        String filename = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase();
        try {
            if (filename.endsWith(".xlsx")) {
                return parseXlsx(file);
            }
            return parseCsv(file);
        } catch (IOException e) {
            throw new IllegalStateException("读取导入文件失败", e);
        }
    }

    private List<AccountRow> parseCsv(MultipartFile file) throws IOException {
        List<AccountRow> rows = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            boolean first = true;
            while ((line = reader.readLine()) != null) {
                if (first) {
                    first = false;
                    continue;
                }
                if (!StringUtils.hasText(line)) {
                    continue;
                }
                List<String> cells = parseCsvLine(line);
                rows.add(toAccountRow(cells));
            }
        }
        return rows;
    }

    private List<AccountRow> parseXlsx(MultipartFile file) throws IOException {
        List<AccountRow> rows = new ArrayList<>();
        DataFormatter formatter = new DataFormatter();
        try (var workbook = WorkbookFactory.create(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);
            boolean first = true;
            for (Row row : sheet) {
                if (first) {
                    first = false;
                    continue;
                }
                List<String> cells = new ArrayList<>();
                for (int index = 0; index < 5; index++) {
                    Cell cell = row.getCell(index);
                    cells.add(cell == null ? "" : formatter.formatCellValue(cell).trim());
                }
                if (cells.stream().allMatch(cell -> !StringUtils.hasText(cell))) {
                    continue;
                }
                rows.add(toAccountRow(cells));
            }
        }
        return rows;
    }

    private List<String> parseCsvLine(String line) {
        List<String> cells = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean quoted = false;
        for (int index = 0; index < line.length(); index++) {
            char ch = line.charAt(index);
            if (ch == '"') {
                quoted = !quoted;
            } else if (ch == ',' && !quoted) {
                cells.add(current.toString().trim());
                current.setLength(0);
            } else {
                current.append(ch);
            }
        }
        cells.add(current.toString().trim());
        return cells;
    }

    private AccountRow toAccountRow(List<String> cells) {
        return new AccountRow(
                cell(cells, 0),
                cell(cells, 1),
                cell(cells, 2),
                cell(cells, 3),
                cell(cells, 4));
    }

    private String cell(List<String> cells, int index) {
        return index < cells.size() ? cells.get(index) : "";
    }

    private boolean accountExists(Long contestId, String username) {
        return contestAccountMapper.selectCount(new LambdaQueryWrapper<SysContestAccount>()
                .eq(SysContestAccount::getContestId, contestId)
                .eq(SysContestAccount::getUsername, username)) > 0;
    }

    private String generateUsername(Long contestId, int rowIndex) {
        int suffix = rowIndex;
        int maxRetries = 10000;
        for (int i = 0; i < maxRetries; i++) {
            String username = "c" + contestId + "-" + String.format("%03d", suffix++);
            if (!accountExists(contestId, username)) {
                return username;
            }
        }
        BusinessException.throwException("无法生成唯一账号，请手动指定账号");
        return null;
    }

    private String generatePassword() {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < 10; i++) {
            builder.append(PASSWORD_CHARS.charAt(RANDOM.nextInt(PASSWORD_CHARS.length())));
        }
        return builder.toString();
    }

    private ContestVO toContestVO(SysContest contest, List<Long> problemIds, boolean joined) {
        return new ContestVO(
                contest.getId(),
                contest.getTitle(),
                contest.getDescription(),
                contest.getType(),
                contest.getStartTime(),
                contest.getEndTime(),
                contest.getStatus(),
                problemIds,
                joined);
    }

    private boolean isCurrentUserJoined(SysContest contest) {
        if (!SysContest.TYPE_PUBLIC.equals(contest.getType())) {
            return false;
        }
        CurrentUser currentUser = SecurityUtils.currentUserOrNull();
        if (currentUser == null) {
            return false;
        }
        return contestParticipantMapper.selectCount(new LambdaQueryWrapper<SysContestParticipant>()
                .eq(SysContestParticipant::getContestId, contest.getId())
                .eq(SysContestParticipant::getUserId, currentUser.id())) > 0;
    }

    private ContestAccountVO toAccountVO(SysContestAccount account, String plainPassword) {
        return new ContestAccountVO(
                account.getId(),
                account.getRealName(),
                account.getGrade(),
                account.getClassName(),
                account.getUsername(),
                plainPassword,
                account.getStatus());
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private record AccountRow(String realName, String grade, String className, String username, String password) {
    }

    private record BestScore(Integer score, LocalDateTime submitTime) {
    }
}
