package com.sunyard.woopay.exchange.manager;

import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.*;
import com.sunyard.woopay.common.core.constant.errorCodeEnums.BizDealError;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.credit.dto.req.CustBorrowCancelReqDto;
import com.sunyard.woopay.credit.dto.req.QuotaChangeReqDto;
import com.sunyard.woopay.data.entity.OrderLogAdjust;
import com.sunyard.woopay.exchange.dto.MkAdjustRespDto;
import com.sunyard.woopay.exchange.dto.MkadjustDto;
import com.sunyard.woopay.exchange.dto.OrderAdjustDto;
import com.sunyard.woopay.exchange.dto.OrderAdjustReqDto;
import com.sunyard.woopay.exchange.enums.OrderPayDealError;
import com.sunyard.woopay.service.channel.dto.request.OrderColseDto;
import com.sunyard.woopay.service.channel.dto.response.OrderColseResDto;
import com.sunyard.woopay.service.channel.feign.CpcnServiceFeign;
import com.sunyard.woopay.service.order.dto.req.*;
import com.sunyard.woopay.service.order.dto.resp.GalleryQueryListRespDto;
import com.sunyard.woopay.service.order.dto.resp.GalleryQueryRespDto;
import com.sunyard.woopay.service.order.dto.resp.PayOrderQueryInfoRespDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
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

	public ResponseDto<MkAdjustRespDto> execute(OrderAdjustReqDto reqContentDto) {
		//根据订单编号查询订单流水
		log.info("《========================营销调整开始，调整流水入参{}",reqContentDto);
		MkAdjustRespDto mkAdjustRespDto=new MkAdjustRespDto();
		ResponseDto responseDto =new ResponseDto<>();
		try {
			PayOrderQueryReqDto payOrderQueryReqDto=new PayOrderQueryReqDto();
			payOrderQueryReqDto.setOrderId(reqContentDto.getOrderId());
			R r1 = woopayOrderFeign.payOrderQuery(payOrderQueryReqDto);
			if (r1.isFail() || null ==r1.getData()) {
				String msg = "支付订单不存在，支付订单号：" + reqContentDto.getOrderId();
			   return ResponseDto.failureResp(OrderPayDealError.ORDER_NO_ERROR.getCode(),OrderPayDealError.ORDER_NO_ERROR.getCode());
			}
			PayOrderQueryInfoRespDto payOrderQueryInfoRespDto = ConvertUtils.convertData(r1.getData(), PayOrderQueryInfoRespDto.class);
			log.info("支付订单查询结果：【支付订单：{}】", payOrderQueryInfoRespDto);
			String customerId=payOrderQueryInfoRespDto.getCustomerId();
			//根据订单号，查询该笔订单是否已被调整过
			//TODO 需要调整 订单号维度查询调整流水 登记或调整状态的流水处理
			R<List<OrderLogAdjust>> result = woopayOrderFeign.queryByOrderId(reqContentDto.getOrderId());
			if(result.isSuccess()){
				List<OrderLogAdjust> list=result.getData();
				if (result.getData().size() != 0) {
					log.info("该笔订单已进行营销调整，不能重复发起！{}",responseDto);
					mkAdjustRespDto.setResult(BizDealError.ORDER_MKT_ORDER_ADJUSTED.getCode());
					mkAdjustRespDto.setResultMsg(BizDealError.ORDER_MKT_ORDER_ADJUSTED.getMsg());
					return ResponseDto.successResp(mkAdjustRespDto);
				}
			}
			//根据调整流水号查询订单调整表，若已调整，返回优惠券已使用
			List<OrderAdjustDto> orderAdjustList = reqContentDto.getAdjustList();
			responseDto=marketing(orderAdjustList,customerId);
			log.info("《========================营销调整结束，调整流水入参{}",reqContentDto);
			return responseDto;
		}catch (Exception e ) {
			log.error("营销调整异常,{}", e.getMessage());
			return ResponseDto.failureResp(null,null);
		}
	}

	@Klock(keys = {"#customerId"})
	private ResponseDto<MkAdjustRespDto> marketing(List<OrderAdjustDto> orderAdjustList, String customerId){
		//  List<ActualAdjustDto> actualAdjustDtoList = new ArrayList<>();
		//已调整的调整流水列表
		List<MkadjustDto> adjustListResult=new ArrayList<>();
		//已登记的调整流水列表
		List<MkadjustDto> regListResult=new ArrayList<>();

		MkAdjustRespDto mkAdjustRespDto=new MkAdjustRespDto();
		for(OrderAdjustDto adjustDto : orderAdjustList){
			//根据调整流水号查询订单调整表，若已调整，返回优惠券已使用
			R<List<OrderLogAdjust>> r=woopayOrderFeign.queryByAdjustMkId(adjustDto.getAdjustMktId());
			List<OrderLogAdjust> listMk=r.getData();
			if(listMk.isEmpty()){
				continue;
			}
			//判断是否能使用的优惠券的标识
			boolean usedFlag=true;
			String resutlMsg="";
			OrderLogAdjust orderLogAdjust=listMk.get(0);

			//根据
			PayOrderQueryReqDto payOrderQueryReqDto=new PayOrderQueryReqDto();
			payOrderQueryReqDto.setOrderId(orderLogAdjust.getOrderId());

			R r1 = woopayOrderFeign.payOrderQuery(payOrderQueryReqDto);
			if (r1.isFail()) {
				log.info("支付订单查询结果：【支付订单不存在：{}】", orderLogAdjust.getOrderId());
				String msg = "支付订单不存在，支付订单号：" + orderLogAdjust.getOrderId();
				mkAdjustRespDto.setResult(BizDealError.ORDER_NO_ERROR.getCode());
				mkAdjustRespDto.setResultMsg(BizDealError.ORDER_NO_ERROR.getMsg());
				return ResponseDto.successResp(mkAdjustRespDto);
			}
			PayOrderQueryInfoRespDto oriOrderLogPay = ConvertUtils.convertData(r1.getData(), PayOrderQueryInfoRespDto.class);
			log.info("支付订单查询结果：【支付订单：{}】", oriOrderLogPay);

			if(AdjustAcctStatusEnum.ADJUSTED.getCode().equals(orderLogAdjust.getAdjustAcctStatus())){
				//调整状态为 已调整 返回 优惠券已使用
				log.info("营销已经被使用，调整流水编号：{}",adjustDto.getAdjustMktId());
				MkadjustDto mkadjustDto=new MkadjustDto();
				BeanUtils.copyProperties(orderLogAdjust,mkadjustDto);
				mkAdjustRespDto.setAdjustList(adjustListResult);
				mkAdjustRespDto.setResult(BizDealError.ORDER_MKT_USERD.getCode());
				mkAdjustRespDto.setResultMsg(BizDealError.ORDER_MKT_USERD.getMsg());
				return ResponseDto.successResp(mkAdjustRespDto);
//				usedFlag=false;
			}else if(AdjustAcctStatusEnum.REGISTERED.getCode().equals(orderLogAdjust.getAdjustAcctStatus())){
				switch(oriOrderLogPay.getOrderStatus()) {
					case "3":
						//TODO 支付成功，返回优惠券已使用
						log.info("调整流水【{}】的原订单【{}】已经支付成功",adjustDto.getAdjustMktId(),oriOrderLogPay.getOrderId());
						usedFlag = false;
						break;
					case "1":
						//TODO 待支付，直接关闭订单 返回优惠券已使用
						log.info("调整流水【{}】的原订单【{}】为待支付，进行关单处理",adjustDto.getAdjustMktId(),oriOrderLogPay.getOrderId());
						R closeWaitPay = closeOrderWaitPay(oriOrderLogPay);
						if(closeWaitPay.isFail()){
							usedFlag = false;
						}
						break;
					case "2":
						//TODO 支付中，调中金关单 返回优惠券已使用
						log.info("调整流水【{}】的原订单【{}】在支付中，进行关单处理",adjustDto.getAdjustMktId(),oriOrderLogPay.getOrderId());
						R closePaying = closeOrderPaying(oriOrderLogPay);
						if(closePaying.isFail()){
							usedFlag = false;
						}
						break;
					default:break;
				}
			}
			if(!usedFlag){
//				mkAdjustRespDto.setResult("F");
				//    OrderAdjustDto orderAdjustDto=new OrderAdjustDto();
				//    orderAdjustDto.setAdjustMktId(orderLogAdjust.getAdjustMktId());
				log.info("该营销不能使用，调整流水编号：{}",adjustDto.getAdjustMktId());
				MkadjustDto mkadjustDto=new MkadjustDto();
				BeanUtils.copyProperties(orderLogAdjust,mkadjustDto);
//				mkAdjustRespDto.setAdjustList(adjustListResult);
				mkAdjustRespDto.setResult(BizDealError.ORDER_MKT_USERD.getCode());
				mkAdjustRespDto.setResultMsg(BizDealError.ORDER_MKT_USERD.getMsg());
				return ResponseDto.successResp(mkAdjustRespDto);
			}
//			else {
				MkadjustDto mkadjustDto=new MkadjustDto();
				BeanUtils.copyProperties(orderLogAdjust,mkadjustDto);
//			}
		}
		//		mkAdjustRespDto.setResult("S");
		mkAdjustRespDto.setResult("S");
		log.info("营销可使用{}",orderAdjustList);
//		mkAdjustRespDto.setAdjustList(regListResult);
		return ResponseDto.successResp(mkAdjustRespDto);
	}

	/**
	 * 订单关闭-待支付
	 * @param ordPay
	 * @return
	 */
	private R closeOrderWaitPay(PayOrderQueryInfoRespDto ordPay){
		try{
			log.info("当该订单为分期支付单，通知资方取消借款申请，解除额度冻结！");
			if(BizTypeEnum.STAGE.getCode().equals(ordPay.getBizType())){
				R closeRes = closeOrderNotify(ordPay);
				if(closeRes.isFail()){
					log.info("通知资方取消借款申请，解除额度冻结失败！");
					return R.failed("通知资方取消借款申请，解除额度冻结失败");
				}
			}else{
				PayOrderUpdateReqDto creditOrdPay = new PayOrderUpdateReqDto();
				creditOrdPay.setOrderStatus(OrderStatusEnum.PAY_CANCEL.getCode());
				creditOrdPay.setOrderStatusDesc("已取消");
				creditOrdPay.setOrderId(ordPay.getOrderId());
				log.info("更新支付订单流水表的状态入参:{}",creditOrdPay);
				R payOrderResult = woopayOrderFeign.updateById(creditOrdPay);
				if(payOrderResult.isFail()){
					log.error("更新支付订单状态失败");
					return R.failed("更新支付订单状态失败");
				}
				updateAdjust(ordPay);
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
				return R.failed("查询原通道流水号失败");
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
						return R.failed("关单失败");
					}
					log.info("当该订单为分期支付单，通知资方取消借款申请，解除额度冻结！");
					if(BizTypeEnum.STAGE.getCode().equals(ordPay.getBizType())){
						R notifyRes = closeOrderNotify(ordPay);
						if(notifyRes.isFail()){
							log.error("通知资方借款申请取消失败");
							return R.failed("通知资方借款申请取消失败");
						}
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
				return R.failed("营销调整关闭订单中金返回关单失败");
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
				return R.failed("营销调整更新通道流水表失败");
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
				return R.failed("订单解除额度冻结失败");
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
				return R.failed("调信贷中心解除冻结服务失败原因：【{}】",result.getMsg());
			}
			PayOrderUpdateReqDto creditOrdPay = new PayOrderUpdateReqDto();
			//更新订单表额度冻结状态
			creditOrdPay.setQuotaUpdateStatus(QuotaChangeEnum.DISMISS.getCode());
			creditOrdPay.setOrderStatus(OrderStatusEnum.PAY_CANCEL.getCode());
			creditOrdPay.setOrderStatusDesc("已取消");
			creditOrdPay.setOrderId(ordPay.getOrderId());
			log.info("更新支付订单流水表的额度变更状态入参:{}",creditOrdPay);
			R payOrderResult = woopayOrderFeign.updateById(creditOrdPay);
			if(payOrderResult.isFail()){
				log.error("更新支付订单状态失败");
				return R.failed("更新支付订单状态失败");
			}
			updateAdjust(ordPay);
			return R.ok();
		}catch (Exception e){
			log.error("解除额度冻结异常");
			return R.failed("解除额度冻结异常");
		}
	}

	/**
	 * 更新订单调整为已关闭
	 * @param ordPay
	 * @return
	 */
	public R updateAdjust(PayOrderQueryInfoRespDto ordPay){
		log.info("订单【"+ordPay.getOrderId()+"】关闭时，更新调整订单为已关闭！");
		AdjustUpdateReqDto updateAdjust = new AdjustUpdateReqDto();
		updateAdjust.setOrderId(ordPay.getOrderId());
		updateAdjust.setAdjustAcctStatus(AdjustAcctStatusEnum.CLOSED.getCode());
		R updateAdj = woopayOrderFeign.updateAdjustById(updateAdjust);
		if(updateAdj.isFail()){
			log.error("更新订单调整表状态为已关闭失败");
			return R.failed();
		}
		return R.ok();
	}

}
