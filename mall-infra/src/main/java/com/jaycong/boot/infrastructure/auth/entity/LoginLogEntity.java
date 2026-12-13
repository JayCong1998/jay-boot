package com.jaycong.boot.infrastructure.auth.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.jaycong.boot.common.model.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("login_logs")
public class LoginLogEntity extends BaseEntity {

    private Long userId;

    private String ip;

    private String ua;

    private Boolean success;

    private String reason;
}
