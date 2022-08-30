package com.sunyard.woopay.service.core.schedule;

import com.kuye.chydan.common.core.constant.R;
import com.kuye.chydan.service.channel.dto.notify.RechargeOrWithdrawNotifyDto;
import com.kuye.chydan.service.channel.dto.request.RechargeOrWithDrawalQueryDto;
import com.kuye.chydan.service.channel.dto.response.RechargeOrWithDrawalQueryResDto;
import com.kuye.chydan.service.channel.feign.ChydanCpcnServiceFeign;
import com.kuye.chydan.service.order.dto.req.account.AmtTradeAcctReqDto;
import com.kuye.chydan.service.order.dto.req.account.TransElecDto;
import com.kuye.chydan.service.order.dto.resp.account.BookQueryRespDto;
import com.kuye.chydan.service.order.feign.ChydanAcctFeign;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.AcctTrxScenesEnum;
import com.sunyard.woopay.common.core.util.CollectionUtils;
import com.sunyard.woopay.data.po.OrderLogFundPo;
import com.sunyard.woopay.service.core.manager.RecWithdNotifyManager;
import com.sunyard.woopay.service.core.service.OrderLogFundService;

import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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
    private ChydanCpcnServiceFeign cpcnServiceFeign;



    @Autowired
    private RecWithdNotifyManager recWithdNotifyManager;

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
            // 所有来源需校验账户余额---当前流程首次判断余额是否足够(高并发时不可靠, 所以在账户中心还有一次控制)
//            R<BookQueryRespDto> resp = accountServiceFeign.findElecBook(new BookQueryReqDto(orderLogFundPo.getBlngSrcId(), orderLogFundPo.getBookType()), SecurityConstants.FROM_IN);
//            if (resp.isFail() || resp.getData() == null) {
//                log.info("调用账户中心服务查询电子账簿信息异常:",resp.getMsg());
//                // 下次继续
//                continue;
//            }
//            BookQueryRespDto bookQueryRespDto = resp.getData();

            log.info("第[{}]笔同步查询开始", i + "");
            RechargeOrWithDrawalQueryDto rechargeOrWithDrawalQueryDto = new RechargeOrWithDrawalQueryDto(orderLogFundPo.getGalleryOrderId(), "4643");
            R<RechargeOrWithDrawalQueryResDto> r = cpcnServiceFeign.rechargeOrWithDrawalQuery(rechargeOrWithDrawalQueryDto, SecurityConstants.FROM_IN);
            if (r.isFail()) {
                // 查询失败,下次继续
                continue;
            }

            RechargeOrWithdrawNotifyDto rechargeOrWithdrawNotifyDto=new RechargeOrWithdrawNotifyDto();
            rechargeOrWithdrawNotifyDto.setStatus(r.getData().getStatus());
            rechargeOrWithdrawNotifyDto.setResponseCode(r.getData().getResponseCode());
            rechargeOrWithdrawNotifyDto.setResponseMessage(r.getData().getResponseMessage());
            rechargeOrWithdrawNotifyDto.setSourceTxSN(r.getData().getTxSN());
			rechargeOrWithdrawNotifyDto.setResponseTime(r.getData().getResponseTime());
			recWithdNotifyManager.withdNotifyResult(rechargeOrWithdrawNotifyDto,orderLogFundPo);


        }
    }

}

