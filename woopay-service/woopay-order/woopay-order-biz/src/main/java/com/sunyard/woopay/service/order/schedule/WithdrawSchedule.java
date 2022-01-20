package com.sunyard.woopay.service.order.schedule;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.util.CollectionUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.data.po.OrderLogFundPo;
import com.sunyard.woopay.service.account.api.feign.AccountServiceFeign;
import com.sunyard.woopay.service.channel.dto.request.RechargeOrWithDrawalQueryDto;
import com.sunyard.woopay.service.channel.dto.response.RechargeOrWithDrawalQueryResDto;
import com.sunyard.woopay.service.channel.feign.CpcnServiceFeign;
import com.sunyard.woopay.service.order.service.OrderLogFundService;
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
public class WithdrawSchedule {

    @Autowired
    private OrderLogFundService orderLogFundService;

    @Autowired
    private CpcnServiceFeign cpcnServiceFeign;

    @Autowired
    private AccountServiceFeign accountServiceFeign;

    /**
     * 提现订单轮询
     */
    @XxlJob("withdrawPollHandler")
    public void rechargePollHandler() {
        log.info("Start withdraw order polling!!");
        String param = XxlJobHelper.getJobParam(); // 获取参数
        // 查询提现中的订单
        List<OrderLogFundPo> result2 = orderLogFundService.queryByTypeAndStatus("1", "1");
        if (CollectionUtils.isEmpty(result2)) {
            XxlJobHelper.handleSuccess(); // v2.3.0 设置任务结果
            return;
        }
        log.info("存在支付中的提现订单,开始同步,数量:[{}]", result2.size());
        // 查询通道获取最终结果
        syncResult(result2);
        XxlJobHelper.handleSuccess(); // v2.3.0 设置任务结果
    }

    private void syncResult(List<OrderLogFundPo> result) {
        int i = 0;
        for (OrderLogFundPo orderLogFundPo : result) {
            i++;
            log.info("第[{}]笔同步查询开始", i + "");
            RechargeOrWithDrawalQueryDto rechargeOrWithDrawalQueryDto = new RechargeOrWithDrawalQueryDto(orderLogFundPo.getGalleryOrderId(), "4643");
            R<RechargeOrWithDrawalQueryResDto> r = cpcnServiceFeign.rechargeOrWithDrawalQuery(rechargeOrWithDrawalQueryDto, SecurityConstants.FROM_IN);
            if (r.isFail()) {
                // 查询失败,下次继续
                continue;
            }
            String status = r.getData().getStatus();
            orderLogFundPo.setRespCode(r.getData().getResponseCode());
            orderLogFundPo.setRespMsg(r.getData().getResponseMessage());
            log.info("第[{}]笔同步查询通道返回结果:[{}]", i + "", JSONUtil.toJsonStr(r.getData()));
            //  处理中
            if (StringUtils.equals("20", status)) {
                log.info("第[{}]笔同步判定结果为处理中,下次继续", i + "");
                continue;
            }

            // 明确成功
            if (StringUtils.equals("30", status)) {
                orderLogFundPo.setOrderStatus("4");
                orderLogFundPo.setOrderStatusDesc("处理完成");
                orderLogFundPo.setTrxStatus("3");
                orderLogFundPo.setUpdatedTime(LocalDateTime.now());
                // 更新充值订单和通道订单为明确成功, 未记账
                orderLogFundService.updateOrderStatus(orderLogFundPo);
                log.info("第[{}]笔同步判定结果为明确成功", i + "");
            }
            // 明确失败
            if (StringUtils.equals("40", status)) {
                orderLogFundPo.setOrderStatus("6");
                orderLogFundPo.setTrxStatus("4");
                orderLogFundPo.setUpdatedTime(LocalDateTime.now());
                // 更新提现订单和通道订单为明确失败
                orderLogFundService.updateOrderStatus(orderLogFundPo);
                // 回退账户提现金额
                log.info("第[{}]笔同步判定结果为明确失败", i + "");

            }

        }
    }
}

