package com.sunyard.woopay.service.account.controller;

import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.account.job.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户进件结果轮询
 *
 * @author daoq.c
 * @date 2021-03-20 19:57:58
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/poll")
@Api(value = "account", tags = "account管理")
public class PollTaskJobController {

    @Autowired
    private VirtualAcctArrivalJob virtualAcctArrivalJob;

    @Autowired
    private WithdrawalQueryJob withdrawalQueryJob;

    @Autowired
    private BalanceAmountUpdateJob balanceAmountUpdateJob;

    @Autowired
    private UserApplyResultQueryJob userApplyResultQueryJob;

    @Autowired
    private VirtualAcctPayQueryJob virtualAcctPayQueryJob;

    @Autowired
    private VirtualAcctRefundQueryJob virtualAcctRefundQueryJob;

    @Autowired
    private VirtualAcctAllocationJob virtualAcctAllocationJob;

    @Autowired
    private VirtualAcctConfirmQueryJob virtualAcctConfirmQueryJob;

    @Autowired
    private VirtualAcctAllocationQueryJob virtualAcctAllocationQueryJob;

    /**
     * 用户进件结果轮询
     * @return
     */
    @ApiOperation(value = "用户进件结果轮询", notes = "用户进件结果轮询")
    @Inner(false)
    @PostMapping("/apply/query")
    public R UserApplyQueryJob(){
        userApplyResultQueryJob.executeQueryUserApplyResult();
        return R.ok("执行成功");
    }

    /**
     * 支付记账结果轮询
     * @return
     */
    @ApiOperation(value = "支付记账结果轮询", notes = "支付记账结果轮询")
    @Inner(false)
    @PostMapping("/acct/payment/query")
    public R virtualAcctPayQueryJob(){
        virtualAcctPayQueryJob.executeQueryAcctPayResult();
        return R.ok("执行成功");
    }

    /**
     * 退款下账结果轮询
     * @return
     */
    @ApiOperation(value = "退款下账结果轮询", notes = "退款下账结果轮询")
    @Inner(false)
    @PostMapping("/acct/refund/query")
    public R virtualAcctRefundQueryJob(){
        virtualAcctRefundQueryJob.executeQueryAcctRefundResult();
        return R.ok("执行成功");
    }

    /**
     * 手续费分账任务（担保支付交易）
     * @return
     */
    @ApiOperation(value = "手续费分账任务", notes = "手续费分账任务")
    @Inner(false)
    @PostMapping("/acct/allocation/guarantee")
    public R executeAllocationGuaranteeJob(){
        virtualAcctAllocationJob.executeAllocationGuaranteeJob();
        return R.ok("执行成功");
    }

    /**
     * 手续费分账任务（及时到账交易）
     * @return
     */
    @ApiOperation(value = "手续费分账任务", notes = "手续费分账任务")
    @Inner(false)
    @PostMapping("/acct/allocation/immediate")
    public R executeAllocationImmediateJob(){
        virtualAcctAllocationJob.executeAllocationImmediateJob();
        return R.ok("执行成功");
    }

    /**
     * 交易分账结果查询
     * @return
     */
    @ApiOperation(value = "交易分账结果查询", notes = "交易分账结果查询")
    @Inner(false)
    @PostMapping("/acct/allocation/query")
    public R QueryAcctAllocationResult(){
        virtualAcctAllocationQueryJob.executeQueryAcctAllocationResult();
        return R.ok("执行成功");
    }

    /**
     * 提现结果查询任务
     * @return
     */
    @ApiOperation(value = "提现结果查询任务", notes = "提现结果查询任务")
    @Inner(false)
    @PostMapping("/acct/withdrawal/query")
    public R withdrawalQueryJob(){
        withdrawalQueryJob.executeWithdrawalQueryJob();
        return R.ok("执行成功");
    }

    /**
     * 资金到账定时划转任务（担保下单）
     * @return
     */
    @ApiOperation(value = "资金到账定时划转任务（担保下单）", notes = "资金到账定时划转任务（担保下单）")
    @Inner(false)
    @PostMapping("/acct/arrival/guarantee")
    public R executeGuaranteeArrivalJob(){
        virtualAcctArrivalJob.executeGuaranteeArrivalJob();
        return R.ok("执行成功");
    }

    /**
     * 资金到账定时划转任务（及时到账）
     * @return
     */
    @ApiOperation(value = "资金到账定时划转任务（及时到账）", notes = "资金到账定时划转任务（及时到账）")
    @Inner(false)
    @PostMapping("/acct/arrival/deposits")
    public R executeDepositsArrivalJob(){
        virtualAcctArrivalJob.executeDepositsArrivalJob();
        return R.ok("执行成功");
    }

    /**
     * 轮询担保确认结果
     * @return
     */
    @ApiOperation(value = "轮询担保确认结果", notes = "轮询担保确认结果")
    @Inner(false)
    @PostMapping("/acct/guarantee/confirmQuery")
    public R executeVirtualAcctConfirmQueryJob(){
        virtualAcctConfirmQueryJob.executeVirtualAcctConfirmQueryJob();
        return R.ok("执行成功");
    }

    /**
     * 电子账簿余额定时刷新
     * @return
     */
    @ApiOperation(value = "电子账簿余额定时刷新", notes = "电子账簿余额定时刷新")
    @Inner(false)
    @PostMapping("/acct/balance/query")
    public R executeBalanceAmountUpdateJob(){
        balanceAmountUpdateJob.executeBalanceAmountUpdateJob();
        return R.ok("执行成功");
    }
}
