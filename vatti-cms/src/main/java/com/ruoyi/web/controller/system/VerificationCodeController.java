package com.ruoyi.web.controller.system;

import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.framework.mail.MailService;
import com.ruoyi.system.service.IVerificationCodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@Anonymous
public class VerificationCodeController {

    @Autowired
    private IVerificationCodeService verificationCodeService;

    @Autowired
    private MailService mailService;

    /**
     * 发送验证码
     * @param params 包含type和target的参数
     * @return 发送结果
     */
    @PostMapping("/vatti/sendCode")
    public AjaxResult sendCode(@RequestBody Map<String, String> params) {
        String type = params.get("type");
        String target = params.get("target");

        if (type == null || target == null) {
            return AjaxResult.error("参数错误");
        }

        try {
            // 生成验证码
            String code = verificationCodeService.generateCode(type, target);

            // 根据类型发送验证码
            if ("email".equals(type)) {
                // 发送邮件验证码
                mailService.sendVerificationCode(target, code);
            } else if ("phone".equals(type)) {
                // 发送短信验证码（实际项目中需要集成短信服务）
                System.out.println("发送短信验证码到 " + target + "，验证码：" + code);
            } else {
                return AjaxResult.error("验证类型错误");
            }

            return AjaxResult.success("验证码发送成功");
        } catch (Exception e) {
            return AjaxResult.error("验证码发送失败：" + e.getMessage());
        }
    }

    /**
     * 验证验证码
     * @param params 包含type、target和code的参数
     * @return 验证结果
     */
    @PostMapping("/vatti/verifyCode")
    public AjaxResult verifyCode(@RequestBody Map<String, String> params) {
        String type = params.get("type");
        String target = params.get("target");
        String code = params.get("code");

        if (type == null || target == null || code == null) {
            return AjaxResult.error("参数错误");
        }

        try {
            boolean result = verificationCodeService.verifyCode(type, target, code);
            if (result) {
                return AjaxResult.success("验证码验证成功");
            } else {
                return AjaxResult.error("验证码错误或已过期");
            }
        } catch (Exception e) {
            return AjaxResult.error("验证码验证失败：" + e.getMessage());
        }
    }
}
