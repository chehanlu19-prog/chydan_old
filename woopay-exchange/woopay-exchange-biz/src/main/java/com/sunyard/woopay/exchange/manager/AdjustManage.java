package com.sunyard.woopay.exchange.manager;

import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.*;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.credit.dto.req.CustBorrowCancelReqDto;
import com.sunyard.woopay.credit.dto.req.QuotaChangeReqDto;
import com.sunyard.woopay.data.entity.OrderLogAdjust;
import com.sunyard.woopay.exchange.dto.ActualAdjustDto;
import com.sunyard.woopay.exchange.dto.OrderAdjustDto;
import com.sunyard.woopay.exchange.dto.OrderAdjustReqDto;
import com.sunyard.woopay.exchange.dto.OrderAdjustRespDto;
import com.sunyard.woopay.service.channel.dto.request.OrderColseDto;
import com.sunyard.woopay.service.channel.dto.response.OrderColseResDto;
import com.sunyard.woopay.service.channel.feign.CpcnServiceFeign;
import com.sunyard.woopay.service.order.dto.req.*;
import com.sunyard.woopay.service.order.dto.resp.GalleryQueryListRespDto;
import com.sunyard.woopay.service.order.dto.resp.GalleryQueryRespDto;
import com.sunyard.woopay.service.order.dto.resp.PayOrderQueryInfoRespDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.klock.annotation.Klock;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @Description 营销调整
 * @Author : ali.lv
 * @Date : 2022/02/15 10:01
 * @Version : 1.0
 */
@Slf4j
@Service
public class AdjustManage {

    @Autowired
    private WoopayOrderFeign woopayOrderFeign;
	@Autowired(required = false)
	private CpcnServiceFeign cpcnServiceFeign;
	@Autowired
	private IntoFeign intoFeign;

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	public void execute(OrderAdjustReqDto reqContentDto) {
		//根据订单编号查询订单流水
		PayOrderQueryReqDto payOrderQueryReqDto=new PayOrderQueryReqDto();
		payOrderQueryReqDto.setOrderId(reqContentDto.getOrderId());
		R r1 = woopayOrderFeign.payOrderQuery(payOrderQueryReqDto);
		if (r1.isFail()) {
			String msg = "支付订单不存在，支付订单号：" + reqContentDto.getOrderId();
			//   return ApiRespDto.fail("40001080", msg);
		}
		PayOrderQueryInfoRespDto payOrderQueryInfoRespDto = ConvertUtils.convertData(r1.getData(), PayOrderQueryInfoRespDto.class);
		log.info("支付订单查询结果：【支付订单：{}】", payOrderQueryInfoRespDto);
		String customerId=payOrderQueryInfoRespDto.getCustomerId();

		//根据调整流水号查询订单调整表，若已调整，返回优惠券已使用
		List<OrderAdjustDto> orderAdjustList = reqContentDto.getAdjustList();
		List<ActualAdjustDto> actualAdjustDtoList = new ArrayList<>();
		marketing(orderAdjustList,customerId);
	}

