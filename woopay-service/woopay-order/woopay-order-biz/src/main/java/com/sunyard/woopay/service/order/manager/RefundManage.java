package com.sunyard.woopay.service.order.manager;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.constant.enums.OrderStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.RefundStatusEnum;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.OrderLogAdjust;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.data.entity.OrderLogRefund;
import com.sunyard.woopay.service.order.dto.req.InvokeRefundReqDto;
import com.sunyard.woopay.service.order.dto.req.OrderRefundQueryReqDto;
import com.sunyard.woopay.service.order.dto.resp.InvokeRefundRespDto;
import com.sunyard.woopay.service.order.dto.resp.OrderRefundQueryRespDto;
import com.sunyard.woopay.service.order.service.OrderLogAdjustService;
import com.sunyard.woopay.service.order.service.OrderLogPayService;
import com.sunyard.woopay.service.order.service.OrderLogRefundService;
import com.sunyard.woopay.service.order.transactional.ExecuteRefundCreate;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.klock.annotation.Klock;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * @description: 订单退款
 * @author: ali.lv
 * @create: 2021/11/30 9:44 上午
 **/
@Slf4j
@Service
@AllArgsConstructor
public class RefundManage {

    @Autowired
    @Qualifier("snowflakeSequence")
    private Sequence sequence;

    @Autowired(required = false)
    private ExecuteRefundCreate executeRefundCreate;

    private final OrderLogPayService orderLogPayService;
    private final OrderLogRefundService orderLogRefundService;
    private final OrderLogAdjustService orderLogAdjustService;

    /**
     * 订单退款
     * 1 判断订单是否符合退款条件
     * 2 生成退款订单
     * 3 返回退款订单信息
     *
     * @param reqDto
     * @return
     */
	@Klock(keys = {"#reqDto.orderId"})
    public R invokeRefund(InvokeRefundReqDto reqDto) {
        try {
            //1.入参校验
            reqDto.validateParam();
            InvokeRefundRespDto invokeRefundRespDto = new InvokeRefundRespDto();
            //2.根据源支付订单号，源外部订单号查询支付订单流水号
            OrderLogPay orderLogPay = orderLogPayService.queryByOrderId(reqDto.getOrderId(), reqDto.getOutOrderId());
            if (orderLogPay == null) {
                return R.failed("未查询到订单信息！");
            }
            if (StringUtils.equals("01", reqDto.getSource())) {
                //判重 根据外部订单号查询退款订单表，
                QueryWrapper queryWrapper = new QueryWrapper();
                queryWrapper.eq("out_refund_id", reqDto.getOutRefundId());
                List<OrderLogRefund> outRefundedList = orderLogRefundService.list(queryWrapper);
                if (outRefundedList != null) {
                    for (OrderLogRefund refunded : outRefundedList) {
                        if (refunded.getRefundId().equals(refunded.getPrntRefundId())) {
							if(!reqDto.getOrderId().equals(refunded.getRefundOriOrderId())){
								log.info("重复的外部退款订单，原支付订单号与当前上送的原支付订单号不一致！");
								return R.failed("外部退款订单号【"+reqDto.getOutRefundId()+"】重复！");
							}
							BeanUtils.copyProperties(refunded, invokeRefundRespDto);
                            invokeRefundRespDto.setOrderId(refunded.getRefundOriOrderId());
                            return R.ok(invokeRefundRespDto);
                        }
                    }
                }
                if (orderLogPay.getOrderStatus().equals(OrderStatusEnum.REFUND_SUCCESS.getCode())) { //6 已退款
                    return R.failed("原支付订单已退款完成，不能重复发起退款！");
                } else if (!orderLogPay.getOrderStatus().equals(OrderStatusEnum.PAY_SUCCESS.getCode())) {//3 已完成
                    return R.failed("原支付订单未完成支付，不能发起退款！");
                }
            }

            //判重 根据源订单号查询退款订单表，
            QueryWrapper queryWrapper1 = new QueryWrapper();
            queryWrapper1.eq("refund_ori_order_id", orderLogPay.getOrderId());
            List<OrderLogRefund> refundedList = orderLogRefundService.list(queryWrapper1);
            if (refundedList != null) {
                for (OrderLogRefund refunded1 : refundedList) {
                    if (refunded1.getRefundId().equals(refunded1.getPrntRefundId())) {
                        if (refunded1.getRefundStatus().equals(RefundStatusEnum.WAIT_REFUND.getCode())
                                || refunded1.getRefundStatus().equals(RefundStatusEnum.REFUNDING.getCode())) {
                            return R.failed("原支付订单号：" + orderLogPay.getOrderId() + "的退款已受理，请等待后台处理！");
                        }
                        if (refunded1.getRefundStatus().equals(RefundStatusEnum.REFUND_SUCCESS.getCode())) {
                            return R.failed("原支付订单已退款完成，不能重复发起退款！");
                        }
                    }
                }
            }
            //创建退款订单，及退款子订单
			OrderLogRefund orderLogRefund = executeRefundCreate.executeRefundCreate(reqDto, orderLogPay);
            BeanUtils.copyProperties(orderLogRefund, invokeRefundRespDto);
            invokeRefundRespDto.setOrderId(orderLogRefund.getRefundOriOrderId());
			invokeRefundRespDto.setOrderShRefundAmt(orderLogRefund.getOrderShRefundAmt().toString());
            return R.ok(invokeRefundRespDto);
        } catch (Exception e) {
			log.error("订单退款失败", e);
			return R.failed(RespCode.FAIL.value(), e.getMessage());
        }
    }

