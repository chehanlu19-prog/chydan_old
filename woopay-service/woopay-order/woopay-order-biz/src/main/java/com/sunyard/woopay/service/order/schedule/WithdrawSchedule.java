package com.sunyard.woopay.service.order.schedule;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.AcctTrxScenesEnum;
import com.sunyard.woopay.common.core.exception.BusinessProcessFailException;
import com.sunyard.woopay.common.core.util.CollectionUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.Rresult;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.SystemError;
import com.sunyard.woopay.data.entity.OrderLogFund;
import com.sunyard.woopay.data.po.OrderLogFundPo;
import com.sunyard.woopay.service.account.api.feign.AccountServiceFeign;
import com.sunyard.woopay.service.account.dto.req.AmtTradeAcctReqDto;
import com.sunyard.woopay.service.account.dto.req.BookQueryReqDto;
import com.sunyard.woopay.service.account.dto.req.TransElecDto;
import com.sunyard.woopay.service.account.dto.resp.AmtTradeAcctRespDto;
import com.sunyard.woopay.service.account.dto.resp.BookQueryRespDto;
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
            // 所有来源需校验账户余额---当前流程首次判断余额是否足够(高并发时不可靠, 所以在账户中心还有一次控制)
            R<BookQueryRespDto> resp = accountServiceFeign.findElecBook(new BookQueryReqDto(orderLogFundPo.getBlngSrcId(), orderLogFundPo.getBookType()), SecurityConstants.FROM_IN);
            if (resp.isFail() || resp.getData() == null) {
                log.info("调用账户中心服务查询电子账簿信息异常:",resp.getMsg());
                // 下次继续
                continue;
            }
            BookQueryRespDto bookQueryRespDto = resp.getData();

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
                AmtTradeAcctReqDto amtTradeAcctReqDto = pack(orderLogFundPo, bookQueryRespDto);
                log.info("组装的资金记账参数:[{}]",amtTradeAcctReqDto);
                // 下单成功后先去账户中心扣除提现金额
                log.info("下单成功后先去账户中心扣除提现金额,记账，入参{}",amtTradeAcctReqDto);
                R<AmtTradeAcctRespDto> rr = accountServiceFeign.tradeAcctRecord(amtTradeAcctReqDto, SecurityConstants.FROM_IN);
                if (rr.isFail() || rr.getData() == null || StringUtils.equals("F", rr.getData().getResult())) {
                    throw new BusinessProcessFailException(SystemError.UNKNOWN_ERROR.getCode(), rr.getMsg());
                }
                // 记账成功更新提现状态
                OrderLogFund orderLogFund=new OrderLogFund();
                orderLogFund.setOrderId(orderLogFundPo.getOrderId());
                orderLogFund.setAcctStatus("1");
                orderLogFundService.updateById(orderLogFund);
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
                TransElecDto transElecDto=packBack(orderLogFundPo, bookQueryRespDto);
                log.info("通道处理返回结果明确失败，资金回退(冻结转回余额)，入参{}",transElecDto);
                accountServiceFeign.transElecBook(transElecDto,SecurityConstants.FROM_IN);
            }

        }
    }

    private AmtTradeAcctReqDto pack(OrderLogFundPo orderLogFund, BookQueryRespDto bookQueryRespDto) {
        log.info("调用账户中心服务查询电子账簿信息{}:",bookQueryRespDto);
        AmtTradeAcctReqDto condition = new AmtTradeAcctReqDto();
        condition.setBlngSrcTp(orderLogFund.getBlngSrcTp());
        condition.setBlngSrcId(orderLogFund.getBlngSrcId());
        condition.setGalleryId(bookQueryRespDto.getGalleryId());
        condition.setBookType(orderLogFund.getBookType());
        condition.setTrxScenes(AcctTrxScenesEnum.WITHDRAWAL.getCode());
        condition.setOrderId(orderLogFund.getOrderId());
        condition.setAcctAmt(orderLogFund.getActionAmt().toString());
        return condition;
    }

    /**
     * 组装回退资金入参
     * @param orderLogFundPo
     * @param bookQueryRespDto
     * @return
     */
    private TransElecDto packBack(OrderLogFundPo orderLogFundPo, BookQueryRespDto bookQueryRespDto) {
        TransElecDto condition = new TransElecDto();
        condition.setBlngSrcTp(orderLogFundPo.getBlngSrcTp());
        condition.setBlngSrcId(orderLogFundPo.getBlngSrcId());
        condition.setGalleryId(bookQueryRespDto.getGalleryId());
        condition.setBookType(orderLogFundPo.getBookType());
        condition.setTransType("1");//划转类型 冻结转可用
        condition.setTransAmt(orderLogFundPo.getActionAmt().toString());
        return condition;
    }
}

