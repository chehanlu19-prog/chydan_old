package com.sunyard.woopay.service.order.manager;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.AcctBookTypeEnum;
import com.sunyard.woopay.common.core.constant.enums.AcctTrxScenesEnum;
import com.sunyard.woopay.common.core.constant.enums.BlngSrcTpEnum;
import com.sunyard.woopay.common.core.constant.enums.ChargeOffStatusEnum;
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
 * @ClassName: ExecuteRepayAcct
 * @Deescription: 执行还款记账功能
 * @Author: guangw.dang
 * @Date: 2022/1/11 18:14
 * @Version: V1.0
 **/
@Slf4j
@Service
@AllArgsConstructor
public class ExecuteRepayAcct {

	@Autowired
	private AccountServiceFeign accountFeign;

	private final OrderLogPayService orderLogPayService;


	@Transactional(rollbackFor = {Exception.class} )
	public void executeRefundAcct(OrderLogPay orderLogPay) {
		log.info("还款记账服务开始：");
		//更新还款子订单流水为落账中
		orderLogPayService.updateChargeOffStatus(orderLogPay.getOrderId(),ChargeOffStatusEnum.ACCTING.getCode());
		//调账户中心记账
		AmtTradeAcctReqDto reqDto = new AmtTradeAcctReqDto();
		reqDto.setAcctAmt(String.valueOf(orderLogPay.getPayAmt()));
		reqDto.setOrderId(orderLogPay.getOrderId());
		reqDto.setGalleryId(orderLogPay.getGalleryId());//通道号
		reqDto.setTrxScenes(AcctTrxScenesEnum.PAY.getCode());
		reqDto.setBlngSrcId(orderLogPay.getFunderId());//资方
		reqDto.setBlngSrcTp(BlngSrcTpEnum.FUNDER.getCode());//所属源类型
		reqDto.setBookType(AcctBookTypeEnum.FUNDER_BOOK.getCode());//资方收款户
		reqDto.setTrxScenes(AcctTrxScenesEnum.REFUND_REPAY.getCode());//退还款
		log.info("调账户中心记账入参：{}",reqDto);
		R result= accountFeign.tradeAcctRecord(reqDto, SecurityConstants.FROM_IN);
		log.info("调账户中心记账出参：{}",result);
		if (!result.isSuccess()){
			throw new OrderException("调账户中心记账返回错误:"+result.getMsg());
		}
		//更新还款子订单流水落账结果为已落账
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
		boolean prntFlag = true;
		for(OrderLogPay orderLogPay1:orderLogList){
			if(!ChargeOffStatusEnum.ACCT_SUCCESS.getCode().equals(orderLogPay1.getChargeOffStatus())){
				prntFlag = false;
			}
		}
		//所有子订单记账成功 修改父订单记账状态
		if(prntFlag){
			orderLogPayService.updateChargeOffStatus(orderLogPay.getPrntOrderId(),ChargeOffStatusEnum.ACCT_SUCCESS.getCode());
		}
	}
}
