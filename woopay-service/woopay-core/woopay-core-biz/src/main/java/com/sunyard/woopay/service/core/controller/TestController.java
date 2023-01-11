package com.sunyard.woopay.service.core.controller;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.kuye.chydan.service.channel.dto.notify.RechargeOrWithdrawNotifyDto;
import com.sunyard.woopay.common.core.dto.MessageDto;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.data.po.OrderLogFundPo;
import com.sunyard.woopay.service.core.manager.RecWithdNotifyManager;
import com.sunyard.woopay.service.core.service.OrderLogFundService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author ：hwx
 * @date ：Created in 2022/12/6 14:33
 * @description：测试接口
 * @modified By：
 * @version:
 */

@RestController
@RequestMapping("/result/")
@Slf4j
public class TestController {

    @Autowired
    private RecWithdNotifyManager recWithdNotifyManager;

    @Autowired
    private OrderLogFundService orderLogFundService;

    @Inner(value = false)
    @PostMapping(value = "pay/withdrecharge")
    public void payResultHandlerTest(@RequestBody MessageDto messageDto) {
        log.info("充值提现结果处理入参:{}", JSON.toJSON(messageDto));
        try {
            RechargeOrWithdrawNotifyDto rechargeOrWithdrawNotifyDto =JSONUtil.toBean(messageDto.getMessageData(),RechargeOrWithdrawNotifyDto.class);
            OrderLogFundPo orderLogFundPo=orderLogFundService.queryByTradeNo(rechargeOrWithdrawNotifyDto.getSourceTxSN());
            if(orderLogFundPo==null){
                log.error("不存在的提现流水，tradeNo:{},SourceTxSN:{}",rechargeOrWithdrawNotifyDto.getSourceTxSN(),rechargeOrWithdrawNotifyDto.getSourceTxSN());
                return;
            }
            if ("4641".equals(rechargeOrWithdrawNotifyDto.getSourceTxCode())) {
                log.info("4641-充值结果通知");
                recWithdNotifyManager.rechargeNotifyResult(rechargeOrWithdrawNotifyDto, orderLogFundPo);
            } else if ("4643".equals(rechargeOrWithdrawNotifyDto.getSourceTxCode())) {
                log.info("4643-提现结果通知");
                recWithdNotifyManager.withdNotifyResult(rechargeOrWithdrawNotifyDto, orderLogFundPo);
            }
            //调支付结果处理服务

        } catch (Exception e) {
            log.error("充值提现结果处理:", e);
        }
    }
}
