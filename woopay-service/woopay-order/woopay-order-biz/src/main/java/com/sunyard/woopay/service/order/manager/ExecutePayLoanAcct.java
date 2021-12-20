package com.sunyard.woopay.service.order.manager;

import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.FunderPayStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.SplitStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.SplitTypeEnum;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.credit.dto.req.CustLoanNotifyReqDto;
import com.sunyard.woopay.credit.dto.resp.LoanNotifyRespDto;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.data.entity.OrderLogSplit;
import com.sunyard.woopay.service.order.schedule.PayLoanSchedule;
import com.sunyard.woopay.service.order.service.OrderLogPayService;
import com.sunyard.woopay.service.order.service.OrderLogSplitService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * @Description: 支付记账
 * @Auther: li.xiang
 * @create: 2021/12/19
 */
@Slf4j
@Service
@AllArgsConstructor
public class ExecutePayLoanAcct {

	@Autowired
	private AccountManage accountManage;

	@Autowired
	private OrderLogPayService orderLogPayService;

	@Autowired
	private OrderLogSplitService orderLogSplitService;

	@Autowired
	private PayLoanSchedule payLoanSchedule;

	@Autowired
	private IntoFeign intoFeign;

	@Transactional(rollbackFor = {Exception.class} )
	public void executeLoanPayAcct(List<OrderLogPay> orderList) {
		for(OrderLogPay orderLogPay :orderList){
			List<OrderLogSplit> bookList = new ArrayList<>();
			try {
				//通过支付流水表查询分账流水表
				List<OrderLogSplit> list = orderLogSplitService.queryOrderLogSplit(orderLogPay.getOrderId(), SplitTypeEnum.FUN_LEND.getCode());
				for(OrderLogSplit list1 :list){
					//判断该流水是否是已分账状态
					if (list1.getSplitStatus().equals(SplitStatusEnum.SPLIT_SUCCESS.getCode())){
						bookList.add(list1);
					}
				}
				if(bookList.size() > 0) {
					if (!accountManage.tradeAcctSplit(bookList)) {
						continue;
					}
					//批量更新分账信息 已记账
					orderLogSplitService.updateBatchSplitInfo(bookList, SplitStatusEnum.ACCT_SUCCESS.getCode());
				}
				//更新支付订单表的订单状态为：已记账
				orderLogPay.setSplitStatus(SplitStatusEnum.ACCT_SUCCESS.getCode());
				orderLogPay.setUpdatedTime(LocalDateTime.now());
				orderLogPayService.updateById(orderLogPay);

				//调信贷中心 放款结果通知
				OrderLogSplit orderLogSplit = bookList.get(0);
				CustLoanNotifyReqDto reqDto = payLoanSchedule.loanNotifyReqDto(orderLogPay, orderLogSplit);
				log.info("调信贷中心发起放款服务入参：【{}】",reqDto);
				R loanResult =intoFeign.loanNotify(reqDto, SecurityConstants.FROM_IN);
				log.info("调信贷中心发起放款服务出参：【{}】",loanResult);
				if(!loanResult.isSuccess() || loanResult.getData()==null){
					log.info("调信贷中心发起放款服务失败，失败原因：【{}】",loanResult.getMsg());
					return;
				}
				//更新支付订单表的订单状态为：已通知
				LoanNotifyRespDto loanNotifyRespDto = ConvertUtils.convertData(loanResult.getData(),LoanNotifyRespDto.class);
				orderLogPay.setOrderId(orderLogSplit.getOrderId());
				orderLogPay.setFunderPayStatus(FunderPayStatusEnum.NOTIFY_SUCCESS.getCode());
				//1 全额无借据、2 未生成、3 已生成
				orderLogPay.setIouCreateStatus("3");
				//00 额度冻结、01 取消冻结、02 额度扣除
				orderLogPay.setQuotaUpdateStatus("02");
				orderLogPay.setIouId(loanNotifyRespDto.getIouId());
				orderLogPay.setIouSumAmt(orderLogSplit.getSplitAmt());
				orderLogPay.setUpdatedTime(LocalDateTime.now());
				orderLogPayService.updateById(orderLogPay);
			}catch (Exception e){
				log.info("当前订单号【{}】放款失败",orderLogPay.getOrderId(),e);
			}
		}
	}

}
