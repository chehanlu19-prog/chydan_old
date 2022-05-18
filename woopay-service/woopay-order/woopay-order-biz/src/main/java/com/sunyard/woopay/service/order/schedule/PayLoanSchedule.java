package com.sunyard.woopay.service.order.schedule;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.FunderPayStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.OrderStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.SplitStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.SplitTypeEnum;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.credit.dto.req.CustLoanNotifyReqDto;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.data.entity.OrderLogSplit;
import com.sunyard.woopay.service.order.manager.AccountManage;
import com.sunyard.woopay.service.order.manager.ExecutePayLoan;
import com.sunyard.woopay.service.order.service.OrderLogPayService;
import com.sunyard.woopay.service.order.service.OrderLogSplitService;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.klock.annotation.Klock;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @Description:支付放款
 * @Auther: li.xiang
 * @create: 2021/12/7
 */
@Slf4j
@Service
@AllArgsConstructor
public class PayLoanSchedule {

	@Autowired
	private IntoFeign intoFeign;

	@Autowired
	private AccountManage accountManage;

	@Autowired
	private ExecutePayLoan executePayLoan;

	private final OrderLogPayService orderLogPayService;
	private final OrderLogSplitService orderLogSplitService;

	/**
	 * 支付成功执行放款
	 * @param ordPay
	 */
	public void payFunderLoan(OrderLogPay ordPay){
		try {
			log.info("支付成功后执行资方放款");
			//执行放款事务
			OrderLogSplit resDto =executePayLoan.executePayLoan(ordPay);
			//调放款成功通知服务
			loanNotice(resDto,ordPay);
		}catch (Exception e){
			log.info("当前订单号【{}】放款失败",ordPay.getOrderId(),e);
		}
	}

	/**
	 * 发起放款
	 */
	@XxlJob("invokeLoanHandler")
	public void invokeLoan(){
		log.info("放款服务开始：");
		List<OrderLogPay> orderList = orderLogPayService.queryByOrderStatus(OrderStatusEnum.PAY_SUCCESS.getCode(), FunderPayStatusEnum.WAIT_FUNDER_PAY.getCode(),"","");
		if(orderList.isEmpty()){
			log.info("未查询到可放款的订单列表！");
			return;
		}
		int executeNum = 0;
		for(OrderLogPay ordPay :orderList){
			try {
				executeNum = executeNum+1;
				log.info("执行次数:【{}】",executeNum);
				//执行放款事务
				OrderLogSplit resDto =executePayLoan.executePayLoan(ordPay);
				//调放款成功通知服务
				loanNotice(resDto,ordPay);
			}catch (Exception e){
				log.info("当前订单号【{}】放款失败",ordPay.getOrderId(),e);
			}
		}
	}

	/**
	 * 放款结果通知服务
	 * @return
	 */
	@Klock(keys = {"#ordPay.orderId"})
	public void loanNotice(OrderLogSplit orderLogSplit,OrderLogPay ordPay){
		//判断该方法是否已经执行过 --add by ali.lv
		log.info("调放款结果通知服务开始");
		QueryWrapper splitQuery = new QueryWrapper();
		splitQuery.eq("order_id",ordPay.getOrderId());
		splitQuery.eq("split_type", SplitTypeEnum.FUN_LEND.getCode());
		OrderLogSplit splitLog = orderLogSplitService.getOne(splitQuery);
		if(null != splitLog){
			if(SplitStatusEnum.SPLIT_SUCCESS.getCode().equals(splitLog.getSplitStatus()) ||
					SplitStatusEnum.SPLIT_FAILD.getCode().equals(splitLog.getSplitStatus())){
				log.info("放款结果通知服务执行完毕");
				return;
			}
		}
		//更新分账流水状态为：分账成功，分账失败
		orderLogSplitService.updateSplitStatus(orderLogSplit, orderLogSplit.getSplitStatus());
		boolean successFlag = orderLogSplit.getSplitStatus().equals(SplitStatusEnum.SPLIT_SUCCESS.getCode());
		if (successFlag){
			//更新支付订单表的订单状态为：已垫资
			ordPay.setRespCode(orderLogSplit.getRespCode());
			ordPay.setRespMsg(orderLogSplit.getRespMsg());
			orderLogPayService.updateFunderPayStatus(ordPay,FunderPayStatusEnum.FUNDER_PAY_SUCCESS.getCode());

			List<OrderLogSplit> bookList = new ArrayList<>();
			bookList.add(orderLogSplit);
			//调账户中心-资金分账
			if(!accountManage.tradeAcctSplit(bookList)){
				return;
			}
			//更新分账流水状态 已记账
			orderLogSplitService.updateSplitStatus(orderLogSplit, SplitStatusEnum.ACCT_SUCCESS.getCode());
			//更新支付订单表的订单状态为：已记账
			orderLogPayService.updateFunderPayStatus(ordPay,FunderPayStatusEnum.ACCT_SUCCESS.getCode());

			//调信贷中心 放款结果通知
			CustLoanNotifyReqDto reqDto = loanNotifyReqDto(ordPay,orderLogSplit);
			log.info("调信贷中心发起放款服务入参：【{}】",reqDto);
			R loanResult =intoFeign.loanNotify(reqDto,SecurityConstants.FROM_IN);
			log.info("调信贷中心发起放款服务出参：【{}】",loanResult);
			if(!loanResult.isSuccess()){
				//更新支付订单表的订单状态为：通知信贷失败
				orderLogPayService.updateFunderPayStatus(ordPay,FunderPayStatusEnum.NOTIFY_FAILD.getCode());
				log.info("调信贷中心发起放款服务失败，失败原因：【{}】",loanResult.getMsg());
				return;
			}
			//更新支付订单表的订单状态为：已通知
			orderLogPayService.updateFunderPayStatus(ordPay,FunderPayStatusEnum.NOTIFY_SUCCESS.getCode());
		}
	}

	public CustLoanNotifyReqDto loanNotifyReqDto(OrderLogPay ordPay, OrderLogSplit orderLogSplit){
		CustLoanNotifyReqDto reqDto = new CustLoanNotifyReqDto();
		reqDto.setOrderId(ordPay.getOrderId());
		reqDto.setGalleryOrderId(orderLogSplit.getSplitId());
		return reqDto;
	}
}
