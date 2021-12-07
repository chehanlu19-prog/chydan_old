package com.sunyard.woopay.service.channel.feign;

import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.service.channel.dto.*;
import com.sunyard.woopay.service.channel.dto.request.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;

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
    R photoCopyCollect(@RequestBody PhotoCopyCollectDto copyCollectDto);

    /**
     * @Method: cardBind
     * @Description: 绑卡接口
     */
    @PostMapping("/cardBind")
    R cardBind(@RequestBody CardBindDto cardBindDto);

    /**
     * @Method: cardBindConfirm
     * @Description: 绑卡确认接口
     */
    @PostMapping("/cardBindConfirm")
    R cardBindConfirm(@RequestBody CardBindConfirmDto cardBindConfirmDto);

    /**
     * @Method: openAccount
     * @Description: 开户接口
     */
    @PostMapping("/openAccount")
    R openAccount(@RequestBody OpenAccountDto openAccountDto);

    /**
     * @Method: accountOrCardQuery
     * @Description: 开户/绑卡查询
     */
    @PostMapping("/accountOrCardQuery")
    R accountOrCardQuery(@RequestBody AccountOrCardQueryDto accountOrCardQueryDto);

    /**
     * @Method: accountOrCardQuery
     * @Description: 充值
     */
    @PostMapping("/recharge")
    R recharge(@RequestBody RechargeDto rechargeDto);

    /**
     * @Method: withDrawal
     * @Description: 提现
     */
    @PostMapping("/withDrawal")
    R withDrawal(@RequestBody WithDrawalDto withDrawalDto);

    /**
     * @Method: rechargeOrWithDrawalQuery
     * @Description: 充值/提现查询
     */
    @PostMapping("/rechargeOrWithDrawalQuery")
    R rechargeOrWithDrawalQuery(@RequestBody RechargeOrWithDrawalQueryDto rechargeOrWithDrawalQueryDto);

    /**
     * @Method: balanceFreezeOrUnfreeze
     * @Description: 余额冻结/解冻
     */
    @RequestMapping("/balanceFreezeOrUnfreeze")
    R balanceFreezeOrUnfreeze(@RequestBody BalanceFreezeOrUnfreezeDto balanceFreezeOrUnfreezeDto);

    /**
     * @Method: balanceFreezeOrUnfreeze
     * @Description: 余额冻结/解冻查询
     */
    @RequestMapping("/balanceFreezeOrUnfreezeQuery")
    R balanceFreezeOrUnfreezeQuery(@RequestBody BalanceFreezeOrUnfreezeQueryDto balanceFreezeOrUnfreezeQueryDto);

    /**
     * @Method: payApi
     * @Description: 交易API
     */
    @RequestMapping("/payApi")
    R payApi(@RequestBody PayApiDto payApiDto);

    /**
     * @Method: orderColse
     * @Description: 订单关闭
     */
    @RequestMapping("/orderColse")
    R orderColse(@RequestBody OrderColseDto orderColseDto);

    /**
     * @Method: quickPaymentConf
     * @Description: 快捷支付确认（短信验证）
     */
    @RequestMapping("/quickPaymentConf")
    R quickPaymentConf(@RequestBody QuickPaymentConfDto quickPaymentConfDto);

    /**
     * @Method: PayQuery
     * @Description: 支付查询
     */
    @RequestMapping("/payQuery")
    R payQuery(@RequestBody PayQueryDto payQueryDto);

    /**
     * @Method: refund
     * @Description: 退款
     */
    @RequestMapping("/refund")
    R refund(@RequestBody RefundDto refundDto);

    /**
     * @Method: refundQuery
     * @Description: 退款查询
     */
    @RequestMapping("/refundQuery")
    R refundQuery(@RequestBody RefundQueryDto refundQueryDto);

    /**
     * @Method: delayAccount
     * @Description: 延迟分账
     */
    @RequestMapping("/delayAccount")
    R delayAccount(@RequestBody DelayAccountDto delayAccountDto);

    /**
     * @Method: delayAccountQuery
     * @Description: 延迟分账查询
     */
    @RequestMapping("/delayAccountQuery")
    R delayAccountQuery(@RequestBody DelayAccountQueryDto delayAccountQueryDto);

    /**
     * @Method: userTradePermQuery
     * @Description: 用户交易权限查询
     */
    @RequestMapping("/userTradePermQuery")
    R userTradePermQuery(@RequestBody UserTradePermQueryDto userTradePermQueryDto);

    /**
     * @Method: statementDownload
     * @Description: 对账单下载
     */
    @RequestMapping("/statementDownload")
    R statementDownload(@RequestBody StatementDownloadDto statementDownloadDto);

    /**
     * @Method: signApply
     * @Description: 用户签约申请
     */
    @RequestMapping("/signApply")
    R signApply(@RequestBody SignApplyDto signApplyDto);

    /**
     * @Method: signStatusQuery
     * @Description: 用户签约状态查询
     */
    @PostMapping("/signStatusQuery")
    R signStatusQuery(@RequestBody SignStatusQuerySto signStatusQuerySto);

    /**
     * @Method: merchantIntoPiece
     * @Description: 商户进件
     */
    @PostMapping("/merchantIntoPiece")
    R merchantIntoPiece(@RequestBody MerchantIntoPieceDto merchantIntoPieceDto);

    /**
     * @Method: merchantIntoPieceQuery
     * @Description: 商户进件状态查询
     */
    @PostMapping("/merchantIntoPieceQuery")
    R merchantIntoPieceQuery(@RequestBody MerchantIntoPieceQueryDto merchantIntoPieceQueryDto);

    /**
     * @Method: cardBinQuery
     * @Description: 卡binc查询
     */
    @RequestMapping("/cardBinQuery")
    R cardBinQuery(@RequestBody CardBinQueryDto cardBinQueryDto);

    /**
     * @Method: userInfoQuery
     * @Description: 用户信息查询
     */
    @RequestMapping("/userInfoQuery")
    R userInfoQuery(@RequestBody UserInfoQueryDto userInfoQueryDto);

    /**
     * @Method: userAccountQuery
     * @Description: 用户账户明细查询
     */
    @RequestMapping("/userAccountQuery")
    R userAccountQuery(@RequestBody UserAccountQueryDto userAccountQueryDto);

    /**
     * @Method: bankAccountBindQuery
     * @Description: 绑定银行账户查询
     */
    @RequestMapping("/bankAccountBindQuery")
    R bankAccountBindQuery(@RequestBody BankAccountBindQueryDto bankAccountBindQueryDto);

    /**
     * @Method: elecReceiptDownload
     * @Description: 电子回单下载
     */
    @RequestMapping("/elecReceiptDownload")
    R elecReceiptDownload(@RequestBody EelecReceiptDownloadDto eelecReceiptDownloadDto);




    /**
     * 支付宝生活号支付
     * @param pubPayReqDto
     * @return
     */
    @PostMapping("/pubPay")
    ResponseDto<PubPayRespDto> pubPay(@RequestBody PubPayReqDto pubPayReqDto);

    /**
     * 支付宝网页支付
     * @param h5PayReqDto
     * @return
     */
    @PostMapping("/h5Pay")
    ResponseDto<H5PayRespDto> h5Pay(@RequestBody H5PayReqDto h5PayReqDto);

    /**
     * 支付宝App支付
     * @param appPayReqDto
     * @return
     */
    @PostMapping("/appPay")
    ResponseDto<AppPayRespDto> appPay(@RequestBody AppPayReqDto appPayReqDto);

    /**
     * 支付宝网页支付
     * @param h5PayReqDto
     * @return
     */
    @RequestMapping("/pagePay")
    ResponseDto<H5PayRespDto> pagePay(@RequestBody H5PayReqDto h5PayReqDto);

    /**
     * 订单退款
     * @param orderRefundReqDto
     * @return
     */
    @RequestMapping("/refund")
    ResponseDto<OrderRefundRespDto> refund(@RequestBody OrderRefundReqDto orderRefundReqDto, @RequestHeader(SecurityConstants.FROM) String from);

    /**
     * 退款订单查询
     *
     * @param ordRefQueryReqDto
     * @return
     */
    @RequestMapping("/ordRfdQuery")
    ResponseDto<OrdRfdQueryRespDto> orderRfdQuery(@RequestBody OrdRefQueryReqDto ordRefQueryReqDto, @RequestHeader(SecurityConstants.FROM) String from);

    /**
     * 订单查询
     *
     * @param orderQueryReqDto
     * @return
     */
    @RequestMapping("/orderQuery")
    ResponseDto<OrderQueryRespDto> orderQuery(@RequestBody OrderQueryReqDto orderQueryReqDto);

    /**
     * 扫码支付
     * @param scanPayReqDto
     * @return
     */
    @RequestMapping("/scanCodePay")
    ResponseDto<ScanPayRespDto> scanCodePay(@RequestBody ScanPayReqDto scanPayReqDto);

    /**
     * 订单关闭
     * @param orderCloseReqDto
     * @return
     */
    @PostMapping("/orderClose")
    ResponseDto<OrderCloseRespDto> orderClose(@RequestBody OrderCloseReqDto orderCloseReqDto);

}
