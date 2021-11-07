package com.sunyard.woopay.service.account.job;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.constant.enums.AcctTypeEnum;
import com.sunyard.woopay.common.core.constant.enums.AllocationFlagEnum;
import com.sunyard.woopay.common.core.constant.enums.ArrivalFlagEnum;
import com.sunyard.woopay.common.core.constant.enums.ConfirmFlagEnum;
import com.sunyard.woopay.common.core.dto.MessageDto;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.service.account.entity.VAcctConsumeLog;
import com.sunyard.woopay.service.account.entity.VAcctRechargeLog;
import com.sunyard.woopay.service.account.rabbitmq.RabbitService;
import com.sunyard.woopay.service.account.rabbitmq.config.AllocationRabbitConfig;
import com.sunyard.woopay.service.account.service.VAcctConsumeLogService;
import com.sunyard.woopay.service.account.service.VAcctRechargeLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * @Author: daoq.c
 * @DateTime: 2021/4/13 0013 15:16
 * @Description: 分账补偿
 */
@Slf4j
@Service
public class VirtualAcctAllocationJob {

    @Autowired
    private RabbitService rabbitService;

    @Autowired
    private AllocationRabbitConfig allocationRabbitConfig;

    @Autowired
    private VAcctConsumeLogService vAcctConsumeLogService;

    @Autowired
    private VAcctRechargeLogService vAcctRechargeLogService;

    /**
     * 分账处理（担保支付交易）
     */
    public void executeAllocationGuaranteeJob(){

        List<VAcctConsumeLog> vAcctConsumeLogs = vAcctConsumeLogService.findNotAllocationAll(ArrivalFlagEnum.YES.getCode(), ConfirmFlagEnum.YES.getCode());
        log.info("等待分账处理数据 size：{} <<<<<<<<<<<<<<", vAcctConsumeLogs.size());
        for (VAcctConsumeLog vAcctConsumeLog : vAcctConsumeLogs){
            try {
                // 存放队列（延迟处理）
                MessageDto messageDto = buildMessage(vAcctConsumeLog.getAcctConsumeId(), AcctTypeEnum.GUARANTEE.getCode());
                rabbitService.sendMsgDelay(
                        allocationRabbitConfig.getAllocationExchangeName(),
                        allocationRabbitConfig.getAllocationRouteKey(), messageDto, 0);
                // 分账处理中
                vAcctConsumeLog.setAllocationFlag(AllocationFlagEnum.EXECUTE.getCode());
                vAcctConsumeLogService.updateById(vAcctConsumeLog);
            } catch (Exception e){
                log.error("分账补偿任务，存放队列失败，data：{}", JSONObject.toJSON(vAcctConsumeLog), e);
            }
        }
    }


    /**
     * 分账处理（及时到账交易）
     */
    public void executeAllocationImmediateJob(){
        List<VAcctRechargeLog> vAcctRechargeLogs = vAcctRechargeLogService.findNotAllocationAll(ArrivalFlagEnum.YES.getCode());
        log.info("等待分账处理数据 size：{} <<<<<<<<<<<<<<", vAcctRechargeLogs.size());
        for (VAcctRechargeLog vAcctRechargeLog : vAcctRechargeLogs){
            try {
                // 存放队列（延迟处理）
                MessageDto messageDto = buildMessage(vAcctRechargeLog.getAcctRechargeId(), AcctTypeEnum.IMMEDIATE.getCode());
                rabbitService.sendMsgDelay(
                        allocationRabbitConfig.getAllocationExchangeName(),
                        allocationRabbitConfig.getAllocationRouteKey(), messageDto, 0);
                // 分账处理中
                vAcctRechargeLog.setAllocationFlag(AllocationFlagEnum.EXECUTE.getCode());
                vAcctRechargeLogService.updateById(vAcctRechargeLog);
            } catch (Exception e){
                log.error("分账补偿任务，存放队列失败，data：{}", JSONObject.toJSON(vAcctRechargeLog), e);
            }
        }
    }

    /**
     * 组装消息
     * @param orderId
     * @param orderType
     * @return
     */
    private MessageDto buildMessage(String orderId, String orderType) {
        MessageDto messageDto = new MessageDto();
        messageDto.setMessageId(String.valueOf(UUID.randomUUID()));
        // 进件数据
        Map<String, Object> data = new HashMap<>();
        data.put("orderId", orderId);
        data.put("orderType", orderType);
        messageDto.setMessageData(JSONObject.toJSONString(data));
        messageDto.setNotifyCount(0);
        messageDto.setCreateTime(DateUtils.getDateTime());
        return messageDto;
    }
}
