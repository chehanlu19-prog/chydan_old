package com.sunyard.woopay.service.order.manager;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.*;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.service.account.api.feign.AccountServiceFeign;
import com.sunyard.woopay.service.account.dto.req.AmtTradeAcctReqDto;
import com.sunyard.woopay.service.order.exception.OrderException;
import com.sunyard.woopay.service.order.service.OrderLogPayService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @Description: 支付记账
 * @Auther: li.xiang
 * @create: 2021/12/19
 */
@Slf4j
@Service
@AllArgsConstructor
public class ExecutePayAcct {
	@Autowired
	private AccountServiceFeign accountFeign;

	private final OrderLogPayService orderLogPayService;

	@Transactional(rollbackFor = {Exception.class} )
	public void executePayAcct(OrderLogPay orderLogPay) {
		log.info("支付记账服务开始：");
		if(BizTypeEnum.REPAY.getCode().equals(orderLogPay.getBizType())){
			log.info("还款记账");
			repayPayAcct(orderLogPay);
		}else{
			log.info("支付记账");
			payPayAcct(orderLogPay);
		}
		log.info("支付记账服务结束：");
	}

	/**
	 * 支付记账
	 * @param orderLogPay
	 */
	public void payPayAcct(OrderLogPay orderLogPay) {
		//更新订单流水为落账中
		orderLogPayService.updateChargeOffStatus(orderLogPay.getOrderId(),ChargeOffStatusEnum.ACCTING.getCode());
		//调账户中心记账
		AmtTradeAcctReqDto reqDto = new AmtTradeAcctReqDto();
		reqDto.setAcctAmt(orderLogPay.getPayAmt().subtract(orderLogPay.getGalleryFeeAmt()).toString());
		reqDto.setBlngSrcId(orderLogPay.getMerchantId());//商户号
		reqDto.setBlngSrcTp(BlngSrcTpEnum.MERCHANT.getCode());//所属源类型
		reqDto.setGalleryId(orderLogPay.getGalleryId());//通道号
		reqDto.setBookType(AcctBookTypeEnum.PEND_BOOK.getCode());//商户在途账户
		reqDto.setOrderId(orderLogPay.getOrderId());
		reqDto.setTrxScenes(AcctTrxScenesEnum.PAY.getCode());
		log.info("调账户中心记账入参：{}",reqDto);
		R result= accountFeign.tradeAcctRecord(reqDto, SecurityConstants.FROM_IN);
		log.info("调账户中心记账出参：{}",result);
		if (!result.isSuccess()){
			throw new OrderException("调账户中心记账返回错误:"+result.getMsg());
		}
		//更新订单流水落账结果
		orderLogPayService.updateChargeOffStatus(orderLogPay.getOrderId(),ChargeOffStatusEnum.ACCT_SUCCESS.getCode());

	}
	/**
	 * 还款记账
	 * @param orderLogPay
	 */
	public void repayPayAcct(OrderLogPay orderLogPay) {
		if(orderLogPay.getOrderId().equals(orderLogPay.getPrntOrderId())){
			log.info("父还款订单，无需记账");
			return;
		}
		//更新订单流水为落账中
		orderLogPayService.updateChargeOffStatus(orderLogPay.getOrderId(),ChargeOffStatusEnum.ACCTING.getCode());
		//调账户中心记账
		AmtTradeAcctReqDto reqDto = new AmtTradeAcctReqDto();
		reqDto.setAcctAmt(orderLogPay.getPayAmt().subtract(orderLogPay.getGalleryFeeAmt()).toString());
		reqDto.setGalleryId(orderLogPay.getGalleryId());//通道号
		reqDto.setOrderId(orderLogPay.getOrderId());
		reqDto.setTrxScenes(AcctTrxScenesEnum.REPAY.getCode());
		reqDto.setBlngSrcId(orderLogPay.getFunderId());//商户号
		reqDto.setBlngSrcTp(BlngSrcTpEnum.FUNDER.getCode());//所属源类型
		reqDto.setBookType(AcctBookTypeEnum.FUNDER_BOOK.getCode());//商户在途账户
		log.info("调账户中心记账入参：{}",reqDto);
		R result= accountFeign.tradeAcctRecord(reqDto, SecurityConstants.FROM_IN);
		log.info("调账户中心记账出参：{}",result);
		if (!result.isSuccess()){
			throw new OrderException("调账户中心记账返回错误:"+result.getMsg());
		}
		//更新订单流水落账结果
		orderLogPayService.updateChargeOffStatus(orderLogPay.getOrderId(),ChargeOffStatusEnum.ACCT_SUCCESS.getCode());
		//判断是否所有子单全部记账成功  根据订单编号的父订单编号查询所有子退款订单
		QueryWrapper Wrapper = new QueryWrapper();
		Wrapper.eq("prnt_order_id",orderLogPay.getPrntOrderId());
		List<OrderLogPay> orderLogList =orderLogPayService.list(Wrapper);
		if(orderLogList.size()<=0){
			log.info("未查询到还款订单信息!");
			return;
		}
		//判断是否所有的子订单都已经记账完成
		for(int i=0; i<orderLogList.size(); i++){
			if(!orderLogList.get(i).getOrderId().equals(orderLogList.get(i).getPrntOrderId())
					&& !ChargeOffStatusEnum.ACCT_SUCCESS.getCode().equals(orderLogList.get(i).getChargeOffStatus())){
				continue;
			}
			//都记账成功时，更新父还款订单状态为记账中
			if(i == (orderLogList.size()-1)){
				orderLogPayService.updateChargeOffStatus(orderLogPay.getPrntOrderId(),ChargeOffStatusEnum.ACCT_SUCCESS.getCode());
			}
		}

	}

}
