package com.sunyard.woopay.exchange.service.Impl;

import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Description 营销调整
 * @Author : ali.lv
 * @Date : 2022/02/15 10:01
 * @Version : 1.0
 */
@Slf4j
@Service("adjustService")
public class AdjustService {

    @Autowired
    private WoopayOrderFeign woopayOrderFeign;

	public void execute() {

	}

}
