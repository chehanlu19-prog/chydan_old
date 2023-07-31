package com.sunyard.woopay.service.core.manager;

import com.kuye.chydan.common.core.dto.v2.SingleResponse;
import com.kuye.chydan.common.core.dto.v2.WoopayUser;
import com.kuye.chydan.service.core.dto.req.OrganInfoQueryDto;
import com.kuye.chydan.service.order.dto.QueryPendFundDto;
import com.kuye.chydan.service.order.dto.req.account.BookQueryReqDto;
import com.kuye.chydan.service.order.dto.req.account.TransElecDto;
import com.kuye.chydan.service.order.dto.resp.account.BookQueryRespDto;
import com.kuye.chydan.service.order.feign.ChydanAcctFeign;
import com.kuye.chydan.service.order.feign.ChydanOrderFeign;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.AcctBookStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.OrganTypeEnum;
import com.sunyard.woopay.common.core.dto.NewApiRespDto;
import com.sunyard.woopay.common.core.dto.NewResponseDto;
import com.sunyard.woopay.common.core.exception.AuthValidateException;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.Rresult;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.OrderPayDealError;
import com.sunyard.woopay.common.core.util.enums.SystemError;
import com.sunyard.woopay.common.security.util.SecurityUtils;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.builder.OrderLogFundBuilder;
import com.sunyard.woopay.data.entity.BankAcctBindInfo;
import com.sunyard.woopay.data.entity.CoreOrganInfo;
import com.sunyard.woopay.data.entity.OrderLogFund;
import com.sunyard.woopay.service.core.dto.req.WithdrawReqDto;
import com.sunyard.woopay.service.core.service.BankAcctBindInfoService;
import com.sunyard.woopay.service.core.service.OrderLogFundService;
import com.sunyard.woopay.service.core.service.impl.AsynWithdrawService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * @author ：hwx
 * @date ：Created in 2022/5/24 15:57
 * @description：平台/资方/商户管理端提现
 * @modified By：
 * @version: 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AcctWithdrawManager {
	@Autowired
	private CoreInnerInvokeManager coreInnerInvokeManager;

    @Autowired
    private BankAcctBindInfoService bankAcctBindInfoService;

    @Autowired
    private ChydanAcctFeign chydanAcctFeign;

    @Autowired
    private OrderLogFundService orderLogFundService;

    @Autowired
    private ChydanOrderFeign chydanOrderFeign;

    @Autowired
    @Qualifier("snowflakeSequence")
    private Sequence sequence;

    @Autowired
    private AsynWithdrawService asynWithdrawService;

    private final StringRedisTemplate stringRedisTemplate;

    public NewApiRespDto withdraw(WithdrawReqDto withdrawReqDto){
        WoopayUser woopayUser= SecurityUtils.getUser();
        if(woopayUser.getOrganType().equals("P")){
            return withdrawPlat(withdrawReqDto,woopayUser);
        }else {
            log.info("资方/商户【{}】提现入参:{}",withdrawReqDto.getOrganId(),withdrawReqDto);
            return withdrawOther(withdrawReqDto,woopayUser);
        }
    }

    public NewApiRespDto withdrawPlat(WithdrawReqDto withdrawReqDto,WoopayUser woopayUser){
        log.info("提现入参:{}",withdrawReqDto);
        //校验验证码
        //存放验证码的key
        String redisKey="phone:smsCode:withdraw:";
        String flag=stringRedisTemplate.opsForValue().get(redisKey+woopayUser.getPhone());
        if(StringUtils.isEmpty(flag)){
            log.info("验证码过期！请重新提现");
            return NewApiRespDto.fail("FAIL","验证码过期，提现失败！请重新获取验证码");
        }
        if(!flag.equals(withdrawReqDto.getSmsCode())){
            return NewApiRespDto.fail("FAIL","验证码错误，提现失败！请输入正确验证码");
        }
        stringRedisTemplate.delete(redisKey+woopayUser.getPhone());
        //校验信息源
        Map<String, Object> context=new HashMap<>();
        Rresult reqResult=bizValidate(withdrawReqDto,context,woopayUser);
        if(reqResult.isFail()){
            return NewApiRespDto.fail(NewResponseDto.failureResp(reqResult.getCode(),reqResult.getMsg()));
        }
        //发送提现订单
        Rresult withdrawResult=makeWithdraw(withdrawReqDto,context);
        if(reqResult.isFail()){
            return NewApiRespDto.fail(NewResponseDto.failureResp(withdrawResult.getCode(),withdrawResult.getMsg()));
        }else {
            return NewApiRespDto.success(NewResponseDto.successResp(withdrawResult.getMsg()));
        }

    }

    public NewApiRespDto withdrawOther(WithdrawReqDto withdrawReqDto,WoopayUser woopayUser){
        //校验信息源
        Map<String, Object> context=new HashMap<>();
        Rresult reqResult=bizValidate(withdrawReqDto,context,woopayUser);
        if(reqResult.isFail()){
            return NewApiRespDto.fail(NewResponseDto.failureResp(reqResult.getCode(),reqResult.getMsg()));
        }
        //发送提现订单
        Rresult withdrawResult=makeWithdraw(withdrawReqDto,context);
        if(reqResult.isFail()){
            return NewApiRespDto.fail(NewResponseDto.failureResp(withdrawResult.getCode(),withdrawResult.getMsg()));
        }else {
            return NewApiRespDto.success(NewResponseDto.successResp(withdrawResult.getMsg()));
        }

    }

    /**
     * 根据信息来源做校验
     * @param reqContentDto
     * @param context
     * @return
     */
    public Rresult bizValidate(WithdrawReqDto reqContentDto, Map<String, Object> context,WoopayUser user) {
        // 根据信息来源做校验
        // 存入
        reqContentDto.setOperatorId(user.getId().toString());
        reqContentDto.setOperatorName(user.getUsername());
        // 管理控制台需要校验登录用户信息与提现信息是否一致
        if (!StringUtils.equals(user.getOrganId(), reqContentDto.getOrganId()) || !StringUtils.equals(user.getOrganType(), reqContentDto.getOrganType())) {
            return Rresult.failed(OrderPayDealError.USER_NO_AUTH.getCode(),OrderPayDealError.USER_NO_AUTH.getMsg());
        }
		R<CoreOrganInfo> r = coreInnerInvokeManager.queryOrgInfoByCondition(OrganInfoQueryDto.build(reqContentDto.getOrganType(), reqContentDto.getOrganId()));
		if (r.isFail() || r.getData() == null) {
            log.info("调用核心服务查询机构信息异常:{}",r.getMsg());
            return Rresult.failed(SystemError.UNKNOWN_ERROR.getCode(), r.getMsg());
        }
        log.info("调用核心服务查询机构信息:{}",r.getData());
        context.put("coreOrganInfo", r.getData());
        BankAcctBindInfo bankAcctBindInfo = bankAcctBindInfoService.getById(reqContentDto.getBindLogId());
        if (bankAcctBindInfo == null) {
            log.info("调用账户中心服务查询绑定银行卡信息异常:{}",r.getMsg());
            return Rresult.failed(SystemError.UNKNOWN_ERROR.getCode(),SystemError.UNKNOWN_ERROR.getMsg());
        }
        log.info("调用账户中心服务查询绑定银行卡信息:{}",bankAcctBindInfo);
        context.put("bankAcctBindInfo", bankAcctBindInfo);
        //TODO 账簿类型需要修改 reqContentDto.getBookType()
        SingleResponse<BookQueryRespDto> resp = chydanAcctFeign.queryAcctBookById(new BookQueryReqDto(reqContentDto.getOrganId(),reqContentDto.getOrganType(), reqContentDto.getBookType()), SecurityConstants.FROM_IN);
        if (!resp.isSuccess() || resp.getData() == null) {
            log.info("调用账户中心服务查询电子账簿信息异常:{}",resp.getErrMessage());
            return Rresult.failed(SystemError.UNKNOWN_ERROR.getCode(), resp.getErrMessage());
        }
        BookQueryRespDto bookQueryRespDto = resp.getData();
        log.info("调用账户中心服务查询电子账簿信息{}:",bookQueryRespDto);
        if (!StringUtils.equals(AcctBookStatusEnum.NORMAL.getType(), bookQueryRespDto.getStatus())) {
            log.info("账户状态异常, 请联系管理员");
            return Rresult.failed("ACCT_BOOK_STATUS_NOT_NORMAL", "账户状态异常, 请联系管理员");
        }
        Rresult rresult=calcWithdrawAmt(bookQueryRespDto,reqContentDto);
        if(rresult.isFail()){
            return rresult;
        }
//        // 可提现金额
//        BigDecimal usableAmt = bookQueryRespDto.getUsableAmt();
//        // 发起提现金额
//        BigDecimal actionAmt = new BigDecimal(reqContentDto.getAmount());
//        if (actionAmt.compareTo(usableAmt) == 1) {
//            log.info("可提现金额不足");
//            return Rresult.failed("USABLE_AMT_NOT_ENOUGH", "可提现金额不足");
//        }
//        if(reqContentDto.getOrganType().equals("M")){
//            // 不可提现余额
//            BigDecimal nonWithAmt= bookQueryRespDto.getNonWithdrawAmt();
//            //TODO 新增不可提现余额的判断
//            if(nonWithAmt.compareTo(usableAmt)==1){
//                //账簿余额小于不可提现余额
//                return Rresult.failed("USABLE_AMT_NOT_ENOUGH", "可提现金额不足");
//            }
//            if(actionAmt.compareTo(usableAmt.subtract(nonWithAmt))==1){
//                //提现余额大于可提现余额
//                return Rresult.failed("USABLE_AMT_NOT_ENOUGH", "可提现金额不足");
//            }
//            if (actionAmt.compareTo(usableAmt) == 1) {
//                return Rresult.failed("USABLE_AMT_NOT_ENOUGH", "可提现金额不足");
//            }
//        }
        context.put("bookQueryRespDto", bookQueryRespDto);
        return Rresult.ok();
    }

    private WoopayUser getUser() {
        WoopayUser user = SecurityUtils.getUser();
        if (user == null || user.getId() == null || StringUtils.isEmpty(user.getId().toString())) {
            throw new AuthValidateException(OrderPayDealError.USER_NOT_LOGIN);
        }
        return user;
    }

    public Rresult makeWithdraw(WithdrawReqDto reqContentDto, Map<String, Object> context) {
        // 参数校验时查询的账簿信息
        BookQueryRespDto bookQueryRespDto = (BookQueryRespDto) context.get("bookQueryRespDto");
        CoreOrganInfo coreOrganInfo = (CoreOrganInfo) context.get("coreOrganInfo");
        BankAcctBindInfo bankAcctBindInfo = (BankAcctBindInfo) context.get("bankAcctBindInfo");
        // 组装提现订单
        OrderLogFund orderLogFund = pack(reqContentDto, bookQueryRespDto, coreOrganInfo, bankAcctBindInfo);
        log.info("组装的提现订单参数:[{}]",orderLogFund);
        R<Boolean> r = orderLogFundService.saveFundLog(orderLogFund);
		if (r.isFail() || !r.getData()) {
            log.info("订单服务下单-(提现)失败:{}", r.getMsg());
            return Rresult.failed(SystemError.UNKNOWN_ERROR.getCode(), r.getMsg());
        }
        //TODO 修改为 先从账簿内做资金划转，可用转冻结
        //账簿内做资金划转，可用转冻结
        TransElecDto transElecDto=pack(orderLogFund,bookQueryRespDto);
        SingleResponse rr=chydanAcctFeign.transAcctBooK(transElecDto, SecurityConstants.FROM_IN);
        if (!rr.isSuccess()) {
            log.info("调账户中心可用余额转冻结-失败");
            return Rresult.failed("ABLE_TO_FREE_FAILD", "调账户中心可用余额转冻结失败,"+rr.getErrMessage());
        }
        // 记账成功更新提现状态
        // 异步发送中金执行提现
        asynWithdrawService.execute(orderLogFund, bookQueryRespDto);
        return Rresult.ok(null,"提现申请已受理");
    }


    private OrderLogFund pack(WithdrawReqDto reqContentDto, BookQueryRespDto bookQueryRespDto, CoreOrganInfo coreOrganInfo, BankAcctBindInfo bankAcctBindInfo) {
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
                .blngSrcTp(reqContentDto.getOrganType())
                .blngSrcId(reqContentDto.getOrganId())
                .acctNo(bookQueryRespDto.getAcctNo())
                .bookType(bookQueryRespDto.getBookType())
                .remark(reqContentDto.getRemark())
                .bookNo(bookQueryRespDto.getBookNo())
                .actionAmt(new BigDecimal(reqContentDto.getAmount()).setScale(2))
                .payerId(bookQueryRespDto.getBookNo())
                .payerName(bookQueryRespDto.getBookName())
                .cashierId(bankAcctBindInfo.getBindLogId())
                .cashierName(cashierName);
        if (StringUtils.equals(reqContentDto.getWithdrawType(), "0")) {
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

        } else {
            // 普通到账
            switch (coreOrganInfo.getUserType()) {
                case "00":
                    // 企业普通到账
                    builder.feeAmt(new BigDecimal("1.00"));
                    break;
                case "01":
                    // 个体普通到账
                    builder.feeAmt(new BigDecimal("0.20"));
                    break;
                default:
                    break;
            }
        }
        return builder.bkAcctId(reqContentDto.getBindLogId())
                .bkAcctNo(bankAcctBindInfo.getBankAcctNo())
                .operatorSource("1")
                .operatorId(reqContentDto.getOperatorId())
                .operatorName(reqContentDto.getOperatorName())
                .bankId(bankAcctBindInfo.getBankId())
                .reserve1(reqContentDto.getWithdrawType())
                .build();
    }

    private TransElecDto pack(OrderLogFund orderLogFund, BookQueryRespDto bookQueryRespDto) {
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

    private Rresult calcWithdrawAmt(BookQueryRespDto bookQueryRespDto,WithdrawReqDto reqContentDto){
        // 可用余额
        BigDecimal usableAmt = bookQueryRespDto.getUsableAmt();
        //不可提现余额
        BigDecimal nonWithdrawAmt=bookQueryRespDto.getNonWithdrawAmt();
        // 发起提现金额
        BigDecimal actionAmt = new BigDecimal(reqContentDto.getAmount());
        // 可提现金额
        BigDecimal canWithdrawAmt=BigDecimal.ZERO;
        if(OrganTypeEnum.MERCHANT.getType().equals(reqContentDto.getOrganType())){
            SingleResponse<QueryPendFundDto> fundResult=chydanOrderFeign.queryPendFund(reqContentDto.getOrganId(),SecurityConstants.FROM_IN);
            if(!fundResult.isSuccess()){
                return Rresult.failed("USABLE_AMT_NOT_ENOUGH", "可提现金额不足");
            }
            QueryPendFundDto pendFundDto=fundResult.getData();
            log.info("[{}]商户今日交易统计:{}",reqContentDto.getOrganId(),pendFundDto);
            //1. 当日的净收入大于等于不可提现余额，可提现余额=余额-（当天收入-支出）
            if (pendFundDto.getCleanAmount().compareTo(nonWithdrawAmt)> -1) {
                canWithdrawAmt=usableAmt.subtract(pendFundDto.getCleanAmount());
            }else {//2. 当日的收入-支出小于不可提现余额，可提现余额=余额-不可提现余额
                canWithdrawAmt=usableAmt.subtract(nonWithdrawAmt);
            }
            log.info("计算后的可提现余额:{}",canWithdrawAmt);
            if(actionAmt.compareTo(canWithdrawAmt)==1){
                //提现余额大于可提现余额
                return Rresult.failed("USABLE_AMT_NOT_ENOUGH", "可提现金额不足");
            }
        }else if(OrganTypeEnum.FUNDER.getType().equals(reqContentDto.getOrganType())){
            //TODO 不计算不可提现余额
//            if (actionAmt.compareTo(usableAmt) == 1) {
//                log.info("可提现金额不足");
//                return Rresult.failed("USABLE_AMT_NOT_ENOUGH", "可提现金额不足");
//            }
        }
        return Rresult.ok();
    }
}
