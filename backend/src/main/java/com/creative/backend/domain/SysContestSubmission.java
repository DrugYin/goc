package com.creative.backend.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("sys_contest_submission")
public class SysContestSubmission {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("contest_id")
    private Long contestId;

    @TableField("participant_id")
    private Long participantId;

    @TableField("problem_id")
    private Long problemId;

    @TableField("score")
    private Integer score;

    @TableField("detail")
    private String detail;

    @TableField("raw_text")
    private String rawText;

    @TableField("submit_time")
    private LocalDateTime submitTime;
}
