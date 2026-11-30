package com.ruoyi.system.service.impl;

import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.domain.VattiCustomer;
import com.ruoyi.system.mapper.VattiCustomerMapper;
import com.ruoyi.system.service.IVattiCustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VattiCustomerServiceImpl implements IVattiCustomerService {

    @Autowired
    private VattiCustomerMapper customerMapper;

    @Override
    public List<VattiCustomer> selectCustomerList(VattiCustomer customer) {
        return customerMapper.selectCustomerList(customer);
    }

    @Override
    public VattiCustomer selectCustomerById(Long customerId) {
        return customerMapper.selectCustomerById(customerId);
    }

    @Override
    public VattiCustomer selectCustomerByUserName(String userName) {
        return customerMapper.selectCustomerByUserName(userName);
    }

    @Override
    public int insertCustomer(VattiCustomer customer) {
        // 密码加密处理
        if (StringUtils.isNotEmpty(customer.getPassword())) {
            customer.setPassword(com.ruoyi.common.utils.SecurityUtils.encryptPassword(customer.getPassword()));
        }
        return customerMapper.insertCustomer(customer);
    }

    @Override
    public int updateCustomer(VattiCustomer customer) {
        return customerMapper.updateCustomer(customer);
    }

    @Override
    public int updateCustomerStatus(VattiCustomer customer) {
        return customerMapper.updateCustomerStatus(customer);
    }

    @Override
    public int updateLoginInfo(VattiCustomer customer) {
        return customerMapper.updateLoginInfo(customer);
    }

    @Override
    public int resetCustomerPwd(VattiCustomer customer) {
        // 密码加密处理
        if (StringUtils.isNotEmpty(customer.getPassword())) {
            customer.setPassword(com.ruoyi.common.utils.SecurityUtils.encryptPassword(customer.getPassword()));
        }
        return customerMapper.resetCustomerPwd(customer);
    }

    @Override
    public int deleteCustomerById(Long customerId) {
        return customerMapper.deleteCustomerById(customerId);
    }

    @Override
    public int deleteCustomerByIds(Long[] customerIds) {
        return customerMapper.deleteCustomerByIds(customerIds);
    }

    @Override
    public String checkUserNameUnique(VattiCustomer customer) {
        Long customerId = StringUtils.isNull(customer.getCustomerId()) ? -1L : customer.getCustomerId();
        VattiCustomer info = customerMapper.checkUserNameUnique(customer.getUserName());
        if (StringUtils.isNotNull(info) && info.getCustomerId().longValue() != customerId.longValue()) {
            return "1";
        }
        return "0";
    }

    @Override
    public String checkPhoneUnique(VattiCustomer customer) {
        Long customerId = StringUtils.isNull(customer.getCustomerId()) ? -1L : customer.getCustomerId();
        VattiCustomer info = customerMapper.checkPhoneUnique(customer.getPhoneNumber());
        if (StringUtils.isNotNull(info) && info.getCustomerId().longValue() != customerId.longValue()) {
            return "1";
        }
        return "0";
    }

    @Override
    public String checkEmailUnique(VattiCustomer customer) {
        Long customerId = StringUtils.isNull(customer.getCustomerId()) ? -1L : customer.getCustomerId();
        VattiCustomer info = customerMapper.checkEmailUnique(customer.getEmail());
        if (StringUtils.isNotNull(info) && info.getCustomerId().longValue() != customerId.longValue()) {
            return "1";
        }
        return "0";
    }
}