	@Klock(keys = {"#customerId"})
	private ApiRespDto marketing(List<OrderAdjustDto> orderAdjustList, String customerId){
		//  List<ActualAdjustDto> actualAdjustDtoList = new ArrayList<>();
		List<OrderAdjustDto> adjustListResult=new ArrayList<>();

		for(OrderAdjustDto adjustDto : orderAdjustList){
			//根据调整流水号查询订单调整表，若已调整，返回优惠券已使用
			R<List<OrderLogAdjust>> r=woopayOrderFeign.queryByAdjustMkId(adjustDto.getAdjustMktId());
			List<OrderLogAdjust> listMk=r.getData();
			if(listMk.isEmpty()){
				continue;
			}
			//判断是否使用的优惠券的标识
			boolean usedFlag=false;

			OrderLogAdjust orderLogAdjust=listMk.get(0);
			if(AdjustAcctStatusEnum.ADJUSTED.getCode().equals(orderLogAdjust.getAdjustMktStatus())){
				usedFlag=true;
			}else if(AdjustAcctStatusEnum.REGISTERED.getCode().equals(orderLogAdjust.getAdjustMktStatus())){
				PayOrderQueryReqDto payOrderQueryReqDto=new PayOrderQueryReqDto();
				payOrderQueryReqDto.setOrderId(orderLogAdjust.getOrderId());
				R r1 = woopayOrderFeign.payOrderQuery(payOrderQueryReqDto);
				if (r1.isFail()) {
					String msg = "原支付订单不存在，原支付订单号：" + orderLogAdjust.getOrderId();
					return ApiRespDto.fail("40001080", msg);
				}
				PayOrderQueryInfoRespDto oriOrderLogPay = ConvertUtils.convertData(r1.getData(), PayOrderQueryInfoRespDto.class);
				log.info("原支付订单查询结果：【原支付订单：{}】", oriOrderLogPay);
				if(oriOrderLogPay.getOrderStatus().equals(OrderStatusEnum.PAY_SUCCESS.getCode())) {
					usedFlag = true;
				}else if(oriOrderLogPay.getOrderStatus().equals(OrderStatusEnum.WAIT_PAY.getCode())) {
					//TODO 待支付，直接关闭订单
					closeOrderWaitPay(oriOrderLogPay);
				}
			}
			if(usedFlag){
				OrderAdjustRespDto orderAdjustRespDto=new OrderAdjustRespDto();
				orderAdjustRespDto.setResult("F");
				//    OrderAdjustDto orderAdjustDto=new OrderAdjustDto();
				//    orderAdjustDto.setAdjustMktId(orderLogAdjust.getAdjustMktId());
				adjustDto.setStatus(orderLogAdjust.getAdjustMktStatus());
				adjustListResult.add(adjustDto);
				orderAdjustRespDto.setAdjustList(adjustListResult);
				return ApiRespDto.fail(ResponseDto.successResp(orderAdjustRespDto));
			}else {
				adjustDto.setStatus(orderLogAdjust.getAdjustMktStatus());
			}
		}

		OrderAdjustRespDto orderAdjustRespDto1=new OrderAdjustRespDto();
		orderAdjustRespDto1.setResult("S");
		orderAdjustRespDto1.setAdjustList(orderAdjustList);
		return ApiRespDto.success(ResponseDto.successResp(orderAdjustRespDto1));
	}

	/**
	 * 订单关闭-待支付
	 * @param ordPay
	 * @return
	 */
	private R closeOrderWaitPay(PayOrderQueryInfoRespDto ordPay){
		try{
			PayOrderUpdateReqDto ordLogPay = new PayOrderUpdateReqDto();
			if(QuotaChangeEnum.FREEZE.getCode().equals(ordPay.getQuotaUpdateStatus())){
				//执行订单关闭事务
				creditQuotaChange(ordPay);
				ordLogPay.setQuotaUpdateStatus("01");//额度恢复
			}
			//更新订单表的额度变更状态为：取消冻结，订单状态：订单关闭
			ordLogPay.setOrderId(ordPay.getOrderId());
			ordLogPay.setOrderStatus(OrderStatusEnum.PAY_CANCEL.getCode());
			ordLogPay.setOrderStatusDesc(OrderStatusEnum.PAY_CANCEL.getMsg());
			log.info("更新支付订单流水表的支付状态入参:{}",ordLogPay);
			R updateOrderResult = woopayOrderFeign.updateById(ordLogPay);
			if(updateOrderResult.isFail()){
				log.info("更新订单【"+ordLogPay.getOrderId()+"】状态为:订单关闭时失败！");
				return R.failed();
			}

			//当改订单使用过优惠券时，通知营销中心回退优惠券，并修改订单调整表的状态
			AdjustUpdateReqDto queryAdjust = new AdjustUpdateReqDto();
			queryAdjust.setOrderId(ordPay.getOrderId());
			R<List<OrderLogAdjust>> queryAdjustRes = woopayOrderFeign.queryAdjust(queryAdjust);
			if(queryAdjustRes.isFail()){
				log.error("查询订单调整状态失败");
				return R.failed();
			}
			List<OrderLogAdjust> adjustList = queryAdjustRes.getData();
			if (!adjustList.isEmpty()) {
				log.info("订单【"+ordPay.getOrderId()+"】关闭时，开始进行优惠券回退！");
				R r = woopayOrderFeign.adjustReturn(ordPay.getOrderId());
				if(r.isFail()){
					log.info("订单【"+ordPay.getOrderId()+"】关闭时，优惠券回退发送失败！");
					return R.failed();
				}
				log.info("订单【"+ordPay.getOrderId()+"】关闭时，优惠券回退发送成功！");
				AdjustUpdateReqDto updateAdjust = new AdjustUpdateReqDto();
				updateAdjust.setOrderId(ordPay.getOrderId());
				updateAdjust.setAdjustAcctStatus(AdjustAcctStatusEnum.BACK.getCode());
				woopayOrderFeign.updateAdjustById(updateAdjust);
			}
			log.info("当该订单为分期支付单，通知资方取消借款申请，解除额度冻结！");
			if(BizTypeEnum.STAGE.getCode().equals(ordPay.getBizType())){
				closeOrderNotify(ordPay);
			}
			return R.ok();
		}catch(Exception e){
			log.error("关闭待支付订单异常");
			return R.failed("关闭待支付订单异常");
		}
	}


