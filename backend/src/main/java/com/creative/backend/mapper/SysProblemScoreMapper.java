package com.creative.backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.creative.backend.controller.problem.vo.ProblemRankingRowVO;
import com.creative.backend.domain.SysProblemScore;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface SysProblemScoreMapper extends BaseMapper<SysProblemScore> {

    @Select("""
            SELECT
                u.id AS user_id,
                u.username AS username,
                u.nickname AS nickname,
                ranking.completed_count AS completed_count,
                ranking.last_completed_at AS last_completed_at
            FROM sys_user u
            JOIN (
                SELECT
                    completed.user_id,
                    COUNT(*) AS completed_count,
                    MAX(completed.completed_at) AS last_completed_at
                FROM (
                    SELECT
                        user_id,
                        problem_id,
                        MIN(gmt_create) AS completed_at
                    FROM sys_problem_score
                    WHERE score >= 100
                    GROUP BY user_id, problem_id
                ) completed
                GROUP BY completed.user_id
            ) ranking ON ranking.user_id = u.id
            WHERE u.status = 1
            ORDER BY ranking.completed_count DESC, ranking.last_completed_at ASC, u.id ASC
            LIMIT #{limit}
            """)
    @Results(id = "ProblemRankingRowMap", value = {
            @Result(property = "userId", column = "user_id"),
            @Result(property = "username", column = "username"),
            @Result(property = "nickname", column = "nickname"),
            @Result(property = "completedCount", column = "completed_count"),
            @Result(property = "lastCompletedAt", column = "last_completed_at")
    })
    List<ProblemRankingRowVO> selectProblemRanking(int limit);
}
