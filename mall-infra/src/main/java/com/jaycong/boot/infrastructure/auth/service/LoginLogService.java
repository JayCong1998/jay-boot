package com.jaycong.boot.infrastructure.auth.service;

import com.jaycong.boot.infrastructure.auth.entity.LoginLogEntity;
import com.jaycong.boot.infrastructure.auth.mapper.LoginLogMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jaycong.boot.common.exception.BusinessException;
import com.jaycong.boot.common.exception.ErrorCode;
import com.jaycong.boot.common.web.PageResult;
import com.jaycong.boot.infrastructure.auth.dto.LoginLogItemView;
import com.jaycong.boot.infrastructure.auth.dto.LoginLogQueryRequest;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/** 登录日志记录与查询服务。 */
@Service
public class LoginLogService {

    private final LoginLogMapper loginLogMapper;

    public LoginLogService(LoginLogMapper loginLogMapper) {
        this.loginLogMapper = loginLogMapper;
    }

    public void record(Long userId, String ip, String ua, boolean success, String reason) {
        LoginLogEntity loginLog = new LoginLogEntity();
        loginLog.setUserId(userId);
        loginLog.setIp(ip);
        loginLog.setUa(ua);
        loginLog.setSuccess(success);
        loginLog.setReason(reason);
        loginLogMapper.insert(loginLog);
    }
    /** 按筛选条件分页查询登录日志。 */
    public PageResult<LoginLogItemView> page(LoginLogQueryRequest request) {
        if (request.startTime() != null && request.endTime() != null
                && request.startTime().isAfter(request.endTime())) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "开始时间不能晚于结束时间");
        }
        LambdaQueryWrapper<LoginLogEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(request.userId() != null, LoginLogEntity::getUserId, request.userId())
                .eq(StringUtils.hasText(request.ip()), LoginLogEntity::getIp, request.ip())
                .eq(request.success() != null, LoginLogEntity::getSuccess, request.success())
                .ge(request.startTime() != null, LoginLogEntity::getCreatedTime, request.startTime())
                .le(request.endTime() != null, LoginLogEntity::getCreatedTime, request.endTime())
                .orderByDesc(LoginLogEntity::getCreatedTime)
                .orderByDesc(LoginLogEntity::getId);
        Page<LoginLogEntity> result = loginLogMapper.selectPage(
                new Page<>(request.page(), request.pageSize()), wrapper);
        return PageResult.of(result.getRecords().stream().map(this::toView).toList(),
                result.getTotal(), result.getCurrent(), result.getSize());
    }

    /** 获取登录日志详情，不存在时返回明确错误。 */
    public LoginLogItemView getById(Long id) {
        LoginLogEntity entity = loginLogMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "登录日志不存在");
        }
        return toView(entity);
    }

    private LoginLogItemView toView(LoginLogEntity entity) {
        return new LoginLogItemView(entity.getId(), entity.getUserId(), entity.getIp(),
                entity.getUa(), entity.getSuccess(), entity.getReason(), entity.getCreatedTime());
    }
}
