package com.creative.backend.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("sys_daily_problem")
public class SysDailyProblem {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("daily_date")
    private LocalDate dailyDate;

    @TableField("problem_id")
    private Long problemId;

    @TableField("gmt_create")
    private LocalDateTime gmtCreate;
}
