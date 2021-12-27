package com.sunyard.woopay.service.order.manager;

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
		orderLogPayService.updateChargeOffStatus(orderLogPay.getOrderId(),ChargeOffStatusEnum.ACCTING.getCode());
		//调账户中心记账
		AmtTradeAcctReqDto reqDto = new AmtTradeAcctReqDto();
		reqDto.setAcctAmt(orderLogPay.getOrderPayAmt().subtract(orderLogPay.getGalleryFeeAmt()).toString());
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
		log.info("支付记账服务结束：");
	}

}
