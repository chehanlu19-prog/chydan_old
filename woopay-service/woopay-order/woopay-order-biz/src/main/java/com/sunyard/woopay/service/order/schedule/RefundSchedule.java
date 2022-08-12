package com.sunyard.woopay.service.order.schedule;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.*;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.OrderLogGallery;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.data.entity.OrderLogRefund;
import com.sunyard.woopay.service.channel.dto.request.RefundDto;
import com.sunyard.woopay.service.channel.dto.request.SplitItem;
import com.sunyard.woopay.service.channel.dto.response.RefundResDto;
import com.sunyard.woopay.service.channel.feign.CpcnServiceFeign;
import com.sunyard.woopay.service.order.account.mananger.OpenElecBookManager;
import com.sunyard.woopay.service.order.dto.acct.BookQueryReqDto;
import com.sunyard.woopay.service.order.dto.acct.BookQueryRespDto;
import com.sunyard.woopay.service.order.dto.req.RefundResultNotifyReqDto;
import com.sunyard.woopay.service.order.exception.OrderException;
import com.sunyard.woopay.service.order.manager.AdjustReturnManage;
import com.sunyard.woopay.service.order.manager.RefundNotifyManager;
import com.sunyard.woopay.service.order.service.OrderLogGalleryService;
import com.sunyard.woopay.service.order.service.OrderLogPayService;
import com.sunyard.woopay.service.order.service.OrderLogRefundService;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * @Description:退款进程调度
 * @Auther: li.xiang
 * @create: 2021/12/19
 */
@Slf4j
@Service
@AllArgsConstructor
public class RefundSchedule {
	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Autowired(required = false)
	private CpcnServiceFeign cpcnServiceFeign;

	@Autowired
	private RefundNotifyManager refundNotifyManager;

	@Autowired
	private OpenElecBookManager openElecBookManager;

	private final OrderLogPayService orderLogPayService;
	private final OrderLogRefundService orderLogRefundService;
	private final OrderLogGalleryService orderLogGalleryService;
	private final AdjustReturnManage adjustReturnManage;

	/**
	 * 执行退款
	 */
	@XxlJob("refundHandler")
	public void refundSchedule(){
		log.info("执行中金退款开始：");
		List<OrderLogRefund> orderLogRefundList = orderLogRefundService.queryByOrderStatus(RefundStatusEnum.WAIT_REFUND.getCode(),SplitStatusEnum.ACCT_SUCCESS.getCode(),"","");
		if(orderLogRefundList.isEmpty()){
			log.info("未查询到待退款的订单列表！");
			return;
		}
		for(OrderLogRefund orderLogRefund : orderLogRefundList){
			log.info("退款订单号：【{}】开始退款",orderLogRefund.getRefundId());
			if(orderLogRefund.getRefundId().equals(orderLogRefund.getPrntRefundId())){
				log.info("该退款订单为父退款订单，无需处理！");
				continue;
			}
			//查询所有退款订单
			QueryWrapper prntWrapper = new QueryWrapper();
			prntWrapper.eq("PRNT_REFUND_ID", orderLogRefund.getPrntRefundId());
			List<OrderLogRefund> refundList =orderLogRefundService.list(prntWrapper);
			log.info("所有退款订单：{}",JSONUtil.toJsonStr(refundList));
			//判断分账标志
			boolean prntFlag = true;
			for(OrderLogRefund refund:refundList){
				if(!refund.getRefundId().equals(refund.getPrntRefundId())){
					if(!SplitStatusEnum.ACCT_SUCCESS.getCode().equals(refund.getSplitStatus())){
						prntFlag = false;
					}
				}
			}
			log.info("所有退款订单的退款分账标志：{}",prntFlag);
			//必须所有子退款单都分账完成后，才能进行退款
			if(!prntFlag){
				log.info("必须等所有子退款单都分账完成后，才能进行退款！");
				continue;
			}
			if(RefundTypeEnum.PAY.getCode().equals(orderLogRefund.getRefundType())){
				//通知营销
				adjustReturnManage.notifyMkt(orderLogRefund.getRefundOriOrderId(),AdjustAcctStatusEnum.BACK.getCode());
			}else{
				OrderLogPay repayOrder = orderLogPayService.queryByOrderId(orderLogRefund.getRefundOriOrderId(),null);
				//若存在营销，调小程序：订单支付成功通知接口
				adjustReturnManage.repayNotifyMkt(repayOrder.getOrderId(),repayOrder.getPrntOrderId(),AdjustAcctStatusEnum.BACK.getCode());
			}
			//通知营销
			//adjustReturnManage.notifyMkt(orderLogRefund.getRefundOriOrderId(),AdjustAcctStatusEnum.BACK.getCode());
			//通道退款
			gallerRefund(orderLogRefund);

		}
		log.info("执行中金退款结束：");
	}

