package com.ruoyi.system.service.impl;

import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.system.domain.SysProductCategory;
import com.ruoyi.system.mapper.SysProductCategoryMapper;
import com.ruoyi.system.service.ISysProductCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class SysProductCategoryServiceImpl implements ISysProductCategoryService {

    @Autowired
    private SysProductCategoryMapper categoryMapper;

    @Override
    public List<SysProductCategory> selectCategoryList(SysProductCategory category) {
        return categoryMapper.selectCategoryList(category);
    }

    @Override
    public SysProductCategory selectCategoryById(Long categoryId) {
        return categoryMapper.selectCategoryById(categoryId);
    }

    @Override
    public int insertCategory(SysProductCategory category) {
        return categoryMapper.insertCategory(category);
    }

    @Override
    public int updateCategory(SysProductCategory category) {
        return categoryMapper.updateCategory(category);
    }

    @Override
    public int deleteCategoryById(Long categoryId) {
        return categoryMapper.deleteCategoryById(categoryId);
    }

    @Override
    public int deleteCategoryByIds(Long[] categoryIds) {
        for (Long categoryId : categoryIds) {
            if (categoryMapper.countChildByParentId(categoryId) > 0) {
                throw new ServiceException("分类下存在子分类，不允许删除");
            }
            if (categoryMapper.countProductByCategoryId(categoryId) > 0) {
                throw new ServiceException("分类下存在产品，不允许删除");
            }
        }
        return categoryMapper.deleteCategoryByIds(categoryIds);
    }

    @Override
    public List<SysProductCategory> selectCategoryTree() {
        return categoryMapper.selectCategoryTree();
    }

    @Override
    public List<SysProductCategory> selectEnabledCategoryTree() {
        return categoryMapper.selectEnabledCategoryTree();
    }
}