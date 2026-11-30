package com.ruoyi.system.service;

public interface ICmsAuditLogService {
    /**
     * 记录内容审核日志
     */
    void record(String contentType, Long contentId, String action, String remark, String operator);
}
