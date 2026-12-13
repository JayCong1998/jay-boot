package com.jaycong.mall.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jaycong.mall.product.entity.ProductEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ProductMapper extends BaseMapper<ProductEntity> {
}
