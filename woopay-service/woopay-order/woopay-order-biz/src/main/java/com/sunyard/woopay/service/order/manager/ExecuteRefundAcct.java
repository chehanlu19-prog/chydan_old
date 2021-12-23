package com.sunyard.woopay.service.order.manager;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.AcctBookTypeEnum;
import com.sunyard.woopay.common.core.constant.enums.AcctTrxScenesEnum;
import com.sunyard.woopay.common.core.constant.enums.BlngSrcTpEnum;
import com.sunyard.woopay.common.core.constant.enums.ChargeOffStatusEnum;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.data.entity.OrderLogRefund;
import com.sunyard.woopay.service.account.api.feign.AccountServiceFeign;
import com.sunyard.woopay.service.account.dto.req.AmtTradeAcctReqDto;
import com.sunyard.woopay.service.order.exception.OrderException;
import com.sunyard.woopay.service.order.service.OrderLogRefundService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @description:
 * @author: ali.lv
 * @create: 2021/12/21 2:36 下午
 **/
@Slf4j
@Service
@AllArgsConstructor
public class ExecuteRefundAcct {

	@Autowired
	private AccountServiceFeign accountFeign;

	private final OrderLogRefundService orderLogRefundService;

	@Transactional(rollbackFor = {Exception.class} )
	public void executeRefundAcct(OrderLogRefund orderLogRefund) {
		//更新退款订单流水为落账中
		OrderLogRefund ordRefund = new OrderLogRefund();
		ordRefund.setRefundId(orderLogRefund.getRefundId());
		ordRefund.setChargeOffStatus(ChargeOffStatusEnum.ACCTING.getCode());
		ordRefund.setUpdatedTime(LocalDateTime.now());
		orderLogRefundService.updateById(ordRefund);
		//调账户中心记账
		AmtTradeAcctReqDto reqDto = new AmtTradeAcctReqDto();
		reqDto.setAcctAmt(orderLogRefund.getOrderShRefundAmt().toString());
		if("00".equals(orderLogRefund.getRefundType())){ //退支付
			reqDto.setBlngSrcId(orderLogRefund.getMerchantId());//商户号
			reqDto.setBlngSrcTp(BlngSrcTpEnum.MERCHANT.getCode());//所属源类型
			reqDto.setBookType(AcctBookTypeEnum.FREE_BOOK.getCode());//商户退款冻结账户
			reqDto.setTrxScenes(AcctTrxScenesEnum.REFUND.getCode());//退支付
		}else{ //退还款
			reqDto.setBlngSrcId(orderLogRefund.getFunderId());//资方
			reqDto.setBlngSrcTp(BlngSrcTpEnum.FUNDER.getCode());//所属源类型
			reqDto.setBookType(AcctBookTypeEnum.FUNDER_BOOK.getCode());//资方收款户
			reqDto.setTrxScenes(AcctTrxScenesEnum.REFUND.getCode());//退还款
		}
		reqDto.setGalleryId(orderLogRefund.getGalleryId());//通道号
		reqDto.setOrderId(orderLogRefund.getRefundId());
		log.info("调账户中心记账入参：{}",reqDto);
		R result= accountFeign.tradeAcctRecord(reqDto, SecurityConstants.FROM_IN);
		log.info("调账户中心记账出参：{}",result);
		if (!result.isSuccess()){
			throw new OrderException("调账户中心记账返回错误:"+result.getMsg());
		}
		//更新退款订单流水落账结果
		ordRefund.setChargeOffStatus(ChargeOffStatusEnum.ACCT_SUCCESS.getCode());//已落账
		ordRefund.setUpdatedTime(LocalDateTime.now());
		orderLogRefundService.updateById(ordRefund);
		//判断是否所有子单全部记账成功  根据订单编号的父订单编号查询所有子退款订单
		QueryWrapper fWrapper = new QueryWrapper();
		fWrapper.eq("prnt_refund_id",orderLogRefund.getPrntRefundId());
		List<OrderLogRefund> orderLogRefundList =orderLogRefundService.list(fWrapper);
		if(orderLogRefundList.size()<=0){
			log.info("未查询到退款订单信息!");
			return;

		}
		boolean prntFlag = true;
		for(OrderLogRefund orderLogRefund1:orderLogRefundList){
			if(!orderLogRefund1.getRefundId().equals(orderLogRefund1.getPrntRefundId())){
				if(!ChargeOffStatusEnum.ACCT_SUCCESS.getCode().equals(orderLogRefund1.getChargeOffStatus())){
					prntFlag = false;
				}
			}
		}
		//所有子订单记账成功 修改父订单记账状态
		if(prntFlag){
			orderLogRefundService.updateRefundStatus(orderLogRefund.getPrntRefundId(),"","",ChargeOffStatusEnum.ACCT_SUCCESS.getCode(),"");
		}
	}
}
