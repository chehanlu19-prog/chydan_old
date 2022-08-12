package com.sunyard.woopay.service.order.schedule;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.AcctTrxScenesEnum;
import com.sunyard.woopay.common.core.util.CollectionUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.data.po.ElecBookPo;
import com.sunyard.woopay.data.po.OrderLogFundPo;
import com.sunyard.woopay.service.channel.dto.request.RechargeOrWithDrawalQueryDto;
import com.sunyard.woopay.service.channel.dto.response.RechargeOrWithDrawalQueryResDto;
import com.sunyard.woopay.service.channel.feign.CpcnServiceFeign;
import com.sunyard.woopay.service.order.account.mananger.OpenElecBookManager;
import com.sunyard.woopay.service.order.account.mananger.TradeRecodExecute;
import com.sunyard.woopay.service.order.builder.AmtTradeAcctReqDtoBuilder;
import com.sunyard.woopay.service.order.dto.acct.AmtTradeAcctRespDto;
import com.sunyard.woopay.service.order.service.OrderLogFundService;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @author Nemo
 * @description TODO
 * @createTime 2021/12/19 9:09
 */
@Slf4j
@Service
public class RechargeSchedule {

    @Autowired
    private OrderLogFundService orderLogFundService;

    @Autowired
    private CpcnServiceFeign cpcnServiceFeign;

//    @Autowired
//    private AccountServiceFeign accountServiceFeign;

    @Autowired
    private OpenElecBookManager openElecBookManager;

    @Autowired
    private TradeRecodExecute tradeRecodExecute;

    /**
     * 充值订单轮询
     */
    @XxlJob("rechargePollHandler")
    public void rechargePollHandler() {
        log.info("Start recharge order polling!!");
        String param = XxlJobHelper.getJobParam(); // 获取参数
        // 查询超过30秒的已下单的充值订单直接改成关闭
        List<OrderLogFundPo> result = orderLogFundService.queryByTypeAndStatusDelay("0", "0", 30);
        // 直接关闭订单
        orderLogFundService.close(result);
        // 查询支付中的充值订单 充值订单与通道流水联表查询 左联
        List<OrderLogFundPo> result2 = orderLogFundService.queryByTypeAndStatusDelay("0", "1", 30);
        if (CollectionUtils.isEmpty(result2)) {
            XxlJobHelper.handleSuccess(); // v2.3.0 设置任务结果
            return;
        }
        log.info("存在支付中的充值订单,开始同步,数量:[{}]", result2.size());
        // 查询通道获取最终结果
        syncResult(result2);
        XxlJobHelper.handleSuccess(); // v2.3.0 设置任务结果
    }

    @XxlJob("rechargePollAcctHandler")
    public void rechargePollAcctHandler() {
        String param = XxlJobHelper.getJobParam(); // 获取参数
        XxlJobHelper.handleSuccess(); // v2.3.0 设置任务结果
    }

    private void syncResult(List<OrderLogFundPo> result2) {
        int i = 0;
        for (OrderLogFundPo orderLogFundPo : result2) {
            i++;
            log.info("第[{}]笔同步查询开始", i + "");
            RechargeOrWithDrawalQueryDto rechargeOrWithDrawalQueryDto = new RechargeOrWithDrawalQueryDto(orderLogFundPo.getGalleryOrderId(), "4641");
            R<RechargeOrWithDrawalQueryResDto> r = cpcnServiceFeign.rechargeOrWithDrawalQuery(rechargeOrWithDrawalQueryDto, SecurityConstants.FROM_IN);
            if (r.isFail()) {
                // 查询失败,下次继续
                continue;
            }
            String status = r.getData().getStatus();
            orderLogFundPo.setRespCode(r.getData().getResponseCode());
            orderLogFundPo.setRespMsg(r.getData().getResponseMessage());
            log.info("第[{}]笔同步查询通道返回结果:[{}]", i + "", JSONUtil.toJsonStr(r.getData()));
            // 支付中
            if (StringUtils.equals("10", status) || StringUtils.equals("20", status)) {
                Duration duration = Duration.between(orderLogFundPo.getCreatedTime(), LocalDateTime.now());
                if (duration.toHours() > 24) {
                    // 直接关闭订单
                    orderLogFundService.close(orderLogFundPo, "6", "已失败");
                }
                log.info("第[{}]笔同步判定结果为支付中,下次继续", i + "");
                continue;
            }

            // 明确成功
            if (StringUtils.equals("30", status)) {
                orderLogFundPo.setOrderStatus("2");
                orderLogFundPo.setTrxStatus("3");
                orderLogFundPo.setUpdatedTime(LocalDateTime.now());
                // 更新充值订单和通道订单为明确成功, 未记账
                orderLogFundService.updateOrderStatus(orderLogFundPo);
                // 执行记账
                keepAccount(orderLogFundPo);
                log.info("第[{}]笔同步判定结果为明确成功", i + "");
            }
            // 明确失败
            if (StringUtils.equals("40", status)) {
                orderLogFundPo.setOrderStatus("6");
                orderLogFundPo.setTrxStatus("4");
                orderLogFundPo.setUpdatedTime(LocalDateTime.now());
                // 更新充值订单和通道订单为明确失败
                orderLogFundService.updateOrderStatus(orderLogFundPo);
                log.info("第[{}]笔同步判定结果为明确失败", i + "");
            }

        }
    }

