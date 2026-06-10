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
                COUNT(DISTINCT sps.problem_id) AS completed_count,
                MAX(sps.min_create) AS last_completed_at
            FROM sys_user u
            JOIN (
                SELECT user_id, problem_id, MIN(gmt_create) AS min_create
                FROM sys_problem_score
                WHERE score >= 100
                GROUP BY user_id, problem_id
            ) sps ON sps.user_id = u.id
            WHERE u.status = 1
            GROUP BY u.id, u.username, u.nickname
            ORDER BY completed_count DESC, last_completed_at ASC, u.id ASC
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
