package com.sunyard.woopay.service.order.manager;

import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.AcctBookTypeEnum;
import com.sunyard.woopay.common.core.constant.enums.AcctTradeEnum;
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

import java.time.LocalDateTime;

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
		//更新订单流水为落账中
		OrderLogPay ordPay = new OrderLogPay();
		ordPay.setOrderId(orderLogPay.getOrderId());
		ordPay.setChargeOffStatus(ChargeOffStatusEnum.ACCTING.getCode());
		ordPay.setUpdatedTime(LocalDateTime.now());
		orderLogPayService.updateById(orderLogPay);
		//调账户中心记账
		AmtTradeAcctReqDto reqDto = new AmtTradeAcctReqDto();
		reqDto.setAcctAmt(orderLogPay.getOrderPayAmt().subtract(orderLogPay.getGalleryFeeAmt()).toString());
		reqDto.setBlngSrcId(orderLogPay.getMerchantId());//商户号
		reqDto.setBlngSrcTp(BlngSrcTpEnum.MERCHANT.getCode());//所属源类型
		reqDto.setGalleryId(orderLogPay.getGalleryId());//通道号
		reqDto.setBookType(AcctBookTypeEnum.RECV_BOOK.getCode());//商户收款户
		reqDto.setOrderId(orderLogPay.getOrderId());
		reqDto.setTrxScenes(AcctTradeEnum.PAY.getCode());//01-支付 02-退款 03-充值 04-提现
		log.info("调账户中心记账入参：{}",reqDto);
		R result= accountFeign.tradeAcctRecord(reqDto, SecurityConstants.FROM_IN);
		log.info("调账户中心记账出参：{}",result);
		if (!result.isSuccess()){
			throw new OrderException("调账户中心记账返回错误:"+result.getMsg());
		}
		//更新订单流水落账结果
		ordPay.setChargeOffStatus(ChargeOffStatusEnum.ACCT_SUCCESS.getCode());//已落账
		ordPay.setUpdatedTime(LocalDateTime.now());
		orderLogPayService.updateById(ordPay);
		log.info("支付记账服务结束：");
	}

}
