package com.sunyard.woopay.service.order.schedule;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.FunderPayStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.OrderStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.SplitStatusEnum;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.credit.dto.req.CustLoanNotifyReqDto;
import com.sunyard.woopay.credit.dto.resp.CaclStageRuleRespDto;
import com.sunyard.woopay.credit.dto.resp.LoanNotifyRespDto;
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
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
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
	public void loanNotice(OrderLogSplit orderLogSplit,OrderLogPay ordPay){
		//更新分账流水状态为：分账成功，分账失败
		orderLogSplitService.updateSplitStatus(orderLogSplit, orderLogSplit.getSplitStatus());
		boolean successFlag = orderLogSplit.getSplitStatus().equals(SplitStatusEnum.SPLIT_SUCCESS.getCode());
		if (successFlag){
			//更新支付订单表的订单状态为：已垫资
			OrderLogPay orderLogPay = new OrderLogPay();
			orderLogPay.setFunderPayStatus(FunderPayStatusEnum.FUNDER_PAY_SUCCESS.getCode());
			orderLogPay.setRespCode(orderLogSplit.getRespCode());
			orderLogPay.setRespMsg(orderLogSplit.getRespMsg());
			orderLogPay.setOrderId(orderLogSplit.getOrderId());
			orderLogPay.setUpdatedTime(LocalDateTime.now());
			orderLogPayService.updateById(orderLogPay);

			List<OrderLogSplit> bookList = new ArrayList<>();
			bookList.add(orderLogSplit);
			//调账户中心-资金分账
			if(!accountManage.tradeAcctSplit(bookList)){
				return;
			}
			//更新分账流水状态 已记账
			orderLogSplitService.updateSplitStatus(orderLogSplit, SplitStatusEnum.ACCT_SUCCESS.getCode());
			//更新支付订单表的订单状态为：已记账
			orderLogPay.setFunderPayStatus(FunderPayStatusEnum.ACCT_SUCCESS.getCode());
			orderLogPay.setUpdatedTime(LocalDateTime.now());
			orderLogPayService.updateById(orderLogPay);

			//调信贷中心 放款结果通知
			CustLoanNotifyReqDto reqDto = loanNotifyReqDto(ordPay,orderLogSplit);
			log.info("调信贷中心发起放款服务入参：【{}】",reqDto);
			R loanResult =intoFeign.loanNotify(reqDto,SecurityConstants.FROM_IN);
			log.info("调信贷中心发起放款服务出参：【{}】",loanResult);
			if(!loanResult.isSuccess() || loanResult.getData()==null){
				log.info("调信贷中心发起放款服务失败，失败原因：【{}】",loanResult.getMsg());
				return;
			}
			//更新支付订单表的订单状态为：已通知
			LoanNotifyRespDto loanNotifyRespDto = ConvertUtils.convertData(loanResult.getData(),LoanNotifyRespDto.class);
			orderLogPay.setOrderId(orderLogSplit.getOrderId());
			orderLogPay.setFunderPayStatus(FunderPayStatusEnum.NOTIFY_SUCCESS.getCode());
			orderLogPay.setIouCreateStatus("3");//1 全额无借据、2 未生成、3 已生成
			orderLogPay.setQuotaUpdateStatus("02");//00 额度冻结、01 取消冻结、02 额度扣除
			orderLogPay.setIouId(loanNotifyRespDto.getIouId());
			orderLogPay.setIouSumAmt(orderLogSplit.getSplitAmt());
			orderLogPay.setUpdatedTime(LocalDateTime.now());
			orderLogPayService.updateById(orderLogPay);
		}
	}

	public CustLoanNotifyReqDto loanNotifyReqDto(OrderLogPay ordPay, OrderLogSplit orderLogSplit){
		CustLoanNotifyReqDto reqDto = new CustLoanNotifyReqDto();
		BeanUtils.copyProperties(ordPay,reqDto);
		reqDto.setGalleryName("");
		reqDto.setGalleryOrderId(orderLogSplit.getSplitId());
		reqDto.setBorrowDate(ordPay.getCreatedTime().format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
		reqDto.setLoanAmt(orderLogSplit.getSplitAmt().toString());
		JSONUtil.toJsonStr(ordPay.getStageInfo());
		//分期信息
		if(StringUtils.isNotEmpty(ordPay.getStageInfo())){
			List<CaclStageRuleRespDto.RepayListDto> stageInfoDtos = JSONUtil.toList(ordPay.getStageInfo(), CaclStageRuleRespDto.RepayListDto.class);
			reqDto.setRepayList(stageInfoDtos);
		}
		return reqDto;
	}
}
