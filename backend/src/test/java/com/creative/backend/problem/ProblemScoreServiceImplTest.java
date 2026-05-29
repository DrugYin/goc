package com.creative.backend.problem;

import com.creative.backend.controller.problem.param.SaveProblemScoreParam;
import com.creative.backend.domain.SysProblemScore;
import com.creative.backend.mapper.SysProblemScoreMapper;
import com.creative.backend.security.CurrentUser;
import com.creative.backend.service.impl.ProblemScoreServiceImpl;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class ProblemScoreServiceImplTest {

    @Mock
    private SysProblemScoreMapper scoreMapper;

    @InjectMocks
    private ProblemScoreServiceImpl scoreService;

    @Test
    void savesCapturedScoreForCurrentUser() {
        SaveProblemScoreParam param = new SaveProblemScoreParam();
        param.setProblemId(210L);
        param.setScore(100);
        param.setDetail("图形正确");
        param.setRawText("测试完成!\n1 100 图形正确");
        CurrentUser user = new CurrentUser(7L, "alice", List.of("USER"));

        scoreService.saveScore(param, user);

        ArgumentCaptor<SysProblemScore> captor = ArgumentCaptor.forClass(SysProblemScore.class);
        verify(scoreMapper).insert(captor.capture());
        SysProblemScore score = captor.getValue();
        assertThat(score.getProblemId()).isEqualTo(210L);
        assertThat(score.getUserId()).isEqualTo(7L);
        assertThat(score.getScore()).isEqualTo(100);
        assertThat(score.getDetail()).isEqualTo("图形正确");
        assertThat(score.getRawText()).contains("测试完成");
    }
}