    /**
     * 根据所属源订单号查询订单调整记录
     *
     * @param orderId
     * @return
     */
    public List<OrderLogAdjust> queryAdjustInfoByOrderId(String orderId) {
        //根据订单号查询营销
        QueryWrapper wrapper = new QueryWrapper();
        wrapper.eq("order_id", orderId);
        List<OrderLogAdjust> orderLogAdjustList = orderLogAdjustService.list(wrapper);
        return orderLogAdjustList;
    }

    /**
     * 退款订单查询
     *
     * @param reqDto
     * @return
     */
    public R queryOrderRefund(OrderRefundQueryReqDto reqDto) {
        try {
            //参数校验
            reqDto.validateParam();
            //根据退款订单号，或外部退款订单号查询退款订单表
            QueryWrapper wrapper = new QueryWrapper();
            if (StringUtils.isNotEmpty(reqDto.getOutRefundId())) {
                wrapper.eq("out_refund_id", reqDto.getOutRefundId());
            }
            if (StringUtils.isNotEmpty(reqDto.getRefundId())) {
                wrapper.eq("prnt_refund_id", reqDto.getRefundId());
            }
            List<OrderLogRefund> list = orderLogRefundService.list(wrapper);
            if (list.isEmpty()) {
                return R.failed("未查询到退款订单信息！");
            }
            //组返回参数
            OrderRefundQueryRespDto orderRefundQueryRespDto = new OrderRefundQueryRespDto();
            List<OrderRefundQueryRespDto.RefundDetail> refundDetailList = new ArrayList<>();
            for (OrderLogRefund logRefund : list) {
                //获取父退款订单记录
                if (logRefund.getPrntRefundId().equals(logRefund.getRefundId())) {
                    BeanUtils.copyProperties(logRefund, orderRefundQueryRespDto);
                    orderRefundQueryRespDto.setCreatedTime(logRefund.getCreatedTime().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")));
                    //查询商家应退金额
                    log.info("退款信息查询调用支付订单查询入参{}" + logRefund.getRefundOriOrderId());
                    OrderLogPay orderLogPay = orderLogPayService.getById(logRefund.getRefundOriOrderId());
                    if (null == orderLogPay) {
                        return R.failed("未查询到源订单信息");
                    }
                    log.info("退款信息查询调用支付订单查询出参{}" + orderLogPay);
                    if (null != orderLogPay.getMerchantActualAmt()) {
                        String mchRefundAmt = orderLogPay.getMerchantActualAmt().toString();
                        orderRefundQueryRespDto.setMchRefundAmt(new BigDecimal(mchRefundAmt));
                    } else {
                        //商家分账金额
                        BigDecimal spiltAmt = orderLogPay.getPlatFeeAmt().add(orderLogPay.getGalleryFeeAmt()).add(orderLogPay.getRefundPreAmt());
                        //商家到账金额
                        orderRefundQueryRespDto.setMchRefundAmt(orderLogPay.getOrderSumAmt().subtract(spiltAmt));
                    }
                    continue;
                }
                //获取子退款订单记录
                OrderRefundQueryRespDto.RefundDetail refundDetail = new OrderRefundQueryRespDto.RefundDetail();
                BeanUtils.copyProperties(logRefund, refundDetail);
                refundDetail.setSubRefundId(logRefund.getRefundId());
                refundDetail.setCreatedTime(logRefund.getCreatedTime().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")));
                refundDetail.setUpdatedTime(logRefund.getUpdatedTime().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")));
                refundDetail.setReqTime(logRefund.getReqTime().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")));
                refundDetailList.add(refundDetail);
            }
            orderRefundQueryRespDto.setRfndDetailList(refundDetailList);
            return R.ok(orderRefundQueryRespDto);
        } catch (Exception e) {
            log.error("查询退款订单信息，处理异常失败！！！", e);
            return R.failed(RespCode.FAIL.value(), e.getMessage());
        }
    }

}
