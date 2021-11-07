package com.sunyard.woopay.service.account.feign;

import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.service.account.dto.provide.open.balanceAccts.BalanceAcctsQuerySysProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.open.balanceAccts.BalanceResetPwdProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.open.balanceAccts.BalanceSmsCodeProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.open.balanceAccts.BalanceUpdatePwdProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.open.cusApplications.CusApplyProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.open.cusApplications.CusApplyQueryProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.open.cusApplications.CusSmsCodeProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.open.mchApplications.MchApplyProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.open.mchApplications.MchApplyQueryProvideReqDto;
import com.sunyard.woopay.service.account.dto.provide.trade.*;
import com.sunyard.woopay.service.account.dto.provide.upload.UploadImgProvideReqDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

/**
 * Created by Administrator on 2021/3/22 0022.
 */
@FeignClient(value = "woopay-account-biz", contextId = "10")
public interface OutAccountSystemApi {

    /**
     * 个人用户进件
     * @param reqDto
     * @return
     */
    @PostMapping("/apply/cusApply")
    ResponseDto sendPersonApplication(@RequestBody CusApplyProvideReqDto reqDto);

    /**
     * 个人用户进件结果查询
     * @param reqDto
     * @return
     */
    @PostMapping("/apply/cusApplyQuery")
    ResponseDto cusApplyQuery(@RequestBody CusApplyQueryProvideReqDto reqDto, @RequestHeader(SecurityConstants.FROM) String from);

    /**
     * 个人用户手机号验证
     * @param cusSmsCodeProvideReqDto
     * @return
     */
    @PostMapping("/apply/smscode")
    ResponseDto userApplySmsCode(@RequestBody CusSmsCodeProvideReqDto cusSmsCodeProvideReqDto);

    /**
     * 二级商户进件
     * @param mchApplyProvideReqDto
     * @return
     */
    @PostMapping("/apply/mchApply")
    ResponseDto sendMerchantApplication(@RequestBody MchApplyProvideReqDto mchApplyProvideReqDto);

    /**
     * 二级商户进件结果查询
     * @param reqDto
     * @return
     */
    @PostMapping("/apply/mchApplyQuery")
    ResponseDto mchApplyQuery(@RequestBody MchApplyQueryProvideReqDto reqDto, @RequestHeader(SecurityConstants.FROM) String from);

    /**
     * 图片上传
     * @param imgUploadProvideReqDto
     * @return
     */
    @PostMapping("/upload/img")
    ResponseDto uploadFile(@RequestBody UploadImgProvideReqDto imgUploadProvideReqDto);

    /**
     * 支付充值
     * @param depositsProvideReqDto
     * @return
     */
    @PostMapping("/deposit/create")
    ResponseDto deposit(@RequestBody DepositsProvideReqDto depositsProvideReqDto, @RequestHeader(SecurityConstants.FROM) String from);

    /**
     * 合并支付充值
     * @param combinedDepositsProvideReqDto
     * @param from
     * @return
     */
    @PostMapping("/deposit/combined/create")
    ResponseDto combinedDeposit(@RequestBody CombinedDepositsProvideReqDto combinedDepositsProvideReqDto, @RequestHeader(SecurityConstants.FROM) String from);

    /**
     * 合并支付充值查询
     * @param reqDto
     * @param from
     * @return
     */
    @PostMapping("/deposit/combined/query")
    ResponseDto combinedDepositQuery(@RequestBody CombinedDepositsQueryProvideReqDto reqDto, @RequestHeader(SecurityConstants.FROM) String from);


    /**
     * 合并支付担保下单
     * @param combinedGuaraProvideReqDto
     * @return
     */
    @PostMapping("/guarantee/combined/create")
    ResponseDto combinedGuaranteeDeposit(@RequestBody CombinedGuaranteeDepositProvideReqDto combinedGuaraProvideReqDto, @RequestHeader(SecurityConstants.FROM) String from);

