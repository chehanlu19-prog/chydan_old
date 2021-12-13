package com.sunyard.woopay.service.order.manager;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.constant.enums.*;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.credit.dto.req.RepaymentPlanReqDto;
import com.sunyard.woopay.credit.dto.resp.PaymentPlanRespDto;
import com.sunyard.woopay.credit.dto.resp.RepayPlanListRespDto;
import com.sunyard.woopay.data.entity.OrderLogAdjust;
import com.sunyard.woopay.data.entity.OrderLogGallery;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.data.entity.OrderLogRefund;
import com.sunyard.woopay.service.channel.dto.request.RefundDto;
import com.sunyard.woopay.service.channel.dto.response.RefundResDto;
import com.sunyard.woopay.service.channel.feign.CpcnServiceFeign;
import com.sunyard.woopay.service.order.dto.req.InvokeRefundReqDto;
import com.sunyard.woopay.service.order.dto.req.OrderRefundQueryReqDto;
import com.sunyard.woopay.service.order.dto.resp.InvokeRefundRespDto;
import com.sunyard.woopay.service.order.dto.resp.OrderRefundQueryRespDto;
import com.sunyard.woopay.service.order.service.OrderLogAdjustService;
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
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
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
	private IntoFeign intoFeign;

	@Autowired(required = false)
	private CpcnServiceFeign cpcnServiceFeign;

	@Autowired
	private RefundSplitManage refundSplitManage;

	@Autowired
	private RefundNotifyManager refundNotifyManager;

	private final OrderLogPayService orderLogPayService;
	private final OrderLogRefundService orderLogRefundService;
	private final OrderLogAdjustService orderLogAdjustService;
	private final OrderLogGalleryService orderLogGalleryService;
	/**
	 * 订单退款
	 * 1 判断订单是否符合退款条件
	 * 2 生成退款订单
	 * 3 返回退款订单信息
	 * @param reqDto
	 * @return
	 */
	public R invokeRefund(InvokeRefundReqDto reqDto) {
		try {
			//1.入参校验
			reqDto.validateParam();
			//2.根据源支付订单号，源外部订单号查询支付订单流水号
			OrderLogPay orderLogPay =orderLogPayService.queryByOrderId(reqDto.getOrderId(),reqDto.getOutOrderId());
			if(orderLogPay==null){
				return R.failed("未查询到订单信息！");
			}
			if(!orderLogPay.getOrderStatus().equals(OrderStatusEnum.PAY_SUCCESS.getCode())){ //3 已完成
				return R.failed("原支付订单未完成支付，不能发起退款！");
			}
			//判重 根据源订单号查询退款订单表，
			QueryWrapper queryWrapper = new QueryWrapper();
			queryWrapper.eq("refund_ori_order_id",orderLogPay.getOrderId());
			queryWrapper.eq("out_refund_id",reqDto.getOutRefundId());
			queryWrapper.isNull("prnt_refund_id");
			OrderLogRefund  refunded =orderLogRefundService.getOne(queryWrapper);
			if(refunded != null){
				return R.failed("重复的外部退款订单号！");
			}
			//判重 根据源订单号查询退款订单表，
			QueryWrapper queryWrapper1 = new QueryWrapper();
			queryWrapper1.eq("refund_ori_order_id",orderLogPay.getOrderId());
			queryWrapper1.isNull("prnt_refund_id");
			OrderLogRefund  refunded1 =orderLogRefundService.getOne(queryWrapper1);
			if(refunded1 != null){
				if(refunded1.getRefundStatus().equals(RefundStatusEnum.WAIT_REFUND.getCode())
						|| refunded1.getRefundStatus().equals(RefundStatusEnum.REFUNDING.getCode())) {
					return R.failed("原支付订单号：" + orderLogPay.getOrderId() + "的退款已受理，请等待后台处理！");
				}
				if(refunded1.getRefundStatus().equals(RefundStatusEnum.REFUND_SUCCESS.getCode())){
					return R.failed("原支付订单已退款完成，不能重复发起退款！");
				}
			}
			//创建退款订单，及退款子订单
			R result = subOrderRefundCreate(reqDto,orderLogPay);
			if(result.isFail()){
				return result;
			}
			//订单退款返回参数
			InvokeRefundRespDto invokeRefundRespDto = new InvokeRefundRespDto();
			OrderLogRefund orderLogRefund = (OrderLogRefund)result.getData();
			BeanUtils.copyProperties(orderLogRefund,invokeRefundRespDto);
			invokeRefundRespDto.setOrderId(orderLogRefund.getRefundOriOrderId());
			return R.ok(invokeRefundRespDto);
		} catch (Exception e) {
			log.error("订单退款，发送请求失败！！！", e);
			return  R.failed("订单退款，发送请求失败！！！");
		}
	}
	/**
	 * 创建子退款订单流水
	 * 首付退款子单 还款子单
	 */
	@Transactional
	 public R subOrderRefundCreate(InvokeRefundReqDto reqDto, OrderLogPay ordPay){
		 try {
			 //生成退款主订单 订单应退总金额 = 订单实付金额
			 OrderLogRefund mainRefund = createRefundDto(reqDto,ordPay,"","");
			 orderLogRefundService.saveInfo(mainRefund);
			 // 生成退款子订单-支付单退款
			 orderLogRefundService.saveInfo(createRefundDto(reqDto,ordPay,mainRefund.getRefundId(),"00"));
			 //如果是 00 全款付 则不查还款订单信息
			 if("00".equals(ordPay.getBizType())){
				 return R.ok(mainRefund);
			 }
			 //查询客户是否有还款订单
			 RepaymentPlanReqDto reqDto1 = new RepaymentPlanReqDto();
			 reqDto1.setCustomerId(ordPay.getCustomerId());
			 reqDto1.setOrderId(ordPay.getOrderId());
			 reqDto1.setRepayStatus("2");//查询已还款的状态
			 ResponseDto result = intoFeign.repaymentPlanQueryInner(reqDto1);
			 if(result.isFail()){
				 return R.failed("查询还款计划失败，失败原因：{}",result.getMsg());
			 }
			 PaymentPlanRespDto respDtos = ConvertUtils.convertData(result.getBizContent(),PaymentPlanRespDto.class);
			 List<RepayPlanListRespDto> repayList = respDtos.getRepayPlanList();
			 if (repayList ==null || repayList.size()<=0){
				return R.ok(mainRefund);
			 }

			 //计算还款总金额
			 BigDecimal repayAmt = new BigDecimal(0.00);
			 for(RepayPlanListRespDto repayDto:repayList){
			 	//根据还款订单号查询支付订单表
				 OrderLogPay repayLogPay =orderLogPayService.queryByOrderId(repayDto.getPayOrderId(),"");
				 if(repayLogPay==null){
					 return R.failed("未查询到还款订单信息！");
				 }
				 if(!repayLogPay.getOrderStatus().equals(OrderStatusEnum.PAY_SUCCESS.getCode())){
					 return R.failed("原还款订单非支付完成的状态，不能退款！");
				 }
				 // 生成退款子订单-还款单退款
				 orderLogRefundService.saveInfo(createRefundDto(reqDto,repayLogPay,mainRefund.getRefundId(),"01"));
				 repayAmt = repayAmt.add(repayDto.getActualRepayAmt()) ;
			 }
			 if(repayAmt.compareTo(new BigDecimal(0.00))>0){
				//更新退款订单主表的应退总金额
				 mainRefund.setOrderShRefundAmt(mainRefund.getOrderShRefundAmt().add(repayAmt));
				 orderLogRefundService.updateById(mainRefund);
			 }
			 return R.ok(mainRefund);
		 } catch (Exception e) {
			 log.error("创建子退款流水订单失败", e);
			 return R.failed(RespCode.FAIL.value(), e.getMessage());
		 }
	 }

	 /**
	 *创建退款订单dto
	 * @param reqDto
	 * @param ordPay
	 * @param prntRefundId
	 * @param refundType
	 * @return
	 */
	public OrderLogRefund createRefundDto(InvokeRefundReqDto reqDto, OrderLogPay ordPay,String prntRefundId,String refundType){
		//生成退款主订单
		OrderLogRefund refund = new OrderLogRefund();
		String id = sequence.nextNo();
		refund.setRefundId(id);
		BeanUtils.copyProperties(ordPay,refund);
		BeanUtils.copyProperties(reqDto,refund);
		refund.setRefundOriOrderId(ordPay.getOrderId());
		refund.setRefundType(refundType);
		if(StringUtils.isNotEmpty(prntRefundId)){
			refund.setPrntRefundId(prntRefundId);
		}else{
			refund.setPrntRefundId(id);
		}
		//订单应退总金额 = 订单实付金额
		refund.setOrderShRefundAmt(ordPay.getPayAmt());
		return refund;
	}

	/**
	 * 执行退款
	 */
	public void executeRefund(){
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("refund_status", RefundStatusEnum.WAIT_REFUND.getCode());
		queryWrapper.le("DATE_FORMAT(CREATED_TIME,'%Y%m%d')",LocalDateTime.now().format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
		queryWrapper.ge("DATE_FORMAT(CREATED_TIME,'%Y%m%d')",LocalDateTime.now().minus( 2, ChronoUnit.DAYS ).format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
		List<OrderLogRefund> orderLogRefundList = orderLogRefundService.list(queryWrapper);

		for(OrderLogRefund orderLogRefund : orderLogRefundList){
			log.info("退款订单信息：{}",orderLogRefund);
			if(orderLogRefund.getRefundId().equals(orderLogRefund.getPrntRefundId())){
				log.info("该退款订单为父退款订单，无需处理！");
				continue;
			}
			//1.根据源支付订单号，源外部订单号查询支付订单流水号
			OrderLogPay orderLogPay =orderLogPayService.queryByOrderId(orderLogRefund.getRefundOriOrderId(),"");
			log.info("退款原订单信息：{}",orderLogPay);
			//更新主订单表的状态为-退款中
			orderLogPayService.updateOrderStatus(orderLogPay.getOrderId(), OrderStatusEnum.REFUNDING.getCode());
			//分账完成后进行子退款流水表更新-退款中
			orderLogRefundService.updateRefundStatus(orderLogRefund.getRefundId(), RefundStatusEnum.REFUNDING.getCode(), SplitStatusEnum.SPLITING.getCode());
			//退款分账总流程
			R splitRefundAcct = refundSplitManage.refundSplitAcct(orderLogPay,orderLogRefund);
			if(splitRefundAcct.isFail()){
				log.info("登记退款分账失败！原因：{}",splitRefundAcct.getMsg());
				return;
			}
			//通道退款
			R result = galleryRefund(orderLogRefund,orderLogPay);
			if(result.isFail()){
				log.info("通道退款失败，失败原因：{}",result.getMsg());
				return;
			}
			RefundResDto resDto = (RefundResDto)result.getData();
			if(!resDto.getStatus().equals(RefundStatusEnum.REFUND_SUCCESS.getCode())){
				//更新退款订单状态为-退款失败
				orderLogRefundService.updateRefundStatus(orderLogRefund.getRefundId(), RefundStatusEnum.REFUND_FAILD.getCode(), SplitStatusEnum.SPLITING.getCode());
				log.info("通道退款失败！");
				return;
			}
			//更新退款订单状态为-退款成功
			orderLogRefundService.updateRefundStatus(orderLogRefund.getRefundId(), RefundStatusEnum.REFUND_SUCCESS.getCode(), SplitStatusEnum.SPLITING.getCode());
			//更新主订单表的状态为-退款成功
			orderLogPayService.updateOrderStatus(orderLogPay.getOrderId(), OrderStatusEnum.REFUND_SUCCESS.getCode());
			//额度恢复
			refundNotifyManager.recoverQuota(orderLogRefund,orderLogPay.getFunderPayAmt());
		}
	}
	/**
	 * TODO 统一退款
	 * @return
	 */
	public R galleryRefund(OrderLogRefund orderLogRefund,OrderLogPay orderLogPay){
		try {
			//创建通道流水
			OrderLogGallery orderLogGallery =orderLogGalleryCreate(orderLogRefund);
			if(!orderLogGalleryService.saveInfo(orderLogGallery)){
				return R.failed("登记通道流水表失败");
			}
			//更新通道流水为支付中
			orderLogGalleryService.updateGalleryStatus(orderLogGallery, GalleryOrderStatusEnum.PAYTING.getCode());

			//1.商户退回客户首付金额 2.查询借据表已经还款金额 商户退回客户已经还款金额（逾期金额也退）（支付通道流水表创建）
			RefundDto refundDto = new RefundDto();
			refundDto.setNoticeURL(orderLogRefund.getNotifyUrl());
			refundDto.setTxSN(orderLogRefund.getRefundId());//退款交易流水号
			refundDto.setPaymentTxSN(orderLogPay.getOrderId());//原支付交易流水号
			refundDto.setSourceTxTime(orderLogPay.getRequestTime().format(DateTimeFormatter.ofPattern ("yyyyMMdd")));//原支付交易时间,格式：yyyyMMdd
			refundDto.setAmount(orderLogRefund.getOrderShRefundAmt().toString());//退款金额，单位：分，不能大于可退款金额
			refundDto.setCancelAmount("");//撤销金额
		/*	R result = cpcnServiceFeign.refund(refundDto);*/

			//todo 模拟返回通道返回结果
			RefundResDto resDto = new RefundResDto();
			resDto.setStatus("3");

			//更新通道流水为支付成功、支付失败
			if(resDto.getStatus().equals("3")){
				orderLogGalleryService.updateGalleryStatus(orderLogGallery, GalleryOrderStatusEnum.PAY_SUCCESS.getCode());
			}else if(resDto.getStatus().equals("4")){
				orderLogGalleryService.updateGalleryStatus(orderLogGallery, GalleryOrderStatusEnum.PAY_FAILD.getCode());

			}
			return R.ok(resDto);
		} catch (Exception e) {
			e.printStackTrace();
			return R.failed(e.getMessage());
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
			log.info("oriOrdGallery:{}",oriOrdGallery);
			orderLogGallery.setPyerNo(oriOrdGallery.getPyeeNo());//付款方编号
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
			log.error("退款订单创建通道支付流水表失败！！", e);
			return null;
		}
	}

	/**
	 * 根据所属源订单号查询订单调整记录
	 * @param orderId
	 * @return
	 */
	public List<OrderLogAdjust> queryAdjustInfoByOrderId(String orderId){
        //根据订单号查询营销
		QueryWrapper wrapper = new QueryWrapper();
		wrapper.eq("order_id",orderId);
		List<OrderLogAdjust> orderLogAdjustList = orderLogAdjustService.list(wrapper);
		return orderLogAdjustList;
	}

	/**
	 * 退款订单查询
	 * @param reqDto
	 * @return
	 */
	public R queryOrderRefund(OrderRefundQueryReqDto reqDto){
		try {
			//参数校验
			reqDto.validateParam();
			//根据退款订单号，或外部退款订单号查询退款订单表
			QueryWrapper wrapper = new QueryWrapper();
			if(StringUtils.isNotEmpty(reqDto.getOutRefundId())){
				wrapper.eq("out_refund_id",reqDto.getOutRefundId());
			}
			if(StringUtils.isNotEmpty(reqDto.getRefundId())){
				wrapper.eq("prnt_refund_id",reqDto.getRefundId());
			}
			List<OrderLogRefund> list = orderLogRefundService.list(wrapper);
			if(list.isEmpty()){
				return R.failed("未查询到退款订单信息！");
			}
			//组返回参数
			OrderRefundQueryRespDto orderRefundQueryRespDto =new OrderRefundQueryRespDto();
			List<OrderRefundQueryRespDto.RefundDetail> refundDetailList = new ArrayList<>();
			for(OrderLogRefund logRefund:list){
				//获取父退款订单记录
				if(logRefund.getPrntRefundId().equals(logRefund.getRefundId())){
					BeanUtils.copyProperties(logRefund, orderRefundQueryRespDto);
					orderRefundQueryRespDto.setCreatedTime(logRefund.getCreatedTime().format(DateTimeFormatter.ofPattern ("yyyyMMddHHmmss")));
					continue;
				}
				//获取子退款订单记录
				OrderRefundQueryRespDto.RefundDetail refundDetail = new OrderRefundQueryRespDto.RefundDetail();
				BeanUtils.copyProperties(logRefund, refundDetail);
				refundDetail.setSubRefundId(logRefund.getRefundId());
				refundDetail.setCreatedTime(logRefund.getCreatedTime().format(DateTimeFormatter.ofPattern ("yyyyMMddHHmmss")));
				refundDetail.setUpdatedTime(logRefund.getUpdatedTime().format(DateTimeFormatter.ofPattern ("yyyyMMddHHmmss")));
				refundDetail.setReqTime(logRefund.getReqTime().format(DateTimeFormatter.ofPattern ("yyyyMMddHHmmss")));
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