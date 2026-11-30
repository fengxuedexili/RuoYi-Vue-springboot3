package com.ruoyi.system.service.impl;

import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.domain.SysProduct;
import com.ruoyi.system.mapper.SysProductMapper;
import com.ruoyi.system.service.ICmsAuditLogService;
import com.ruoyi.system.service.ISysProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
public class SysProductServiceImpl implements ISysProductService {

    @Autowired
    private SysProductMapper productMapper;

    @Autowired
    private ICmsAuditLogService auditLogService;

    @Override
    public List<SysProduct> selectProductList(SysProduct product) {
        return productMapper.selectProductList(product);
    }

    @Override
    public SysProduct selectProductById(Long productId) {
        return productMapper.selectProductById(productId);
    }

    @Override
    public int insertProduct(SysProduct product) {
        return productMapper.insertProduct(product);
    }

    @Override
    public int updateProduct(SysProduct product) {
        int rows = productMapper.updateProduct(product);
        if (rows == 0 && product.getVersion() != null) {
            throw new ServiceException("内容已被他人修改，请刷新后重试");
        }
        return rows;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changeStatus(Long productId, String action, String remark, String operator) {
        SysProduct product = productMapper.selectProductById(productId);
        if (product == null) {
            throw new ServiceException("产品不存在");
        }
        String current = product.getProductStatus();
        String target;
        boolean audit = false;
        switch (action == null ? "" : action) {
            case "submit":
                if (!"0".equals(current)) {
                    throw new ServiceException("仅草稿状态可提交审核");
                }
                target = "1";
                break;
            case "approve":
            case "publish":
                if (!"1".equals(current)) {
                    throw new ServiceException("仅待审核状态可审核通过或发布");
                }
                target = "2";
                audit = true;
                break;
            case "reject":
                if (!"1".equals(current)) {
                    throw new ServiceException("仅待审核状态可驳回");
                }
                if (StringUtils.isEmpty(remark)) {
                    throw new ServiceException("驳回意见不能为空");
                }
                target = "0";
                audit = true;
                break;
            case "offline":
                if (!"2".equals(current)) {
                    throw new ServiceException("仅已发布产品可下架");
                }
                target = "3";
                break;
            case "reedit":
                if (!"3".equals(current)) {
                    throw new ServiceException("仅已下架产品可重新编辑");
                }
                target = "0";
                break;
            default:
                throw new ServiceException("不支持的状态操作");
        }

        SysProduct update = new SysProduct();
        update.setProductId(productId);
        update.setProductStatus(target);
        update.setUpdateBy(operator);
        if ("2".equals(target)) {
            update.setPublishTime(new Date());
        }
        if (audit) {
            update.setAuditBy(operator);
            update.setAuditTime(new Date());
            update.setAuditRemark(remark);
        }
        productMapper.updateProductStatus(update);
        auditLogService.record("product", productId, action, remark, operator);
    }

    @Override
    public int deleteProductById(Long productId) {
        return productMapper.deleteProductById(productId);
    }

    @Override
    public int deleteProductByIds(Long[] productIds) {
        return productMapper.deleteProductByIds(productIds);
    }
}
