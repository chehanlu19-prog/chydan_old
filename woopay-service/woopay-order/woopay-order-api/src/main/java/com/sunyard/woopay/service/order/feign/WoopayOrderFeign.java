package com.sunyard.woopay.service.order.feign;

import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.data.entity.*;
import com.sunyard.woopay.service.order.dto.req.*;
import com.sunyard.woopay.service.order.dto.req.order.OrderLinkCustomerReqDto;
import com.sunyard.woopay.service.order.dto.resp.GalleryCreateRespDto;
import com.sunyard.woopay.service.order.dto.resp.PayOrderQueryInfoRespDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author li.xiang
 * @program: woopay
 * @description: 订单feign服务
 * @date 2021-11-29 10:56:45
 * @Version 1.0
 */
@Component
@FeignClient(value = "woopay-order-biz", contextId = "99")
public interface WoopayOrderFeign {

	/**
	 * 修改支付订单流水表
	 *
	 * @param reqDto
	 * @return
	 */
	@PostMapping("/ord/pay/update")
	R updateById(@RequestBody PayOrderUpdateReqDto reqDto);

	/**
	 * 修改支付订单流水表
	 *
	 * @param reqDto 有From_in
	 * @return
	 */
	@PostMapping("/ord/pay/update")
	R updateByIdAddFromIn(@RequestBody PayOrderUpdateReqDto reqDto, @RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 恢复源还款订单流水表
	 *
	 * @return
	 */
	@PostMapping(value = "/ord/repay/update")
	R updateRepayOrder(@RequestBody PayOrderUpdateReqDto reqDto);

	/**
	 * 创建支付订单流水表
	 *
	 * @param reqDto
	 * @return
	 */
	@PostMapping("/ord/pay/create")
	R payOrderCreate(@RequestBody PayOrderCreateReqDto reqDto);

	/**
	 * 查询支付订单流水表
	 *
	 * @param reqDto
	 * @return
	 */
	@PostMapping("/ord/pay/query")
	R payOrderQuery(@RequestBody PayOrderQueryReqDto reqDto);

	/**
	 * 查询支付订单流水表
	 *
	 * @param reqDto
	 * @return
	 */
	@PostMapping("/ord/pay/query/info")
	R payOrderQueryInfo(@RequestBody PayOrderQueryReqDto reqDto);

	@PostMapping("/ord/pay/query/info")
	R payOrderQueryInfoAddFromIn(@RequestBody PayOrderQueryReqDto reqDto, @RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 查询支付订单列表
	 *
	 * @param reqDto
	 * @return
	 */
	@PostMapping("/ord/pay/query/batch")
	R payOrderQueryBatch(@RequestBody PayOrdQryBatchReqDto reqDto);

	/**
	 * 支付结果通知
	 *
	 * @param reqDto
	 * @return
	 */
	@PostMapping("/ord/pay/result/notify")
	R payResultNotify(@RequestBody PayResultnNotifyReqDto reqDto);

	/**
	 * 创建支付订单调整记录表
	 *
	 * @param reqDto
	 * @return
	 */
	@PostMapping("/ord/adjust/create")
	R payAdjustCreate(@RequestBody AdjustCreateReqDto reqDto);

	/**
	 * 创建还款订单调整记录表
	 *
	 * @param reqDto
	 * @return
	 */
	@PostMapping("/order/adjust/create")
	R repayAdjustCreate(@RequestBody AdjustCreateReqDto reqDto);

	/**
	 * 更新订单调整流水表
	 *
	 * @param reqDto
	 * @return
	 */
	@PostMapping("/ord/adjust/update")
	R updateAdjustById(@RequestBody AdjustUpdateReqDto reqDto);

	/**
	 * 根据调整流水号查调整流水表
	 *
	 * @return
	 */
	@PostMapping(value = "/ord/query/adjust/mk")
	R<List<OrderLogAdjust>> queryByAdjustMkId(@RequestParam("adjustMktId") String adjustMktId);

	/**
	 * 创建订单支付通道流水表
	 *
	 * @param reqDto
	 * @return
	 */
	@PostMapping("/ord/gallery/create")
	R<GalleryCreateRespDto> galleryCreate(@RequestBody GalleryCreateReqDto reqDto);

	/**
	 * 更新订单支付通道流水表
	 *
	 * @param reqDto
	 * @return
	 */
	@PostMapping("/ord/gallery/update")
	R galleryLogUpdate(@RequestBody GalleryLogUpdateReqDto reqDto);

	/**
	 * 查询订单支付通道流水表
	 *
	 * @param reqDto
	 * @return
	 */
	@PostMapping("/ord/gallery/query")
	R galleryLogQuery(@RequestBody GalleryLogQueryReqDto reqDto);

	/**
	 * 用户订单列表查询
	 *
	 * @param reqDto
	 * @return
	 */
	@PostMapping("/ord/cust/list/query")
	R custOrderListQuery(@RequestBody QueryReqDto reqDto);

	/**
	 * 订单退款
	 *
	 * @param reqDto
	 * @return
	 */
	@PostMapping("/order/invoke/refund")
	R invokeRefund(@RequestBody InvokeRefundReqDto reqDto);

	/**
	 * 退款订单查询
	 *
	 * @return
	 */
	@PostMapping("/order/refund/query")
	R queryOrderRefund(@RequestBody OrderRefundQueryReqDto req);

	/**
	 * 还款订单创建
	 *
	 * @return
	 */
	@PostMapping("/order/repayment/create")
	R orderRepaymentCreate(@RequestBody OrderPaymentCreateReqDto req);

	/**
	 * 根据外部订单号查询充值订单
	 *
	 * @param outOrderId
	 * @return
	 */
	@RequestMapping(value = "/orderlogfund/recharge/query")
	R<OrderLogFund> queryRecharge(@RequestParam("outOrderId") String outOrderId);

	@PostMapping(value = "/orderlogfund/recharge/save")
	R<Boolean> saveOrderLogFund(@RequestBody OrderLogFund orderLogFund);

	@PostMapping(value = "/orderlogfund/recharge/update")
	R<Boolean> updateOrderLogFund(@RequestBody OrderLogFund orderLogFund);

	/**
	 * 对账支付订单查询
	 *
	 * @param pageQueryRecon
	 * @param from
	 * @return
	 */
	@PostMapping(value = "/ord/pay/recon/page/query")
	R<List<OrderLogPay>> payOrderReconQuery(@RequestBody OrderReconQueryReqDto pageQueryRecon, @RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 对账退款订单查询
	 *
	 * @param pageQueryRecon
	 * @param from
	 * @return
	 */
	@PostMapping(value = "/order/refund/recon/page/query")
	R<List<OrderLogRefund>> refundOrderReconQuery(@RequestBody OrderReconQueryReqDto pageQueryRecon, @RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 还款订单查询
	 *
	 * @param req
	 * @return
	 */
	@PostMapping(value = "/order/repay/query/info")
	R rePayOrderQueryInfo(@RequestBody PayOrderQueryReqDto req);

	/**
	 * 通过还款计划查询员订单信息
	 *
	 * @param
	 * @return
	 */
	@PostMapping(value = "/ord/pay/query/repay/plan")
	R<OrderLogPay> payOrderQueryByPlanId(@RequestBody String repayPlanId);


	/**
	 * 查询静态码支付订单流水表---校验订单
	 *
	 * @param reqDto
	 * @return
	 */
	@PostMapping("/ord/pay/static/query")
	R payStaticOrderQuery(@RequestBody PayStaticOrderQueryReqDto reqDto);


	/**
	 * 创建静态码支付订单流水表
	 *
	 * @param reqDto
	 * @return
	 */
	@PostMapping("/ord/pay/static/create")
	R payStaticOrderCreate(@RequestBody PayStaticOrderCreateReqDto reqDto);

	/**
	 * 查询静态码支付订单流水表
	 *
	 * @param reqDto
	 * @return
	 */
	@PostMapping("/ord/pay/static/query/info")
	R payStaticOrderQueryInfo(@RequestBody PayStaticOrderQueryReqDto reqDto);

	@RequestMapping(value = "/orderlogfund/withdraw/query")
	R<OrderLogFund> queryWithdraw(@RequestParam("outOrderId") String outOrderId);


	@PostMapping(value = "/orderlogfund/withdraw/save")
	R<Boolean> saveWithdraw(@RequestBody OrderLogFund orderLogFund);

	@PostMapping(value = "/orderlogfund/withdraw/update")
	R<Boolean> updateWithdraw(@RequestBody OrderLogFund orderLogFund);

	/**
	 * 根据订单号主动查询支付结果
	 *
	 * @return
	 */
	@PostMapping(value = "/ord/query/pay/result")
	R<PayOrderQueryInfoRespDto> queryPayResult(@RequestParam("orderId") String orderId);

	/**
	 * 根据订单号查询已调整的营调整流水
	 *
	 * @return
	 */
	@PostMapping(value = "/ord/query/mkt/result")
	R<List<OrderLogAdjust>> queryByOrderId(@RequestParam("orderId") String orderId);

	/**
	 * 查询还款订单列表
	 *
	 * @return
	 */
	@PostMapping(value = "/ord/repay/query/list")
	R<List<OrderLogPay>> queryRepayList(@RequestParam("orderId") String orderId);

	/**
	 * 调上上签接口
	 *
	 * @return
	 */
	@PostMapping(value = "/order/eseal/bestSign")
	R bestSign(@RequestBody BestSignReqDto reqDto, @RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 上上签下载签章图片至文件服务器
	 *
	 * @return
	 */
	@PostMapping(value = "/order/eseal/signatureImageDownload")
	R signatureImageDownload(@RequestParam("account") String account);

	/**
	 * 根据订单id,下载分期合同
	 *
	 * @return
	 */

	@PostMapping(value = "/ordercontractinfo/contract/downloadByOrder")
	R<String> downloadByOrder(@RequestBody ContractFIleReqDto apiReqContractDto, @RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 根据分期合同id,下载分期合同
	 *
	 * @return
	 */
	@PostMapping(value = "/ordercontractinfo/contract/downloadByContract")
	R<String> downloadByContract(@RequestBody TsContractReqDto tsContractReqDto, @RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 根据用户id,查询用户的分期合同列表
	 *
	 * @return
	 */
	@PostMapping(value = "/ordercontractinfo/queryPageByCustomer")
	R<List<OrderContractInfo>> queryTsPageByCustomer(@RequestBody QueryTsContractReqDto queryTsContractReqDto);

	/**
	 * 批量下载企业签章信息
	 *
	 * @return
	 */
	@PostMapping("/order/eseal/download/batch")
	R<List<AcctEsealEntInfo>> downloadEntEsealBatch(@RequestBody List<AcctEsealEntInfo> list, @RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 更新看板数据
	 */
	@PostMapping("/databoard/saveOrUpdate")
	R saveDataBoard(@RequestBody DataboradUpdateReqDto reqDto, @RequestHeader(SecurityConstants.FROM) String from);

	/**
	 * 根据id修改订单表放款状态
	 * @param
	 * @return
	 */
	@PostMapping("/orderlogpay/update/deposit/loan/status")
	 R updateDepositStatusById(@RequestBody PayOrderQueryReqDto dto,@RequestHeader(SecurityConstants.FROM) String from);


	/**
	 *根据订单号查询订单信息
	 * @param
	 * @param from
	 * @return
	 */

	@PostMapping("/orderlogpay/query/order/totalAmt")
	R<OrderLogPay> queryTotalAmtById(@RequestBody PayOrderQueryReqDto dto,@RequestHeader(SecurityConstants.FROM) String from);

	@PostMapping("/orderlogpay/setCusotmer")
	R customerOrder(@RequestBody OrderLinkCustomerReqDto reqDto, @RequestHeader(SecurityConstants.FROM) String from);
}
