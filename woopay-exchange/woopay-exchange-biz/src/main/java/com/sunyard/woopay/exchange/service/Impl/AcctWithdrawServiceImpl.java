package com.sunyard.woopay.exchange.service.Impl;

import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.AcctBookStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.AcctBookTypeEnum;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.exception.AuthValidateException;
import com.sunyard.woopay.common.core.exception.BusinessProcessFailException;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.SystemError;
import com.sunyard.woopay.common.security.service.WoopayUser;
import com.sunyard.woopay.common.security.util.SecurityUtils;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.builder.OrderLogFundBuilder;
import com.sunyard.woopay.data.entity.BankAcctBindInfo;
import com.sunyard.woopay.data.entity.CoreOrganInfo;
import com.sunyard.woopay.data.entity.OrderLogFund;
import com.sunyard.woopay.data.entity.OrderLogWithdraw;
import com.sunyard.woopay.exchange.dto.AcctWithdrawReqDto;
import com.sunyard.woopay.exchange.service.AbstractCommonReqService;
import com.sunyard.woopay.service.account.api.feign.AccountServiceFeign;
import com.sunyard.woopay.service.account.dto.req.BookQueryReqDto;
import com.sunyard.woopay.service.account.dto.resp.BookQueryRespDto;
import com.sunyard.woopay.service.account.dto.resp.ElecBookBatchQueryRespDto;
import com.sunyard.woopay.service.core.api.feign.CoreFeign;
import com.sunyard.woopay.service.core.dto.req.OrganInfoQueryDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * @Description 提现
 * @Author : zyf
 * @Date : 2021/11/28 09:44
 * @Version : 1.0
 */
@Slf4j
@Service("acctWithdrawService")
public class AcctWithdrawServiceImpl extends AbstractCommonReqService<AcctWithdrawReqDto> {

    @Autowired(required = false)
    private AccountServiceFeign accountServiceFeign;

    @Autowired(required = false)
    private CoreFeign coreFeign;

    @Autowired
    private WoopayOrderFeign woopayOrderFeign;

    @Autowired
    @Qualifier("snowflakeSequence")
    private Sequence sequence;

    @Override
    public void bizValidate(ApiReqDto request, AcctWithdrawReqDto reqContentDto, Map<String, Object> context) {
        // 根据信息来源做校验
        // 接口需要校验外部订单号, 不允许出现相同的提现订单， 出现失败使用新的外部订单号再次提交即可
        if (StringUtils.equals(reqContentDto.getOperatorSource(), "0")) {
            validateDuplicate(reqContentDto.getOutWithdrawId());
        } else {
            // 管理端发起需获取当前用户信息
            WoopayUser user = getUser();
            // 存入
            reqContentDto.setOperatorId(user.getId().toString());
            reqContentDto.setOperatorName(user.getUsername());
            // 管理控制台需要校验登录用户信息与提现信息是否一致
            if (!StringUtils.equals(user.getOrganId(), reqContentDto.getBlngSrcId()) || !StringUtils.equals(user.getOrganType(), reqContentDto.getBlngSrcTp())) {
                throw new AuthValidateException(com.sunyard.woopay.common.core.util.enums.OrderPayDealError.USER_NO_AUTH);
            }
        }
        R<CoreOrganInfo> r = coreFeign.queryOrgInfoByCondition(OrganInfoQueryDto.build(reqContentDto.getBlngSrcTp(), reqContentDto.getBlngSrcId()));
        if (r.isFail() || r.getData() == null) {
            throw new BusinessProcessFailException(SystemError.UNKNOWN_ERROR.getCode(), r.getMsg());
        }
        context.put("coreOrganInfo", r.getData());
        R<BankAcctBindInfo> rr = accountServiceFeign.queryById(reqContentDto.getBindLogId(), SecurityConstants.FROM_IN);
        if (rr.isFail() || rr.getData() == null) {
            throw new BusinessProcessFailException(SystemError.UNKNOWN_ERROR.getCode(), rr.getMsg());
        }
        context.put("bankAcctBindInfo", rr.getData());
        // 所有来源需校验账户余额---当前流程首次判断余额是否足够(高并发时不可靠, 所以在账户中心还有一次控制)
        R<BookQueryRespDto> resp = accountServiceFeign.findElecBook(new BookQueryReqDto(reqContentDto.getBlngSrcId(), AcctBookTypeEnum.RECV_BOOK.getCode()), SecurityConstants.FROM_IN);
        if (resp.isFail() || resp.getData() == null) {
            throw new BusinessProcessFailException(SystemError.UNKNOWN_ERROR.getCode(), resp.getMsg());
        }
        BookQueryRespDto bookQueryRespDto = resp.getData();
        if (!StringUtils.equals(AcctBookStatusEnum.NORMAL.getCode(), bookQueryRespDto.getStatus())) {
            throw new BusinessProcessFailException("ACCT_BOOK_STATUS_NOT_NORMAL", "账户状态异常, 请联系管理员");
        }
        // 可提现金额
        BigDecimal usableAmt = bookQueryRespDto.getUsableAmt();
        // 发起提现金额
        BigDecimal actionAmt = new BigDecimal(reqContentDto.getAmt());
        if (actionAmt.compareTo(usableAmt) == 1) {
            throw new BusinessProcessFailException("USABLE_AMT_NOT_ENOUGH", "可提现金额不足");
        }
        context.put("bookQueryRespDto", bookQueryRespDto);
    }

    private WoopayUser getUser() {
        WoopayUser user = SecurityUtils.getUser();
        if (user == null || user.getId() == null || StringUtils.isEmpty(user.getId().toString())) {
            throw new AuthValidateException(com.sunyard.woopay.common.core.util.enums.OrderPayDealError.USER_NOT_LOGIN);
        }
        return user;
    }

