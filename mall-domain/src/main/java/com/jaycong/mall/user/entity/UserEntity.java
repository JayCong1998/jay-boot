package com.jaycong.mall.user.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.jaycong.mall.model.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("users")
public class UserEntity extends BaseEntity {

    private String username;

    private String email;

    private String passwordHash;

    private String role;

    private String status;
}
