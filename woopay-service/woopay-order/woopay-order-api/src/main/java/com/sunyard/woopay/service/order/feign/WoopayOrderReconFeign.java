package com.sunyard.woopay.service.order.feign;

import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.data.entity.OrderLogSettle;
import com.sunyard.woopay.data.po.CollectionPo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.*;

/**
 * @author li.xiang
 * @program: woopay
 * @description: 订单feign服务
 * @date 2021-11-29 10:56:45
 * @Version 1.0
 */
@Component
@FeignClient(value = "woopay-order-biz", contextId = "woopayOrderReconFeign")
public interface WoopayOrderReconFeign {

    @RequestMapping(value = "/ord/recon/actualRecon")
    R<Boolean> actualRecon(@RequestParam("reconDate") String reconDate, @RequestHeader(SecurityConstants.FROM) String from);

    @RequestMapping(value = "/orderlogsettle/findOne")
    R<OrderLogSettle> findOne(@RequestParam("organId") String organId, @RequestParam("billDate") String billDate, @RequestHeader(SecurityConstants.FROM) String from);

    @RequestMapping(value = "/orderlogsettle/calc/inAmt")
    R<CollectionPo> calcInAmt(@RequestParam("organId") String organId, @RequestParam("billDate") String billDate, @RequestHeader(SecurityConstants.FROM) String from);

    @PostMapping(value = "/orderlogsettle/recordSettleLog")
    R<Boolean> recordSettleLog(@RequestBody OrderLogSettle orderLogSettle, @RequestHeader(SecurityConstants.FROM) String from);

    @PostMapping(value = "/orderlogsettle/updateSettleLog")
    R<Boolean> updateSettleLog(OrderLogSettle orderLogSettle, @RequestHeader(SecurityConstants.FROM) String from);
}
