package com.sunyard.woopay.service.channel.feign;

import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.service.channel.dto.request.*;
import com.sunyard.woopay.service.channel.dto.response.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

/**
 * @author wd
 * @program: woopay
 * @description: 中金B2C支付
 * @date 2021-07-27 09:35:12
 * @Version 1.0
 */
@FeignClient(value = "woopay-channel-cpcn", contextId = "333")
public interface CpcnServiceFeign {

    /**
     * @Method: photoCopyCollect
     * @Description: 影印件采集接口
     */
    @PostMapping("/photoCopyCollect")
    R<PhotoCopyCollectResDto> photoCopyCollect(@RequestBody PhotoCopyCollectDto copyCollectDto);

    /**
     * @Method: cardBind
     * @Description: 绑卡接口
     */
    @PostMapping("/cardBind")
    R<CardBindResDto> cardBind(@RequestBody CardBindDto cardBindDto);

    /**
     * @Method: cardBindConfirm
     * @Description: 绑卡确认接口
     */
    @PostMapping("/cardBindConfirm")
    R<CardBindConfirmResDto> cardBindConfirm(@RequestBody CardBindConfirmDto cardBindConfirmDto);

    /**
     * @Method: openAccount
     * @Description: 开户接口
     */
    @PostMapping("/openAccount")
    R<OpenAccountResDto> openAccount(@RequestBody OpenAccountDto openAccountDto);

    /**
     * @Method: accountOrCardQuery
     * @Description: 开户/绑卡查询
     */
    @PostMapping("/accountOrCardQuery")
    R<AccountOrCardQueryResDto> accountOrCardQuery(@RequestBody AccountOrCardQueryDto accountOrCardQueryDto, @RequestHeader(SecurityConstants.FROM) String from);

    /**
     * @Method: accountOrCardQuery
     * @Description: 充值
     */
    @PostMapping("/recharge")
    R<RechargeResDto> recharge(@RequestBody RechargeDto rechargeDto);

    /**
     * @Method: withDrawal
     * @Description: 提现
     */
    @PostMapping("/withDrawal")
    R<WithDrawalResDto> withDrawal(@RequestBody WithDrawalDto withDrawalDto);

    /**
     * @Method: rechargeOrWithDrawalQuery
     * @Description: 充值/提现查询
     */
    @PostMapping("/rechargeOrWithDrawalQuery")
    R<RechargeOrWithDrawalQueryResDto> rechargeOrWithDrawalQuery(@RequestBody RechargeOrWithDrawalQueryDto rechargeOrWithDrawalQueryDto, @RequestHeader(SecurityConstants.FROM) String from);

    /**
     * @Method: balanceFreezeOrUnfreeze
     * @Description: 余额冻结/解冻
     */
    @PostMapping("/balanceFreezeOrUnfreeze")
    R<BalanceFreezeOrUnfreezeResDto> balanceFreezeOrUnfreeze(@RequestBody BalanceFreezeOrUnfreezeDto balanceFreezeOrUnfreezeDto);

    /**
     * @Method: balanceFreezeOrUnfreeze
     * @Description: 余额冻结/解冻查询
     */
    @PostMapping("/balanceFreezeOrUnfreezeQuery")
    R<BalanceFreezeOrUnfreezeQueryResDto> balanceFreezeOrUnfreezeQuery(@RequestBody BalanceFreezeOrUnfreezeQueryDto balanceFreezeOrUnfreezeQueryDto);

    /**
     * @Method: payApi
     * @Description: 交易API
     */
    @PostMapping("/payApi")
    R<PayApiResDto> payApi(@RequestBody PayApiDto payApiDto,@RequestHeader(SecurityConstants.FROM) String from);

    /**
     * @Method: orderColse
     * @Description: 订单关闭
     */
    @PostMapping("/orderColse")
    R<OrderColseResDto> orderColse(@RequestBody OrderColseDto orderColseDto,@RequestHeader(SecurityConstants.FROM) String from);

    /**
     * @Method: quickPaymentConf
     * @Description: 快捷支付确认（短信验证）
     */
    @PostMapping("/quickPaymentConf")
    R<QuickPaymentConfResDto> quickPaymentConf(@RequestBody QuickPaymentConfDto quickPaymentConfDto);

