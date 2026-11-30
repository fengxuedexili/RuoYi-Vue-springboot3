package com.ruoyi.system.service;

import com.ruoyi.system.domain.SysProductSpec;
import java.util.List;

public interface ISysProductSpecService {
    List<SysProductSpec> selectSpecList(SysProductSpec spec);
    List<SysProductSpec> selectSpecByProductId(Long productId);
    SysProductSpec selectSpecById(Long specId);
    int insertSpec(SysProductSpec spec);
    int updateSpec(SysProductSpec spec);
    int deleteSpecById(Long specId);
    int deleteSpecByProductId(Long productId);
}