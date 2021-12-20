package com.sunyard.woopay.service.order.manager;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.constant.enums.GalleryOrderStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.OrderTypeEnum;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.data.entity.OrderLogGallery;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.data.entity.OrderLogRefund;
import com.sunyard.woopay.service.channel.dto.request.RefundDto;
import com.sunyard.woopay.service.channel.dto.response.RefundResDto;
import com.sunyard.woopay.service.channel.feign.CpcnServiceFeign;
import com.sunyard.woopay.service.order.exception.OrderException;
import com.sunyard.woopay.service.order.service.OrderLogGalleryService;
import com.sunyard.woopay.service.order.service.OrderLogPayService;
import com.sunyard.woopay.service.order.service.OrderLogRefundService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;

/**
 * @Description:
 * @Auther: li.xiang
 * @create: 2021/12/20
 */
@Slf4j
@Service
@AllArgsConstructor
public class ExecuteRefundGallery {

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Autowired(required = false)
	private IntoFeign intoFeign;

	@Autowired(required = false)
	private CpcnServiceFeign cpcnServiceFeign;

	@Autowired
	private ExecuteRefundSplit executeRefundSplit;

	@Autowired
	private RefundNotifyManager refundNotifyManager;

	private final OrderLogPayService orderLogPayService;
	private final OrderLogRefundService orderLogRefundService;
	private final OrderLogGalleryService orderLogGalleryService;

	/**
	 * 中金退款
	 * @return
	 */
	@Transactional(rollbackFor = {Exception.class} )
	public RefundResDto galleryRefund(OrderLogRefund orderLogRefund){
		try {
			//1.根据源支付订单号，源外部订单号查询支付订单流水号
			OrderLogPay orderLogPay =orderLogPayService.queryByOrderId(orderLogRefund.getRefundOriOrderId(),"");
			log.info("退款原订单信息：{}",orderLogPay);
			//根据订单号查原通道流水
			QueryWrapper queryWrapper = new QueryWrapper();
			queryWrapper.eq("order_id",orderLogPay.getOrderId());
			queryWrapper.eq("order_type","00");
			OrderLogGallery oriOrderLogGallery=orderLogGalleryService.getOne(queryWrapper);
			//创建通道流水
			OrderLogGallery orderLogGallery =orderLogGalleryCreate(orderLogRefund);
			if(!orderLogGalleryService.saveInfo(orderLogGallery)){
				log.info("登记通道流水表失败");
				throw new OrderException("登记通道流水表失败");
			}
			//更新通道流水为支付中
			boolean updateFlag = orderLogGalleryService.updateGalleryStatus(orderLogGallery, GalleryOrderStatusEnum.PAYTING.getCode());
			if(!updateFlag){
				log.info("更新通道流水表失败");
				throw new OrderException("更新通道流水表失败");
			}
			//1.商户退回客户首付金额 2.查询借据表已经还款金额 商户退回客户已经还款金额（逾期金额也退）（支付通道流水表创建）
			RefundDto refundDto = new RefundDto();
			refundDto.setNoticeURL(orderLogRefund.getNotifyUrl());
			refundDto.setTxSN(orderLogRefund.getRefundId());//退款交易流水号
			refundDto.setPaymentTxSN(oriOrderLogGallery.getGalleryOrderId());//原支付交易流水号
			refundDto.setSourceTxTime(orderLogPay.getRequestTime().format(DateTimeFormatter.ofPattern ("yyyyMMdd")));//原支付交易时间,格式：yyyyMMdd
			refundDto.setAmount(orderLogRefund.getOrderShRefundAmt().toString());//退款金额，单位：分，不能大于可退款金额
			log.info("中金通道退款入参：{}",refundDto);
			R result = cpcnServiceFeign.refund(refundDto);
			log.info("中金通道退款出参：{}",result);
			if(!result.isSuccess()){
				log.info("调通道退款返回报错:{}",result.getMsg());
				throw new OrderException("调通道退款返回报错:"+result.getMsg());
			}
			RefundResDto resDto = ConvertUtils.convertData(result.getData(),RefundResDto.class);
			return resDto;
		} catch (Exception e) {
			e.printStackTrace();
			throw new OrderException("通道退款失败："+e.getMessage());
		}
	}

	/**
	 * 退款订单创建通道支付流水表
	 * @return
	 */
	public OrderLogGallery orderLogGalleryCreate(OrderLogRefund orderLogRefund){
		try {
			OrderLogGallery orderLogGallery = new OrderLogGallery();
			orderLogGallery.setGalleryOrderId(sequence.nextNo());
			orderLogGallery.setOrderId(orderLogRefund.getRefundId());//所属订单编号
			orderLogGallery.setOrderType(OrderTypeEnum.REFUND.getCode());//订单类别 01-退款
			String oriOrderType = "";
			if(orderLogRefund.getRefundType().equals("00")){ //退支付单
				oriOrderType = "00";
			}else if(orderLogRefund.getRefundType().equals("01")) { //退还款单
				oriOrderType = "06";
			}
			//查原支付通道流水
			QueryWrapper queryWrapper = new QueryWrapper();
			queryWrapper.eq("order_type",oriOrderType );//00-支付 06-还款
			queryWrapper.eq("order_id",orderLogRefund.getRefundOriOrderId());
			OrderLogGallery oriOrdGallery = orderLogGalleryService.getOne(queryWrapper);
			if(oriOrdGallery == null){
				log.info("查询原通道流水失败");
				throw new OrderException("查询原通道流水失败");
			}
			if(StringUtils.isNotEmpty(oriOrdGallery.getPyeeNo())){
				orderLogGallery.setPyerNo(oriOrdGallery.getPyeeNo());//付款方编号
			}
			orderLogGallery.setPyerNo("");//付款方编号
			orderLogGallery.setPyerId(oriOrdGallery.getPyeeId());//付款方账号
			orderLogGallery.setPyerName(oriOrdGallery.getPyeeName());//付款方名称
			orderLogGallery.setPyeeNo(oriOrdGallery.getPyerNo());//收款方编号 商户退款备付金账户
			orderLogGallery.setPyeeId(oriOrdGallery.getPyerId());//收款方账号
			orderLogGallery.setPyeeName(oriOrdGallery.getPyerName());//收款方名称
			orderLogGallery.setAmt(orderLogRefund.getOrderShRefundAmt());//交易金额
			orderLogGallery.setGalleryFeeAmt(new BigDecimal(3.00));//渠道手续费
			orderLogGallery.setActualAmt(orderLogRefund.getOrderShRefundAmt());//实际到账金额
			return orderLogGallery;
		} catch (Exception e) {
			log.info("创建退款订单的通道支付流水失败");
			throw new OrderException("创建退款订单的通道支付流水失败");
		}
	}



}
