package com.sunyard.woopay.service.core.manager;

import cn.hutool.core.date.DateUtil;
import cn.hutool.json.JSONUtil;
import com.kuye.chydan.common.core.constant.Page;
import com.kuye.chydan.common.core.dto.v2.SingleResponse;
import com.kuye.chydan.service.core.dto.req.OrganInfoQueryDto;
import com.kuye.chydan.service.order.dto.account.QueryAcctInfoReq;
import com.kuye.chydan.service.order.dto.req.account.AcctInfoMainDto;
import com.kuye.chydan.service.order.dto.req.account.BookQueryReqDto;
import com.kuye.chydan.service.order.dto.req.account.TransElecDto;
import com.kuye.chydan.service.order.dto.resp.account.BookQueryRespDto;
import com.kuye.chydan.service.order.feign.ChydanAcctFeign;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.AcctBookStatusEnum;
import com.sunyard.woopay.common.core.util.*;
import com.sunyard.woopay.common.core.util.enums.SystemError;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.builder.OrderLogFundBuilder;
import com.sunyard.woopay.data.entity.BankAcctBindInfo;
import com.sunyard.woopay.data.entity.CoreOrganInfo;
import com.sunyard.woopay.data.entity.OrderLogFund;
import com.sunyard.woopay.service.core.config.AutoWithdrawQueneConfig;
import com.sunyard.woopay.service.core.config.MqExchangeConfig;
import com.sunyard.woopay.service.core.dto.AutoWithMessageDto;
import com.sunyard.woopay.service.core.service.BankAcctBindInfoService;
import com.sunyard.woopay.service.core.service.OrderLogFundService;
import com.sunyard.woopay.service.core.service.impl.AsynWithdrawService;
import com.xxl.job.core.context.XxlJobHelper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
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
@RefreshScope
public class AutoWithdrawManager {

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

    @Resource
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private MqExchangeConfig mqExchangeConfig;

    @Autowired
    private AutoWithdrawQueneConfig autoWithdrawQueneConfig;

    /**
     * 自动提现延迟时间
     */
    @Value("${autoWithdraw.delayTime}")
    private int delayTime;


    public void initiateWithdraw() {
        // 查询开启自动提现的商户
        Page page=new Page<>();
        page.setSize(1000L);
        page.setCurrent(1);
        QueryAcctInfoReq queryAcctInfoReq=new QueryAcctInfoReq();
        queryAcctInfoReq.setAutoWithdraw("OPEN");
        queryAcctInfoReq.setPage(page);
        SingleResponse<List<AcctInfoMainDto>> result = chydanAcctFeign.listAccts(queryAcctInfoReq,SecurityConstants.FROM_IN);
        if (CollectionUtils.isEmpty(result.getData())) {
            log.info("没有开启自动提现的商户，任务结束-------------");
            XxlJobHelper.handleSuccess(); // v2.3.0 设置任务结果
            return;
        }
        log.info("存在开启自动提现的商户,开始自动提现,数量:[{}]", result.getData().size());
        int i = 0;
        for (AcctInfoMainDto acctInfoMainDto : result.getData()) {
            i++;
            log.info("第[{}]个机构,机构号{}开始准备自动提现",i,acctInfoMainDto.getUserId());
            Map<String, Object> data=new HashMap<>();
            Rresult rresult=bizValidate(data,acctInfoMainDto);
            if(rresult.isFail()){
                log.error("机构号{}自动提现校验异常！,异常信息{}",acctInfoMainDto.getUserId(),rresult.getMsg());
            }else {
                //发送提现订单
                Rresult withdrawResult=makeWithdraw(data);
                if(withdrawResult.isFail()){
                    log.error("机构号{}发起自动预提现异常！,异常信息{}",acctInfoMainDto.getUserId(),rresult.getMsg());
                }
            }
        }
    }

