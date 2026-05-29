package com.creative.backend.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("sys_problem_score")
public class SysProblemScore {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("problem_id")
    private Long problemId;

    @TableField("user_id")
    private Long userId;

    @TableField("score")
    private Integer score;

    @TableField("detail")
    private String detail;

    @TableField("raw_text")
    private String rawText;

    @TableField("gmt_create")
    private LocalDateTime gmtCreate;
}
