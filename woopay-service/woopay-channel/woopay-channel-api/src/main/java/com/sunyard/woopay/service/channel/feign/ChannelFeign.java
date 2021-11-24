package com.sunyard.woopay.service.channel.feign;

import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.service.channel.dto.*;
import com.sunyard.woopay.service.channel.dto.request.*;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import payment.api.tx.aggregate.*;
import payment.api.tx.enrollment.Tx7703Response;
import payment.api.tx.enrollment.Tx7704Response;
import payment.api.tx.foundationaccount.*;
import payment.api.tx.gatheringaccredit.Tx2734Response;
import payment.api.tx.gatheringaccredit.Tx2735Response;
import payment.api.tx.gatheringaccredit.Tx2751Response;
import payment.api.tx.payroll.Tx4600Response;
import payment.api.tx.statement.Tx1850Response;

public interface ChannelFeign {


    /**
     * @Method: photoCopyCollect
     * @Description: 影印件采集接口
     */
    @RequestMapping("/photoCopyCollect")
    ResponseDto<Tx4600Response> photoCopyCollect(@RequestBody PhotoCopyCollectDto copyCollectDto);

    /**
     * @Method: cardBind
     * @Description: 绑卡接口
     */
    @RequestMapping("/cardBind")
    ResponseDto<Tx4611Response> cardBind(@RequestBody CardBindDto cardBindDto);

    /**
     * @Method: cardBindConfirm
     * @Description: 绑卡确认接口
     */
    @RequestMapping("/cardBindConfirm")
    ResponseDto<Tx4613Response> cardBindConfirm(@RequestBody CardBindConfirmDto cardBindConfirmDto);

    /**
     * @Method: openAccount
     * @Description: 开户接口
     */
    @RequestMapping("/openAccount")
    ResponseDto<Tx4601Response> openAccount(@RequestBody OpenAccountDto openAccountDto);

    /**
     * @Method: accountOrCardQuery
     * @Description: 开户/绑卡查询
     */
    @RequestMapping("/accountOrCardQuery")
    ResponseDto<Tx4616Response> accountOrCardQuery(@RequestBody AccountOrCardQueryDto accountOrCardQueryDto);

    /**
     * @Method: accountOrCardQuery
     * @Description: 充值
     */
    @RequestMapping("/recharge")
    ResponseDto<Tx4641Response> recharge(@RequestBody RechargeDto rechargeDto);

    /**
     * @Method: withDrawal
     * @Description: 提现
     */
    @RequestMapping("/withDrawal")
    ResponseDto<Tx4643Response> withDrawal(@RequestBody WithDrawalDto withDrawalDto);

    /**
     * @Method: rechargeOrWithDrawalQuery
     * @Description: 充值/提现查询
     */
    @RequestMapping("/rechargeOrWithDrawalQuery")
    ResponseDto<Tx4663Response> rechargeOrWithDrawalQuery(@RequestBody RechargeOrWithDrawalQueryDto rechargeOrWithDrawalQueryDto);

    /**
     * @Method: balanceFreezeOrUnfreeze
     * @Description: 余额冻结/解冻
     */
    @RequestMapping("/balanceFreezeOrUnfreeze")
    ResponseDto<Tx4663Response> balanceFreezeOrUnfreeze(@RequestBody BalanceFreezeOrUnfreezeDto balanceFreezeOrUnfreezeDto);

    /**
     * @Method: balanceFreezeOrUnfreeze
     * @Description: 余额冻结/解冻查询
     */
    @RequestMapping("/balanceFreezeOrUnfreezeQuery")
    ResponseDto<Tx4664Response> balanceFreezeOrUnfreezeQuery(@RequestBody BalanceFreezeOrUnfreezeQueryDto balanceFreezeOrUnfreezeQueryDto);

    /**
     * @Method: payApi
     * @Description: 交易API
     */
    @RequestMapping("/payApi")
    ResponseDto<Tx5011Response> payApi(@RequestBody PayApiDto payApiDto);

    /**
     * @Method: orderColse
     * @Description: 订单关闭
     */
    @RequestMapping("/orderColse")
    ResponseDto<Tx5014Response> orderColse(@RequestBody OrderColseDto orderColseDto);

    /**
     * @Method: quickPaymentConf
     * @Description: 快捷支付确认（短信验证）
     */
    @RequestMapping("/quickPaymentConf")
    public ResponseDto<Tx5015Response> quickPaymentConf(@RequestBody QuickPaymentConfDto quickPaymentConfDto);