    public Rresult bizValidate(Map<String, Object> data, AcctInfoMainDto acctInfoMainDto) {
        // 根据信息来源做校验
        R<CoreOrganInfo> organInfo= coreInnerInvokeManager.queryOrgInfoByCondition(OrganInfoQueryDto.build(acctInfoMainDto.getUserType(), acctInfoMainDto.getUserId()));
        if (organInfo.isFail() || organInfo.getData() == null) {
            log.info("调用核心服务查询机构信息异常:{}",organInfo.getMsg());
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
            log.info("调用账户中心服务查询余额账簿信息异常:{}",resp.getErrMessage());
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
        if(organInfo.getData().getType().equals("M")){
            // 不可提现余额
            BigDecimal nonWithAmt= bookQueryRespDto.getNonWithdrawAmt();
            //TODO 新增不可提现余额的判断
//            if(nonWithAmt.compareTo(usableAmt)==1){
//                //账簿余额小于不可提现余额
//                return Rresult.failed("USABLE_AMT_NOT_ENOUGH", "可提现金额不足");
//            }
            if(usableAmt.compareTo(nonWithAmt)>0){
                //账簿余额大于不可提现余额
                log.info("账簿bookNo[{}]可提现金额大于不可提现余额，可以提现！",bookQueryRespDto.getBookNo());
                bookQueryRespDto.setUsableAmt(usableAmt.subtract(nonWithAmt));
            }else {
                log.info("账簿bookNo[{}]可提现金额小于不可提现余额，提现失败！",bookQueryRespDto.getBookNo());
                return Rresult.failed("USABLE_AMT_NOT_ENOUGH", "可提现金额不足");
            }
        }
        data.put("bookInfo", bookQueryRespDto);
        return Rresult.ok();
    }

    public Rresult withdrawRequestPoll(){
        List<OrderLogFund> list = orderLogFundService.listByTypeAndStatus("1", "0","自动提现");
        if (CollectionUtils.isEmpty(list)) {
            log.info("无已下单的自动提现订单,任务结束----------------");
            return Rresult.ok("","无已下单的自动提现订单,任务结束");
        }
        log.info("有已下单的自动提现订单,开始向中金发起提现,数量:[{}]", list.size());
        // 向中金发起提现
        int i=0;
        for (OrderLogFund orderLogFund : list) {
            i++;
            log.info("第[{}]笔提现单，订单号{}准备向中金发起自提现",i,orderLogFund.getOrderId());
            withdrawRequestChannel(orderLogFund);
        }
        return Rresult.ok("","已处理完自动提现订单,任务结束");
    }

    public void withdrawRequestChannel(OrderLogFund orderLogFund){
        //TODO 查询账簿
        SingleResponse<BookQueryRespDto> resp = chydanAcctFeign.queryAcctBookById(new BookQueryReqDto(orderLogFund.getBlngSrcId(),orderLogFund.getBlngSrcTp(), orderLogFund.getBookType()), SecurityConstants.FROM_IN);
        if (!resp.isSuccess() || resp.getData() == null) {
            log.info("订单号{},调用账户中心服务查询余额账簿信息异常:{}",orderLogFund.getOrderId(),resp.getErrMessage());
//            return Rresult.failed("FAILED","调用账户中心服务查询余额账簿信息异常");
        }
        BookQueryRespDto bookQueryRespDto = resp.getData();
        log.info("订单号{},调用账户中心服务查询电子账簿信息:{}",orderLogFund.getOrderId(),bookQueryRespDto);
        log.info("异步执行提现操作");
        asynWithdrawService.execute(orderLogFund, bookQueryRespDto);
//        return Rresult.ok();
    }

    public Rresult makeWithdraw( Map<String, Object> context) {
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
        //发送消息至延时队列
        sendTaskToMq(orderLogFund.getOrderId());
        return Rresult.ok(null,"提现申请已发起");
    }

    private void sendTaskToMq(String orderId) {
        AutoWithMessageDto messageByMq = new AutoWithMessageDto();
        messageByMq.setFundOrderId(orderId);
        String msg = JSONUtil.toJsonStr(messageByMq);
        log.info("提现预下单订单号放入队列发送数据={},延迟时间{}分钟以后", msg, delayTime);
        try {
            rabbitTemplate.convertAndSend(mqExchangeConfig.getExchangeName(), autoWithdrawQueneConfig.getRouteKey(), msg, message -> {
                message.getMessageProperties().setDelay(delayTime* 60 * 1000);
                return message;
            });
        }catch (Exception e){
            log.error("提现预下单订单号推送消息异常:{}。",e.getMessage());
        }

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
                .remark("自动提现"+ DateUtil.today())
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
        if(StringUtils.isNotEmpty(orderLogFund.getRemark())){
            condition.setRemark(orderLogFund.getRemark());
        }
        return condition;
    }
}

