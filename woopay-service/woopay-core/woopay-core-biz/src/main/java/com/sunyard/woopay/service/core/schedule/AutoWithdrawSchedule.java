package com.sunyard.woopay.service.core.schedule;

import com.kuye.chydan.common.core.constant.Page;
import com.kuye.chydan.common.core.dto.v2.SingleResponse;
import com.kuye.chydan.common.core.dto.v2.WoopayUser;
import com.kuye.chydan.service.channel.dto.notify.RechargeOrWithdrawNotifyDto;
import com.kuye.chydan.service.channel.dto.request.RechargeOrWithDrawalQueryDto;
import com.kuye.chydan.service.channel.dto.response.RechargeOrWithDrawalQueryResDto;
import com.kuye.chydan.service.channel.feign.ChydanCpcnServiceFeign;
import com.kuye.chydan.service.core.dto.req.OrganInfoQueryDto;
import com.kuye.chydan.service.order.dto.account.QueryAcctInfoReq;
import com.kuye.chydan.service.order.dto.req.account.AcctInfoMainDto;
import com.kuye.chydan.service.order.dto.req.account.BookQueryReqDto;
import com.kuye.chydan.service.order.dto.req.account.TransElecDto;
import com.kuye.chydan.service.order.dto.resp.account.BookQueryRespDto;
import com.kuye.chydan.service.order.feign.ChydanAcctFeign;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.AcctBookStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.AcctBookTypeEnum;
import com.sunyard.woopay.common.core.dto.NewApiRespDto;
import com.sunyard.woopay.common.core.dto.NewResponseDto;
import com.sunyard.woopay.common.core.util.*;
import com.sunyard.woopay.common.core.util.enums.OrderPayDealError;
import com.sunyard.woopay.common.core.util.enums.SystemError;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.builder.OrderLogFundBuilder;
import com.sunyard.woopay.data.entity.BankAcctBindInfo;
import com.sunyard.woopay.data.entity.CoreOrganInfo;
import com.sunyard.woopay.data.entity.OrderLogFund;
import com.sunyard.woopay.data.po.OrderLogFundPo;
import com.sunyard.woopay.service.core.dto.req.WithdrawReqDto;
import com.sunyard.woopay.service.core.manager.AutoWithdrawManager;
import com.sunyard.woopay.service.core.manager.CoreInnerInvokeManager;
import com.sunyard.woopay.service.core.manager.RecWithdNotifyManager;
import com.sunyard.woopay.service.core.service.BankAcctBindInfoService;
import com.sunyard.woopay.service.core.service.OrderLogFundService;
import com.sunyard.woopay.service.core.service.impl.AsynWithdrawService;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author hwx
 * @description TODO
 * @createTime 2023/06/27 9:09
 */
@Slf4j
@Service
public class AutoWithdrawSchedule {

    @Autowired
    private ChydanAcctFeign chydanAcctFeign;

    @Autowired
    private AutoWithdrawManager autoWithdrawManager;

    /**
     * 自动提现发起
     */
    @XxlJob("createAutoWithdraw")
    public void createAutoWithdraw() {
        log.info("Start auto withdraw!!");
        String param = XxlJobHelper.getJobParam(); // 获取参数
        // 查询开启自动提现的商户
        Page page=new Page<>();
        page.setSize(1000L);
        page.setCurrent(1);
        QueryAcctInfoReq queryAcctInfoReq=new QueryAcctInfoReq();
        queryAcctInfoReq.setAutoWithdraw("OPEN");
        queryAcctInfoReq.setPage(page);
        SingleResponse<List<AcctInfoMainDto>> result2 = chydanAcctFeign.listAccts(queryAcctInfoReq,SecurityConstants.FROM_IN);
        if (CollectionUtils.isEmpty(result2.getData())) {
            log.info("没有开启自动提现的商户，任务结束-------------");
            XxlJobHelper.handleSuccess(); // v2.3.0 设置任务结果
            return;
        }
        log.info("存在开启自动提现的商户,开始自动提现,数量:[{}]", result2.getData().size());
        // 发起预提现，进行资金的划拨冻结
        autoWithdrawManager.initiateWithdraw(result2.getData());
        XxlJobHelper.handleSuccess(); // v2.3.0 设置任务结果
    }

    /**
     * 向中金请求提现
     */
    @XxlJob("applyAutoWithdraw")
    public void applyAutoWithdraw() {
        log.info("向中金请求提现!!");
        String param = XxlJobHelper.getJobParam(); // 获取参数
        // 查询待支付的提现订单
        Rresult rresult=autoWithdrawManager.withdrawRequestPoll();
        log.info("向中金请求提现处理结果:{}",rresult.getMsg());
        XxlJobHelper.handleSuccess(); // v2.3.0 设置任务结果
    }
}

