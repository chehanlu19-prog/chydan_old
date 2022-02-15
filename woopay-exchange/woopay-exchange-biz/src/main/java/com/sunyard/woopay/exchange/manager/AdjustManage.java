package com.sunyard.woopay.exchange.manager;

import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.BizTypeEnum;
import com.sunyard.woopay.common.core.constant.enums.GalleryOrderStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.QuotaChangeEnum;
import com.sunyard.woopay.common.core.exception.OrderPayDealException;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.credit.dto.req.CustBorrowCancelReqDto;
import com.sunyard.woopay.credit.dto.req.QuotaChangeReqDto;
import com.sunyard.woopay.exchange.dto.OrderAdjustReqDto;
import com.sunyard.woopay.service.order.dto.req.GalleryLogQueryReqDto;
import com.sunyard.woopay.service.order.dto.req.PayOrderUpdateReqDto;
import com.sunyard.woopay.service.order.dto.resp.GalleryQueryListRespDto;
import com.sunyard.woopay.service.order.dto.resp.GalleryQueryRespDto;
import com.sunyard.woopay.service.order.dto.resp.PayOrderQueryInfoRespDto;
import com.sunyard.woopay.service.order.exception.OrderException;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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

	@Autowired
	private IntoFeign intoFeign;

    private GalleryOrderManager galleryOrderManager;

	public void execute(OrderAdjustReqDto reqContentDto) {
		//根据调整流水号查询订单调整表，若已调整，返回优惠券已使用


	}

	private void closeOrder(PayOrderQueryInfoRespDto ordPay){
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
			throw new OrderPayDealException("","查询原通道流水号失败!");
		}
		log.info("查询通道流水信息返回结果：{}",result);
		GalleryQueryListRespDto galleryrespDto = ConvertUtils.convertData(result.getData(),GalleryQueryListRespDto.class);
		List<GalleryQueryRespDto> list = galleryrespDto.getGalleryQueryList();
		for(GalleryQueryRespDto respDto:list){
			if(respDto.getTrxStatus().equals(GalleryOrderStatusEnum.PAYTING.getCode())){
				log.info("调通道接口关闭订单！");
				galleryOrderManager.galleryOrderColse(ordPay,respDto.getGalleryOrderId());
				if(BizTypeEnum.STAGE.getCode().equals(ordPay.getBizType())){
					closeOrderNotify(ordPay);
				}
			}
		}
	}

	//如果为支付单，则需要调资方借款申请取消接口，解除额度冻结 还款单不需要
	private void closeOrderNotify(PayOrderQueryInfoRespDto ordPay){
		//调信贷解除额度冻结
		creditQuotaChange(ordPay);
		PayOrderUpdateReqDto creditOrdPay = new PayOrderUpdateReqDto();
		//更新订单表额度冻结状态
		creditOrdPay.setQuotaUpdateStatus(QuotaChangeEnum.DISMISS.getCode());
		creditOrdPay.setOrderId(ordPay.getOrderId());
		log.info("更新支付订单流水表的额度变更状态入参:{}",creditOrdPay);
		R result = woopayOrderFeign.updateById(creditOrdPay);
		if(result.isFail()){
			throw new OrderPayDealException(result.getCode()+"",result.getMsg());
		}

		//分期付的支付订单关闭时，发借款申请取消通知
		log.info("订单【"+ordPay.getOrderId()+"】关闭时，开始进行借款申请取消通知发送！");
		CustBorrowCancelReqDto custBorrowCancelReqDto = new CustBorrowCancelReqDto();
		custBorrowCancelReqDto.setOrderId(ordPay.getOrderId());
		R r1 = intoFeign.borrowCancel(custBorrowCancelReqDto, SecurityConstants.FROM_IN);
		if(r1.isFail()){
			log.info("订单【"+ordPay.getOrderId()+"】关闭时，借款申请取消通知发送失败！");
		}else {
			log.info("订单【"+ordPay.getOrderId()+"】关闭时，借款申请取消通知发送成功！");
		}
	}

	/**
	 * 订单关闭则调信贷中心解除冻结
	 * @param ordPay
	 * @return
	 */
	public void creditQuotaChange(PayOrderQueryInfoRespDto ordPay) {
		if(ordPay.getQuotaUpdateStatus().equals(QuotaChangeEnum.DISMISS.getCode())){
			log.info("已对该笔订单进行额度解冻，不再调信贷系统！");
			return;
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
			throw new OrderException("调信贷中心解除冻结服务失败原因"+result.getMsg());
		}
	}




}
