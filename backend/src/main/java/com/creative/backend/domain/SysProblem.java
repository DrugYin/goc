package com.creative.backend.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("sys_problem")
public class SysProblem {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("custom_id")
    private String customId;

    @TableField("title")
    private String title;

    @TableField("status")
    private Integer status;

    @TableField("url")
    private String url;

    @TableField("difficulty")
    private Integer difficulty;

    @TableField("gmt_create")
    private LocalDateTime gmtCreate;

    @TableField("gmt_modified")
    private LocalDateTime gmtModified;
}
