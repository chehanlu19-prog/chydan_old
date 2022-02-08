package com.sunyard.woopay.service.account.manager;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.service.account.dto.req.AmtTradeAcctBatchReqDto;
import com.sunyard.woopay.service.account.dto.req.AmtTradeAcctReqDto;
import com.sunyard.woopay.service.account.dto.resp.AmtTradeAcctBatchRespDto;
import com.sunyard.woopay.service.account.dto.resp.AmtTradeAcctRespDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author daoq.c
 * @description 批量记账交易
 * @createTime 2021/11/24 10:10
 */
@Slf4j
@Service
public class TradeRecodBatchManager {

    @Autowired
    @Qualifier("snowflakeSequence")
    private Sequence sequence;

    @Autowired
    private TradeRecodManager tradeRecodManager;

    /**
     * 批量记账
     * @param reqDto
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    public R<AmtTradeAcctBatchRespDto> recordAcctHandler(AmtTradeAcctBatchReqDto reqDto){
        log.info("接收批量记账请求：{}", JSONUtil.toJsonStr(reqDto));
        // 参数校验
        reqDto.validateParam();
        // 遍历执行记账
        List<AmtTradeAcctBatchReqDto.TradeInfo> tradeInfoList = reqDto.getTradeInfos();
        for (AmtTradeAcctBatchReqDto.TradeInfo tradeInfo : tradeInfoList) {
            AmtTradeAcctReqDto amtTradeAcctReqDto = new AmtTradeAcctReqDto();
            BeanUtils.copyProperties(tradeInfo, amtTradeAcctReqDto);
            R<AmtTradeAcctRespDto> result = tradeRecodManager.recordAcctHandler(amtTradeAcctReqDto);
            if(result.isFail()){
                log.error("批量记账失败，【{}】订单记账失败，原因：{}", tradeInfo.getOrderId(), result.getMsg());
                throw new RuntimeException("批量记账失败，【"+tradeInfo.getOrderId()+"】订单记账失败，原因：{}" + result.getMsg());
            }
        }
        return R.ok(new AmtTradeAcctBatchRespDto("S", "批量记账执行成功"));
    }

    /**
     * 单笔记账
     * @param reqDto
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    public R<AmtTradeAcctBatchRespDto> singleRecordAcctHandler(AmtTradeAcctReqDto reqDto){
        log.info("接收单笔记账请求：{}", JSONUtil.toJsonStr(reqDto));
        // 参数校验
        reqDto.validateParam();
        // 执行单笔记账
        R<AmtTradeAcctRespDto> result = tradeRecodManager.recordAcctHandler(reqDto);
        if(result.isFail()){
            log.error("记账失败，【{}】订单记账失败，原因：{}", reqDto.getOrderId(), result.getMsg());
            throw new RuntimeException("记账失败，【"+reqDto.getOrderId()+"】订单记账失败，原因：{}" + result.getMsg());
        }
        return R.ok(new AmtTradeAcctBatchRespDto("S", "记账执行成功"));
    }
}
