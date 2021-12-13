package com.sunyard.woopay.credit.manager;

import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.credit.dto.req.CustLoanNotifyReqDto;
import com.sunyard.woopay.credit.dto.req.CustRefundApplyReqDto;
import com.sunyard.woopay.credit.dto.req.CustRepaymentNotifyReqDto;
import com.sunyard.woopay.credit.dto.req.RefundNotifyReqDto;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @Description:通知类
 * @Auther: li.xiang
 * @create: 2021/12/13
 */
@Slf4j
@Service
@AllArgsConstructor
public class NotifyManager {

	/**
	 *放款通知
	 * @param req
	 * @return
	 */
	public R loanNotify(CustLoanNotifyReqDto req) {

		return R.ok();
	}

	/**
	 *客户退款申请
	 * @param req
	 * @return
	 */
	public R custRefundApply(CustRefundApplyReqDto req) {

		return R.ok();
	}

	/**
	 *退款通知
	 * @param req
	 * @return
	 */
	public R refundNotify(RefundNotifyReqDto req) {

		return R.ok();
	}

	/**
	 *客户还款通知
	 * @param req
	 * @return
	 */
	public R custRepaymentNotify(CustRepaymentNotifyReqDto req) {

		return R.ok();
	}

}
