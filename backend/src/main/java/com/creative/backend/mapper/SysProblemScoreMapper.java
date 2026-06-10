package com.creative.backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.creative.backend.controller.problem.vo.DailyProblemRankingRowVO;
import com.creative.backend.controller.problem.vo.ProblemHeatmapCountVO;
import com.creative.backend.controller.problem.vo.ProblemRankingRowVO;
import com.creative.backend.domain.SysProblemScore;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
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

    @Select("""
            SELECT
                u.id AS user_id,
                u.username AS username,
                u.nickname AS nickname,
                MIN(s.gmt_create) AS completed_at
            FROM sys_problem_score s
            JOIN sys_user u ON u.id = s.user_id
            WHERE s.problem_id = #{problemId}
              AND s.score >= 100
              AND s.gmt_create >= #{startAt}
              AND s.gmt_create < #{endAt}
              AND u.status = 1
            GROUP BY u.id, u.username, u.nickname
            ORDER BY completed_at ASC, u.id ASC
            LIMIT #{limit}
            """)
    @Results(id = "DailyProblemRankingRowMap", value = {
            @Result(property = "userId", column = "user_id"),
            @Result(property = "username", column = "username"),
            @Result(property = "nickname", column = "nickname"),
            @Result(property = "completedAt", column = "completed_at")
    })
    List<DailyProblemRankingRowVO> selectDailyProblemRanking(
            @Param("problemId") Long problemId,
            @Param("startAt") LocalDateTime startAt,
            @Param("endAt") LocalDateTime endAt,
            @Param("limit") int limit);

    @Select("""
            SELECT
                CAST(gmt_create AS DATE) AS submit_date,
                COUNT(*) AS submit_count,
                SUM(CASE WHEN score >= 100 THEN 1 ELSE 0 END) AS completed_count
            FROM sys_problem_score
            WHERE user_id = #{userId}
              AND gmt_create >= #{startAt}
              AND gmt_create < #{endAt}
            GROUP BY CAST(gmt_create AS DATE)
            ORDER BY submit_date ASC
            """)
    @Results(id = "ProblemHeatmapCountMap", value = {
            @Result(property = "submitDate", column = "submit_date"),
            @Result(property = "submitCount", column = "submit_count"),
            @Result(property = "completedCount", column = "completed_count")
    })
    List<ProblemHeatmapCountVO> selectHeatmapCounts(
            @Param("userId") Long userId,
            @Param("startAt") LocalDateTime startAt,
            @Param("endAt") LocalDateTime endAt);
}