	/**
	 * 订单关闭-支付中
	 * @param ordPay
	 */
	private R closeOrderPaying(PayOrderQueryInfoRespDto ordPay){
		try{
			//查询通道流水信息-查询原通道流水号
			GalleryLogQueryReqDto reqDto = new GalleryLogQueryReqDto();
			reqDto.setOrderId(ordPay.getOrderId());
			if(BizTypeEnum.STAGE.getCode().equals(ordPay.getBizType())){
				reqDto.setOrderType("00");//支付订单
			}else if(BizTypeEnum.REPAY.getCode().equals(ordPay.getBizType())){
				reqDto.setOrderType("06");//还款单
			}
			R result= woopayOrderFeign.galleryLogQuery(reqDto);
			if(result.isFail()){
				log.error("查询原通道流水号失败!");
				return R.failed();
			}
			log.info("查询通道流水信息返回结果：{}",result);
			GalleryQueryListRespDto galleryrespDto = ConvertUtils.convertData(result.getData(),GalleryQueryListRespDto.class);
			List<GalleryQueryRespDto> list = galleryrespDto.getGalleryQueryList();
			for(GalleryQueryRespDto respDto:list){
				if(respDto.getTrxStatus().equals(GalleryOrderStatusEnum.PAYTING.getCode())){
					log.info("调通道接口关闭订单！");
					R galleryOrderColse = galleryOrderColse(ordPay,respDto.getGalleryOrderId());
					if(galleryOrderColse.isFail()){
						log.error("关单失败");
					}
					log.info("当该订单为分期支付单，通知资方取消借款申请，解除额度冻结！");
					if(BizTypeEnum.STAGE.getCode().equals(ordPay.getBizType())){
						R notifyRes = closeOrderNotify(ordPay);
						if(notifyRes.isFail()){
							log.error("通知资方借款申请取消失败");
							return R.failed("通知资方借款申请取消失败");
						}
						log.info("订单【"+ordPay.getOrderId()+"】关闭时，更新调整订单为已关闭！");
						AdjustUpdateReqDto updateAdjust = new AdjustUpdateReqDto();
						updateAdjust.setOrderId(ordPay.getOrderId());
						updateAdjust.setAdjustAcctStatus(AdjustAcctStatusEnum.CLOSED.getCode());
						woopayOrderFeign.updateAdjustById(updateAdjust);
					}
				}
			}
			return R.ok();
		}catch(Exception e){
			log.error("关闭支付中订单异常");
			return R.failed("关闭支付中订单异常");
		}
	}

	/**
	 * 中金关单
	 * @param respDto
	 * @param galleryId
	 * @return
	 */
	private R galleryOrderColse(PayOrderQueryInfoRespDto respDto,String galleryId ) {
		try{
			//调用中金订单关闭
			OrderColseDto OrderColseDto = new OrderColseDto();
			OrderColseDto.setCloseType("10");//10 关单
			OrderColseDto.setPaymentTxSN(galleryId);
			OrderColseDto.setTxSN(sequence.nextNo());
			log.info("订单关闭输入信息：【{}】", OrderColseDto);
			R r = cpcnServiceFeign.orderColse(OrderColseDto);
			log.info("订单关闭返回结果：{}",r);
			if(r.isFail() || r.getData()==null){
				log.info("营销调整关闭订单失败");
				return R.failed();
			}
			OrderColseResDto orderColseResDto = ConvertUtils.convertData(r.getData(),OrderColseResDto.class);
			log.info("支付通道返回信息:{}",r);
			//关单状态，10=关单成功，20=关单失败
			if(orderColseResDto.getStatus().equals("20")){
				log.info("营销调整关闭订单中金返回关单失败");
				return R.failed();
			}
			//更新通道流水表状态为支付失败
			GalleryLogUpdateReqDto reqDto = new GalleryLogUpdateReqDto();
			reqDto.setTrxStatus(GalleryOrderStatusEnum.PAY_FAILD.getCode());
			reqDto.setRespCode(orderColseResDto.getResponseCode());
			reqDto.setRespMsg(orderColseResDto.getResponseMessage());
			reqDto.setGalleryOrderId(galleryId);
			log.info("更新通道流水表状态输入信息：【{}】", reqDto);
			R galleryResult = woopayOrderFeign.galleryLogUpdate(reqDto);
			log.info("更新通道流水表状态输出信息：【{}】", galleryResult);
			if(!galleryResult.isSuccess()){
				log.info("营销调整更新通道流水表失败");
				return R.failed();
			}
			//更新订单流水表状态为待支付
			PayOrderUpdateReqDto orderReqDto = new PayOrderUpdateReqDto();
			orderReqDto.setOrderStatus(OrderStatusEnum.WAIT_PAY.getCode());
			orderReqDto.setOrderId(respDto.getOrderId());
			log.info("更新订单流水表状态输入信息：【{}】", orderReqDto);
			R orderResult = woopayOrderFeign.updateById(orderReqDto);
			log.info("更新订单流水表状态输出信息：【{}】", orderResult);
			if(!orderResult.isSuccess()){
				log.error("营销调整更新订单流水表失败");
				return R.failed();
			}
			return R.ok();
		}catch (Exception e){
			log.error("调用中金关单异常");
			return R.failed("调用中金关单异常");
		}
	}

