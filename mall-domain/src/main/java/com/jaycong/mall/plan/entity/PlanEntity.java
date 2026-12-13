package com.jaycong.mall.plan.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.jaycong.mall.model.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("plans")
public class PlanEntity extends BaseEntity {

    private String code;

    private String name;

    private String billingCycle;

    private String quotaJson;

    private Long price;

    private String status;
}

