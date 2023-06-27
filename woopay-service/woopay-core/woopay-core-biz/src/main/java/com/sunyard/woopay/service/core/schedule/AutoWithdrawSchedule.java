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
    private CoreInnerInvokeManager coreInnerInvokeManager;

    @Autowired
    private ChydanAcctFeign chydanAcctFeign;

    @Autowired
    private BankAcctBindInfoService bankAcctBindInfoService;

    @Autowired
    @Qualifier("snowflakeSequence")
    private Sequence sequence;

    @Autowired
    private OrderLogFundService orderLogFundService;

    @Autowired
    private AsynWithdrawService asynWithdrawService;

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
        initiateWithdraw(result2.getData());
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
        List<OrderLogFund> list = orderLogFundService.listByTypeAndStatus("1", "0","自动提现");
        if (CollectionUtils.isEmpty(list)) {
            log.info("无已下单的自动提现订单,任务结束----------------");
            XxlJobHelper.handleSuccess(); // v2.3.0 设置任务结果
            return;
        }
        log.info("有已下单的自动提现订单,开始向中金发起提现,数量:[{}]", list.size());
        // 向中金发起提现
        int i=0;
        for (OrderLogFund orderLogFund : list) {
            i++;
            log.info("订单号{}准备向中金发起自提现",orderLogFund.getOrderId());
            //TODO 查询账簿
            SingleResponse<BookQueryRespDto> resp = chydanAcctFeign.queryAcctBookById(new BookQueryReqDto(orderLogFund.getBlngSrcId(),orderLogFund.getBlngSrcTp(), orderLogFund.getBookType()), SecurityConstants.FROM_IN);
            if (!resp.isSuccess() || resp.getData() == null) {
                log.info("调用账户中心服务查询余额账簿信息异常:",resp.getErrMessage());
                continue;
            }
            BookQueryRespDto bookQueryRespDto = resp.getData();
            log.info("调用账户中心服务查询电子账簿信息{}:",bookQueryRespDto);
            asynWithdrawService.execute(orderLogFund, bookQueryRespDto);

        }
        XxlJobHelper.handleSuccess(); // v2.3.0 设置任务结果
    }

    private void initiateWithdraw(List<AcctInfoMainDto> result) {
        int i = 0;
        for (AcctInfoMainDto acctInfoMainDto : result) {
            i++;
            log.info("机构号{}开始准备自动提现",acctInfoMainDto.getUserId());
            Map<String, Object> data=new HashMap<>();
            Rresult rresult=bizValidate(data,acctInfoMainDto);
            if(rresult.isFail()){
                log.info("机构号{}自动提现校验异常！,异常信息{}",acctInfoMainDto.getUserId(),rresult.getMsg());
                continue;
            }
            //发送提现订单
            Rresult withdrawResult=makeWithdraw(acctInfoMainDto,data);
            if(rresult.isFail()){
                log.info("机构号{}发起自动预提现异常！,异常信息{}",acctInfoMainDto.getUserId(),rresult.getMsg());
                continue;
            }
        }
    }

    public Rresult bizValidate(Map<String, Object> data, AcctInfoMainDto acctInfoMainDto) {
        // 根据信息来源做校验
        R<CoreOrganInfo> organInfo= coreInnerInvokeManager.queryOrgInfoByCondition(OrganInfoQueryDto.build(acctInfoMainDto.getUserType(), acctInfoMainDto.getUserId()));
        if (organInfo.isFail() || organInfo.getData() == null) {
            log.info("调用核心服务查询机构信息异常:",organInfo.getMsg());
            return Rresult.failed(SystemError.UNKNOWN_ERROR.getCode(), organInfo.getMsg());
        }
        log.info("调用核心服务查询机构信息:{}",organInfo.getData());
        data.put("organInfo", organInfo.getData());
        BankAcctBindInfo bankAcctBindInfo = bankAcctBindInfoService.getById(acctInfoMainDto.getAutoBankCard());
        if (bankAcctBindInfo == null) {
            log.info("调用账户中心服务查询绑定银行卡信息异常");
            return Rresult.failed(SystemError.UNKNOWN_ERROR.getCode(),"查询绑定银行卡信息异常");
        }
        log.info("调用账户中心服务查询绑定银行卡信息:{}",bankAcctBindInfo);
        data.put("bankAcctBind", bankAcctBindInfo);
        //TODO 查询余额账簿
        SingleResponse<BookQueryRespDto> resp = chydanAcctFeign.queryAcctBookById(new BookQueryReqDto(acctInfoMainDto.getUserId(),acctInfoMainDto.getUserType(), "BOOK_BALANCE"), SecurityConstants.FROM_IN);
        if (!resp.isSuccess() || resp.getData() == null) {
            log.info("调用账户中心服务查询余额账簿信息异常:",resp.getErrMessage());
            return Rresult.failed(SystemError.UNKNOWN_ERROR.getCode(), resp.getErrMessage());
        }
        BookQueryRespDto bookQueryRespDto = resp.getData();
        log.info("调用账户中心服务查询电子账簿信息{}:",bookQueryRespDto);
        if (!StringUtils.equals(AcctBookStatusEnum.NORMAL.getType(), bookQueryRespDto.getStatus())) {
            log.info("账户状态异常");
            return Rresult.failed("ACCT_BOOK_STATUS_NOT_NORMAL", "账户状态异常");
        }
        // 账簿余额
        BigDecimal usableAmt = bookQueryRespDto.getUsableAmt();
        // 发起提现金额
//        BigDecimal actionAmt = new BigDecimal(reqContentDto.getAmount());
        if (usableAmt.compareTo(BigDecimal.ZERO) < 1) {
            log.info("账簿bookNo[{}]可用余额[{}]不足",bookQueryRespDto.getBookNo(),bookQueryRespDto.getUsableAmt());
            return Rresult.failed("USABLE_AMT_NOT_ENOUGH", "可提现金额不足");
        }
        if(organInfo.getData().getUserType().equals("M")){
            // 不可提现余额
            BigDecimal nonWithAmt= bookQueryRespDto.getNonWithdrawAmt();
            //TODO 新增不可提现余额的判断
//            if(nonWithAmt.compareTo(usableAmt)==1){
//                //账簿余额小于不可提现余额
//                return Rresult.failed("USABLE_AMT_NOT_ENOUGH", "可提现金额不足");
//            }
            if(usableAmt.compareTo(nonWithAmt)<1){
                //账簿余额大于不可提现余额
                bookQueryRespDto.setUsableAmt(usableAmt.subtract(nonWithAmt));
            }else {
                log.info("账簿bookNo[{}]可提现金额小于不可提现余额，提现失败！",bookQueryRespDto.getBookNo(),bookQueryRespDto.getUsableAmt());
                return Rresult.failed("USABLE_AMT_NOT_ENOUGH", "可提现金额不足");
            }
        }
        data.put("bookInfo", bookQueryRespDto);
        return Rresult.ok();
    }

    public Rresult makeWithdraw( AcctInfoMainDto acctInfoMainDto, Map<String, Object> context) {
        // 参数校验时查询的账簿信息
        BookQueryRespDto bookQueryRespDto = (BookQueryRespDto) context.get("bookInfo");
        CoreOrganInfo coreOrganInfo = (CoreOrganInfo) context.get("organInfo");
        BankAcctBindInfo bankAcctBindInfo = (BankAcctBindInfo) context.get("bankAcctBind");
        // 组装提现订单
        OrderLogFund orderLogFund = pack(bookQueryRespDto, coreOrganInfo, bankAcctBindInfo);
        log.info("组装的提现订单参数:[{}]",orderLogFund);
        R<Boolean> r = orderLogFundService.saveFundLog(orderLogFund);
        if (r.isFail() || !r.getData()) {
            log.info("订单服务下单-(提现)失败:{}", r.getMsg());
            return Rresult.failed(SystemError.UNKNOWN_ERROR.getCode(), r.getMsg());
        }
        //TODO 修改为 先从账簿内做资金划转，可用转冻结
        //账簿内做资金划转，可用转冻结
        TransElecDto transElecDto=packTrans(orderLogFund,bookQueryRespDto);
        SingleResponse rr=chydanAcctFeign.transAcctBooK(transElecDto, SecurityConstants.FROM_IN);
        if (!rr.isSuccess()) {
            log.info("调账户中心可用余额转冻结-失败");
            return Rresult.failed("ABLE_TO_FREE_FAILD", "调账户中心可用余额转冻结失败,"+rr.getErrMessage());
        }
//        asynWithdrawService.execute(orderLogFund, bookQueryRespDto);
        return Rresult.ok(null,"提现申请已发起");
    }

    private OrderLogFund pack(BookQueryRespDto bookQueryRespDto, CoreOrganInfo coreOrganInfo, BankAcctBindInfo bankAcctBindInfo) {
        String orderId = sequence.nextNo();
        String requestDate= DateUtils.getDate();
        String requestTime= DateUtils.getTime();
        String str=bankAcctBindInfo.getBankAcctNo().substring(bankAcctBindInfo.getBankAcctNo().length()-4);
        String cashierName=bankAcctBindInfo.getBankName()+"("+ str+")";
        OrderLogFundBuilder builder = OrderLogFundBuilder.init()
                .orderId(orderId)
                .outOrderId(orderId)
                .actionType("1")
                .requestDate(requestDate)
                .requestTime(requestTime)
                .blngSrcTp(coreOrganInfo.getType())
                .blngSrcId(coreOrganInfo.getOrganId())
                .acctNo(bookQueryRespDto.getAcctNo())
                .bookType(bookQueryRespDto.getBookType())
                .remark("自动提现")
                .bookNo(bookQueryRespDto.getBookNo())
                .actionAmt(bookQueryRespDto.getUsableAmt())
                .payerId(bookQueryRespDto.getBookNo())
                .payerName(bookQueryRespDto.getBookName())
                .cashierId(bankAcctBindInfo.getBindLogId())
                .cashierName(cashierName);
                // 快速到账
                switch (coreOrganInfo.getUserType()) {
                    case "00":
                        // 企业快速提现
                        builder.feeAmt(new BigDecimal("2.00"));
                        break;
                    case "01":
                        // 个体快速提现
                        builder.feeAmt(new BigDecimal("0.40"));
                        break;
                    default:
                        break;
                }


        return builder.bkAcctId(bankAcctBindInfo.getBindLogId())
                .bkAcctNo(bankAcctBindInfo.getBankAcctNo())
                .operatorSource("1")
                .operatorId("admin")
                .operatorName("admin")
                .bankId(bankAcctBindInfo.getBankId())
                .reserve1("0")//当日到帐
                .build();
    }

    private TransElecDto packTrans(OrderLogFund orderLogFund, BookQueryRespDto bookQueryRespDto) {
        TransElecDto condition = new TransElecDto();
        condition.setBlngSrcTp(orderLogFund.getBlngSrcTp());
        condition.setBlngSrcId(orderLogFund.getBlngSrcId());
        condition.setGalleryId(bookQueryRespDto.getGalleryId());
        condition.setBookType(orderLogFund.getBookType());
        condition.setTransType("0");//划转类型 可用转冻结
        condition.setTransAmt(orderLogFund.getActionAmt().toString());
        condition.setTradeNo(orderLogFund.getOrderId());
        return condition;
    }
}

