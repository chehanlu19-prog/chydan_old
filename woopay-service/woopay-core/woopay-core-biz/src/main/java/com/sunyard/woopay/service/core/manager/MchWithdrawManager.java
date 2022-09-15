//package com.sunyard.woopay.service.core.manager;
//
//import com.kuye.chydan.common.core.constant.R;
//import com.kuye.chydan.common.core.dto.v2.SingleResponse;
//import com.kuye.chydan.common.core.util.StringUtils;
//import com.kuye.chydan.service.core.dto.req.OrganInfoQueryDto;
//import com.kuye.chydan.service.order.dto.OrderLogFundDto;
//import com.kuye.chydan.service.order.dto.req.account.BookQueryReqDto;
//import com.kuye.chydan.service.order.dto.req.account.TransElecDto;
//import com.kuye.chydan.service.order.dto.resp.account.BookQueryRespDto;
//import com.kuye.chydan.service.order.feign.ChydanAcctFeign;
//import com.kuye.chydan.service.order.feign.ChydanOrderFeign;
//import com.sunyard.woopay.common.core.constant.SecurityConstants;
//import com.sunyard.woopay.common.core.constant.enums.AcctBookStatusEnum;
//import com.sunyard.woopay.common.core.constant.enums.AcctBookTypeEnum;
//import com.sunyard.woopay.common.core.constant.enums.AcctTrxScenesEnum;
//import com.sunyard.woopay.common.core.dto.ApiReqDto;
//import com.sunyard.woopay.common.core.dto.ApiRespDto;
//import com.sunyard.woopay.common.core.exception.AuthValidateException;
//import com.sunyard.woopay.common.core.exception.BusinessProcessFailException;
//import com.sunyard.woopay.common.core.exception.OrderPayDealException;
//import com.sunyard.woopay.common.core.util.BeanUtils;
//import com.sunyard.woopay.common.core.util.ParamValidateUtils;
//import com.sunyard.woopay.common.core.util.enums.OrderPayDealError;
//import com.sunyard.woopay.common.core.util.enums.SystemError;
//import com.sunyard.woopay.common.security.service.WoopayUser;
//import com.sunyard.woopay.common.security.util.SecurityUtils;
//import com.sunyard.woopay.common.sequence.sequence.Sequence;
//import com.sunyard.woopay.data.builder.OrderLogFundBuilder;
//import com.sunyard.woopay.data.entity.BankAcctBindInfo;
//import com.sunyard.woopay.data.entity.CoreOrganInfo;
//import com.sunyard.woopay.data.entity.OrderLogFund;
//import com.sunyard.woopay.service.core.dto.req.AcctWithdrawReqDto;
//import com.sunyard.woopay.service.core.dto.req.AmtTradeAcctReqDto;
//import com.sunyard.woopay.service.core.dto.resp.AcctWithdrawRespDto;
//import com.sunyard.woopay.service.core.service.BankAcctBindInfoService;
//import com.sunyard.woopay.service.core.service.OrderLogFundService;
//import com.sunyard.woopay.service.core.service.impl.AsynWithdrawService;
//import lombok.AllArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.beans.factory.annotation.Qualifier;
//import org.springframework.stereotype.Service;
//
//import java.math.BigDecimal;
//import java.util.HashMap;
//import java.util.Map;
//
///**
// * @Description 提现
// * @Author : zyf
// * @Date : 2021/11/28 09:44
// * @Version : 1.0
// */
//@Slf4j
//@Service
//@AllArgsConstructor
//public class MchWithdrawManager  {
//
//    @Autowired
//	private CoreInnerInvokeManager coreInnerInvokeManager;
//
//    @Autowired(required = false)
//    private ChydanOrderFeign woopayOrderFeign;
//
//    @Autowired
//    private ChydanAcctFeign chydanAcctFeign;
//
//    @Autowired
//    private OrderLogFundService orderLogFundService;
//
//    @Autowired
//    @Qualifier("snowflakeSequence")
//    private Sequence sequence;
//
//    @Autowired
//    private BankAcctBindInfoService bankAcctBindInfoService;
//
//    @Autowired
//    private AsynWithdrawService asynWithdrawService;
//
//    public ApiRespDto platWithdraw(ApiReqDto request, AcctWithdrawReqDto reqContentDto){
//        //校验信息源
//        Map<String, Object> context=new HashMap<>();
//        bizValidate(request,reqContentDto,context);
//        //发送提现订单
//        ApiRespDto withdrawResult=makeWithdraw(request,reqContentDto,context);
//        return withdrawResult;
//    }
//
//    public void bizValidate(ApiReqDto request, AcctWithdrawReqDto reqContentDto, Map<String, Object> context) {
//        // 根据信息来源做校验
//        // 接口需要校验外部订单号, 不允许出现相同的提现订单， 出现失败使用新的外部订单号再次提交即可
//        if (StringUtils.equals(reqContentDto.getOperatorSource(), "0")) {
//            validateDuplicate(reqContentDto.getOutWithdrawId());
//        } else {
//            // 管理端发起需获取当前用户信息
//            WoopayUser user = getUser();
//            // 存入
//            reqContentDto.setOperatorId(user.getId().toString());
//            reqContentDto.setOperatorName(user.getUsername());
//            // 管理控制台需要校验登录用户信息与提现信息是否一致
//            if (!StringUtils.equals(user.getOrganId(), reqContentDto.getBlngSrcId()) || !StringUtils.equals(user.getOrganType(), reqContentDto.getBlngSrcTp())) {
//                throw new AuthValidateException(OrderPayDealError.USER_NO_AUTH);
//            }
//        }
////        R<CoreOrganInfo> r = coreFeign.queryOrgInfoByCondition(OrganInfoQueryDto.build(reqContentDto.getBlngSrcTp(), reqContentDto.getBlngSrcId()));
//		com.sunyard.woopay.common.core.util.R<CoreOrganInfo> r = coreInnerInvokeManager.queryOrgInfoByCondition(OrganInfoQueryDto.build(reqContentDto.getBlngSrcTp(), reqContentDto.getBlngSrcId()));
//		if (r.isFail() || r.getData() == null) {
//            throw new BusinessProcessFailException(SystemError.UNKNOWN_ERROR.getCode(), r.getMsg());
//        }
//        context.put("coreOrganInfo", r.getData());
//        BankAcctBindInfo bankAcctBindInfo = bankAcctBindInfoService.getById(reqContentDto.getBindLogId());
//        if (bankAcctBindInfo == null) {
//            log.info("调用账户中心服务查询绑定银行卡信息异常:",r.getMsg());
//            throw new BusinessProcessFailException(SystemError.UNKNOWN_ERROR.getCode(),SystemError.UNKNOWN_ERROR.getMsg());
//        }
//        log.info("调用账户中心服务查询绑定银行卡信息:{}",bankAcctBindInfo);
//        context.put("bankAcctBindInfo", bankAcctBindInfo);
//        // 所有来源需校验账户余额---当前流程首次判断余额是否足够(高并发时不可靠, 所以在账户中心还有一次控制)
////        R<BookQueryRespDto> resp = chydanAcctFeign.findElecBook(new BookQueryReqDto(reqContentDto.getBlngSrcId(), AcctBookTypeEnum.RECV_BOOK.getCode()), SecurityConstants.FROM_IN);
////		R<BookQueryRespDto> resp = woopayOrderFeign.findElecBook(new BookQueryReqDto(reqContentDto.getBlngSrcId(), AcctBookTypeEnum.RECV_BOOK.getCode()), SecurityConstants.FROM_IN);
////		if (resp.isFail() || resp.getData() == null) {
////            throw new BusinessProcessFailException(SystemError.UNKNOWN_ERROR.getCode(), resp.getMsg());
////        }
//        SingleResponse<BookQueryRespDto> resp = chydanAcctFeign.queryAcctBookById(new BookQueryReqDto(reqContentDto.getBlngSrcId(),reqContentDto.getBlngSrcId(), "BOOK_BALANCE"), SecurityConstants.FROM_IN);
//        if (!resp.isSuccess() || resp.getData() == null) {
//            log.info("调用账户中心服务查询电子账簿信息异常:",resp.getErrMessage());
//            throw new BusinessProcessFailException(SystemError.UNKNOWN_ERROR.getCode(), "");
//        }
//        BookQueryRespDto bookQueryRespDto = resp.getData();
//        if (!StringUtils.equals(AcctBookStatusEnum.NORMAL.getType(), bookQueryRespDto.getStatus())) {
//            throw new BusinessProcessFailException("ACCT_BOOK_STATUS_NOT_NORMAL", "账户状态异常, 请联系管理员");
//        }
//        // 可提现金额
//        BigDecimal usableAmt = bookQueryRespDto.getUsableAmt();
//        // 发起提现金额
//        BigDecimal actionAmt = new BigDecimal(reqContentDto.getAmt());
//        // 不可提现余额
//        BigDecimal nonWithAmt= bookQueryRespDto.getNonWithdrawAmt();
//        //TODO 新增不可提现余额的判断
//        if(nonWithAmt.compareTo(usableAmt)==1){
//            //账簿余额小于不可提现余额
//            throw new BusinessProcessFailException("USABLE_AMT_NOT_ENOUGH", "可提现金额不足");
//        }
//        if(actionAmt.compareTo(usableAmt.subtract(nonWithAmt))==1){
//            //提现余额大于可提现余额
//            throw new BusinessProcessFailException("USABLE_AMT_NOT_ENOUGH", "可提现金额不足");
//        }
//        if (actionAmt.compareTo(usableAmt) == 1) {
//            throw new BusinessProcessFailException("USABLE_AMT_NOT_ENOUGH", "可提现金额不足");
//        }
//        context.put("bookQueryRespDto", bookQueryRespDto);
//    }
//
//    private WoopayUser getUser() {
//        WoopayUser user = SecurityUtils.getUser();
//        if (user == null || user.getId() == null || StringUtils.isEmpty(user.getId().toString())) {
//            throw new AuthValidateException(OrderPayDealError.USER_NOT_LOGIN);
//        }
//        return user;
//    }
//
//    private void validateDuplicate(String outOrderId) {
//        if (StringUtils.isEmpty(outOrderId)) {
//            ParamValidateUtils.throwMissParamException("outWithdrawId");
//        }
//		R<OrderLogFundDto> r = orderLogFundService.queryWithdraw(outOrderId);
//
//		if (r.isFail()) {
//            log.error("查询提现订单失败, 应答码[{}], 应答信息[{}]", r.getCode(), r.getMsg());
//            // 查询失败, 订单服务异常
//            throw new BusinessProcessFailException(SystemError.UNKNOWN_ERROR.getCode(), r.getMsg());
//        }
//        if (r.getData() != null) {
//            // 查询失败, 订单服务异常
//            throw new OrderPayDealException(OrderPayDealError.ORDER_REQ_REPEAT_ERROR);
//        }
//    }
//
//
//    public ApiRespDto makeWithdraw(ApiReqDto request, AcctWithdrawReqDto reqContentDto, Map<String, Object> context) {
//        // 参数校验时查询的账簿信息
//        BookQueryRespDto bookQueryRespDto = (BookQueryRespDto) context.get("bookQueryRespDto");
//        CoreOrganInfo coreOrganInfo = (CoreOrganInfo) context.get("coreOrganInfo");
//        BankAcctBindInfo bankAcctBindInfo = (BankAcctBindInfo) context.get("bankAcctBindInfo");
//        // 组装提现订单
//        OrderLogFund orderLogFund = pack(request, reqContentDto, bookQueryRespDto, coreOrganInfo, bankAcctBindInfo);
////        R<Boolean> r = woopayOrderFeign.saveWithdraw(orderLogFund);
//		OrderLogFundDto orderLogFundReqDto = BeanUtils.copyProperties(orderLogFund, OrderLogFundDto.class);
//		R<Boolean> r = woopayOrderFeign.saveWithdraw(orderLogFundReqDto);
//		if (r.isFail() || !r.getData()) {
//            log.error("订单服务下单-(提现)失败:{}", r.getMsg());
//            throw new BusinessProcessFailException(SystemError.UNKNOWN_ERROR.getCode(), r.getMsg());
//        }
////        AmtTradeAcctReqDto amtTradeAcctReqDto = pack(orderLogFund, bookQueryRespDto);
////        // 下单成功后先去账户中心扣除提现金额
////        R<AmtTradeAcctRespDto> rr = accountServiceFeign.tradeAcctRecord(amtTradeAcctReqDto, SecurityCon   stants.FROM_IN);
////        if (rr.isFail() || rr.getData() == null || StringUtils.equals("F", rr.getData().getResult())) {
////            throw new BusinessProcessFailException(SystemError.UNKNOWN_ERROR.getCode(), rr.getMsg());
////        }
////        // 记账成功更新提现状态
////        orderLogFund.setAcctStatus("1");
////        woopayOrderFeign.updateWithdraw(orderLogFund);
//
//        //TODO 修改为 先从账簿内做资金划转，可用转冻结
//        TransElecDto transElecDto=packElec(orderLogFund,bookQueryRespDto);
//        R rr=woopayOrderFeign.transElecBook(transElecDto,SecurityConstants.FROM_IN);
//        if (rr.isFail()) {
//            log.info("调账户中心可用余额转冻结-失败");
//            throw new BusinessProcessFailException(SystemError.UNKNOWN_ERROR.getCode(), r.getMsg());
//        }
//        // 异步发送中金执行提现
//        asynWithdrawService.execute(orderLogFund, bookQueryRespDto);
//        AcctWithdrawRespDto result = new AcctWithdrawRespDto(orderLogFund.getOutOrderId(), orderLogFund.getOrderId(), orderLogFund.getActionAmt(), orderLogFund.getAcctStatus(), "提现申请已受理");
//        return ApiRespDto.success().build(result);
//    }
//
//    private AmtTradeAcctReqDto pack(OrderLogFund orderLogFund, BookQueryRespDto bookQueryRespDto) {
//        AmtTradeAcctReqDto condition = new AmtTradeAcctReqDto();
//        condition.setBlngSrcTp(orderLogFund.getBlngSrcTp());
//        condition.setBlngSrcId(orderLogFund.getBlngSrcId());
//        condition.setGalleryId(bookQueryRespDto.getGalleryId());
//        condition.setBookType(orderLogFund.getBookType());
//        condition.setTrxScenes(AcctTrxScenesEnum.WITHDRAWAL.getCode());
//        condition.setOrderId(orderLogFund.getOrderId());
//        condition.setAcctAmt(orderLogFund.getActionAmt().toString());
//        return condition;
//    }
//
//    private OrderLogFund pack(ApiReqDto request, AcctWithdrawReqDto reqContentDto, BookQueryRespDto bookQueryRespDto, CoreOrganInfo coreOrganInfo, BankAcctBindInfo bankAcctBindInfo) {
//        String orderId = sequence.nextNo();
//        OrderLogFundBuilder builder = OrderLogFundBuilder.init()
//                .orderId(orderId)
//                .outOrderId(StringUtils.equals(reqContentDto.getOperatorSource(), "0") ? reqContentDto.getOutWithdrawId() : orderId)
//                .actionType("1")
//                .requestDate(request.getReqDate())
//                .requestTime(request.getReqTime())
//                .blngSrcTp(reqContentDto.getBlngSrcTp())
//                .blngSrcId(reqContentDto.getBlngSrcId())
//                .acctNo(bookQueryRespDto.getAcctNo())
//                .bookType(bookQueryRespDto.getBookType())
//                .bookNo(bookQueryRespDto.getBookNo())
//                .actionAmt(new BigDecimal(reqContentDto.getAmt()).setScale(2));
//        if (StringUtils.equals(reqContentDto.getWithdrawType(), "0")) {
//            // 快速到账
//            switch (coreOrganInfo.getUserType()) {
//                case "00":
//                    // 企业快速提现
//                    builder.feeAmt(new BigDecimal("2.00"));
//                    break;
//                case "01":
//                    // 个体快速提现
//                    builder.feeAmt(new BigDecimal("0.40"));
//                    break;
//                default:
//                    break;
//            }
//
//        } else {
//            // 普通到账
//            switch (coreOrganInfo.getUserType()) {
//                case "00":
//                    // 企业普通到账
//                    builder.feeAmt(new BigDecimal("1.00"));
//                    break;
//                case "01":
//                    // 个体普通到账
//                    builder.feeAmt(new BigDecimal("0.20"));
//                    break;
//                default:
//                    break;
//            }
//        }
//        return builder.bkAcctId(reqContentDto.getBindLogId())
//                .bkAcctNo(bankAcctBindInfo.getBankAcctNo())
//                .operatorSource(reqContentDto.getOperatorSource())
//                .operatorId(reqContentDto.getOperatorId())
//                .operatorName(reqContentDto.getOperatorName())
//                .bankId(bankAcctBindInfo.getBankId())
//                .reserve1(reqContentDto.getWithdrawType())
//                .build();
//    }
//
//    private TransElecDto packElec(OrderLogFund orderLogFund, BookQueryRespDto bookQueryRespDto) {
//        TransElecDto condition = new TransElecDto();
//        condition.setBlngSrcTp(orderLogFund.getBlngSrcTp());
//        condition.setBlngSrcId(orderLogFund.getBlngSrcId());
//        condition.setGalleryId(bookQueryRespDto.getGalleryId());
//        condition.setBookType(orderLogFund.getBookType());
//        condition.setTransType("0");//划转类型 可用转冻结
//        condition.setTransAmt(orderLogFund.getActionAmt().toString());
//        return condition;
//    }
//
//}
