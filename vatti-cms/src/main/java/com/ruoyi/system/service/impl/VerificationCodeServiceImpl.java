package com.ruoyi.system.service.impl;

import com.ruoyi.system.service.IVerificationCodeService;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.TimeUnit;

@Service
public class VerificationCodeServiceImpl implements IVerificationCodeService {

    // 存储验证码的Map，实际项目中应该使用Redis
    private static final Map<String, VerificationCode> CODE_MAP = new HashMap<>();

    // 验证码有效期：5分钟
    private static final long EXPIRE_TIME = TimeUnit.MINUTES.toMillis(5);

    @Override
    public String generateCode(String type, String target) {
        // 生成6位随机验证码
        String code = String.format("%06d", new Random().nextInt(999999));
        
        // 生成key
        String key = type + ":" + target;
        
        // 存储验证码
        CODE_MAP.put(key, new VerificationCode(code, System.currentTimeMillis() + EXPIRE_TIME));
        
        return code;
    }

    @Override
    public boolean verifyCode(String type, String target, String code) {
        // 生成key
        String key = type + ":" + target;
        
        // 获取验证码
        VerificationCode verificationCode = CODE_MAP.get(key);
        
        // 验证验证码
        if (verificationCode == null) {
            return false;
        }
        
        // 检查是否过期
        if (System.currentTimeMillis() > verificationCode.getExpireTime()) {
            CODE_MAP.remove(key);
            return false;
        }
        
        // 检查验证码是否正确
        if (!verificationCode.getCode().equals(code)) {
            return false;
        }
        
        // 验证成功后删除验证码
        CODE_MAP.remove(key);
        
        return true;
    }

    // 验证码实体类
    private static class VerificationCode {
        private String code;
        private long expireTime;

        public VerificationCode(String code, long expireTime) {
            this.code = code;
            this.expireTime = expireTime;
        }

        public String getCode() {
            return code;
        }

        public long getExpireTime() {
            return expireTime;
        }
    }
}
