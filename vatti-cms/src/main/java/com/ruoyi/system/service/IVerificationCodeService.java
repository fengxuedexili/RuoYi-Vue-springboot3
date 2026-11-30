package com.ruoyi.system.service;

import java.util.Map;

public interface IVerificationCodeService {
    /**
     * 生成验证码
     * @param type 验证类型：phone或email
     * @param target 目标：手机号或邮箱
     * @return 验证码
     */
    String generateCode(String type, String target);

    /**
     * 验证验证码
     * @param type 验证类型：phone或email
     * @param target 目标：手机号或邮箱
     * @param code 验证码
     * @return 是否验证通过
     */
    boolean verifyCode(String type, String target, String code);
}
