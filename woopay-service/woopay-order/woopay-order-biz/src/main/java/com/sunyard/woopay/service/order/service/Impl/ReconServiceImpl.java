package com.sunyard.woopay.service.order.service.Impl;

import com.sunyard.woopay.data.mapper.OrderLogPayMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author Nemo
 * @description TODO
 * @createTime 2021/12/22 16:21
 */
@Service
public class ReconServiceImpl {
    @Autowired
    private OrderLogPayMapper orderLogPayMapper;

    public Boolean actualRecon(String reconDate) {
        int result = orderLogPayMapper.actualRecon(reconDate);
        return true;
    }
}