	/**
	 * 如果为支付单，则需要调资方借款申请取消接口，解除额度冻结 还款单不需要
	 */
	private R closeOrderNotify(PayOrderQueryInfoRespDto ordPay){
		try{
			log.info("订单【"+ordPay.getOrderId()+"】关闭时，开始进行借款申请取消通知发送！");
			CustBorrowCancelReqDto custBorrowCancelReqDto = new CustBorrowCancelReqDto();
			custBorrowCancelReqDto.setOrderId(ordPay.getOrderId());
			R r1 = intoFeign.borrowCancel(custBorrowCancelReqDto, SecurityConstants.FROM_IN);
			if(r1.isFail()){
				log.info("订单【"+ordPay.getOrderId()+"】关闭时，借款申请取消通知发送失败！");
				return R.failed();
			}else {
				log.info("订单【"+ordPay.getOrderId()+"】关闭时，借款申请取消通知发送成功！");
			}
			R dismissCreditRes = creditQuotaChange(ordPay);
			if(dismissCreditRes.isFail()){
				log.error("订单解除额度冻结失败");
				return R.failed();
			}
			return R.ok();
		}catch (Exception e){
			log.error("借款申请取消异常");
			return R.failed("借款申请取消异常");
		}
	}

	/**
	 * 订单关闭则调信贷中心解除冻结
	 * @param ordPay
	 * @return
	 */
	public R creditQuotaChange(PayOrderQueryInfoRespDto ordPay) {
		try{
			if(ordPay.getQuotaUpdateStatus().equals(QuotaChangeEnum.DISMISS.getCode())){
				log.info("已对该笔订单进行额度解冻，不再调信贷系统！");
				return R.ok();
			}
			QuotaChangeReqDto changeReqDto = new QuotaChangeReqDto();
			changeReqDto.setChangeAmout(ordPay.getFunderPayAmt());
			changeReqDto.setCustomerId(ordPay.getCustomerId());
			changeReqDto.setMerchantId(ordPay.getMerchantId());
			changeReqDto.setChangeType(QuotaChangeEnum.DISMISS.getCode());
			log.info("调信贷中心解除冻结入参:{}",changeReqDto);
			R result = intoFeign.quotaChange(changeReqDto, SecurityConstants.FROM_IN);
			if(result.isFail()){
				log.info("调信贷中心解除冻结服务失败原因：【{}】",result.getMsg());
				return R.failed();
			}
			PayOrderUpdateReqDto creditOrdPay = new PayOrderUpdateReqDto();
			//更新订单表额度冻结状态
			creditOrdPay.setQuotaUpdateStatus(QuotaChangeEnum.DISMISS.getCode());
			creditOrdPay.setOrderId(ordPay.getOrderId());
			log.info("更新支付订单流水表的额度变更状态入参:{}",creditOrdPay);
			R payOrderResult = woopayOrderFeign.updateById(creditOrdPay);
			if(payOrderResult.isFail()){
				return R.failed();
			}
			return R.ok();
		}catch (Exception e){
			log.error("解除额度冻结异常");
			return R.failed("解除额度冻结异常");
		}
	}
}
