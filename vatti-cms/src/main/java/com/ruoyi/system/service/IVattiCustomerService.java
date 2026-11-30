package com.ruoyi.system.service;

import com.ruoyi.system.domain.VattiCustomer;

import java.util.List;

public interface IVattiCustomerService {
    /**
     * 查询客户列表
     *
     * @param customer 客户信息
     * @return 客户列表
     */
    public List<VattiCustomer> selectCustomerList(VattiCustomer customer);

    /**
     * 通过客户ID查询客户
     *
     * @param customerId 客户ID
     * @return 客户信息
     */
    public VattiCustomer selectCustomerById(Long customerId);

    /**
     * 通过用户名查询客户
     *
     * @param userName 用户名
     * @return 客户信息
     */
    public VattiCustomer selectCustomerByUserName(String userName);

    /**
     * 新增客户
     *
     * @param customer 客户信息
     * @return 结果
     */
    public int insertCustomer(VattiCustomer customer);

    /**
     * 修改客户
     *
     * @param customer 客户信息
     * @return 结果
     */
    public int updateCustomer(VattiCustomer customer);

    /**
     * 修改客户状态
     *
     * @param customer 客户信息
     * @return 结果
     */
    public int updateCustomerStatus(VattiCustomer customer);

    /**
     * 修改客户登录信息
     *
     * @param customer 客户信息
     * @return 结果
     */
    public int updateLoginInfo(VattiCustomer customer);

    /**
     * 重置客户密码
     *
     * @param customer 客户信息
     * @return 结果
     */
    public int resetCustomerPwd(VattiCustomer customer);

    /**
     * 删除客户
     *
     * @param customerId 客户ID
     * @return 结果
     */
    public int deleteCustomerById(Long customerId);

    /**
     * 批量删除客户
     *
     * @param customerIds 需要删除的客户ID
     * @return 结果
     */
    public int deleteCustomerByIds(Long[] customerIds);

    /**
     * 检查用户名是否唯一
     *
     * @param customer 客户信息
     * @return 结果
     */
    public String checkUserNameUnique(VattiCustomer customer);

    /**
     * 检查手机号码是否唯一
     *
     * @param customer 客户信息
     * @return 结果
     */
    public String checkPhoneUnique(VattiCustomer customer);

    /**
     * 检查邮箱是否唯一
     *
     * @param customer 客户信息
     * @return 结果
     */
    public String checkEmailUnique(VattiCustomer customer);
}