package com.sunyard.woopay.service.core.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sunyard.woopay.data.entity.CoreCustomerLoginInfo;
import com.sunyard.woopay.data.mapper.CoreCustomerLoginInfoMapper;
import com.sunyard.woopay.service.core.service.CoreCustomerLoginInfoService;
import org.springframework.stereotype.Service;

/**
 * 客户登录信息表
 *
 * @author lvzhen
 * @date 2022-06-13 15:58:21
 */
@Service
public class CoreCustomerLoginInfoServiceImpl extends ServiceImpl<CoreCustomerLoginInfoMapper, CoreCustomerLoginInfo> implements CoreCustomerLoginInfoService {

}
