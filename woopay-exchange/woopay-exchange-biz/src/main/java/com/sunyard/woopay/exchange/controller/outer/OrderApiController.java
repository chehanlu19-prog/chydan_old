package com.sunyard.woopay.exchange.controller.outer;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.kuye.chydan.service.order.dto.resp.orderbizinfo.PayingQueryOrderRespDto;
import com.kuye.chydan.service.order.dto.resp.orderbizinfo.QueryByAppRespDto;
import com.kuye.chydan.service.order.dto.resp.repay.CreateOverdueRepayRespDto;
import com.kuye.chydan.service.order.dto.resp.repay.CreateRepayRespDto;
import com.sunyard.woopay.common.core.dto.NewApiReqDto;
import com.sunyard.woopay.common.core.dto.NewApiRespDto;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.common.sign.annotation.NewApiSign;
import com.sunyard.woopay.exchange.dto.core.customer.CustomerLoginReqDto;
import com.sunyard.woopay.exchange.dto.core.customer.CustomerLoginResDto;
import com.sunyard.woopay.exchange.dto.discount.DiscountReqDto;
import com.sunyard.woopay.exchange.dto.order.create.CreatePayOrderReqDto;
import com.sunyard.woopay.exchange.dto.order.create.CreateStaticPayOrderReqDto;
import com.sunyard.woopay.exchange.dto.order.create.CreateUnionPayOrderReqDto;
import com.sunyard.woopay.exchange.dto.payment.FirstPayWXReqDto;
import com.sunyard.woopay.exchange.dto.order.query.FirstPayResultQueryReqDto;
import com.sunyard.woopay.exchange.dto.order.query.PayingQueryOrderReqDto;
import com.sunyard.woopay.exchange.dto.order.query.QueryByAppReqDto;
import com.sunyard.woopay.exchange.dto.order.repay.CreateOverdueReqDto;
import com.sunyard.woopay.exchange.dto.order.repay.CreateRepayReqDto;
import com.sunyard.woopay.exchange.manager.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * @description:支付接口
 * @author: ali.lv
 * @create: 2022/8/16 3:52 下午
 **/
@Slf4j
@RequestMapping(value = "/exchange/")
@RestController
public class OrderApiController {

	@Autowired
	private FirstPayResultQueryManager firstPayResultQueryManager;

	@Autowired
	private CustomerLoginManager customerLoginManager;

	@Autowired
	private CreateOrderManager createOrderManager;

	@Autowired
	private DiscountManager discountManager;

	@Autowired
	private PayingQueryManager payingQueryManager;


	@Autowired
	private CreateRepayManager createRepayManager;

	@Autowired
	private FirstPayWXMananger firstPayWXMananger;

	/**
	 * 首款支付结果查询
	 *
	 * @param reqDto
	 * @return
	 */
	@NewApiSign
	@Inner(value = false)
	@PostMapping(value = "order/firstpay/result/query")
	public NewApiRespDto<String> FirstPayResultQuery(@RequestBody NewApiReqDto<FirstPayResultQueryReqDto> reqDto) {
		log.info("首款支付结果查询请求参数:{}", JSON.toJSON(reqDto));
		return firstPayResultQueryManager.firstPayResultQuery(reqDto.getContent());
	}


	/**
	 * 线上订单创建
	 *
	 * @param reqDto
	 * @return
	 */
	@NewApiSign
	@Inner(value = false)
	@PostMapping(value = "order/pay/precreate")
	public NewApiRespDto<String> payPrecreate(@RequestBody NewApiReqDto<CreatePayOrderReqDto> reqDto) {
		log.info("线上订单创建请求参数:{}", JSON.toJSON(reqDto));
		return createOrderManager.createOrderOnline(reqDto);
	}

	/**
	 * 线下订单创建
	 *
	 * @param reqDto
	 * @return
	 */
	@NewApiSign
	@Inner(value = false)
	@PostMapping(value = "order/static/precreate")
	public NewApiRespDto<String> staticPrecreate(@RequestBody NewApiReqDto<CreateStaticPayOrderReqDto> reqDto) {
		log.info("线下订单预创建请求参数:{}", JSON.toJSON(reqDto));
		return createOrderManager.createOrderOffline(reqDto);
	}

