package com.ruoyi.system.service.impl;

import com.ruoyi.system.domain.CmsAuditLog;
import com.ruoyi.system.mapper.CmsAuditLogMapper;
import com.ruoyi.system.service.ICmsAuditLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CmsAuditLogServiceImpl implements ICmsAuditLogService {

    @Autowired
    private CmsAuditLogMapper auditLogMapper;

    @Override
    public void record(String contentType, Long contentId, String action, String remark, String operator) {
        CmsAuditLog log = new CmsAuditLog();
        log.setContentType(contentType);
        log.setContentId(contentId);
        log.setAction(action);
        log.setRemark(remark);
        log.setOperator(operator);
        auditLogMapper.insertAuditLog(log);
    }
}
