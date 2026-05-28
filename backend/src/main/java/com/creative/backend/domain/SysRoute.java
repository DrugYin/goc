package com.creative.backend.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("sys_route")
public class SysRoute {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("path")
    private String path;

    @TableField("name")
    private String name;

    @TableField("title")
    private String title;

    @TableField("component")
    private String component;

    @TableField("icon")
    private String icon;

    @TableField("parent_id")
    private Long parentId;

    @TableField("sort_order")
    private Integer sortOrder;

    @TableField("visible")
    private Boolean visible;

    @TableField("status")
    private Integer status;

    @TableField("gmt_create")
    private LocalDateTime gmtCreate;

    @TableField("gmt_modified")
    private LocalDateTime gmtModified;
}
