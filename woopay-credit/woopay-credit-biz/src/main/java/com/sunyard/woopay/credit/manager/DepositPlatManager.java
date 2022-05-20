package com.sunyard.woopay.credit.manager;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.credit.PlatDepositEnum;
import com.sunyard.woopay.common.core.util.*;
import com.sunyard.woopay.credit.dto.command.CrDepositFunderFlowCommand;
import com.sunyard.woopay.credit.entity.CrDepositFunderFlow;
import com.sunyard.woopay.credit.entity.CrDepositFunderInfo;
import com.sunyard.woopay.credit.entity.CrFunderCntFeeRule;
import com.sunyard.woopay.credit.entity.CrRepaymentPlan;
import com.sunyard.woopay.credit.event.DepositDTO;
import com.sunyard.woopay.credit.service.CrDepositFunderFlowService;
import com.sunyard.woopay.credit.service.CrDepositFunderInfoService;
import com.sunyard.woopay.credit.service.CrFunderCntFeeRuleService;
import com.sunyard.woopay.credit.service.CrRepaymentPlanService;
import com.sunyard.woopay.data.entity.CoreOrganInfo;
import com.sunyard.woopay.service.core.api.feign.CoreFeign;
import com.sunyard.woopay.service.core.dto.req.OrganInfoQueryDto;
import com.sunyard.woopay.service.order.dto.req.PayOrderQueryReqDto;
import com.sunyard.woopay.service.order.dto.resp.PayOrderQueryInfoRespDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

	@Autowired
	private CrFunderCntFeeRuleService crFunderCntFeeRuleService;


	/**
	 * 增加平台保证金变动信息
	 *
	 * @param dto: 如果是资方调用，则设置noticeType属性。
	 *             如果是内部调用，则设置changeType属性，因为要对金额做处理。
	 * @return
	 */
	@Transactional(rollbackFor = Exception.class)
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
		R r = woopayOrderFeign.payOrderQueryInfo(orderDto);
		if (r.isFail()) {
			log.info("订单：{}不存在", dto.getOrderId());
			return;
		}
		PayOrderQueryInfoRespDto orderLogPay = ConvertUtils.convertData(r.getData(), PayOrderQueryInfoRespDto.class);
		if (orderLogPay == null) {
			log.info("订单：{}不存在", dto.getOrderId());
			return;
		}
		CrDepositFunderFlowCommand command = new CrDepositFunderFlowCommand();
		command.setFunderId(orderLogPay.getFunderId());
		command.setFunderName(orderLogPay.getFunderName());
		command.setChangedTime(LocalDateTime.now());
		command.setOperator("P");
		// 出资比例
		CrFunderCntFeeRule one = crFunderCntFeeRuleService.getOne(Wrappers.lambdaQuery(CrFunderCntFeeRule.class)
				.eq(CrFunderCntFeeRule::getFunderId, orderLogPay.getFunderId())
				.eq(CrFunderCntFeeRule::getDeletedFlag, "0")
				.last("order by id desc limit 1"));
		BigDecimal rate = new BigDecimal("1");
		if (one != null) {
			rate = one.getDepositRatio();
		}
		command.setDepositRatio(rate);

		command.setUsableAmt(depositFunderInfo.getUsableAmt());
		command.setFrozenAmt(depositFunderInfo.getFrozenAmt());


		BigDecimal dealAmt = dto.getAmt();
		// 如果是内部事件，则需要计算出资比例
		if (StringUtils.isEmpty(dto.getNoticeType())
				&& StringUtils.isNotEmpty(dto.getChangeType())) {
			//处理金额：如果是借款申请，那金额就是需要冻结的金额。如果是借款申请取消，那解冻金额就是金额。
			// 如果是还款，那解冻金额就是金额，如果是退款，那解冻金额就是未还款金额。
			List<CrRepaymentPlan> repaymentPlans = getRepayPlan(dto.getOrderId());
			if (CollectionUtils.isNotEmpty(repaymentPlans)) {
				command.setRepayPlanList(repaymentPlans.stream().map(CrRepaymentPlan::getRepayPlanId).collect(Collectors.toList()));
			}
			if (PlatDepositEnum.REFUND.getCode().equals(dto.getChangeType())) {
				//如果是退款，则变动的金额是未还款金额。
				dealAmt = repaymentPlans.stream().map(CrRepaymentPlan::getPlanRepayAmt).reduce(BigDecimal::add).orElse(BigDecimal.ZERO);
			} else if (PlatDepositEnum.BORROW_CANCEL.getCode().equals(dto.getChangeType())) {
				// 借款申请取消
				dealAmt = orderLogPay.getFunderPayAmt();
			}
			//保证调整金额等于金额*出资比例
			dealAmt = dealAmt.multiply(rate);
			//将内部事件类型转换为统一
			dto.setNoticeType(PlatDepositEnum.caleEnum(dto.getChangeType()));

			// 计算金额
			command.caleAmt(dto.getChangeType(), dealAmt);
		}

		// 传递过来的信息
		if (dto.getRepaymentPlan() != null) {
			command.setRepayPlanList(dto.getRepaymentPlan());
		}
		command.setNoticeType(dto.getNoticeType());
		command.setOrderId(dto.getOrderId());
		CrDepositFunderFlow crDepositFunderFlow = new CrDepositFunderFlow();
		BeanUtils.copyProperties(command, crDepositFunderFlow);
		depositFunderFlowService.save(crDepositFunderFlow);

		// 修改保证金余额
		depositFunderInfoService.update(Wrappers.lambdaUpdate(CrDepositFunderInfo.class)
				.set(CrDepositFunderInfo::getUsableAmt, command.getUsableAmt())
				.set(CrDepositFunderInfo::getFrozenAmt, command.getFrozenAmt())
				.eq(CrDepositFunderInfo::getOperator, "P"));

	}

	/**
	 * 获取还款计划
	 *
	 * @param orderId
	 * @return
	 */
	public List<CrRepaymentPlan> getRepayPlan(String orderId) {
		CrRepaymentPlan crRepaymentPlan = new CrRepaymentPlan();
		crRepaymentPlan.setPayOrderId(orderId);
		crRepaymentPlan.setRepayStatus("0");
		//查询还款计划
		return crRepaymentPlanService.repaymentPlanQuery(crRepaymentPlan);
	}


	public CrDepositFunderInfo saveInfo() {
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