    private void validateDuplicate(String outOrderId) {
        R<OrderLogFund> r = woopayOrderFeign.queryWithdraw(outOrderId);
        if (r.isFail()) {
            log.error("查询提现订单失败, 应答码[{}], 应答信息[{}]", r.getCode(), r.getMsg());
            // 查询失败, 订单服务异常
            throw new BusinessProcessFailException(SystemError.UNKNOWN_ERROR.getCode(), r.getMsg());
        }
        if (r.getData() != null) {
            // 查询失败, 订单服务异常
            throw new BusinessProcessFailException(com.sunyard.woopay.common.core.util.enums.OrderPayDealError.REQ_ORDID_IS_REPEAT);
        }
    }

    @Override
    public ApiRespDto doBiz(ApiReqDto request, AcctWithdrawReqDto reqContentDto, Map<String, Object> context) {
        // 参数校验时查询的账簿信息
        BookQueryRespDto bookQueryRespDto = (BookQueryRespDto) context.get("bookQueryRespDto");
        CoreOrganInfo coreOrganInfo = (CoreOrganInfo) context.get("coreOrganInfo");
        BankAcctBindInfo bankAcctBindInfo = (BankAcctBindInfo) context.get("bankAcctBindInfo");
        // 组装提现订单
        OrderLogFund orderLogFund = pack(request, reqContentDto, bookQueryRespDto, coreOrganInfo, bankAcctBindInfo);
        R<Boolean> r = woopayOrderFeign.saveWithdraw(orderLogFund);
        if (r.isFail() || !r.getData()) {
            log.error("订单服务下单-(提现)失败:{}", r.getMsg());
            throw new BusinessProcessFailException(SystemError.UNKNOWN_ERROR.getCode(), r.getMsg());
        }
        // 下单成功后先去账户中心扣除提现金额
//        accountServiceFeign.tradeAcctRecord()
//        saveAcctWithdraw(withdrawElecBook, reqContentDto);

        //调通道前置接口去提现
        // TODO: 2021/12/1

        return null;
    }

    private OrderLogFund pack(ApiReqDto request, AcctWithdrawReqDto reqContentDto, BookQueryRespDto bookQueryRespDto, CoreOrganInfo coreOrganInfo, BankAcctBindInfo bankAcctBindInfo) {
        String orderId = sequence.nextNo();
        OrderLogFundBuilder builder = OrderLogFundBuilder.init()
                .orderId(orderId)
                .outOrderId(StringUtils.equals(reqContentDto.getOperatorSource(), "0") ? reqContentDto.getOutWithdrawId() : orderId)
                .actionType("1")
                .requestDate(request.getReqDate())
                .requestTime(request.getReqTime())
                .blngSrcTp(reqContentDto.getBlngSrcTp())
                .blngSrcId(reqContentDto.getBlngSrcId())
                .acctNo(bookQueryRespDto.getAcctNo())
                .bookType(bookQueryRespDto.getBookType())
                .bookNo(bookQueryRespDto.getBookNo())
                .actionAmt(new BigDecimal(reqContentDto.getAmt()).setScale(2));
        if (StringUtils.equals(reqContentDto.getWithdrawType(), "0")) {
            // 快速到账
            switch (coreOrganInfo.getUserType()) {
                case "12":
                    // 企业快速提现
                    builder.feeAmt(new BigDecimal("2.00"));
                    break;
                case "13":
                    // 个体快速提现
                    builder.feeAmt(new BigDecimal("0.40"));
                    break;
                default:
                    break;
            }

        } else {
            // 普通到账
            switch (coreOrganInfo.getUserType()) {
                case "12":
                    // 企业快速提现
                    builder.feeAmt(new BigDecimal("1.00"));
                    break;
                case "13":
                    // 个体快速提现
                    builder.feeAmt(new BigDecimal("0.20"));
                    break;
                default:
                    break;
            }
        }
        return builder.bkAcctId(reqContentDto.getBindLogId())
                .bkAcctNo(bankAcctBindInfo.getBankAcctNo())
                .operatorSource(reqContentDto.getOperatorSource())
                .operatorId(reqContentDto.getOperatorId())
                .operatorName(reqContentDto.getOperatorName())
                .bankId(bankAcctBindInfo.getBankId())
                .reserve1(reqContentDto.getWithdrawType())
                .build();

    }

    //在订单中心生成提现订单
    private void saveAcctWithdraw(ElecBookBatchQueryRespDto.ElecBook withdrawElecBook, AcctWithdrawReqDto reqContentDto) {
        OrderLogWithdraw orderLogWithdraw = new OrderLogWithdraw();
        orderLogWithdraw.setOrderId("");//订单编号
        orderLogWithdraw.setOutOrderId(reqContentDto.getOutWithdrawId());//外部订单编号
        orderLogWithdraw.setRequestTime(LocalDateTime.now());//请求时间
        orderLogWithdraw.setBizScenes("06");//支付场景-提现
        orderLogWithdraw.setBlngSrcTp(reqContentDto.getBlngSrcTp());//所属源类型
        orderLogWithdraw.setBlngSrcId(reqContentDto.getBlngSrcId());//所属源编号
        orderLogWithdraw.setAcctNo(reqContentDto.getAcctNo());//账簿号
//		orderLogWithdraw.setAmt(reqContentDto.getAmt());//提现金额
        orderLogWithdraw.setBkAcctId(reqContentDto.getBindLogId());//银行收款账户编号
        orderLogWithdraw.setCurrency("CNY");//币种
        orderLogWithdraw.setOrderStatus("00");//订单状态-已受理
        orderLogWithdraw.setCreatedTime(LocalDateTime.now());//创建时间
        //调用订单中心提现订单创建接口
        // TODO: 2021/12/8
    }


}
