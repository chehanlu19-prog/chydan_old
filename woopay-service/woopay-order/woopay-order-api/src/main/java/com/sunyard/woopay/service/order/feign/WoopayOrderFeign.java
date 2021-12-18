package com.sunyard.woopay.service.order.feign;

import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.data.entity.OrderLogFund;
import com.sunyard.woopay.service.order.dto.req.*;
import com.sunyard.woopay.service.order.dto.resp.GalleryCreateRespDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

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

    /**
     * 查询支付订单列表
     *
     * @param reqDto
     * @return
     */
    @PostMapping("/ord/pay/batch")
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
     * 创建订单调整记录表
     *
     * @param reqDto
     * @return
     */
    @PostMapping("/ord/adjust/create")
    R adjustCreate(@RequestBody AdjustCreateReqDto reqDto);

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
	 * @param reqDto
	 * @return
	 */
	@PostMapping("/ord/gallery/query")
	R galleryLogQuery(@RequestBody GalleryLogQueryReqDto reqDto,@RequestHeader(SecurityConstants.FROM) String from);

	/**
     * 用户订单列表查询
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
    @PostMapping("/order/payment/create")
    R orderRepaymentCreate(@RequestBody OrderPaymentCreateReqDto req);

    /**
     * 根据外部订单号查询充值订单
     *
     * @param outOrderId
     * @return
     */
    @PostMapping(value = "/order/recharge/query")
    R<OrderLogFund> queryRecharge(@RequestParam("outOrderId") String outOrderId);

    @PostMapping(value = "/order/recharge/save")
    R<Boolean> saveOrderLogFund(@RequestBody OrderLogFund orderLogFund);

    @PostMapping(value = "/order/recharge/update")
    R<Boolean> updateOrderLogFund(OrderLogFund orderLogFund);
}