	public void gallerRefund(OrderLogRefund orderLogRefund){
		try {
			//1.根据源支付订单号，源外部订单号查询支付订单流水号
			OrderLogPay orderLogPay =orderLogPayService.queryByOrderId(orderLogRefund.getRefundOriOrderId(),"");
			//根据订单号查原支付或还款的通道流水
			QueryWrapper queryWrapper = new QueryWrapper();
			if(orderLogRefund.getRefundType().equals("00")){ //退支付单
				queryWrapper.eq("order_type", OrderTypeEnum.PAY.getCode());
				queryWrapper.eq("order_id",orderLogPay.getOrderId());
			}else if(orderLogRefund.getRefundType().equals("01")) { //退还款单
				queryWrapper.eq("order_id",orderLogPay.getPrntOrderId());
				queryWrapper.eq("order_type", OrderTypeEnum.REPAY.getCode());
			}
			queryWrapper.eq("trx_status",GalleryOrderStatusEnum.PAY_SUCCESS.getCode());
			OrderLogGallery oriOrderLogGallery=orderLogGalleryService.getOne(queryWrapper);
			if(oriOrderLogGallery == null){
				log.error("原通道流水为空！");
				return;
			}
			/*//创建通道流水
			OrderLogGallery refundLogGallery =orderLogGalleryCreate(orderLogRefund,oriOrderLogGallery);
			if(!orderLogGalleryService.saveInfo(refundLogGallery)){
				log.error("登记通道流水表失败");
				return;
			}
			//中金退款-商户退回客户首付金额
			RefundDto refundDto=refundDto(orderLogRefund,refundLogGallery.getGalleryOrderId(),oriOrderLogGallery,orderLogPay);*/
			//通道流水编号
			String galleryOrderId = sequence.nextNo();
			//中金退款-商户退回客户首付金额-入参
			RefundDto refundDto=refundDto(orderLogRefund,galleryOrderId,oriOrderLogGallery,orderLogPay);
			//创建通道流水
			OrderLogGallery refundLogGallery =orderLogGalleryCreate(orderLogRefund,oriOrderLogGallery,galleryOrderId);
			refundLogGallery.setRemark(JSONUtil.toJsonStr(refundDto.getSplitItemsList()));
			if(!orderLogGalleryService.saveInfo(refundLogGallery)){
				log.error("登记通道流水表失败");
				return;
			}
			log.info("中金通道退款入参：{}",refundDto);
			R result = cpcnServiceFeign.refund(refundDto, SecurityConstants.FROM_IN);
			log.info("中金通道退款出参：{}",result);
			if(!result.isSuccess()){
				log.error("调通道退款返回报错:{}",result.getMsg());
				return;
			}
			RefundResDto resDto = ConvertUtils.convertData(result.getData(),RefundResDto.class);
			//退款状态，10=受理成功，20=退款成功，30=退款失败，40=退票
			if(resDto.getStatus().equals("10")){
				//更新通道流水为支付中
				if(!orderLogGalleryService.updateGalleryStatus(refundLogGallery, GalleryOrderStatusEnum.PAYTING.getCode())){
					log.error("更新通道流水表失败");
					return;
				}
				//更新子退款订单的退款状态为退款中
				if(!orderLogRefundService.updateRefundStatus(orderLogRefund.getRefundId(),RefundStatusEnum.REFUNDING.getCode(),"","","")){
					log.error("更新退款流水表失败");
					return;
				}
				//更新父退款订单的退款状态为退款中
				if(!orderLogRefundService.updateRefundStatus(orderLogRefund.getPrntRefundId(),RefundStatusEnum.REFUNDING.getCode(),"","","")){
					log.error("更新退款流水表失败");
					return;
				}
			}else if(resDto.getStatus().equals("20")){
				RefundResultNotifyReqDto notifyRespDto = new RefundResultNotifyReqDto();
				notifyRespDto.setOrderStatus(RefundStatusEnum.REFUND_SUCCESS.getCode());
				notifyRespDto.setRefundGalleryId(resDto.getTxSN());
				notifyRespDto.setResponseTime(resDto.getResponseTime());
				notifyRespDto.setResponseCode(resDto.getResponseCode());
				notifyRespDto.setResponseMessage(resDto.getResponseMessage());
				log.info("调退款结果通知服务入参：{}",notifyRespDto);
				refundNotifyManager.refundResultNotify(notifyRespDto);
			}
		}catch (Exception e){
			log.error("当前退款订单号【{}】退款失败",orderLogRefund.getRefundId(),e);
			XxlJobHelper.log(e);
		}
	}

