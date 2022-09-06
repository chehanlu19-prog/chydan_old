package com.sunyard.woopay.service.core.manager;

import com.kuye.chydan.common.core.dto.v2.SingleResponse;
import com.kuye.chydan.common.core.util.BeanUtils;
import com.kuye.chydan.service.core.dto.req.OrganInfoQueryDto;
import com.kuye.chydan.service.order.dto.OrderLogFundDto;
import com.kuye.chydan.service.order.dto.req.account.BookQueryReqDto;
import com.kuye.chydan.service.order.dto.req.account.TransElecDto;
import com.kuye.chydan.service.order.dto.resp.account.BookQueryRespDto;
import com.kuye.chydan.service.order.feign.ChydanAcctFeign;
import com.kuye.chydan.service.order.feign.ChydanOrderFeign;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.AcctBookStatusEnum;
import com.sunyard.woopay.common.core.dto.NewApiRespDto;
import com.sunyard.woopay.common.core.dto.NewResponseDto;
import com.sunyard.woopay.common.core.exception.AuthValidateException;
import com.sunyard.woopay.common.core.exception.BusinessProcessFailException;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.Rresult;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.OrderPayDealError;
import com.sunyard.woopay.common.core.util.enums.SystemError;
import com.sunyard.woopay.common.security.service.WoopayUser;
import com.sunyard.woopay.common.security.util.SecurityUtils;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.builder.OrderLogFundBuilder;
import com.sunyard.woopay.data.entity.BankAcctBindInfo;
import com.sunyard.woopay.data.entity.CoreOrganInfo;
import com.sunyard.woopay.data.entity.OrderLogFund;
import com.sunyard.woopay.service.core.dto.req.PlatWithdrawReqDto;
import com.sunyard.woopay.service.core.service.BankAcctBindInfoService;
import com.sunyard.woopay.service.core.service.OrderLogFundService;
import com.sunyard.woopay.service.core.service.impl.AsynWithdrawService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * @author ：hwx
 * @date ：Created in 2022/5/24 15:57
 * @description：平台提现
 * @modified By：
 * @version: 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PlatWithdrawManager {
	@Autowired
	private CoreInnerInvokeManager coreInnerInvokeManager;

    @Autowired(required = false)
    private ChydanOrderFeign woopayOrderFeign;

    @Autowired
    private BankAcctBindInfoService bankAcctBindInfoService;

    @Autowired
    private ChydanAcctFeign chydanAcctFeign;

    @Autowired
    private OrderLogFundService orderLogFundService;

    @Autowired
    @Qualifier("snowflakeSequence")
    private Sequence sequence;

    @Autowired
    private AsynWithdrawService asynWithdrawService;

    private final StringRedisTemplate stringRedisTemplate;
    public NewApiRespDto platWithdraw(PlatWithdrawReqDto platWithdrawReqDto){
        log.info("平台提现入参:{}",platWithdrawReqDto);
        WoopayUser woopayUser= SecurityUtils.getUser();
        //校验验证码
        //存放验证码的key
        String redisKey="phone:smsCode:withdraw:";
        String flag=stringRedisTemplate.opsForValue().get(redisKey+woopayUser.getPhone());
        if(StringUtils.isEmpty(flag)){
            log.info("验证码过期！请重新提现");
            return NewApiRespDto.fail("FAIL","验证码过期，提现失败！请重新获取验证码");
        }
        if(!flag.equals(platWithdrawReqDto.getSmsCode())){
            return NewApiRespDto.fail("FAIL","验证码错误，提现失败！请输入正确验证码");
        }
        stringRedisTemplate.delete(redisKey+woopayUser.getPhone());
        //校验信息源
        Map<String, Object> context=new HashMap<>();
        Rresult reqResult=bizValidate(platWithdrawReqDto,context);
        if(reqResult.isFail()){
            return NewApiRespDto.fail(NewResponseDto.failureResp(reqResult.getCode(),reqResult.getMsg()));
        }
        //发送提现订单
        Rresult withdrawResult=makeWithdraw(platWithdrawReqDto,context);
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
    public Rresult bizValidate(PlatWithdrawReqDto reqContentDto, Map<String, Object> context) {
        // 根据信息来源做校验

        // 管理端发起需获取当前用户信息
        WoopayUser user = getUser();
        // 存入
        reqContentDto.setOperatorId(user.getId().toString());
        reqContentDto.setOperatorName(user.getUsername());
        // 管理控制台需要校验登录用户信息与提现信息是否一致
        if (!StringUtils.equals(user.getOrganId(), reqContentDto.getBlngSrcId()) || !StringUtils.equals(user.getOrganType(), reqContentDto.getBlngSrcTp())) {
            return Rresult.failed(OrderPayDealError.USER_NO_AUTH.getCode(),OrderPayDealError.USER_NO_AUTH.getMsg());
        }
        if(!user.getOrganType().equals("P")){
            return Rresult.failed("FAIL","非平台操作员，无权提现操作！");
        }
        //R<CoreOrganInfo> r = woopayOrderFeign.queryOrgInfoByCondition(OrganInfoQueryDto.build(reqContentDto.getBlngSrcTp(), reqContentDto.getBlngSrcId()));
		R<CoreOrganInfo> r = coreInnerInvokeManager.queryOrgInfoByCondition(OrganInfoQueryDto.build(reqContentDto.getBlngSrcTp(), reqContentDto.getBlngSrcId()));
		if (r.isFail() || r.getData() == null) {
            log.info("调用核心服务查询机构信息异常:",r.getMsg());
            return Rresult.failed(SystemError.UNKNOWN_ERROR.getCode(), r.getMsg());
        }
        log.info("调用核心服务查询机构信息:{}",r.getData());
        context.put("coreOrganInfo", r.getData());
        BankAcctBindInfo bankAcctBindInfo = bankAcctBindInfoService.getById(reqContentDto.getBindLogId());
        if (bankAcctBindInfo == null) {
            log.info("调用账户中心服务查询绑定银行卡信息异常:",r.getMsg());
            return Rresult.failed(SystemError.UNKNOWN_ERROR.getCode(),SystemError.UNKNOWN_ERROR.getMsg());
        }
        log.info("调用账户中心服务查询绑定银行卡信息:{}",bankAcctBindInfo);
        context.put("bankAcctBindInfo", bankAcctBindInfo);
        // 所有来源需校验账户余额---当前流程首次判断余额是否足够(高并发时不可靠, 所以在账户中心还有一次控制)
//		com.kuye.chydan.common.core.constant.R<BookQueryRespDto> resp =  woopayOrderFeign.findElecBook(new BookQueryReqDto(reqContentDto.getBlngSrcId(), reqContentDto.getBookType()), SecurityConstants.FROM_IN);
//		if (resp.isFail() || resp.getData() == null) {
//            log.info("调用账户中心服务查询电子账簿信息异常:",resp.getMsg());
//            return Rresult.failed(SystemError.UNKNOWN_ERROR.getCode(), resp.getMsg());
//        }
        //TODO 账簿类型需要修改 reqContentDto.getBookType()
        SingleResponse<BookQueryRespDto> resp = chydanAcctFeign.queryAcctBookById(new BookQueryReqDto(reqContentDto.getBlngSrcId(),reqContentDto.getBlngSrcTp(), reqContentDto.getBookType()), SecurityConstants.FROM_IN);
        if (!resp.isSuccess() || resp.getData() == null) {
            log.info("调用账户中心服务查询电子账簿信息异常:",resp.getErrMessage());
            return Rresult.failed(SystemError.UNKNOWN_ERROR.getCode(), resp.getErrMessage());
        }
        BookQueryRespDto bookQueryRespDto = resp.getData();
        log.info("调用账户中心服务查询电子账簿信息{}:",bookQueryRespDto);
        if (!StringUtils.equals(AcctBookStatusEnum.NORMAL.getType(), bookQueryRespDto.getStatus())) {
            log.info("账户状态异常, 请联系管理员");
            return Rresult.failed("ACCT_BOOK_STATUS_NOT_NORMAL", "账户状态异常, 请联系管理员");
        }
        // 可提现金额
        BigDecimal usableAmt = bookQueryRespDto.getUsableAmt();
        // 发起提现金额
        BigDecimal actionAmt = new BigDecimal(reqContentDto.getAmount());
        if (actionAmt.compareTo(usableAmt) == 1) {
            log.info("可提现金额不足");
            return Rresult.failed("USABLE_AMT_NOT_ENOUGH", "可提现金额不足");
        }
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

    public Rresult makeWithdraw(PlatWithdrawReqDto reqContentDto, Map<String, Object> context) {
        // 参数校验时查询的账簿信息
        BookQueryRespDto bookQueryRespDto = (BookQueryRespDto) context.get("bookQueryRespDto");
        CoreOrganInfo coreOrganInfo = (CoreOrganInfo) context.get("coreOrganInfo");
        BankAcctBindInfo bankAcctBindInfo = (BankAcctBindInfo) context.get("bankAcctBindInfo");
        // 组装提现订单
        OrderLogFund orderLogFund = pack(reqContentDto, bookQueryRespDto, coreOrganInfo, bankAcctBindInfo);
        log.info("组装的提现订单参数:[{}]",orderLogFund);
//		OrderLogFundDto orderLogFundDto = BeanUtils.copyProperties(orderLogFund, OrderLogFundDto.class);
        R<Boolean> r = orderLogFundService.saveFundLog(orderLogFund);
		if (r.isFail() || !r.getData()) {
            log.info("订单服务下单-(提现)失败:{}", r.getMsg());
            return Rresult.failed(SystemError.UNKNOWN_ERROR.getCode(), r.getMsg());
        }
//        AmtTradeAcctReqDto amtTradeAcctReqDto = pack(orderLogFund, bookQueryRespDto);
//        log.info("组装的资金记账参数:[{}]",amtTradeAcctReqDto);
//        // 下单成功后先去账户中心扣除提现金额
//        R<AmtTradeAcctRespDto> rr = accountServiceFeign.tradeAcctRecord(amtTradeAcctReqDto, SecurityConstants.FROM_IN);
        //TODO 修改为 先从账簿内做资金划转，可用转冻结
        //账簿内做资金划转，可用转冻结
        TransElecDto transElecDto=pack(orderLogFund,bookQueryRespDto);
        SingleResponse rr=chydanAcctFeign.transAcctBooK(transElecDto, SecurityConstants.FROM_IN);
        if (!rr.isSuccess()) {
            log.info("调账户中心可用余额转冻结-失败");
            return Rresult.failed("ABLE_TO_FREE_FAILD", "调账户中心可用余额转冻结失败,"+rr.getErrMessage());
        }
        // 记账成功更新提现状态
//        orderLogFund.setAcctStatus("1");
//        woopayOrderFeign.updateWithdraw(orderLogFund);
        // 异步发送中金执行提现
        asynWithdrawService.execute(orderLogFund, bookQueryRespDto);
//        AcctWithdrawRespDto result = new AcctWithdrawRespDto(orderLogFund.getOutOrderId(), orderLogFund.getOrderId(), orderLogFund.getActionAmt(), orderLogFund.getAcctStatus(), "提现申请已受理");

        return Rresult.ok(null,"提现申请已受理");
    }


    private OrderLogFund pack(PlatWithdrawReqDto reqContentDto, BookQueryRespDto bookQueryRespDto, CoreOrganInfo coreOrganInfo, BankAcctBindInfo bankAcctBindInfo) {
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
                .blngSrcTp(reqContentDto.getBlngSrcTp())
                .blngSrcId(reqContentDto.getBlngSrcId())
                .acctNo(bookQueryRespDto.getAcctNo())
                .bookType(bookQueryRespDto.getBookType())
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
        return condition;
    }
}
