package com.sunyard.woopay.service.core.schedule;

import cn.hutool.json.JSONUtil;
import com.kuye.chydan.common.core.constant.R;
import com.kuye.chydan.common.core.dto.v2.SingleResponse;
import com.kuye.chydan.service.channel.dto.notify.RechargeOrWithdrawNotifyDto;
import com.kuye.chydan.service.channel.dto.request.RechargeOrWithDrawalQueryDto;
import com.kuye.chydan.service.channel.dto.response.RechargeOrWithDrawalQueryResDto;
import com.kuye.chydan.service.channel.feign.ChydanCpcnServiceFeign;
import com.kuye.chydan.service.order.feign.ChydanAcctFeign;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.AcctTrxScenesEnum;
import com.sunyard.woopay.common.core.util.CollectionUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.data.po.ElecBookPo;
import com.sunyard.woopay.data.po.OrderLogFundPo;
import com.sunyard.woopay.service.core.manager.RecWithdNotifyManager;
import com.sunyard.woopay.service.core.service.OrderLogFundService;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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
    private ChydanCpcnServiceFeign cpcnServiceFeign;

    @Autowired
    private ChydanAcctFeign accountServiceFeign;

    @Autowired
    private RecWithdNotifyManager recWithdNotifyManager;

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
            log.info("第[{}]笔同步查询通道返回结果:[{}]", i + "", JSONUtil.toJsonStr(r.getData()));
            RechargeOrWithdrawNotifyDto rechargeOrWithdrawNotifyDto=new RechargeOrWithdrawNotifyDto();
            rechargeOrWithdrawNotifyDto.setStatus(r.getData().getStatus());
            rechargeOrWithdrawNotifyDto.setResponseCode(r.getData().getResponseCode());
            rechargeOrWithdrawNotifyDto.setResponseMessage(r.getData().getResponseMessage());
            rechargeOrWithdrawNotifyDto.setSourceTxSN(r.getData().getTxSN());
            rechargeOrWithdrawNotifyDto.setResponseTime(r.getData().getResponseTime());
            recWithdNotifyManager.rechargeNotifyResult(rechargeOrWithdrawNotifyDto,orderLogFundPo);

        }
    }

}

