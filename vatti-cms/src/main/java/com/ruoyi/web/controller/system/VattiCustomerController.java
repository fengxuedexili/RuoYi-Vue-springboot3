package com.ruoyi.web.controller.system;

import com.ruoyi.common.annotation.Anonymous;
import com.github.pagehelper.PageHelper;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.PageDomain;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.core.page.TableSupport;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.system.domain.VattiCustomer;
import com.ruoyi.system.service.IVattiCustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletResponse;
import java.util.List;

@RestController
@RequestMapping("/system/customer")
public class VattiCustomerController extends BaseController {

    @Autowired
    private IVattiCustomerService customerService;

    /**
     * 查询客户列表（分页）
     */
    @PreAuthorize("@ss.hasPermi('system:customer:list')")
    @GetMapping("/list")
    public TableDataInfo list(VattiCustomer customer) {
        PageDomain pageDomain = TableSupport.buildPageRequest();
        int pageNum = pageDomain.getPageNum() == null ? 1 : pageDomain.getPageNum();
        int pageSize = pageDomain.getPageSize() == null ? 10 : pageDomain.getPageSize();
        if (pageSize > 100) {
            pageSize = 100;
        }
        PageHelper.startPage(pageNum, pageSize);
        List<VattiCustomer> list = customerService.selectCustomerList(customer);
        return getDataTable(list);
    }

    /**
     * 导出客户列表
     */
    @PreAuthorize("@ss.hasPermi('system:customer:export')")
    @PostMapping("/export")
    public void export(HttpServletResponse response, VattiCustomer customer) {
        List<VattiCustomer> list = customerService.selectCustomerList(customer);
        ExcelUtil<VattiCustomer> util = new ExcelUtil<VattiCustomer>(VattiCustomer.class);
        util.exportExcel(response, list, "客户数据");
    }

    /**
     * 获取客户详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:customer:query')")
    @GetMapping(value = "/{customerId}")
    public AjaxResult getInfo(@PathVariable("customerId") Long customerId) {
        return AjaxResult.success(customerService.selectCustomerById(customerId));
    }

    /**
     * 新增客户
     */
    @Anonymous
    @PostMapping
    public AjaxResult add(@RequestBody VattiCustomer customer) {
        if ("1".equals(customerService.checkUserNameUnique(customer))) {
            return AjaxResult.error("新增客户'" + customer.getUserName() + "'失败，用户名已存在");
        } else if ("1".equals(customerService.checkPhoneUnique(customer))) {
            return AjaxResult.error("新增客户'" + customer.getUserName() + "'失败，手机号码已存在");
        } else if ("1".equals(customerService.checkEmailUnique(customer))) {
            return AjaxResult.error("新增客户'" + customer.getUserName() + "'失败，邮箱已存在");
        }
        // 匿名用户注册时，设置创建者为系统
        customer.setCreateBy("system");
        // 如果没有提供密码，使用默认密码"123"
        if (customer.getPassword() == null || customer.getPassword().isEmpty()) {
            customer.setPassword("123");
        }
        return toAjax(customerService.insertCustomer(customer));
    }

    /**
     * 修改客户
     */
    @PreAuthorize("@ss.hasPermi('system:customer:edit')")
    @PutMapping
    public AjaxResult edit(@RequestBody VattiCustomer customer) {
        if ("1".equals(customerService.checkUserNameUnique(customer))) {
            return AjaxResult.error("修改客户'" + customer.getUserName() + "'失败，用户名已存在");
        } else if ("1".equals(customerService.checkPhoneUnique(customer))) {
            return AjaxResult.error("修改客户'" + customer.getUserName() + "'失败，手机号码已存在");
        } else if ("1".equals(customerService.checkEmailUnique(customer))) {
            return AjaxResult.error("修改客户'" + customer.getUserName() + "'失败，邮箱已存在");
        }
        customer.setUpdateBy(getUsername());
        return toAjax(customerService.updateCustomer(customer));
    }

    /**
     * 删除客户
     */
    @PreAuthorize("@ss.hasPermi('system:customer:remove')")
    @DeleteMapping("/{customerIds}")
    public AjaxResult remove(@PathVariable Long[] customerIds) {
        return toAjax(customerService.deleteCustomerByIds(customerIds));
    }

    /**
     * 重置密码
     */
    @PreAuthorize("@ss.hasPermi('system:customer:resetPwd')")
    @PutMapping("/resetPwd")
    public AjaxResult resetPwd(@RequestBody VattiCustomer customer) {
        customer.setUpdateBy(getUsername());
        return toAjax(customerService.resetCustomerPwd(customer));
    }

    /**
     * 修改状态
     */
    @PreAuthorize("@ss.hasPermi('system:customer:edit')")
    @PutMapping("/changeStatus")
    public AjaxResult changeStatus(@RequestBody VattiCustomer customer) {
        customer.setUpdateBy(getUsername());
        return toAjax(customerService.updateCustomerStatus(customer));
    }
}