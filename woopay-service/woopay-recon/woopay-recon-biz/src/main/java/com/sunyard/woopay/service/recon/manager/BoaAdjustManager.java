package com.sunyard.woopay.service.recon.manager;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.constant.enums.BoaStatusEnum;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.service.recon.dto.BoaAdjustRequestDto;
import com.sunyard.woopay.service.recon.dto.BoaAdjustResponseDto;
import com.sunyard.woopay.service.recon.entity.BoaEvent;
import com.sunyard.woopay.service.recon.entity.BoaResultDetail;
import com.sunyard.woopay.service.recon.enums.BizException;
import com.sunyard.woopay.service.recon.exception.BoaException;
import com.sunyard.woopay.service.recon.service.BoaDataAdjustAcctService;
import com.sunyard.woopay.service.recon.service.BoaDataAdjustPayService;
import com.sunyard.woopay.service.recon.service.BoaEventService;
import com.sunyard.woopay.service.recon.service.BoaResultDetailService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @Author: daoq.c
 * @DateTime: 2021/5/10 0010 18:51
 * @Description:
 */
@Slf4j
@Component
public class BoaAdjustManager {

    @Autowired
    private BoaResultDetailService boaResultDetailService;

    @Autowired
    private BoaEventService boaEventService;

    @Autowired
    private BoaDataAdjustAcctService boaDataAdjustAcctService;

    @Autowired
    private BoaDataAdjustPayService boaDataAdjustPayService;

    /**
     * 对账结果明细调账（主流程）
     * @param boaAdjustRequestDto
     * @return
     */
    public BoaAdjustResponseDto boaAdjustHandler(BoaAdjustRequestDto boaAdjustRequestDto){

        // 查询对账结果明细
        log.info("开始调账处理，调账请求数据：{}", JSONObject.toJSON(boaAdjustRequestDto));
        BoaResultDetail boaResultDetail = boaResultDetailService.getById(boaAdjustRequestDto.getId());
        log.info("查询校验对账结果明细：{}", JSONObject.toJSON(boaResultDetail));
        verifyResultDeatil(boaResultDetail);

        // 查询对账事件
        BoaEvent boaEvent = boaEventService.findOne(boaResultDetail.getEventId());
        log.info("查询对账事件数据：{}", JSONObject.toJSON(boaEvent));
        if(null == boaEvent){
            throw new BoaException(BizException.ILLEGAL_EVENT);
        }

        log.info("进行调账处理，明细id：{}", boaResultDetail.getId());
        switch (boaEvent.getEventDescription()){
            case "A":
                // 调账处理支付类订单
                handlerPay(boaResultDetail);
                break;
            case "B":
                // 调账处理记账类订单
                handlerAcct(boaResultDetail);
                break;
            default:
                break;
        }

        // TODO 处理成功，更新对账结果明细及汇总



        log.info("完成调账处理，明细 boaResultDetail-id：{}", boaResultDetail.getId());
        return BoaAdjustResponseDto.ok();
    }

    /**
     * 校验对账结果明细
     * @param boaResultDetail
     */
    private void verifyResultDeatil(BoaResultDetail boaResultDetail) {
        if(null == boaResultDetail){
            // 结果明细查询不存在
            throw new BoaException(BizException.BOA_RESULT_DETAIL_ILLEGAL);
        }
        if(StringUtils.equals(boaResultDetail.getIsHandler(), "01")){
            // 已处理
            throw new BoaException(BizException.BOA_ALREADY_ADJUST);
        }
    }

    /**
     * 处理订单（金额不匹配、状态不一致）
     * @param boaResultDetail
     */
    public void handlerPay(BoaResultDetail boaResultDetail) {
        switch (boaResultDetail.getOrderType()) {
            case "01":
                // 处理支付订单交易状态不一
                if(StringUtils.equals(boaResultDetail.getBoaStatus(), BoaStatusEnum.STATUSDIFF.getCode())){
                    boaDataAdjustPayService.handlerPayStatusDiff(boaResultDetail);
                }
                // 处理支付订单资金不符
                if(StringUtils.equals(boaResultDetail.getBoaStatus(), BoaStatusEnum.AMTDIFF.getCode())){
                    boaDataAdjustPayService.handlerPayAmtDiff(boaResultDetail);
                }
                break;

            case "02":
                // 处理退款订单交易状态不一
                if(StringUtils.equals(boaResultDetail.getBoaStatus(), BoaStatusEnum.STATUSDIFF.getCode())){
                    boaDataAdjustPayService.handlerRefundStatusDiff(boaResultDetail);
                }
                // 处理退款订单资金不符
                if(StringUtils.equals(boaResultDetail.getBoaStatus(), BoaStatusEnum.AMTDIFF.getCode())){
                    boaDataAdjustPayService.handlerRefundAmtDiff(boaResultDetail);
                }
                break;

            default:
                break;
        }
    }

    /**
     * 处理虚拟帐（金额不匹配、状态不一致）
     * @param boaResultDetail
     */
    public void handlerAcct(BoaResultDetail boaResultDetail) {
        switch (boaResultDetail.getOrderType()) {
            case "01":
                if(StringUtils.equals(boaResultDetail.getBoaStatus(), BoaStatusEnum.AMTDIFF.getCode())){
                    boaDataAdjustAcctService.handlerPayAmtDiff(boaResultDetail);
                }
                if(StringUtils.equals(boaResultDetail.getBoaStatus(), BoaStatusEnum.STATUSDIFF.getCode())){
                    boaDataAdjustAcctService.handlerPayStatusDiff(boaResultDetail);
                }
                break;

            case "02":
                if(StringUtils.equals(boaResultDetail.getBoaStatus(), BoaStatusEnum.AMTDIFF.getCode())){
                    boaDataAdjustAcctService.handlerRefundAmtDiff(boaResultDetail);
                }
                if(StringUtils.equals(boaResultDetail.getBoaStatus(), BoaStatusEnum.STATUSDIFF.getCode())){
                    boaDataAdjustAcctService.handlerRefundStatusDiff(boaResultDetail);
                }
                break;

            default:
                break;
        }
    }
}