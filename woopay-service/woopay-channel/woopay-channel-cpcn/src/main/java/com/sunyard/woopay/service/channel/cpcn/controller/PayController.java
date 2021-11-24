//package com.sunyard.woopay.service.channel.cpcn.controller;
//
//import com.sunyard.woopay.common.core.dto.ResponseDto;
//import com.sunyard.woopay.common.security.annotation.Inner;
//import com.sunyard.woopay.service.channel.cpcn.manager.PayManager;
//import com.sunyard.woopay.service.channel.dto.*;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.web.bind.annotation.RequestBody;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RestController;
//
///**
// * @author hongfu
// * @version 1.0
// * @date 2021/7/7 19:40
// */
//@Slf4j
//@RestController
//@RequestMapping
//public class PayController {
//	@Autowired
//	private PayManager payManager;
//
//	/**
//	 * 聚合扫码支付接口
//	 * @param scanPayReqDto
//	 * @return
//	 */
//	@Inner(value = false)
//	@RequestMapping("/scanCodePay")
//	public ResponseDto<ScanPayRespDto> scanCodePay(@RequestBody ScanPayReqDto scanPayReqDto) {
//		return payManager.scanPay(scanPayReqDto);
//	}
//
//
//	/**
//	 * 支付订单查询接口
//	 * @param orderQueryReqDto
//	 * @return
//	 */
//	@Inner(value = false)
//	@RequestMapping("/orderQuery")
//	public ResponseDto<OrderQueryRespDto> orderQuery(@RequestBody OrderQueryReqDto orderQueryReqDto) {
//		return payManager.orderQuery(orderQueryReqDto);
//	}
//
//	/**
//	 * 支付退款接口接口
//	 * @param orderRefundReqDto
//	 * @return
//	 */
//	@Inner(value = false)
//	@RequestMapping("/refund")
//	ResponseDto<OrderRefundRespDto> refund(@RequestBody OrderRefundReqDto orderRefundReqDto) {
//		return payManager.refund(orderRefundReqDto);
//	}
//
//
//	/**
//	 * 退款订单查询
//	 *
//	 * @param ordRefQueryReqDto
//	 * @return
//	 */
//	@Inner(false)
//	@RequestMapping("/ordRfdQuery")
//	ResponseDto<OrdRfdQueryRespDto> orderRfdQuery(@RequestBody OrdRefQueryReqDto ordRefQueryReqDto){
//		return payManager.orderRfdQuery(ordRefQueryReqDto);
//	}
//
//	/**
//	 * 关闭订单
//	 *
//	 * @param orderCloseReqDto
//	 * @return
//	 */
//	@Inner(false)
//	@RequestMapping("/orderClose")
//	public ResponseDto<OrderCloseRespDto> orderClose(@RequestBody OrderCloseReqDto orderCloseReqDto){
//		return payManager.orderClose(orderCloseReqDto);
//	}
//
//	/**
//	 * 跳转支付---app
//	 * @param appPayReqDto
//	 * @return
//	 */
//	@Inner(value = false)
//	@RequestMapping("/appPay")
//	public ResponseDto jumpPayApp(@RequestBody AppPayReqDto appPayReqDto) {
//		return payManager.jumpPayApp(appPayReqDto);
//	}
//
//	/**
//	 * 跳转支付--h5、小程序
//	 * @param h5PayReqDto
//	 * @return
//	 */
//	@Inner(value = false)
//	@RequestMapping("/h5Pay")
//	public ResponseDto jumpPayH5(@RequestBody H5PayReqDto h5PayReqDto) {
//		return payManager.jumpPayH5(h5PayReqDto);
//	}
//
//	/**
//	 * 跳转支付--公众号/生活号
//	 * @param pubPayReqDto
//	 * @return
//	 */
//	@Inner(value = false)
//	@RequestMapping("/pubPay")
//	public ResponseDto jumpPayPub(@RequestBody PubPayReqDto pubPayReqDto) {
//		return payManager.jumpPayPub(pubPayReqDto);
//	}
//
////	/**
////	 * 跳转支付--小程序
////	 * @param h5PayReqDto
////	 * @return
////	 */
////	@Inner(value = false)
////	@RequestMapping("/jumpPayMini")
////	public ResponseDto jumpPayMini(@RequestBody H5PayReqDto h5PayReqDto) {
////		return payManager.jumpPayMini(h5PayReqDto);
////	}
//}