    /**
     * @Method: PayQuery
     * @Description: 支付查询
     */
    @RequestMapping("/payQuery")
    ResponseDto<Tx5016Response> payQuery(@RequestBody PayQueryDto payQueryDto);

    /**
     * @Method: refund
     * @Description: 退款
     */
    @RequestMapping("/refund")
    ResponseDto<Tx5021Response> refund(@RequestBody RefundDto refundDto);

    /**
     * @Method: refundQuery
     * @Description: 退款查询
     */
    @RequestMapping("/refundQuery")
    ResponseDto<Tx5026Response> refundQuery(@RequestBody RefundQueryDto refundQueryDto);

    /**
     * @Method: delayAccount
     * @Description: 延迟分账
     */
    @RequestMapping("/delayAccount")
    ResponseDto<Tx5031Response> delayAccount(@RequestBody DelayAccountDto delayAccountDto);

    /**
     * @Method: delayAccountQuery
     * @Description: 延迟分账查询
     */
    @RequestMapping("/delayAccountQuery")
    ResponseDto<Tx5036Response> delayAccountQuery(@RequestBody DelayAccountQueryDto delayAccountQueryDto);

    /**
     * @Method: userTradePermQuery
     * @Description: 用户交易权限查询
     */
    @RequestMapping("/userTradePermQuery")
    ResponseDto<Tx4695Response> userTradePermQuery(@RequestBody UserTradePermQueryDto userTradePermQueryDto);

    /**
     * @Method: statementDownload
     * @Description: 对账单下载
     */
    @RequestMapping("/statementDownload")
    public ResponseDto<Tx1850Response> statementDownload(@RequestBody StatementDownloadDto statementDownloadDto);

    /**
     * @Method: signApply
     * @Description: 用户签约申请
     */
    @RequestMapping("/signApply")
    ResponseDto<Tx7703Response> signApply(@RequestBody SignApplyDto signApplyDto);

    /**
     * @Method: signStatusQuery
     * @Description: 用户签约状态查询
     */
    @RequestMapping("/signStatusQuery")
    ResponseDto<Tx7704Response> signStatusQuery(@RequestBody SignStatusQuerySto signStatusQuerySto);

    /**
     * @Method: merchantIntoPiece
     * @Description: 商户进件
     */
    @RequestMapping("/merchantIntoPiece")
    ResponseDto<Tx2734Response> merchantIntoPiece(@RequestBody MerchantIntoPieceDto merchantIntoPieceDto);

    /**
     * @Method: merchantIntoPieceQuery
     * @Description: 商户进件状态查询
     */
    @RequestMapping("/merchantIntoPieceQuery")
    ResponseDto<Tx2735Response> merchantIntoPieceQuery(@RequestBody MerchantIntoPieceQueryDto merchantIntoPieceQueryDto);

    /**
     * @Method: cardBinQuery
     * @Description: 卡binc查询
     */
    @RequestMapping("/cardBinQuery")
    ResponseDto<Tx2751Response> cardBinQuery(@RequestBody CardBinQueryDto cardBinQueryDto);

    /**
     * @Method: userInfoQuery
     * @Description: 用户信息查询
     */
    @RequestMapping("/userInfoQuery")
    ResponseDto<Tx4691Response> userInfoQuery(@RequestBody UserInfoQueryDto userInfoQueryDto);

    /**
     * @Method: userAccountQuery
     * @Description: 用户账户明细查询
     */
    @RequestMapping("/userAccountQuery")
    ResponseDto<Tx4692Response> userAccountQuery(@RequestBody UserAccountQueryDto userAccountQueryDto);

    /**
     * @Method: bankAccountBindQuery
     * @Description: 绑定银行账户查询
     */
    @RequestMapping("/bankAccountBindQuery")
    ResponseDto<Tx4693Response> bankAccountBindQuery(@RequestBody BankAccountBindQueryDto bankAccountBindQueryDto);

    /**
     * @Method: elecReceiptDownload
     * @Description: 电子回单下载
     */
    @RequestMapping("/elecReceiptDownload")
    ResponseDto<Tx4698Response> elecReceiptDownload(@RequestBody EelecReceiptDownloadDto eelecReceiptDownloadDto);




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