    public void keepAccount(OrderLogFundPo orderLogFundPo) {
        // 查询电子账簿信息
//        R<ElecBookPo> r = accountServiceFeign.findOne(orderLogFundPo.getAcctNo(), orderLogFundPo.getBookType(), SecurityConstants.FROM_IN);
//        if (r.isFail()) {
//            log.warn("记账前查询电子账簿失败, 账户号:[{}], 账簿类型:[{}]", orderLogFundPo.getAcctNo(), orderLogFundPo.getBookType());
//            return;
//        }
        ElecBookPo elecBookPo = openElecBookManager.queryElecBook(orderLogFundPo.getAcctNo(),orderLogFundPo.getBookType());
        if(elecBookPo==null){
            log.warn("记账前查询电子账簿失败, 账户号:[{}], 账簿类型:[{}]", orderLogFundPo.getAcctNo(), orderLogFundPo.getBookType());
            return;
        }
        // 更新充值流水为记账处理中
        orderLogFundPo.setOrderStatus("3");
        orderLogFundPo.setUpdatedTime(LocalDateTime.now());
        orderLogFundService.updateById(orderLogFundPo);
        // 记账
//        R<AmtTradeAcctRespDto> r2 = accountServiceFeign.tradeAcctRecord(AmtTradeAcctReqDtoBuilder.instance()
//                .blngSrcTp(orderLogFundPo.getBlngSrcTp())
//                .blngSrcId(orderLogFundPo.getBlngSrcId())
//                .galleryId(r.getData().getGalleryId())
//                .bookType(orderLogFundPo.getBookType())
//                .trxScenes(AcctTrxScenesEnum.RECHARGE.getCode())
//                .orderId(orderLogFundPo.getOrderId())
//                .acctAmt(orderLogFundPo.getActionAmt().toString())
//                .build(), SecurityConstants.FROM_IN);
        R<AmtTradeAcctRespDto> result = tradeRecodExecute.executeRecord(AmtTradeAcctReqDtoBuilder.instance()
                .blngSrcTp(orderLogFundPo.getBlngSrcTp())
                .blngSrcId(orderLogFundPo.getBlngSrcId())
                .galleryId(elecBookPo.getGalleryId())
                .bookType(orderLogFundPo.getBookType())
                .trxScenes(AcctTrxScenesEnum.RECHARGE.getCode())
                .orderId(orderLogFundPo.getOrderId())
                .acctAmt(orderLogFundPo.getActionAmt().toString())
                .build());
        if (result.isFail() || StringUtils.equals("F", result.getData().getResult())) {
            log.warn("充值记账失败, 账户号:[{}], 账簿类型:[{}], 订单流水号:[{}]", orderLogFundPo.getAcctNo(), orderLogFundPo.getBookType(), orderLogFundPo.getOrderId());
            return;
        }
        // 记账成功, 更新充值流水
        orderLogFundPo.setOrderStatus("4");
        orderLogFundPo.setAcctStatus("1");
        orderLogFundPo.setUpdatedTime(LocalDateTime.now());
        orderLogFundService.updateById(orderLogFundPo);

    }
}

