package com.sunyard.woopay.service.order.schedule;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.BizTypeEnum;
import com.sunyard.woopay.common.core.constant.enums.ChargeOffStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.OrderStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.SplitStatusEnum;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.data.entity.OrderLogSplit;
import com.sunyard.woopay.service.channel.dto.request.PayApiDto;
import com.sunyard.woopay.service.channel.dto.response.PayApiResDto;
import com.sunyard.woopay.service.channel.feign.CpcnServiceFeign;
import com.sunyard.woopay.service.order.manager.AccountManage;
import com.sunyard.woopay.service.order.manager.ExecutePaySplitDetail;
import com.sunyard.woopay.service.order.service.OrderLogPayService;
import com.sunyard.woopay.service.order.service.OrderLogSplitService;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

/**
 * @Description:支付分账
 * @Auther: li.xiang
 * @create: 2021/12/6
 */
@Slf4j
@Service
@AllArgsConstructor
public class PaySplitSchedule {

	@Autowired
	private CpcnServiceFeign cannelFeign;

	@Autowired
	private AccountManage accountManage;

	@Autowired
	private ExecutePaySplitDetail executePaySplitDetail;

	private final OrderLogSplitService orderLogSplitService;
	private final OrderLogPayService orderLogPayService;
	/**
	 * 分账总流程
	 * @return
	 */
	@XxlJob("splitAcctScheduleHandler")
	public void splitAcctSchedule(){
		//查询订单表中状态为支付中的流水 条件：订单状态为待分账，查询日期为当天的订单
		log.info("分账服务开始：");
		//List<OrderLogPay> orderList = orderLogPayService.queryByOrderStatus(OrderStatusEnum.PAY_SUCCESS.getCode(),null,SplitStatusEnum.WAIT_SPLIT.getCode(),null);
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.in("order_status",OrderStatusEnum.PAY_SUCCESS.getCode(),OrderStatusEnum.REFUNDING.getCode());
		queryWrapper.eq("split_status",SplitStatusEnum.WAIT_SPLIT.getCode());
		queryWrapper.le("DATE_FORMAT(CREATED_TIME,'%Y%m%d')", LocalDateTime.now().format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
		queryWrapper.ge("DATE_FORMAT(CREATED_TIME,'%Y%m%d')",LocalDateTime.now().minus( 3, ChronoUnit.DAYS ).format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
		List<OrderLogPay> orderList = orderLogPayService.list(queryWrapper);
		if(orderList ==null || orderList.size()<=0){
			log.info("未查询到可分账的订单列表！");
			return;
		}
		for(OrderLogPay ordPay :orderList){
			try {
				log.info("订单号：【{}】开始支付分账",ordPay.getOrderId());
				if(BizTypeEnum.REPAY.getCode().equals(ordPay.getBizType()) && ordPay.getOrderId().equals(ordPay.getPrntOrderId())){
					log.info("父还款订单，无需支付分账");
					continue;
				}
				//登记分账流水表
				R result = executePaySplitDetail.splitAcctDetail(ordPay);
				List<OrderLogSplit> galleryList = (List<OrderLogSplit>)((Map)result.getData()).get("galleryList");
				List<OrderLogSplit> bookList = (List<OrderLogSplit>)((Map)result.getData()).get("bookList");
				//调通道记账
				boolean galleryFlag = gallerySplit(galleryList);
				//如果通道记账成功，则调账户中心记账
				if (galleryFlag && bookList.size()>0){
					if(!accountManage.tradeAcctSplit(bookList)){
						continue;
					}
					//批量更新分账信息 已记账
					orderLogSplitService.updateBatchSplitInfo(bookList, SplitStatusEnum.ACCT_SUCCESS.getCode());
				}
				//更新支付订单表的订单状态为：已记账
				orderLogPayService.updateSplitStatus(ordPay.getOrderId(),SplitStatusEnum.ACCT_SUCCESS.getCode());

				//判断是否所有子单全部记账成功  根据订单编号的父订单编号查询所有子退款订单
				if(checkAllRepayOrderStatus(ordPay,SplitStatusEnum.ACCT_SUCCESS.getCode())){
					//更新支付订单表的订单状态为：已记账
					orderLogPayService.updateSplitStatus(ordPay.getPrntOrderId(),SplitStatusEnum.ACCT_SUCCESS.getCode());
				}
			}catch (Exception e){
				log.info("当前订单号【{}】分账失败",ordPay.getOrderId(),e);
			}
		}
		log.info("分账服务结束：");
	}

	/**
	 * 检查还款订单的状态是否都分账成功
	 * @param orderLogPay
	 * @param targetStatus
	 * @return
	 */
	public boolean checkAllRepayOrderStatus(OrderLogPay orderLogPay,String targetStatus){
		if(!BizTypeEnum.REPAY.getCode().equals(orderLogPay.getBizType())){
			return false;
		}
		QueryWrapper Wrapper = new QueryWrapper();
		Wrapper.eq("prnt_order_id",orderLogPay.getPrntOrderId());
		List<OrderLogPay> orderLogList =orderLogPayService.list(Wrapper);
		if(orderLogList.size()<=0){
			log.error("未查询到还款订单信息!");
			return false;
		}
		//判断是否所有的子订单都已经记账完成
		boolean prntFlag = true;
		for(OrderLogPay ordPay:orderLogList){
			if(ordPay.getOrderId().equals(ordPay.getPrntOrderId())){
				continue;
			}
			if(!targetStatus.equals(ordPay.getSplitStatus())){
				prntFlag = false;
			}
		}
		return prntFlag;
	}
	/**
	 * 通道支付分账
	 * @param galleryList
	 * @return
	 */
	public boolean gallerySplit(List<OrderLogSplit> galleryList){
		log.info("调通道前置 进行余额转账");
		boolean successFlag = true;
		if(galleryList.size()<=0){
			log.info("无需要调通道转账的分账流水！");
			return successFlag;
		}
		for(OrderLogSplit orderLogSplit : galleryList){
			//更新分账状态为分账中
			if(!orderLogSplitService.updateSplitStatus(orderLogSplit,SplitStatusEnum.SPLITING.getCode())){
				log.info("分账编号【{}】，更新分账状态为分账中时失败",orderLogSplit.getSplitId());
				successFlag =false;
				continue;
			}
			//中间通道->余额转账
			PayApiDto payApiDto =payApiDto(orderLogSplit);
			log.info("调通道余额转账入参：{}",payApiDto);
			R fResult = cannelFeign.payApi(payApiDto, SecurityConstants.FROM_IN);
			log.info("调通道余额转账出参：{}",fResult);
			if(!fResult.isSuccess()){
				log.info("调支付通道失败！");
				successFlag =false;
				continue;
			}
			PayApiResDto resDto = ConvertUtils.convertData(fResult.getData(),PayApiResDto.class);
			//更新分账状态 10=未支付 20=支付处理中 30=支付成功 40=支付失败 50=订单关闭 如果不是转账成功的状态，则账户中心的分账标识置为否
			if(resDto.getStatus().equals("40") || resDto.getStatus().equals("50") ){
				orderLogSplit.setSplitStatus(SplitStatusEnum.SPLIT_FAILD.getCode());
				successFlag =false;
			}else if(resDto.getStatus().equals("30")){
				orderLogSplit.setSplitStatus(SplitStatusEnum.SPLIT_SUCCESS.getCode());
			}else{
				successFlag =false;
			}
			orderLogSplit.setTrxPayTime(resDto.getResponseTime());
			orderLogSplit.setRespMsg(resDto.getResponseMessage());
			orderLogSplit.setRespCode(resDto.getResponseCode());
			orderLogSplitService.updateSplitStatus(orderLogSplit,orderLogSplit.getSplitStatus());
		}
		return successFlag;
	}

	/**
	 * 组装余额转账入参
	 * @param orderLogSplit
	 * @return
	 */
	public PayApiDto payApiDto(OrderLogSplit orderLogSplit){
		PayApiDto payApiDto = new PayApiDto();
		payApiDto.setTxSN(orderLogSplit.getSplitId());//交易流水号
		payApiDto.setPayerUserID(orderLogSplit.getPyerOutAcctNo());//付款用户id
		payApiDto.setPayeeUserID(orderLogSplit.getPyeeOutAcctNo());//收款用户id
		payApiDto.setPayeeAccountNumber("");//收款用户账号
		payApiDto.setPaymentWay("00");//00=余额支付
		payApiDto.setNoticeURL("");//后台通知地址
		payApiDto.setDeductionSettlementFlag("");//实时扣收手续费挂账的结算标识
		payApiDto.setAmount(orderLogSplit.getSplitAmt().toString());//分账金额
		return payApiDto;
	}




}