	public RefundDto refundDto(OrderLogRefund orderLogRefund,String galleryOrderId,OrderLogGallery oriOrderLogGallery,OrderLogPay orderLogPay){
		RefundDto refundDto = new RefundDto();
		refundDto.setTxSN(galleryOrderId);//退款交易流水号
		refundDto.setPaymentTxSN(oriOrderLogGallery.getGalleryOrderId());//原支付交易流水号
		refundDto.setSourceTxTime(orderLogPay.getRequestTime().format(DateTimeFormatter.ofPattern ("yyyyMMdd")));//原支付交易时间,格式：yyyyMMdd
		refundDto.setAmount(orderLogRefund.getOrderShRefundAmt().toString());//退款金额，单位：分，不能大于可退款金额
		List<SplitItem> splitItemsList = JSON.parseArray(JSONUtil.toJsonStr(oriOrderLogGallery.getRemark()), SplitItem.class);
		//退还款时，需组分账结算域，确认那个资方作为付款方
		if(RefundTypeEnum.REFUND.getCode().equals(orderLogRefund.getRefundType())){
			ArrayList<SplitItem> splitItems = new ArrayList<>();
			//查询营销付款账户
			BookQueryReqDto bookQueryReqDto = new BookQueryReqDto();
			bookQueryReqDto.setBlngSrcId(orderLogRefund.getFunderId());
			bookQueryReqDto.setBookType(AcctBookTypeEnum.FUNDER_BOOK.getCode());
			log.info("营销查询付款账户信息入参：{}",bookQueryReqDto);
//			R<BookQueryRespDto> funderResult = accountFeign.findElecBook(bookQueryReqDto, SecurityConstants.FROM_IN);
			R<BookQueryRespDto> funderResult =openElecBookManager.findElecBook(bookQueryReqDto);
			log.info("营销查询付款账户信息出参：{}",funderResult);
			if(funderResult.isFail()){
				throw new OrderException(funderResult.getMsg());
			}
			if(funderResult.getData() == null){
				throw new OrderException("未查询到资方账户信息！");
			}
			SplitItem splitMchFee = new SplitItem();
			splitMchFee.setSplitTxSN(galleryOrderId);
			for (SplitItem splitItem : splitItemsList){
				if(funderResult.getData().getOutUserId().equals(splitItem.getSplitUserID())){
					splitMchFee.setSplitPaymentTxSN(splitItem.getSplitTxSN());
				}
			}
			if(StringUtils.isEmpty(splitMchFee.getSplitPaymentTxSN())){
				log.error("未查询到原资方分账流水号!");
				throw new OrderException("未查询到原资方分账流水号！");
			}
			splitMchFee.setSplitUserID(funderResult.getData().getOutUserId());
			splitMchFee.setSplitAmount(orderLogRefund.getOrderShRefundAmt().toString());
			splitItems.add(splitMchFee);
			refundDto.setSplitItemsList(splitItems);
		}else if(RefundTypeEnum.PAY.getCode().equals(orderLogRefund.getRefundType())){
			//组退支付的分账结算域
			ArrayList<SplitItem> splitItemsPay = new ArrayList<>();
			for (SplitItem splitItem : splitItemsList){
				SplitItem splitItemPay = new SplitItem();
				splitItemPay.setSplitTxSN(sequence.nextNo());
				splitItemPay.setSplitPaymentTxSN(splitItem.getSplitTxSN());
				splitItemPay.setSplitAmount(splitItem.getSplitAmount());
				splitItemPay.setSplitUserID(splitItem.getSplitUserID());
				splitItemsPay.add(splitItemPay);
			}
			refundDto.setSplitItemsList(splitItemsPay);
		}

		return refundDto;
	}
	/**
	 * 退款订单创建通道支付流水表
	 * @return
	 */
	public OrderLogGallery orderLogGalleryCreate(OrderLogRefund orderLogRefund,OrderLogGallery oriOrdGallery,String galleryOrderId){
		try {
			OrderLogGallery orderLogGallery = new OrderLogGallery();
			orderLogGallery.setGalleryOrderId(galleryOrderId);
			orderLogGallery.setOrderId(orderLogRefund.getRefundId());//所属订单编号
			orderLogGallery.setOrderType(OrderTypeEnum.REFUND.getCode());//订单类别 01-退款
			if(StringUtils.isNotEmpty(oriOrdGallery.getPyeeNo())){
				orderLogGallery.setPyerNo(oriOrdGallery.getPyeeNo());//付款方编号
			}
			orderLogGallery.setPyerId(oriOrdGallery.getPyeeId());//付款方账号
			orderLogGallery.setPyerName(oriOrdGallery.getPyeeName());//付款方名称
			orderLogGallery.setPyeeNo(oriOrdGallery.getPyerNo());//收款方编号 商户退款备付金账户
			orderLogGallery.setPyeeId(oriOrdGallery.getPyerId());//收款方账号
			orderLogGallery.setPyeeName(oriOrdGallery.getPyerName());//收款方名称
			orderLogGallery.setAmt(orderLogRefund.getOrderShRefundAmt());//交易金额
			orderLogGallery.setGalleryFeeAmt(BigDecimal.ZERO);//渠道手续费
			orderLogGallery.setActualAmt(orderLogRefund.getOrderShRefundAmt());//实际到账金额
			return orderLogGallery;
		} catch (Exception e) {
			log.error("创建退款订单的通道支付流水失败");
			throw new OrderException("创建退款订单的通道支付流水失败");
		}
	}

}
