package com.sunyard.woopay.service.order.schedule;

import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.data.po.OrderLogFundPo;
import com.sunyard.woopay.service.account.api.feign.AccountServiceFeign;
import com.sunyard.woopay.service.account.builder.AmtTradeAcctReqDtoBuilder;
import com.sunyard.woopay.service.channel.dto.request.RechargeOrWithDrawalQueryDto;
import com.sunyard.woopay.service.channel.dto.response.RechargeOrWithDrawalQueryResDto;
import com.sunyard.woopay.service.channel.feign.CpcnServiceFeign;
import com.sunyard.woopay.service.order.service.OrderLogFundService;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author Nemo
 * @description TODO
 * @createTime 2021/12/19 9:09
 */
@Service
public class RechargeSchedule {

    @Autowired
    private OrderLogFundService orderLogFundService;

    @Autowired
    private CpcnServiceFeign cpcnServiceFeign;

    @Autowired
    private AccountServiceFeign accountServiceFeign;

    /**
     * 充值订单轮询
     */
    @XxlJob("rechargePollHandler")
    public void demoJobHandler() {
        String param = XxlJobHelper.getJobParam(); // 获取参数
        // 查询超过30秒的已下单的充值订单直接改成关闭
        List<OrderLogFundPo> result = orderLogFundService.queryByTypeAndStatusDelay("0", "0", 30);
        // 直接关闭订单
        orderLogFundService.close(result);
        // 查询支付中的充值订单 充值订单与通道流水联表查询 左联
        List<OrderLogFundPo> result2 = orderLogFundService.queryByTypeAndStatusDelay("0", "1", 30);
        // 查询通道获取最终结果
        syncResult(result2);
        XxlJobHelper.handleSuccess(); // v2.3.0 设置任务结果
    }

    // TODO 补充记账轮询

    private void syncResult(List<OrderLogFundPo> result2) {
        for (OrderLogFundPo orderLogFundPo : result2) {
            RechargeOrWithDrawalQueryDto rechargeOrWithDrawalQueryDto = new RechargeOrWithDrawalQueryDto(orderLogFundPo.getGalleryOrderId(), "4641");
            R<RechargeOrWithDrawalQueryResDto> r = cpcnServiceFeign.rechargeOrWithDrawalQuery(rechargeOrWithDrawalQueryDto, SecurityConstants.FROM_IN);
            if (r.isFail()) {
                // 查询失败,下次继续
                continue;
            }
            String status = r.getData().getStatus();
            orderLogFundPo.setRespCode(r.getData().getResponseCode());
            orderLogFundPo.setRespMsg(r.getData().getResponseMessage());
            // 支付中
            if (StringUtils.equals("10", status) || StringUtils.equals("20", status)) {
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
            }
            // 明确失败
            if (StringUtils.equals("40", status)) {
                orderLogFundPo.setOrderStatus("6");
                orderLogFundPo.setTrxStatus("4");
                orderLogFundPo.setUpdatedTime(LocalDateTime.now());
                // 更新充值订单和通道订单为明确失败
                orderLogFundService.updateOrderStatus(orderLogFundPo);
            }
        }
    }

    public void keepAccount(OrderLogFundPo orderLogFundPo) {

        accountServiceFeign.tradeAcctRecord(AmtTradeAcctReqDtoBuilder.instance().acctType("05").acctNo(orderLogFundPo.getAcctNo()).acctType("").build(), SecurityConstants.FROM_IN);
    }
}

