package com.sunyard.woopay.credit.manager;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.credit.DepositTypeEnum;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.CollectionUtils;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.credit.dto.command.CrDepositFunderFlowCommand;
import com.sunyard.woopay.credit.entity.CrDepositFunderFlow;
import com.sunyard.woopay.credit.entity.CrDepositFunderInfo;
import com.sunyard.woopay.credit.entity.CrRepaymentPlan;
import com.sunyard.woopay.credit.event.DepositDTO;
import com.sunyard.woopay.credit.service.CrDepositFunderFlowService;
import com.sunyard.woopay.credit.service.CrDepositFunderInfoService;
import com.sunyard.woopay.credit.service.CrRepaymentPlanService;
import com.sunyard.woopay.data.entity.CoreOrganInfo;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.service.core.api.feign.CoreFeign;
import com.sunyard.woopay.service.core.dto.req.OrganInfoQueryDto;
import com.sunyard.woopay.service.order.dto.req.PayOrderQueryReqDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @version 1.0
 * @Description 保证金平台记录
 * @Author: lvzhen
 * @Date: 2022/5/18 16:46
 */

@Service
@Slf4j
public class DepositPlatManager {


	@Autowired
	private CrDepositFunderFlowService depositFunderFlowService;

	@Autowired
	private CrDepositFunderInfoService depositFunderInfoService;

	@Autowired(required = false)
	private WoopayOrderFeign woopayOrderFeign;

	@Autowired(required = false)
	private CoreFeign coreFeign;

	@Autowired
	private CrRepaymentPlanService crRepaymentPlanService;


	/**
	 * 增加平台保证金变动信息
	 *
	 * @return
	 */
	public void saveDepositPlat(DepositDTO dto) {
		log.info("平台保证金变动记录：订单{}执行{}操作", dto.getOrderId(), dto.getChangeType());
		// 先查询出平台的可用余额和冻结余额。
		CrDepositFunderInfo depositFunderInfo = depositFunderInfoService.getOne(new LambdaQueryWrapper<CrDepositFunderInfo>()
				.eq(CrDepositFunderInfo::getOperator, "P").last("order by id desc limit 1"));
		if (depositFunderInfo == null) {
			// 如果平台保证金为空，则插入一条数据，根据资方的保证金信息插入。
			CrDepositFunderInfo depositPlat = saveInfo();
			if (null == depositPlat) {
				return;
			}
			depositFunderInfo = new CrDepositFunderInfo();
			BeanUtils.copyProperties(depositPlat, depositFunderInfo);
		}
		PayOrderQueryReqDto orderDto = new PayOrderQueryReqDto();
		orderDto.setOrderId(dto.getOrderId());
		R r = woopayOrderFeign.payOrderQuery(orderDto);
		if (r.isFail()) {
			log.info("订单：{}不存在", dto.getOrderId());
			return;
		}
		OrderLogPay orderLogPay = ConvertUtils.convertData(r.getData(), OrderLogPay.class);
		if (orderLogPay == null) {
			log.info("订单：{}不存在", dto.getOrderId());
			return;
		}
		CrDepositFunderFlowCommand command = new CrDepositFunderFlowCommand();
		command.setFunderId(orderLogPay.getFunderId());
		command.setFunderName(orderLogPay.getFunderName());
		command.setChangedTime(LocalDateTime.now());
		command.setOperator("P");
		command.setNoticeType(dto.getChangeType());
		//TODO 当前保证金比例 这个在哪里获取

		//type 只有冻结和解冻。如果是冻结。则可用减，解冻余额加；反着相反。
		command.setUsableAmt(depositFunderInfo.getUsableAmt());
		command.setFrozenAmt(depositFunderInfo.getFrozenAmt());

		// 获取还款计划还未还款的信息
		List<CrRepaymentPlan> repaymentPlans = getRepayPlan(dto.getOrderId());
		if (CollectionUtils.isNotEmpty(repaymentPlans)) {
			command.setRepayPlanList(repaymentPlans.stream().map(CrRepaymentPlan::getRepayPlanId).collect(Collectors.toList()));
		}
		//处理金额：如果是借款申请，那金额就是需要冻结的金额。如果是借款申请取消，那解冻金额就是金额。如果是还款，那解冻金额就是金额，如果是退款，那解冻金额就是未还款金额。
		BigDecimal dealAmt = dto.getAmt();
		if (DepositTypeEnum.REFUND.getCode().equals(dto.getChangeType())) {
			//如果是退款，则变动的金额是未还款金额。
			dealAmt = repaymentPlans.stream().map(CrRepaymentPlan::getPlanRepayAmt).reduce(BigDecimal::add).orElse(BigDecimal.ZERO);
		} else if (DepositTypeEnum.BORROW_CANCEL.getCode().equals(dto.getChangeType())) {
			// 需要获取到金额
			dealAmt = orderLogPay.getFunderPayAmt();
		}
		// 计算金额
		command.caleAmt(dto.getChangeType(), dealAmt);

		command.setOrderId(dto.getOrderId());
		CrDepositFunderFlow crDepositFunderFlow = new CrDepositFunderFlow();
		BeanUtils.copyProperties(command, crDepositFunderFlow);
		depositFunderFlowService.save(crDepositFunderFlow);

		// 修改保证金余额
		depositFunderInfo.setUsableAmt(command.getUsableAmt());
		depositFunderInfo.setFrozenAmt(command.getFrozenAmt());

		depositFunderInfoService.updateById(depositFunderInfo);

	}

	/**
	 * 获取还款计划
	 *
	 * @param orderId
	 * @return
	 */
	private List<CrRepaymentPlan> getRepayPlan(String orderId) {
		CrRepaymentPlan crRepaymentPlan = new CrRepaymentPlan();
		crRepaymentPlan.setPayOrderId(orderId);
		crRepaymentPlan.setRepayStatus("0");
		//查询还款计划
		return crRepaymentPlanService.repaymentPlanQuery(crRepaymentPlan);
	}


	private CrDepositFunderInfo saveInfo() {
		// 插入一条记录。数据铺底方式,查询出资方的保证金金额。
		CrDepositFunderInfo info = depositFunderInfoService.getOne(new LambdaQueryWrapper<CrDepositFunderInfo>()
				.eq(CrDepositFunderInfo::getOperator, "F").last("order by id desc limit 1"));
		if (info == null) {
			// 如果连资方的信息都没有，那就记录不了
			log.info("资方信息都没有，不记录平台保证金信息。");
			return null;
		}
		CoreOrganInfo organInfo = queryFunderInfo();
		CrDepositFunderInfo var1 = new CrDepositFunderInfo();
		var1.setFunderId(organInfo != null ? organInfo.getOrganId() : null);
		var1.setFunderName(organInfo != null ? organInfo.getName() : null);
		var1.setTotalAmt(info.getTotalAmt());
		var1.setUsableAmt(info.getUsableAmt());
		var1.setFrozenAmt(info.getFrozenAmt());
		var1.setOperator("P");
		depositFunderInfoService.save(var1);
		return var1;
	}


	private CoreOrganInfo queryFunderInfo() {
		OrganInfoQueryDto dto = new OrganInfoQueryDto();
		dto.setType("P");
		R<List<CoreOrganInfo>> r = coreFeign.queryOrgInfoListByCondition(SecurityConstants.FROM_IN, dto);
		if (r.isSuccess()) {
			if (CollectionUtils.isNotEmpty(r.getData())) {
				return r.getData().stream().findFirst().orElse(null);
			}
		}
		return null;
	}


}
