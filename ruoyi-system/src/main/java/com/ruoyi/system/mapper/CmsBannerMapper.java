package com.ruoyi.system.mapper;

import com.ruoyi.system.domain.CmsBanner;
import java.util.List;

public interface CmsBannerMapper {
    List<CmsBanner> selectPublishedBannerList(CmsBanner banner);
    List<CmsBanner> selectBannerList(CmsBanner banner);
    CmsBanner selectBannerById(Long bannerId);
    int insertBanner(CmsBanner banner);
    int updateBanner(CmsBanner banner);
    int updateBannerStatus(CmsBanner banner);
    int deleteBannerByIds(Long[] bannerIds);
}
