package com.sunyard.woopay.exchange.controller.outer;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.kuye.chydan.common.core.constant.Page;
import com.kuye.chydan.service.order.dto.WaitPayAmountDto;
import com.kuye.chydan.service.order.dto.resp.contract.QueryContractRespDto;
import com.kuye.chydan.service.order.dto.resp.orderbizinfo.FullPayQueryRespDto;
import com.kuye.chydan.service.order.dto.resp.orderbizinfo.OrderInfoListRespDto;
import com.kuye.chydan.service.order.dto.resp.orderbizinfo.QueryByAppRespDto;
import com.kuye.chydan.service.order.dto.resp.orderbizinfo.QueryByMchRespDto;
import com.kuye.chydan.service.order.dto.resp.repay.CreateOverdueRepayRespDto;
import com.kuye.chydan.service.order.dto.resp.repay.CreateRepayRespDto;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.NewApiReqDto;
import com.sunyard.woopay.common.core.dto.NewApiRespDto;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.common.sign.annotation.ApiSign;
import com.sunyard.woopay.common.sign.annotation.NewApiSign;
import com.sunyard.woopay.exchange.dto.*;
import com.sunyard.woopay.exchange.dto.core.customer.CustomerLoginReqDto;
import com.sunyard.woopay.exchange.dto.core.customer.CustomerLoginResDto;
import com.sunyard.woopay.exchange.dto.discount.DiscountReqDto;
import com.sunyard.woopay.exchange.dto.discount.PayDiscountResDto;
import com.sunyard.woopay.exchange.dto.discount.RepayDiscountReq;
import com.sunyard.woopay.exchange.dto.order.close.ColseOrderReqDto;
import com.sunyard.woopay.exchange.dto.order.close.OrderCallOffReqDto;
import com.sunyard.woopay.exchange.dto.order.create.CreateMallPayOrderReqDto;
import com.sunyard.woopay.exchange.dto.order.create.CreatePayOrderReqDto;
import com.sunyard.woopay.exchange.dto.order.create.CreateStaticPayOrderReqDto;
import com.sunyard.woopay.exchange.dto.order.create.CreateUnionPayOrderReqDto;
import com.sunyard.woopay.exchange.dto.order.query.FirstPayResultQueryReqDto;
import com.sunyard.woopay.exchange.dto.order.query.FullPayResQueryReqDto;
import com.sunyard.woopay.exchange.dto.order.query.PayingQueryOrderReqDto;
import com.sunyard.woopay.exchange.dto.order.query.QueryByAppReqDto;
import com.sunyard.woopay.exchange.dto.order.repay.*;
import com.sunyard.woopay.exchange.dto.payment.PaymentWXReqDto;
import com.sunyard.woopay.exchange.dto.payment.RepaymentWXReqDto;
import com.sunyard.woopay.exchange.dto.refund.QueryRefundOrderMchReqDto;
import com.sunyard.woopay.exchange.dto.refund.QueryRefundOrderMchRespDto;
import com.sunyard.woopay.exchange.dto.refund.RefundApplyReqDto;
import com.sunyard.woopay.exchange.dto.refund.RefundApplyRespDto;
import com.sunyard.woopay.exchange.dto.refund.old.RefundOrderReqDto;
import com.sunyard.woopay.exchange.dto.refund.old.RefundOrderRespDto;
import com.sunyard.woopay.exchange.manager.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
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
	private RepayResultQueryManager repayResultQueryManager;

	@Autowired
	private CreateRepayManager createRepayManager;

	@Autowired
	private RefundOrderManager refundOrderManager;

	@Autowired
	private UserContractManager userContractManager;

	@Autowired
	private PaymentWXMananger paymentWXMananger;

	@Autowired
	private QueryCustWaitRepayMchInfoManager queryCustWaitRepayMchInfoManager;

	@Autowired
	private RepaymentManager repaymentManager;

	@Autowired
	private SubscribeManager subscribeManager;

	@Autowired
	private MallCreateOrderManager mallCreateOrderManager;

	@Autowired
	private CloseOrderManager closeOrderManager;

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
	@ApiSign
	@Inner(value = false)
	@PostMapping(value = "order/pay/precreate")
	public ApiRespDto<String> payPrecreate(@RequestBody ApiReqDto<CreatePayOrderReqDto> reqDto) {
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
	public NewApiRespDto<PayDiscountResDto> payDiscount(@RequestBody NewApiReqDto<DiscountReqDto> reqDto) {
		log.info("首款营销调整请求参数:{}", JSON.toJSON(reqDto));
		return discountManager.payDiscount(reqDto.getContent());
	}

	/**
	 * 尾款营销调整
	 */
	@NewApiSign
	@Inner(value = false)
	@PostMapping(value = "order/repayment/adjust")
	public NewApiRespDto<PayDiscountResDto> repayDiscount(@RequestBody NewApiReqDto<RepayDiscountReq> reqDto) {
		log.info("尾款营销调整请求参数:{}", JSON.toJSON(reqDto));
		return discountManager.repayDiscount(reqDto.getContent());
	}

	/**
	 * 用户订单列表查询
	 *
	 * @param dto
	 * @return
	 */
	@NewApiSign
	@Inner(value = false)
	@PostMapping("/order/pay/paging/query")
	public NewApiRespDto<List<OrderInfoListRespDto>> payingQuery(@RequestBody NewApiReqDto<PayingQueryOrderReqDto> dto) {
		log.info("用户订单列表查询:{}", JSON.toJSON(dto));
		return payingQueryManager.payingQuery(dto.getContent());
	}

	/**
	 * 支付订单查询—小程序
	 *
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
	@PostMapping("/order/contract/queryByUser")
	public NewApiRespDto<Page<QueryContractRespDto>> contractQuery(@RequestBody NewApiReqDto<UserContractQueryReqDto> dto) {
		log.info("合同列表查询:{}", JSON.toJSON(dto));
		return userContractManager.getContractList(dto.getContent());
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
	 * 全额支付结果查询
	 *
	 * @param dto
	 * @return
	 */
	@NewApiSign
	@Inner(value = false)
	@PostMapping("/order/fullpay/result/query")
	public NewApiRespDto<FullPayQueryRespDto> queryFullPayRes(@RequestBody NewApiReqDto<FullPayResQueryReqDto> dto) {
		log.info("全额支付结果查询入参:{}", JSON.toJSON(dto));
		return payingQueryManager.fullPayResQuery(dto);
	}

	/**
	 * 订单退款（驿氪）
	 *
	 * @param reqDto
	 * @return
	 */
	@ApiSign
	@Inner(value = false)
	@PostMapping(value = "/order/refund")
	public ApiRespDto<RefundOrderRespDto> refundOrder(@RequestBody ApiReqDto<RefundOrderReqDto> reqDto) {
		log.info("订单退款请求参数:{}", JSON.toJSON(reqDto));
		return refundOrderManager.refundOrder(reqDto);
	}

	/**
	 * 订单退款（新商家）
	 *
	 * @param reqDto
	 * @return
	 */
	@NewApiSign
	@Inner(value = false)
	@PostMapping(value = "/order/refund/apply")
	public NewApiRespDto<RefundApplyRespDto> refundApply(@RequestBody NewApiReqDto<RefundApplyReqDto> reqDto) {
		log.info("订单退款请求参数:{}", JSON.toJSON(reqDto));
		return refundOrderManager.refundApply(reqDto);
	}
	/**
	 * 退款订单查询（驿氪）
	 *
	 * @param reqDto
	 * @return
	 */
	@ApiSign
	@Inner(value = false)
	@PostMapping(value = "/order/refund/query")
	public ApiRespDto<QueryRefundOrderMchRespDto> queryRefundOrder(@RequestBody ApiReqDto<QueryRefundOrderMchReqDto> reqDto) {
		log.info("退款订单查询请求参数:{}", JSON.toJSON(reqDto));
		return refundOrderManager.queryRefundOrder(reqDto);
	}
	/**
	 * 退款订单查询（新商家）
	 *
	 * @param reqDto
	 * @return
	 */
	@NewApiSign
	@Inner(value = false)
	@PostMapping(value = "/order/refund/query/merchant")
	public NewApiRespDto<QueryRefundOrderMchRespDto> queryRefundInfo(@RequestBody NewApiReqDto<QueryRefundOrderMchReqDto> reqDto) {
		log.info("退款订单查询请求参数:{}", JSON.toJSON(reqDto));
		return refundOrderManager.queryRefundInfo(reqDto);
	}
	/**
	 * 还款支付结果查询
	 *
	 * @param reqDto
	 * @return
	 */
	@NewApiSign
	@Inner(value = false)
	@PostMapping(value = "/order/repayment/result/query")
	public NewApiRespDto<QueryRepayResultResDto> repayResultQuery(@RequestBody NewApiReqDto<QueryRepayResultReqDto> reqDto) {
		log.info("还款支付结果查询:{}", JSON.toJSON(reqDto));
		return repayResultQueryManager.repayResultQuery(reqDto.getContent());
	}

	/**
	 * 还款订单查询
	 *
	 * @param reqDto
	 * @return
	 */
	@NewApiSign
	@Inner(value = false)
	@PostMapping(value = "/order/repayment/query")
	public NewApiRespDto<QueryRepayResDto> repaymentQuery(@RequestBody NewApiReqDto<QueryRepayResultReqDto> reqDto) {
		log.info("还款订单查询:{}", JSON.toJSON(reqDto));
		return repaymentManager.repaymentQuery(reqDto.getContent());
	}


	/**
	 * 首款微信支付
	 *
	 * @param reqDto
	 * @return
	 */
	@NewApiSign
	@Inner(value = false)
	@PostMapping(value = "order/firstpay/wx")
	public NewApiRespDto<JSONObject> firstPayWX(@RequestBody NewApiReqDto<PaymentWXReqDto> reqDto, HttpServletRequest request) {
		log.info("请求地址为:{}:{}", request.getRemoteAddr(), request.getHeader("x-forwarded-for"));
		log.info("首款微信支付请求参数:{}", JSON.toJSON(reqDto));
		reqDto.getContent().getDeviceInfo().setIp(request.getRemoteAddr());
		return paymentWXMananger.firstPayWx(reqDto);
	}

	/**
	 * 合同下载
	 */
	@NewApiSign
	@Inner(value = false)
	@PostMapping("/order/contract/download")
	public void contractDownload(@RequestBody NewApiReqDto<UserContractDownDto> dto, HttpServletResponse response) {
		log.info("合同下载:{}", JSON.toJSON(dto));
		userContractManager.downloadContract(dto.getContent(), response);
	}


	/**
	 * 全款微信支付
	 *
	 * @param reqDto
	 * @return
	 */
	@NewApiSign
	@Inner(value = false)
	@PostMapping(value = "order/fullpay/wx")
	public NewApiRespDto<JSONObject> fullPayWX(@RequestBody NewApiReqDto<PaymentWXReqDto> reqDto, HttpServletRequest request) {
		log.info("请求地址为:{}:{}", request.getRemoteAddr(), request.getHeader("x-forwarded-for"));
		log.info("全额微信支付请求参数:{}", JSON.toJSON(reqDto));
		reqDto.getContent().getDeviceInfo().setIp(request.getRemoteAddr());
		return paymentWXMananger.fullPayWx(reqDto);
	}


	/**
	 * 还款微信支付
	 *
	 * @param reqDto
	 * @return
	 */
	@NewApiSign
	@Inner(value = false)
	@PostMapping(value = "order/repayment/wx")
	public NewApiRespDto<JSONObject> repaymentWX(@RequestBody NewApiReqDto<RepaymentWXReqDto> reqDto, HttpServletRequest request) {
		log.info("请求地址为:{}:{}", request.getRemoteAddr(), request.getHeader("x-forwarded-for"));
		log.info("还款微信支付请求参数:{}", JSON.toJSON(reqDto));
		reqDto.getContent().getDeviceInfo().setIp(request.getRemoteAddr());
		return paymentWXMananger.repaymentWx(reqDto);
	}

	/**
	 * 根据客户待还款订单查询商户信息
	 */
	@NewApiSign
	@Inner(value = false)
	@PostMapping(value = "cust/waitrepay/mch/query")
	public NewApiRespDto<QueryCustWaitRepayMchInfoRespDto> queryCustWaitRepayMchInfo(@RequestBody NewApiReqDto<QueryCustWaitRepayMchInfoReqDto> reqDto) {
		log.info("根据客户待还款订单查询商户信息请求参数:{}", JSON.toJSON(reqDto));
		return queryCustWaitRepayMchInfoManager.queryCustWaitRepayMchInfo(reqDto.getContent());
	}

	/**
	 * 获取待还款总金额，最近一次待还款金额
	 */
	@NewApiSign
	@Inner(value = false)
	@PostMapping(value = "cust/waitrepay/getWaitPayAmount")
	public NewApiRespDto<WaitPayAmountDto> getWaitPayAmount(@RequestBody NewApiReqDto<QueryCustWaitRepayMchInfoReqDto> reqDto) {
		log.info("获取待还款总金额，最近一次待还款金额请求参数:{}", JSON.toJSON(reqDto));
		return payingQueryManager.getWaitPayAmount(reqDto.getContent());
	}

	/**
	 * @param reqDto
	 * @return
	 */
	@NewApiSign
	@Inner(value = false)
	@PostMapping(value = "subscribe")
	public NewApiRespDto<String> subscribe(@RequestBody NewApiReqDto<SubscribeReqDto> reqDto) {
		log.info("订阅通知请求参数:{}", JSON.toJSON(reqDto));
		return subscribeManager.subscribe(reqDto.getContent());
	}

	/**
	 * 外部订单查询
	 * @param reqDto
	 * @return
	 */
	@NewApiSign
	@Inner(value = false)
	@PostMapping(value = "order/pay/queryByMch")
	public NewApiRespDto<QueryByMchRespDto> queryOrderByMch(@RequestBody NewApiReqDto<QueryPayOrderReqDto> reqDto){
		log.info("商户查询订单支付结果：{}", JSON.toJSON(reqDto));
		return payingQueryManager.queryOrderByMch(reqDto.getContent());
	}

	/**
	 * 商场下单
	 *
	 * @param reqDto
	 * @return
	 */
	@NewApiSign
	@Inner(value = false)
	@PostMapping(value = "order/pay/mallFullPay")
	public NewApiRespDto<JSONObject> payMallFullPay(@RequestBody NewApiReqDto<CreateMallPayOrderReqDto> reqDto) {
		log.info("商城下单请求参数:{}", JSON.toJSON(reqDto));
		return mallCreateOrderManager.createMallOrder(reqDto);
	}

	@NewApiSign
	@Inner(value = false)
	@PostMapping(value = "order/pay/cancel")
	public NewApiRespDto merchantOrderClose(@RequestBody NewApiReqDto<ColseOrderReqDto> reqDto){
		log.info("商家订单关闭请求参数：{}",JSON.toJSON(reqDto));
		return closeOrderManager.merchantOrderClose(reqDto);
	}


    @NewApiSign
    @Inner(value = false)
    @PostMapping(value = "order/pay/callOff")
    public NewApiRespDto orderPayCallOff(@RequestBody NewApiReqDto<OrderCallOffReqDto> reqDto) {
        log.info("用户支付取消请求参数：{}", JSON.toJSON(reqDto));
        return closeOrderManager.orderPayCallOff(reqDto);
    }
}
