package com.sunyard.woopay.service.order.schedule;

import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.OrderStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.SplitStatusEnum;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.data.entity.OrderLogSplit;
import com.sunyard.woopay.service.account.api.feign.AccountServiceFeign;
import com.sunyard.woopay.service.channel.dto.request.PayApiDto;
import com.sunyard.woopay.service.channel.dto.response.PayApiResDto;
import com.sunyard.woopay.service.channel.feign.CpcnServiceFeign;
import com.sunyard.woopay.service.order.manager.AccountManage;
import com.sunyard.woopay.service.order.manager.ExecutePaySplitDetail;
import com.sunyard.woopay.service.order.service.OrderLogAdjustService;
import com.sunyard.woopay.service.order.service.OrderLogPayService;
import com.sunyard.woopay.service.order.service.OrderLogSplitService;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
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
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Autowired
	private CpcnServiceFeign cannelFeign;

	@Autowired
	private AccountServiceFeign accountFeign;

	@Autowired
	private AccountManage accountManage;

	@Autowired
	private ExecutePaySplitDetail executePaySplitDetail;

	private final OrderLogSplitService orderLogSplitService;
	private final OrderLogPayService orderLogPayService;
	private final OrderLogAdjustService orderLogAdjustService;
	/**
	 * 分账总流程
	 * @return
	 */
	@XxlJob("splitAcctScheduleHandler")
	public void splitAcctSchedule(){
		//查询订单表中状态为支付中的流水 条件：订单状态为待分账，查询日期为当天的订单
		log.info("分账服务开始：");
		List<OrderLogPay> orderList = orderLogPayService.queryByOrderStatus(OrderStatusEnum.PAY_SUCCESS.getCode(),"",SplitStatusEnum.WAIT_SPLIT.getCode(),"");
		if(orderList ==null || orderList.size()<=0){
			log.info("未查询到可分账的订单列表！");
			return;
		}
		for(OrderLogPay ordPay :orderList){
			try {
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
				ordPay.setSplitStatus(SplitStatusEnum.ACCT_SUCCESS.getCode());
				ordPay.setUpdatedTime(LocalDateTime.now());
				orderLogPayService.updateById(ordPay);
			}catch (Exception e){
				log.info("当前订单号【{}】分账失败",ordPay.getOrderId(),e);
			}
		}
		log.info("分账服务结束：");
	}

	/**
	 * 通道分账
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
			//余额转账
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

			//更新分账状态
			if(resDto.getStatus().equals("40") || resDto.getStatus().equals("50") ){
				orderLogSplit.setSplitStatus("4");//1-已登记、2-分账中、3-已分账、4-分账失败 5-已记账
			}else if(resDto.getStatus().equals("30")){
				orderLogSplit.setSplitStatus("3");//1-已登记、2-分账中、3-已分账、4-分账失败 5-已记账
			}
			orderLogSplit.setUpdatedTime(LocalDateTime.now());
			orderLogSplit.setRespCode(resDto.getResponseCode());
			orderLogSplit.setRespMsg(resDto.getResponseMessage());
			orderLogSplitService.updateById(orderLogSplit);
			//如果不是转账成功的状态，则账户中心的分账标识置为否
			if (!resDto.getStatus().equals("30")){
				successFlag =false;
			}
		}

		return successFlag;
	}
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
