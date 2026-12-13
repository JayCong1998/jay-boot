package com.jaycong.mall.product.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jaycong.mall.constant.enums.ProductStatus;
import com.jaycong.mall.exception.BusinessException;
import com.jaycong.mall.exception.ErrorCode;
import com.jaycong.mall.web.PageResult;
import com.jaycong.mall.log.annotation.OperationLog;
import com.jaycong.mall.product.dto.AdminProductSaveRequest;
import com.jaycong.mall.product.dto.AdminProductStatusRequest;
import com.jaycong.mall.product.dto.AdminProductView;
import com.jaycong.mall.product.entity.ProductEntity;
import com.jaycong.mall.product.mapper.ProductMapper;
import java.net.URI;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class AdminProductService {

    private final ProductMapper productMapper;

    public AdminProductService(ProductMapper productMapper) {
        this.productMapper = productMapper;
    }

    public PageResult<AdminProductView> page(int pageNo, int pageSize, String keyword, ProductStatus status) {
        var query = Wrappers.lambdaQuery(ProductEntity.class);
        if (StringUtils.hasText(keyword)) {
            query.like(ProductEntity::getName, keyword.strip());
        }
        if (status != null) {
            query.eq(ProductEntity::getStatus, status.name());
        }
        query.orderByDesc(ProductEntity::getUpdatedTime, ProductEntity::getId);

        var page = productMapper.selectPage(new Page<>(pageNo, pageSize), query);
        var records = page.getRecords().stream().map(this::toView).toList();
        return PageResult.of(records, page.getTotal(), page.getCurrent(), page.getSize());
    }

    public AdminProductView detail(Long id) {
        return toView(requireProduct(id));
    }

    @Transactional
    @OperationLog(module = "商品管理", action = "创建", detail = "创建商品：#{#request.name}")
    public void create(AdminProductSaveRequest request) {
        var product = new ProductEntity();
        applyDetails(product, request);
        product.setStatus(ProductStatus.DRAFT.name());
        productMapper.insert(product);
    }

    @Transactional
    @OperationLog(module = "商品管理", action = "修改", detail = "修改商品ID：#{#id}")
    public void update(Long id, AdminProductSaveRequest request) {
        var product = requireProduct(id);
        requireVersion(product, request.lockVersion());
        applyDetails(product, request);
        saveUpdate(product);
    }

    @Transactional
    @OperationLog(module = "商品管理", action = "修改状态", detail = "修改商品#{#id}状态为#{#request.status}")
    public void updateStatus(Long id, AdminProductStatusRequest request) {
        var product = requireProduct(id);
        requireVersion(product, request.lockVersion());
        var current = ProductStatus.valueOf(product.getStatus());
        var target = request.status();
        if (target == ProductStatus.DRAFT || (current == ProductStatus.DRAFT && target == ProductStatus.OFF_SALE)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "不支持此商品状态变更");
        }
        if (current == target) {
            return;
        }
        product.setStatus(target.name());
        saveUpdate(product);
    }

    private ProductEntity requireProduct(Long id) {
        var product = productMapper.selectById(id);
        if (product == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "商品不存在");
        }
        return product;
    }

    private void requireVersion(ProductEntity product, Integer lockVersion) {
        if (lockVersion == null) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "缺少商品版本号");
        }
        if (!lockVersion.equals(product.getLockVersion())) {
            throw new BusinessException(ErrorCode.CONFLICT, "商品已变更，请刷新后重试");
        }
    }

    private void saveUpdate(ProductEntity product) {
        if (productMapper.updateById(product) == 0) {
            throw new BusinessException(ErrorCode.CONFLICT, "商品已变更，请刷新后重试");
        }
    }

    private void applyDetails(ProductEntity product, AdminProductSaveRequest request) {
        product.setName(request.name().strip());
        product.setDescription(StringUtils.hasText(request.description()) ? request.description().strip() : null);
        String coverUrl = StringUtils.hasText(request.coverUrl()) ? request.coverUrl().strip() : null;
        if (coverUrl != null) {
            validateCoverUrl(coverUrl);
        }
        product.setCoverUrl(coverUrl);
        product.setPrice(request.price().longValueExact());
    }

    private void validateCoverUrl(String coverUrl) {
        try {
            URI uri = URI.create(coverUrl);
            if (uri.getHost() != null && uri.getUserInfo() == null
                    && ("https".equalsIgnoreCase(uri.getScheme()) || "http".equalsIgnoreCase(uri.getScheme()))) {
                return;
            }
        } catch (IllegalArgumentException ignored) {
            // Handle malformed URLs with the same message as unsupported URLs.
        }
        throw new BusinessException(ErrorCode.BAD_REQUEST, "封面地址必须是有效的 HTTP 或 HTTPS URL");
    }

    private AdminProductView toView(ProductEntity product) {
        return new AdminProductView(product.getId(), product.getName(), product.getDescription(),
                product.getCoverUrl(), product.getPrice(), ProductStatus.valueOf(product.getStatus()),
                product.getLockVersion(), product.getUpdatedTime());
    }
}
