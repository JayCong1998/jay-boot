package com.jaycong.mall.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jaycong.mall.user.entity.UserEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<UserEntity> {
}
