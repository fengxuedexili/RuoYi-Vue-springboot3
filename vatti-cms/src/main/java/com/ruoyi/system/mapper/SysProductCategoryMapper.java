package com.ruoyi.system.mapper;

import com.ruoyi.system.domain.SysProductCategory;
import java.util.List;

public interface SysProductCategoryMapper {
    List<SysProductCategory> selectCategoryList(SysProductCategory category);
    SysProductCategory selectCategoryById(Long categoryId);
    int insertCategory(SysProductCategory category);
    int updateCategory(SysProductCategory category);
    int deleteCategoryById(Long categoryId);
    int deleteCategoryByIds(Long[] categoryIds);
    List<SysProductCategory> selectCategoryTree();
    List<SysProductCategory> selectEnabledCategoryTree();
    int countChildByParentId(Long categoryId);
    int countProductByCategoryId(Long categoryId);
}