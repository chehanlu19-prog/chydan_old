package com.sunyard.woopay.service.order.manager;

import com.sunyard.woopay.common.core.constant.enums.OrderStatusEnum;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.service.account.api.feign.AccountServiceFeign;
import com.sunyard.woopay.service.account.dto.req.AmtTradeAcctReqDto;
import com.sunyard.woopay.service.order.service.OrderLogGalleryService;
import com.sunyard.woopay.service.order.service.OrderLogPayService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @Description:
 * @Auther: li.xiang
 * @create: 2021/12/18
 */

@Slf4j
@Service
@AllArgsConstructor
public class PayAcctManager {

	@Autowired
	private AccountManage accountManage;

	@Autowired
	private AccountServiceFeign accountFeign;

	private final OrderLogPayService orderLogPayService;
	private final OrderLogGalleryService orderLogGalleryService;
	/**
	 * 支付记账服务
	 * @return
	 */
	public void payAcct() {
		//查询支付流水表 条件：订单状态为成功，查询日期为3天内的订单
		List<OrderLogPay> orderList = orderLogPayService.queryByOrderStatus(OrderStatusEnum.PAY_SUCCESS.getCode(),"","" ,"00");
		if(orderList.isEmpty()){
			log.info("未查询到可记账的订单列表！");
			return;
		}
		for(OrderLogPay orderLogPay :orderList){
			//更新订单流水为落账中
			orderLogPay.setChargeOffStatus("01");
			orderLogPay.setUpdatedTime(LocalDateTime.now());
			orderLogPayService.updateById(orderLogPay);
			//调账户中心记账
			AmtTradeAcctReqDto reqDto = new AmtTradeAcctReqDto();
			reqDto.setAcctAmt(orderLogPay.getOrderPayAmt().toString());
			reqDto.setAcctNo("");//账户号
			reqDto.setBookNo("");//电子账簿号
			reqDto.setAcctType("01");//01-支付 02-退款 03-分账 04-提现 05-充值"
			reqDto.setOrderId(orderLogPay.getOrderId());
			reqDto.setTrxScenes(orderLogPay.getBizScenes());
			R result= accountFeign.tradeAcctRecord(reqDto);
			if (!result.isSuccess()){
				log.info("调账户中心返回错误：{}",result.getMsg());
				continue;
			}
			//更新订单流水落账结果
			orderLogPay.setChargeOffStatus("02");//已落账
			orderLogPay.setUpdatedTime(LocalDateTime.now());
			orderLogPayService.updateById(orderLogPay);

		}
	}

}
