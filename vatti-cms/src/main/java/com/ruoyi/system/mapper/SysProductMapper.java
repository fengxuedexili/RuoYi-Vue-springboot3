package com.ruoyi.system.mapper;

import com.ruoyi.system.domain.SysProduct;
import java.util.List;

public interface SysProductMapper {
    List<SysProduct> selectProductList(SysProduct product);
    SysProduct selectProductById(Long productId);
    int insertProduct(SysProduct product);
    int updateProduct(SysProduct product);
    int updateProductStatus(SysProduct product);
    int deleteProductById(Long productId);
    int deleteProductByIds(Long[] productIds);
}