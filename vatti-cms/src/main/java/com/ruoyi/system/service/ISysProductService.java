package com.ruoyi.system.service;

import com.ruoyi.system.domain.SysProduct;
import java.util.List;

public interface ISysProductService {
    List<SysProduct> selectProductList(SysProduct product);
    SysProduct selectProductById(Long productId);
    int insertProduct(SysProduct product);
    int updateProduct(SysProduct product);
    /**
     * 内容状态流转（提交审核/审核通过/驳回/发布/下架）
     */
    void changeStatus(Long productId, String action, String remark, String operator);
    int deleteProductById(Long productId);
    int deleteProductByIds(Long[] productIds);
}