package com.ruoyi.system.service.impl;

import com.ruoyi.system.domain.SysProductSpec;
import com.ruoyi.system.mapper.SysProductSpecMapper;
import com.ruoyi.system.service.ISysProductSpecService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class SysProductSpecServiceImpl implements ISysProductSpecService {

    @Autowired
    private SysProductSpecMapper specMapper;

    @Override
    public List<SysProductSpec> selectSpecList(SysProductSpec spec) {
        return specMapper.selectSpecList(spec);
    }

    @Override
    public List<SysProductSpec> selectSpecByProductId(Long productId) {
        return specMapper.selectSpecByProductId(productId);
    }

    @Override
    public SysProductSpec selectSpecById(Long specId) {
        return specMapper.selectSpecById(specId);
    }

    @Override
    public int insertSpec(SysProductSpec spec) {
        return specMapper.insertSpec(spec);
    }

    @Override
    public int updateSpec(SysProductSpec spec) {
        return specMapper.updateSpec(spec);
    }

    @Override
    public int deleteSpecById(Long specId) {
        return specMapper.deleteSpecById(specId);
    }

    @Override
    public int deleteSpecByProductId(Long productId) {
        return specMapper.deleteSpecByProductId(productId);
    }
}