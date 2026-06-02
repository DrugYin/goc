package com.creative.backend.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("sys_contest_participant")
public class SysContestParticipant {

    public static final String TYPE_USER = "USER";
    public static final String TYPE_ACCOUNT = "ACCOUNT";

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("contest_id")
    private Long contestId;

    @TableField("participant_type")
    private String participantType;

    @TableField("user_id")
    private Long userId;

    @TableField("account_id")
    private Long accountId;

    @TableField("participant_name")
    private String participantName;

    @TableField("grade")
    private String grade;

    @TableField("class_name")
    private String className;

    @TableField("gmt_create")
    private LocalDateTime gmtCreate;
}
