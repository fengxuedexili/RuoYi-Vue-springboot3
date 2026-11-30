package com.ruoyi.system.service.impl;

import com.ruoyi.system.domain.CmsBanner;
import com.ruoyi.system.mapper.CmsBannerMapper;
import com.ruoyi.system.service.ICmsBannerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CmsBannerServiceImpl implements ICmsBannerService {

    @Autowired
    private CmsBannerMapper bannerMapper;

    @Override
    public List<CmsBanner> selectPublishedBannerList(CmsBanner banner) {
        return bannerMapper.selectPublishedBannerList(banner);
    }

    @Override
    public List<CmsBanner> selectBannerList(CmsBanner banner) {
        return bannerMapper.selectBannerList(banner);
    }

    @Override
    public CmsBanner selectBannerById(Long bannerId) {
        return bannerMapper.selectBannerById(bannerId);
    }

    @Override
    public int insertBanner(CmsBanner banner) {
        return bannerMapper.insertBanner(banner);
    }

    @Override
    public int updateBanner(CmsBanner banner) {
        return bannerMapper.updateBanner(banner);
    }

    @Override
    public int updateBannerStatus(CmsBanner banner) {
        return bannerMapper.updateBannerStatus(banner);
    }

    @Override
    public int deleteBannerByIds(Long[] bannerIds) {
        return bannerMapper.deleteBannerByIds(bannerIds);
    }
}
