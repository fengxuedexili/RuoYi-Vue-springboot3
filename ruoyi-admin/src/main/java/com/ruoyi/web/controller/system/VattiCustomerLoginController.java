package com.ruoyi.web.controller.system;

import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.annotation.RateLimiter;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.model.LoginBody;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.enums.LimitType;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.ip.IpUtils;
import com.ruoyi.framework.web.service.TokenService;
import com.ruoyi.system.domain.VattiCustomer;
import com.ruoyi.system.service.IVattiCustomerService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;

/**
 * 客户登录验证
 * 
 * @author ruoyi
 */
@Anonymous
@RestController
public class VattiCustomerLoginController
{
    @Autowired
    private IVattiCustomerService customerService;

    @Autowired
    private TokenService tokenService;

    /**
     * 客户登录方法
     * 
     * @param loginBody 登录信息
     * @return 结果
     */
    @RateLimiter(time = 60, count = 10, limitType = LimitType.IP)
    @PostMapping("/vatti/login")
    public AjaxResult login(@RequestBody LoginBody loginBody, HttpServletRequest request)
    {
        AjaxResult ajax = AjaxResult.success();
        // 验证客户
        VattiCustomer customer = customerService.selectCustomerByUserName(loginBody.getUsername());
        if (customer == null) {
            return AjaxResult.error("客户不存在");
        }
        if ("1".equals(customer.getStatus())) {
            return AjaxResult.error("客户已停用");
        }
        // 验证密码
        if (!com.ruoyi.common.utils.SecurityUtils.matchesPassword(loginBody.getPassword(), customer.getPassword())) {
            return AjaxResult.error("密码错误");
        }
        // 更新登录信息
        customer.setLoginIp(IpUtils.getIpAddr(request));
        customer.setLoginDate(new Date());
        customerService.updateLoginInfo(customer);
        // 生成令牌
        // 实际项目中应该创建专门的CustomerLoginUser类
        // 这里简化处理，创建一个临时的SysUser对象
        com.ruoyi.common.core.domain.entity.SysUser tempUser = new com.ruoyi.common.core.domain.entity.SysUser();
        tempUser.setUserName(customer.getUserName());
        tempUser.setPassword(customer.getPassword());
        LoginUser loginUser = new LoginUser(customer.getCustomerId(), null, tempUser, null);
        String token = tokenService.createToken(loginUser);
        ajax.put(Constants.TOKEN, token);
        return ajax;
    }

    /**
     * 客户退出方法
     * 
     * @return 结果
     */
    @PostMapping("/vatti/logout")
    public AjaxResult logout()
    {
        // 实际项目中应该清理客户的登录状态
        return AjaxResult.success("退出成功");
    }
}