    /**
     * @Method: PayQuery
     * @Description: 支付查询
     */
    @PostMapping("/payQuery")
    R<PayQueryResDto> payQuery(@RequestBody PayQueryDto payQueryDto,@RequestHeader(SecurityConstants.FROM) String from);

    /**
     * @Method: refund
     * @Description: 退款
     */
    @PostMapping("/refund")
    R<RefundResDto> refund(@RequestBody RefundDto refundDto,@RequestHeader(SecurityConstants.FROM) String from);

    /**
     * @Method: refundQuery
     * @Description: 退款查询
     */
    @PostMapping("/refundQuery")
    R<RefundQueryResDto> refundQuery(@RequestBody RefundQueryDto refundQueryDto,@RequestHeader(SecurityConstants.FROM) String from);

    /**
     * @Method: delayAccount
     * @Description: 延迟分账
     */
    @PostMapping("/delayAccount")
    R<DelayAccountResDto> delayAccount(@RequestBody DelayAccountDto delayAccountDto);

    /**
     * @Method: delayAccountQuery
     * @Description: 延迟分账查询
     */
    @PostMapping("/delayAccountQuery")
    R<DelayAccountQueryResDto> delayAccountQuery(@RequestBody DelayAccountQueryDto delayAccountQueryDto);

    /**
     * @Method: userTradePermQuery
     * @Description: 用户交易权限查询
     */
    @PostMapping("/userTradePermQuery")
    R<UserTradePermQueryResDto> userTradePermQuery(@RequestBody UserTradePermQueryDto userTradePermQueryDto);

    /**
     * @Method: statementDownload
     * @Description: 对账单下载
     */
    @PostMapping("/statementDownload")
    R<StatementDownloadResDto> statementDownload(@RequestBody StatementDownloadDto statementDownloadDto,@RequestHeader(SecurityConstants.FROM) String from);

    /**
     * @Method: signApply
     * @Description: 用户签约申请
     */
    @PostMapping("/signApply")
    R<SignApplyResDto> signApply(@RequestBody SignApplyDto signApplyDto);

    /**
     * @Method: signStatusQuery
     * @Description: 用户签约状态查询
     */
    @PostMapping("/signStatusQuery")
    R<SignStatusQueryResSto> signStatusQuery(@RequestBody SignStatusQuerySto signStatusQuerySto, @RequestHeader(SecurityConstants.FROM) String from);

    /**
     * @Method: merchantIntoPiece
     * @Description: 商户进件
     */
    @PostMapping("/merchantIntoPiece")
    R<MerchantIntoPieceResDto> merchantIntoPiece(@RequestBody MerchantIntoPieceDto merchantIntoPieceDto);

    /**
     * @Method: merchantIntoPieceQuery
     * @Description: 商户进件状态查询
     */
    @PostMapping("/merchantIntoPieceQuery")
    R<MerchantIntoPieceQueryResDto> merchantIntoPieceQuery(@RequestBody MerchantIntoPieceQueryDto merchantIntoPieceQueryDto, @RequestHeader(SecurityConstants.FROM) String from);

    /**
     * @Method: cardBinQuery
     * @Description: 卡binc查询
     */
    @PostMapping("/cardBinQuery")
    R<CardBinQueryResDto> cardBinQuery(@RequestBody CardBinQueryDto cardBinQueryDto);

    /**
     * @Method: userInfoQuery
     * @Description: 用户信息查询
     */
    @PostMapping("/userInfoQuery")
    R<UserInfoQuerResDto> userInfoQuery(@RequestBody UserInfoQueryDto userInfoQueryDto);

    /**
     * @Method: userAccountQuery
     * @Description: 用户账户明细查询
     */
    @PostMapping("/userAccountQuery")
    R<UserAccountQueryResDto> userAccountQuery(@RequestBody UserAccountQueryDto userAccountQueryDto);

    /**
     * @Method: bankAccountBindQuery
     * @Description: 绑定银行账户查询
     */
    @PostMapping("/bankAccountBindQuery")
    R<BankAccountBindQueryResDto> bankAccountBindQuery(@RequestBody BankAccountBindQueryDto bankAccountBindQueryDto);

    /**
     * @Method: elecReceiptDownload
     * @Description: 电子回单下载
     */
    @PostMapping("/elecReceiptDownload")
    R<EelecReceiptDownloadResDto> elecReceiptDownload(@RequestBody EelecReceiptDownloadDto eelecReceiptDownloadDto);

    
}