    /**
     * 合并支付担保下单查询
     * @param reqDto
     * @param from
     * @return
     */
    @PostMapping("/guarantee/combined/query")
    ResponseDto combinedGuaranteeDepositQuery(@RequestBody CombinedGuaranteeQueryProvideReqDto reqDto, @RequestHeader(SecurityConstants.FROM) String from);


    /**
     * 担保确认
     * @param reqDto
     * @return
     */
    @PostMapping("/guarantee/confirm")
    ResponseDto guaranteeConfirm(@RequestBody GuaranteeConfirmProvideReqDto reqDto);

    /**
     * 退款
     * @param reqDto
     * @return
     */
    @PostMapping("/refund/create")
    ResponseDto refund(@RequestBody RefundProvideReqDto reqDto, @RequestHeader(SecurityConstants.FROM) String from);

    /**
     * 退款查询
     * @param reqDto
     * @return
     */
    @PostMapping("/refund/query")
    ResponseDto refundQuery(@RequestBody RefundQueryProvideReqDto reqDto, @RequestHeader(SecurityConstants.FROM) String from);

    /**
     * 合并支付担保确认
     * @param req
     * @return
     */
    @PostMapping("/guarantee/combined/confirm")
    ResponseDto combinedGuaranteeConfirm(@RequestBody CombinedDepositsConfirmProvideReqDto req);

    /**
     * 合并支付担保确认结果查询
     * @param req
     * @return
     */
    @PostMapping("/guarantee/combined/confirmQuery")
    ResponseDto combinedGuaranteeConfirmQuery(@RequestBody CombinedDepositsConfirmQueryProvideReqDto req);

    /**
     * 分账创建
     * @param req
     * @return
     */
    @PostMapping("/separate/account/query")
    ResponseDto separateAccountQuery(@RequestBody SeparateAccountQueryProvideReqDto req);

    /**
     * 分账创建
     * @param req
     * @return
     */
    @PostMapping("/separate/account/create")
    ResponseDto separateAccount(@RequestBody SeparateAccountProvideReqDto req);

    /**
     * 提现创建
     * @param withdrawalsProvideReqDto
     * @param from
     * @return
     */
    @PostMapping("/withdrawals/create")
    ResponseDto withdrawalsCreate(@RequestBody WithdrawalsProvideReqDto withdrawalsProvideReqDto, @RequestHeader(SecurityConstants.FROM) String from);

    /**
     * 提现查询
     * @param reqDto
     * @param from
     * @return
     */
    @PostMapping("/withdrawals/query")
    ResponseDto withdrawalsQuery(@RequestBody WithdrawalsQueryProvideReqDto reqDto, @RequestHeader(SecurityConstants.FROM) String from);

    /**
     * 电子账簿交易授权码重置-获取短信验证码
     * @param reqDto
     * @param from
     * @return
     */
    @PostMapping("/balance/resetPwd/smsCode")
    ResponseDto resetPwdSmsCode(@RequestBody BalanceSmsCodeProvideReqDto reqDto, @RequestHeader(SecurityConstants.FROM) String from);

    /**
     * 电子账簿交易授权码重置
     * @param reqDto
     * @param from
     * @return
     */
    @PostMapping("/balance/resetPassword")
    ResponseDto resetPassword(@RequestBody BalanceResetPwdProvideReqDto reqDto, @RequestHeader(SecurityConstants.FROM) String from);

    /**
     * 电子账簿交易授权码修改
     * @param reqDto
     * @param from
     * @return
     */
    @PostMapping("/balance/updatePassword")
    ResponseDto updatePassword(@RequestBody BalanceUpdatePwdProvideReqDto reqDto, @RequestHeader(SecurityConstants.FROM) String from);

    /**
     * 电子账簿查询
     * @param reqDto
     * @param from
     * @return
     */
    @PostMapping("/balanceAcctsSysQuery")
    ResponseDto queryBalanceData(@RequestBody BalanceAcctsQuerySysProvideReqDto reqDto, @RequestHeader(SecurityConstants.FROM) String from);

}