	/**
	 * 订单创建
	 *
	 * @param reqDto
	 * @return
	 */
	@NewApiSign
	@Inner(value = false)
	@PostMapping(value = "order/pay/unifiedOrder")
	public NewApiRespDto<String> payUnifiedorder(@RequestBody NewApiReqDto<CreateUnionPayOrderReqDto> reqDto) {
		log.info("统一订单创建请求参数:{}", JSON.toJSON(reqDto));
		return createOrderManager.createOrderUnifiedOrder(reqDto);
	}

	@NewApiSign
	@Inner(value = false)
	@PostMapping(value = "core/customer/login")
	public NewApiRespDto<CustomerLoginResDto> customerLogin(@RequestBody NewApiReqDto<CustomerLoginReqDto> reqDto) {
		log.info("用户登录请求:{}", JSON.toJSON(reqDto));
		return customerLoginManager.service(reqDto.getContent());
	}

	/**
	 * 首款营销调整
	 */
	@NewApiSign
	@Inner(value = false)
	@PostMapping(value = "order/pay/adjust")
	public NewApiRespDto<String> payDiscount(@RequestBody NewApiReqDto<DiscountReqDto> reqDto) {
		log.info("首款营销调整请求参数:{}", JSON.toJSON(reqDto));
		return discountManager.payDiscount(reqDto.getContent());
	}

	/**
	 * 用户订单列表查询
	 * @param dto
	 * @return
	 */
	@NewApiSign
	@Inner(value = false)
	@PostMapping("/order/pay/paging/query")
	public NewApiRespDto<List<PayingQueryOrderRespDto.OrderInfo>> payingQuery(@RequestBody NewApiReqDto<PayingQueryOrderReqDto> dto) {
		log.info("用户订单列表查询:{}", JSON.toJSON(dto));
		return payingQueryManager.payingQuery(dto.getContent());
	}

	/**
	 * 支付订单查询—小程序
	 * @param dto
	 * @return
	 */
	@NewApiSign
	@Inner(value = false)
	@PostMapping("/order/pay/queryByApp")
	public NewApiRespDto<QueryByAppRespDto> queryByApp(@RequestBody NewApiReqDto<QueryByAppReqDto> dto) {
		log.info("支付订单查询—小程序:{}", JSON.toJSON(dto));
		return payingQueryManager.queryOrderByApp(dto);
	}

	/**
	 * 合同列表查询
	 */
	@NewApiSign
	@Inner(value = false)
	@PostMapping("/or")
	// TODO: 2022/8/25 入参出参和manager待写
	public NewApiRespDto contract(@RequestBody NewApiReqDto dto) {
		log.info("合同列表查询:{}", JSON.toJSON(dto));
		return null;
	}

	/**
	 * 尾款单创建
	 *
	 * @param reqDto
	 * @return
	 */
	@NewApiSign
	@Inner(value = false)
	@PostMapping(value = "order/repayment/precreate")
	public NewApiRespDto<CreateRepayRespDto> repaymentCreate(@RequestBody NewApiReqDto<CreateRepayReqDto> reqDto) {
		log.info("单笔尾单创建请求参数:{}", JSON.toJSON(reqDto));
		return createRepayManager.repaymentCreate(reqDto);
	}

	/**
	 * 逾期尾款单创建
	 *
	 * @param reqDto
	 * @return
	 */
	@NewApiSign
	@Inner(value = false)
	@PostMapping(value = "order/overdue/precreate")
	public NewApiRespDto<CreateOverdueRepayRespDto> overdueCreate(@RequestBody NewApiReqDto<CreateOverdueReqDto> reqDto) {
		log.info("逾期尾单创建请求参数:{}", JSON.toJSON(reqDto));
		return createRepayManager.overdueCreate(reqDto);
	}


	/**
	 * 首款微信支付
	 * @param reqDto
	 * @return
	 */
	@NewApiSign
	@Inner(value = false)
	@PostMapping(value = "order/firstpay/wx")
	public NewApiRespDto<JSONObject> firstPayWX(@RequestBody NewApiReqDto<FirstPayWXReqDto> reqDto, HttpServletRequest request) {
		log.info("请求地址为:{}:{}",request.getRemoteAddr(),request.getHeader("x-forwarded-for"));
		log.info("首款微信支付请求参数:{}", JSON.toJSON(reqDto));
		reqDto.getContent().getDeviceInfo().setIp(request.getRemoteAddr());
		return firstPayWXMananger.firstPayWx(reqDto);
	}

}
