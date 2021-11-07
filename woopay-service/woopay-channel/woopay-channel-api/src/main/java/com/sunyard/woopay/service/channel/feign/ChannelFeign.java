package com.sunyard.woopay.service.channel.feign;

import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.service.channel.dto.*;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;

public interface ChannelFeign {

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
