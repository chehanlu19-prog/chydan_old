package com.sunyard.woopay.credit.manager;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.BlngSrcTpEnum;
import com.sunyard.woopay.common.core.constant.enums.CreditRepayStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.OrganTypeEnum;
import com.sunyard.woopay.common.core.constant.enums.ReconStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.credit.PlatDepositEnum;
import com.sunyard.woopay.common.core.util.*;
import com.sunyard.woopay.common.core.util.enums.ApiRespCode;
import com.sunyard.woopay.credit.dto.command.CrDepositFunderFlowCommand;
import com.sunyard.woopay.credit.dto.req.CrFunderCntFeeRuleDto;
import com.sunyard.woopay.credit.dto.req.DepositQueryReqDto;
import com.sunyard.woopay.credit.dto.req.EmailInfoDto;
import com.sunyard.woopay.credit.dto.req.FunderInterDto;
import com.sunyard.woopay.credit.dto.resp.DepositQueryRespDto;
import com.sunyard.woopay.credit.entity.CrDepositFunderFlow;
import com.sunyard.woopay.credit.entity.CrDepositFunderInfo;
import com.sunyard.woopay.credit.entity.CrRepaymentPlan;
import com.sunyard.woopay.credit.event.CreditConstants;
import com.sunyard.woopay.credit.event.DepositDTO;
import com.sunyard.woopay.credit.sendFunder.FunderResponse;
import com.sunyard.woopay.credit.service.CrDepositFunderFlowService;
import com.sunyard.woopay.credit.service.CrDepositFunderInfoService;
import com.sunyard.woopay.credit.service.CrRepaymentPlanService;
import com.sunyard.woopay.data.entity.CoreOrganExpandInfo;
import com.sunyard.woopay.data.entity.CoreOrganInfo;
import com.sunyard.woopay.service.core.api.feign.CoreFeign;
import com.sunyard.woopay.service.core.dto.req.OrganExpendInfoQueryDto;
import com.sunyard.woopay.service.core.dto.req.OrganInfoQueryDto;
import com.sunyard.woopay.service.message.api.feign.MessageNotifyFeign;
import com.sunyard.woopay.service.message.dto.EventParam;
import com.sunyard.woopay.service.message.dto.MessageNotifyRequestDto;
import com.sunyard.woopay.service.order.dto.req.PayOrderQueryReqDto;
import com.sunyard.woopay.service.order.dto.resp.PayOrderQueryInfoRespDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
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


	private static final String LIMIT = "order by id desc limit 1";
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

	@Autowired(required = false)
	private MessageNotifyFeign messageNotifyFeign;

	@Autowired
	private FunderManager funderManager;

	@Autowired
	private Environment env;

	/**
	 * 增加平台保证金变动信息
	 *
	 * @param dto: 如果是资方调用，则设置funderId,noticeType,usableAmt,frozenAmt,changeUsableAmt,changeFrozenAmt属性,
	 *             order 可选属性;
	 * @return
	 */
	@Transactional(rollbackFor = Exception.class)
	public void saveDepositPlat(DepositDTO dto) {
		log.info("资方通知平台保证金变动记录入参:{}", JSONObject.toJSONString(dto));

		if (!PlatDepositEnum.PURCHASE.getCode().equals(dto.getNoticeType())
				&& !PlatDepositEnum.RECHARGE.getCode().equals(dto.getNoticeType())
				&& !PlatDepositEnum.UNFREEZE.getCode().equals(dto.getNoticeType())) {
			log.info("记录资方：{}保证金变动类型：{}错误：平台不记录。", dto.getFunderId(), dto.getNoticeType());
			return;
		}

		// 先查询出平台的可用余额和冻结余额。
		CrDepositFunderInfo depositFunderInfo = getCrDepositFunderInfo(dto);
		if (depositFunderInfo == null) {
			log.info("平台保证金信息为空，结束流程。");
			return;
		}

		CrDepositFunderFlowCommand command = getCrDepositFunderFlowCommand(dto, depositFunderInfo);

		// 计算金额
		command.setUsableAmt(command.getUsableAmt().add(command.getChangeUsableAmt()));
		command.setFrozenAmt(command.getFrozenAmt().add(command.getChangeFrozenAmt()));

		dealData(dto, command);

	}


	@Transactional(rollbackFor = Exception.class)
	public void saveDepositPlatInner(DepositDTO dto) {
		log.info("平台保证金变动记录入参:{}", JSONObject.toJSONString(dto));
		if (PlatDepositEnum.BORROW.getCode().equals(dto.getChangeType())) {
			// 如果是借款申请的时候，需要处理是否重复借款申请。
			borrowCancel(dto);
		}
		//退款时增加是否已经撤销放款2022/06/15 --add lvzhen
		if (PlatDepositEnum.REFUND.getCode().equals(dto.getChangeType())) {
			//如果是退款的话，查询是否记录了撤销放款
			CrDepositFunderFlow var = depositFunderFlowService.getOne(Wrappers.lambdaQuery(CrDepositFunderFlow.class)
					.eq(CrDepositFunderFlow::getOrderId, dto.getOrderId())
					.eq(CrDepositFunderFlow::getOperator, OrganTypeEnum.PLATFORM.getType())
					.eq(CrDepositFunderFlow::getNoticeType, PlatDepositEnum.PURCHASE.getCode()).last(LIMIT));
			if (var != null) {
				log.info("订单：{}已经记录:{},不在记录退款操作。", dto.getOrderId(), PlatDepositEnum.PURCHASE.getMsg());
				return;
			}
		}
		PayOrderQueryInfoRespDto orderLogPay = null;
		// 获取到那个资方，从订单中获取
		if (StringUtils.isNotEmpty(dto.getOrderId())) {
			PayOrderQueryReqDto orderDto = new PayOrderQueryReqDto();
			orderDto.setOrderId(dto.getOrderId());
			R r = woopayOrderFeign.payOrderQueryInfo(orderDto);
			if (r.isFail()) {
				log.info("订单：{}不存在", dto.getOrderId());
				return;
			}
			orderLogPay = ConvertUtils.convertData(r.getData(), PayOrderQueryInfoRespDto.class);
			if (orderLogPay == null) {
				log.info("订单：{}不存在", dto.getOrderId());
				return;
			}
			dto.setFunderId(orderLogPay.getFunderId());
			dto.setFunderName(orderLogPay.getFunderName());
		}

		// 先查询出平台的可用余额和冻结余额。
		CrDepositFunderInfo depositFunderInfo = getCrDepositFunderInfo(dto);
		if (depositFunderInfo == null) {
			log.info("平台保证金信息为空，结束流程。");
			return;
		}

		dto.setNoticeType(PlatDepositEnum.caleEnum(dto.getChangeType()));

		CrDepositFunderFlowCommand command = getCrDepositFunderFlowCommand(dto, depositFunderInfo);

		// 需要计算出资比例
		if (orderLogPay != null) {
			dealType(dto, command, orderLogPay);
		}

		dealData(dto, command);

	}


	/**
	 * 根据订单id查询是否有借款申请记录。
	 * 如果有的话，则需要做一个借款申请取消流程。
	 *
	 * @param dto
	 */
	@Transactional(rollbackFor = Exception.class)
	public void borrowCancel(DepositDTO dto) {
		// 查询上一个申请。
		List<CrDepositFunderFlow> list = depositFunderFlowService.list(Wrappers.lambdaQuery(CrDepositFunderFlow.class)
				.eq(CrDepositFunderFlow::getOrderId, dto.getOrderId())
				.eq(CrDepositFunderFlow::getOperator, OrganTypeEnum.PLATFORM.getType())
				.eq(CrDepositFunderFlow::getNoticeType, PlatDepositEnum.FROZEN.getCode()).last(LIMIT));
		if (CollectionUtils.isNotEmpty(list)) {
			list.forEach(item -> {
				/**
				 * 	将借款申请冻结的金额解冻。所以可用变更金额和冻结变更金额相反！
				 */
				log.info("开始解冻订单：{}的借款申请取消操作，", item.getOrderId());
				DepositDTO var = new DepositDTO();
				var.setOrderId(item.getOrderId());
				var.setFunderId(item.getFunderId());
				var.setFunderName(item.getFunderName());
				var.setNoticeType(PlatDepositEnum.UNFREEZE.getCode());
				/**
				 * 实时查询出当前总余额
				 */
				CrDepositFunderInfo var2 = getCrDepositFunderInfo(var);
				var.setChangeUsableAmt(item.getChangeFrozenAmt());
				var.setChangeFrozenAmt(item.getChangeUsableAmt());
				// 计算出可用余额和冻结余额
				var.setUsableAmt(var2.getUsableAmt().add(item.getChangeFrozenAmt()));
				var.setFrozenAmt(var2.getFrozenAmt().add(item.getChangeUsableAmt()));

				saveDepositPlat(var);

			});
		}
	}

	/**
	 * 计算出资比例
	 *
	 * @param dto
	 * @param depositFunderInfo
	 * @return
	 */
	public CrDepositFunderFlowCommand getCrDepositFunderFlowCommand(DepositDTO dto, CrDepositFunderInfo depositFunderInfo) {
		log.info("获取出资比例。");
		CrDepositFunderFlowCommand command = new CrDepositFunderFlowCommand();
		command.init(depositFunderInfo, dto);
		// 出资比例
		BigDecimal rate = new BigDecimal("1");
		OrganExpendInfoQueryDto expendInfoQueryDto = new OrganExpendInfoQueryDto();
		expendInfoQueryDto.setOrganId(dto.getFunderId());
		expendInfoQueryDto.setParamName(CreditConstants.DEPOSITRULE);
		R<CoreOrganExpandInfo> r = coreFeign.getOrganExpandParamByName(expendInfoQueryDto, SecurityConstants.FROM_IN);
		if (r.isSuccess() && r.getData() != null) {
			log.info("根据资方id:{}获取到的出资信息：{}", expendInfoQueryDto.getOrganId(), JSONUtil.toJsonStr(r.getData().getParamValue()));
			CrFunderCntFeeRuleDto ruleDto = JSONUtil.toBean(JSONUtil.toJsonStr(r.getData().getParamValue()), CrFunderCntFeeRuleDto.class);
			rate = ruleDto.getDepositRatio();
		}
		command.setDepositRatio(rate);
		return command;
	}

	/**
	 * 获取平台保证金总额
	 *
	 * @param dto
	 * @return
	 */
	public CrDepositFunderInfo getCrDepositFunderInfo(DepositDTO dto) {
		log.info("获取平台在资方：{}的保证金金额。", dto.getFunderId());
		if (StringUtils.isEmpty(dto.getFunderName())) {
			CoreOrganInfo organInfo = queryFunderInfo(dto.getFunderId());
			dto.setFunderName(organInfo != null ? organInfo.getName() : null);
		}
		CrDepositFunderInfo depositFunderInfo = depositFunderInfoService.getOne(new LambdaQueryWrapper<CrDepositFunderInfo>()
				.eq(CrDepositFunderInfo::getOperator, OrganTypeEnum.PLATFORM.getType())
				.eq(CrDepositFunderInfo::getFunderId, dto.getFunderId()).last(LIMIT));
		if (depositFunderInfo == null) {
			// 如果平台保证金为空，则插入一条数据，根据资方的保证金信息插入。
			CrDepositFunderInfo depositPlat = saveInfo(dto);
			if (null == depositPlat) {
				return null;
			}
			depositFunderInfo = new CrDepositFunderInfo();
			BeanUtils.copyProperties(depositPlat, depositFunderInfo);
			log.info("获取平台在资方：{}保证金总金额：{}，可用余额：{}，冻结余额：{}", depositFunderInfo.getFunderName(),
					depositFunderInfo.getTotalAmt(), depositFunderInfo.getUsableAmt(), depositFunderInfo.getFrozenAmt());
		}
		return depositFunderInfo;
	}


	public void dealData(DepositDTO dto, CrDepositFunderFlowCommand command) {
		CrDepositFunderFlow crDepositFunderFlow = new CrDepositFunderFlow();
		BeanUtils.copyProperties(command, crDepositFunderFlow);
		depositFunderFlowService.save(crDepositFunderFlow);

		BigDecimal totalAmt = command.getUsableAmt().add(command.getFrozenAmt());
		log.info("资方：{}保证金可用余额：{}，冻结余额：{},可用变更金额：{},冻结变更金额：{},", command.getFunderId(), command.getUsableAmt(), command.getFrozenAmt(),
				command.getChangeUsableAmt(), command.getChangeFrozenAmt());
		// 修改保证金余额
		depositFunderInfoService.update(Wrappers.lambdaUpdate(CrDepositFunderInfo.class)
				.set(CrDepositFunderInfo::getUsableAmt, command.getUsableAmt())
				.set(CrDepositFunderInfo::getFrozenAmt, command.getFrozenAmt())
				.set(CrDepositFunderInfo::getTotalAmt, totalAmt)
				.set(CrDepositFunderInfo::getFunderName, dto.getFunderName())
				.eq(CrDepositFunderInfo::getOperator, OrganTypeEnum.PLATFORM.getType())
				.eq(CrDepositFunderInfo::getFunderId, dto.getFunderId()));
	}


	/**
	 * 处理内部调用
	 *
	 * @param dto
	 * @param command
	 * @param orderLogPay
	 * @return
	 */
	private void dealType(DepositDTO dto, CrDepositFunderFlowCommand command, PayOrderQueryInfoRespDto orderLogPay) {
		log.info("计算出资金额。");
		BigDecimal dealAmt = dto.getAmt();

		if (PlatDepositEnum.BORROW_CANCEL.getCode().equals(dto.getChangeType())) {
			// 如果是借款申请取消，是没有金额的，所以需要获取到资方垫付金额
			dealAmt = orderLogPay.getFunderPayAmt();
		}
		//保证调整金额等于金额*出资比例
		dealAmt = dealAmt.multiply(command.getDepositRatio());
		// 计算金额:设置可用和冻结金额
		command.caleAmt(dto.getChangeType(), dealAmt);

	}

	/**
	 * 初始化一条平台记录。
	 *
	 * @param dto
	 * @return
	 */
	public CrDepositFunderInfo saveInfo(DepositDTO dto) {
		// 插入一条记录。数据铺底方式,查询出资方的保证金金额。
		CrDepositFunderInfo info = depositFunderInfoService.getOne(new LambdaQueryWrapper<CrDepositFunderInfo>()
				.eq(CrDepositFunderInfo::getOperator, OrganTypeEnum.FUNDER.getType())
				.eq(CrDepositFunderInfo::getFunderId, dto.getFunderId()).last(LIMIT));
		// 如果查询为空，但是属于资方调用的时候，则使用资方的信息
		if (info == null && StringUtils.isNotEmpty(dto.getNoticeType())) {
			info = new CrDepositFunderInfo();
			info.setTotalAmt(dto.getUsableAmt().add(dto.getFrozenAmt()));
			info.setUsableAmt(dto.getUsableAmt());
			info.setFrozenAmt(dto.getFrozenAmt());
		}
		if (info == null) {
			// 如果连资方的信息都没有，那就记录不了
			log.info("资方信息都没有，不记录平台保证金信息。");
			return null;
		}
		CrDepositFunderInfo var1 = new CrDepositFunderInfo();
		var1.setFunderId(dto.getFunderId());
		var1.setFunderName(dto.getFunderName());
		var1.setTotalAmt(info.getTotalAmt());
		var1.setUsableAmt(info.getUsableAmt());
		var1.setFrozenAmt(info.getFrozenAmt());
		var1.setOperator(OrganTypeEnum.PLATFORM.getType());
		depositFunderInfoService.save(var1);
		return var1;
	}


	private CoreOrganInfo queryFunderInfo(String funderId) {
		OrganInfoQueryDto dto = new OrganInfoQueryDto();
		dto.setType(OrganTypeEnum.FUNDER.getType());
		dto.setOrganId(funderId);
		R<List<CoreOrganInfo>> r = coreFeign.queryOrgInfoListByCondition(SecurityConstants.FROM_IN, dto);
		if (r.isSuccess() && CollectionUtils.isNotEmpty(r.getData())) {
			return r.getData().stream().findFirst().orElse(null);

		}
		return null;
	}


	/**
	 * 记录逾期抵扣:
	 * 查询出逾期大于等于6天的数据
	 * 找到订单还未出还款计划
	 * 根据  逾期抵扣： 未出账余额：等于逾期后用户订单未还款金额
	 * 出资比例：a
	 * 可用金额-（1-a）*未出账金额
	 * 冻结金额-a*未出账金额
	 * 记录保证金变动信息
	 */
	@Transactional(rollbackFor = Exception.class)
	public void overdue() {
		log.info("查询逾期超过6天的订单。");
		List<CrRepaymentPlan> repaymentPlanList = depositFunderFlowService.getOverdue();
		if (CollectionUtils.isEmpty(repaymentPlanList)) {
			log.info("没有逾期未记录保证金变动的订单。");
			return;
		}
		// 对订单去重一下
		repaymentPlanList = repaymentPlanList.stream().collect(Collectors.collectingAndThen
				(Collectors.toCollection(() -> new TreeSet<>(Comparator.comparing(CrRepaymentPlan::getPayOrderId))), ArrayList::new));
		log.info("查询逾期超过6天的订单条数：{}", repaymentPlanList.size());

		// 查询一下资方名称，这样就不用对每个订单查询。
		Map<String, String> funderMap = new HashMap<>();
		List<String> funderList = repaymentPlanList.stream().map(CrRepaymentPlan::getFunderId).collect(Collectors.toList());
		for (String var : funderList) {
			CoreOrganInfo info = queryFunderInfo(var);
			if (info != null) {
				funderMap.put(var, info.getName());
			}
		}
		for (CrRepaymentPlan item : repaymentPlanList) {
			log.info("开始处理订单：{}的保证金逾期记录。", item.getPayOrderId());

			// 获取该订单剩余未还金额
			QueryWrapper wrapper = new QueryWrapper();
			wrapper.in("repay_status", CreditRepayStatusEnum.NO_REPAY.getCode(), CreditRepayStatusEnum.OVERDUE.getCode());
			wrapper.eq("PAY_ORDER_ID", item.getPayOrderId());
			List<CrRepaymentPlan> orderInfo = crRepaymentPlanService.list(wrapper);

			if (CollectionUtils.isNotEmpty(orderInfo)) {
				BigDecimal overdueAmt = orderInfo.stream().map(CrRepaymentPlan::getPlanRepayAmt).reduce(BigDecimal.ZERO, BigDecimal::add);
				// 先查询出平台的可用余额和冻结余额。
				DepositDTO dto = new DepositDTO();
				dto.setOrderId(item.getPayOrderId());
				dto.setFunderId(item.getFunderId());
				dto.setFunderName(funderMap.get(item.getFunderId()));
				dto.setRepaymentPlan(orderInfo.stream().map(CrRepaymentPlan::getRepayPlanId).collect(Collectors.toList()));
				CrDepositFunderInfo depositFunderInfo = getCrDepositFunderInfo(dto);
				if (depositFunderInfo == null) {
					log.info("平台保证金信息为空，结束流程。");
					continue;
				}
				// 获取出资比例
				dto.setNoticeType(PlatDepositEnum.OVERTIME.getCode());
				CrDepositFunderFlowCommand command = getCrDepositFunderFlowCommand(dto, depositFunderInfo);

				/**
				 * 可用变动金额：（1-出资比例）* 逾期金额; 冻结变动金额：出资比例*逾期金额
				 * 可用余额： 原可用余额-可用变动金额; 冻结余额：原冻结余额-冻结变动金额
				 */
				command.setChangeUsableAmt(BigDecimal.ZERO.subtract(BigDecimal.ONE.subtract(command.getDepositRatio()).multiply(overdueAmt)));
				command.setChangeFrozenAmt(BigDecimal.ZERO.subtract(command.getDepositRatio().multiply(overdueAmt)));
				command.setUsableAmt(command.getUsableAmt().add(command.getChangeUsableAmt()));
				command.setFrozenAmt(command.getFrozenAmt().add(command.getChangeFrozenAmt()));

				dealData(dto, command);
			}
		}
		log.info("设置逾期订单结束...");
	}


	/**
	 * 保证金对账：对总账
	 */
	public void recon() {
		log.info("开始查询平台保证金信息》》》");
		try {
			// 对账异常记录
			List<ReconData> reconDataList = new ArrayList<>();
			// 先执行一次。
			doRecon(reconDataList);
			int index = 0;
			// 尝试两次，如果idnex小于2并且未对平的集合有值
			while (index < 2 && !reconDataList.isEmpty()) {
				Thread.sleep(5000);
				doRecon(reconDataList);
				index++;
			}
			log.info("对账异常资方条数：{}", reconDataList.size());
			if (CollectionUtils.isNotEmpty(reconDataList)) {
				for (ReconData item : reconDataList) {
					log.info("资方：{} 对账异常，资方保证金余额：{},拆蛋记录保证金余额:{}", item.getFunderId(), item.getFTotalAmt(), item.getPTotalAmt());
					sendMsg(item);
				}
				List<String> funderIds = reconDataList.stream().map(ReconData::getFunderId).collect(Collectors.toList());
				depositFunderInfoService.update(Wrappers.lambdaUpdate(CrDepositFunderInfo.class)
						.set(CrDepositFunderInfo::getReconStatus,ReconStatusEnum.FAILD.getCode())
						.set(CrDepositFunderInfo::getReconTime,LocalDateTime.now())
						.in(CrDepositFunderInfo::getFunderId,funderIds));
			}
		} catch (InterruptedException e) {
			log.error("对账异常：{}", e.getMessage());
			Thread.currentThread().interrupt();
		} catch (Exception e) {
			log.error("对账异常：{}", e.getMessage());
		}
		log.info("保证金对账结束》》》");

	}

	private void doRecon(List<ReconData> reconDataList) {
		try {
			queryFunderDeposit();
		}catch (Exception e){
			log.error("保证金对账，查询富盛保证金信息异常,{}",e.getMessage());
		}
		//查询未对平的资方
		LambdaQueryWrapper<CrDepositFunderInfo> wrapper = Wrappers.lambdaQuery(CrDepositFunderInfo.class)
				.eq(CrDepositFunderInfo::getOperator, OrganTypeEnum.FUNDER.getType());
		if (CollectionUtils.isNotEmpty(reconDataList)) {
			wrapper.in(CrDepositFunderInfo::getFunderId, reconDataList.stream().map(ReconData::getFunderId).collect(Collectors.toList()));
		}
		List<CrDepositFunderInfo> list = depositFunderInfoService.list(wrapper);
		if (CollectionUtils.isNotEmpty(list)) {
			for (CrDepositFunderInfo var : list) {
				// 根据资方id查询平台的保证金记录
				log.info("开始资方：{}执行对账。", var.getFunderId());
				CrDepositFunderInfo pVar = depositFunderInfoService.getOne(new LambdaQueryWrapper<CrDepositFunderInfo>()
						.eq(CrDepositFunderInfo::getOperator, OrganTypeEnum.PLATFORM.getType())
						.eq(CrDepositFunderInfo::getFunderId, var.getFunderId()).last(LIMIT));
				if (pVar != null && var.getTotalAmt().compareTo(pVar.getTotalAmt()) == 0) {
					//如果有的话，从对账异常的集合中去除
					if (reconDataList.stream().map(ReconData::getFunderId).anyMatch(item -> var.getFunderId().equals(item))) {
						Iterator<ReconData> iter = reconDataList.iterator();
						while (iter.hasNext()) {
							ReconData data = iter.next();
							if (StringUtils.equals(data.getFunderId(), var.getFunderId())) {
								iter.remove();
							}
						}
					}
					depositFunderInfoService.update(Wrappers.lambdaUpdate(CrDepositFunderInfo.class)
							.set(CrDepositFunderInfo::getReconStatus,ReconStatusEnum.SUCCESS.getCode())
							.set(CrDepositFunderInfo::getReconTime,LocalDateTime.now())
							.eq(CrDepositFunderInfo::getFunderId,var.getFunderId()));
				} else {
					// 如果对账异常集合不存在，则添加进去。
					if (reconDataList.stream().map(ReconData::getFunderId).noneMatch(item -> var.getFunderId().equals(item))) {
						ReconData reconData = new ReconData();
						reconData.setFunderId(var.getFunderId());
						reconData.setFunderName(var.getFunderName());
						reconData.setFTotalAmt(var.getTotalAmt());
						reconData.setPTotalAmt(pVar == null ? BigDecimal.ZERO : pVar.getTotalAmt());
						reconDataList.add(reconData);
					}
				}
			}
		}
	}

	private void sendMsg(ReconData reconData) {
		MessageNotifyRequestDto messageNotifyRequestDto = new MessageNotifyRequestDto();

		messageNotifyRequestDto.setEventId("EventId_00021");
		String dateTime = DateUtils.getDateTime();
		JSONObject requestJson = new JSONObject();
		EventParam eventParam = new EventParam();
		requestJson.put("year", dateTime.substring(0, 4));
		requestJson.put("month", dateTime.substring(4, 6));
		requestJson.put("day", dateTime.substring(6, 8));
		requestJson.put("fTotalAmt", String.valueOf(reconData.getFTotalAmt()));
		requestJson.put("pTotalAmt", String.valueOf(reconData.getPTotalAmt()));
		log.info("保证金对账异常邮件参数:{}", requestJson);
		eventParam.setTemplateParam(requestJson);
		messageNotifyRequestDto.setEventContent(String.valueOf(requestJson));
		messageNotifyRequestDto.setEventParam(eventParam);
		//发送消息
		messageNotifyFeign.sendNotify(messageNotifyRequestDto, SecurityConstants.FROM_IN);

	}

	@Data
	public class ReconData {
		private String funderId;
		private String funderName;
		private BigDecimal fTotalAmt;
		private BigDecimal pTotalAmt;
	}

	/**
	 * 查询资方保证金信息--目前仅适用于富盛单资方
	 * @param
	 */
	public void queryFunderDeposit(){
		//封装报错邮件的参数
		EmailInfoDto emailInfoDto = new EmailInfoDto();
		emailInfoDto.setInteface("查询资方保证金信息4015");
		emailInfoDto.setFileInfo(getFileNameAndLine());
		emailInfoDto.setName("taoye");
		emailInfoDto.setEnv(env.getProperty("depositLess.url"));
		//查富盛
		FunderInterDto interDto = new FunderInterDto();
		interDto.setDepositQueryReqDto(new DepositQueryReqDto());
		FunderResponse<DepositQueryRespDto> response = funderManager.requestFunder(interDto);
		//更新富盛资方查询的最新保证金信息
		if (ApiRespCode.SUCCESS.getCode().equals(response.getCode())){
			DepositQueryRespDto respDto = JSON.parseObject(String.valueOf(response.getData()), DepositQueryRespDto.class);
			//查询成功，更新cr_deposit_info表资方统计的信息
			UpdateWrapper<CrDepositFunderInfo> wrapper = new UpdateWrapper<>();
			wrapper.set("total_amt",new BigDecimal(respDto.getFrozenAmt()).add(new BigDecimal(respDto.getUsableAmt())))
					.set("usable_amt",new BigDecimal(respDto.getUsableAmt()))
					.set("frozen_amt",new BigDecimal(respDto.getFrozenAmt()))
					.set("updated_time", LocalDateTime.now())
					//更新funderId为富盛的
					.eq(StringUtils.isNotEmpty(env.getProperty("funderhead.sourceId")),"funder_id",env.getProperty("funderhead.sourceId"))
					.eq("operator", BlngSrcTpEnum.FUNDER.getCode());
			boolean b = depositFunderInfoService.update(wrapper);
			if (!b){
				//更新失败,发送邮件
				emailInfoDto.setParam(String.valueOf(response));
				emailInfoDto.setRes(String.valueOf(b));
				sendErrEmail(emailInfoDto);
			}
		}else{
			//查询资方保证金信息失败，发送邮件
			emailInfoDto.setParam(String.valueOf(response));
			sendErrEmail(emailInfoDto);
		}
	}

	/**
	 * 获取当前文件当前行数
	 * @return
	 */
	public  String getFileNameAndLine(){
		StringBuffer stringBuffer = new StringBuffer();
		String fileName = Thread.currentThread().getStackTrace()[1].getFileName();
		int number = Thread.currentThread().getStackTrace()[1].getLineNumber();
		return  stringBuffer.append(fileName + "第" + number + "行").toString();
	}

	/**
	 * 发送报错邮件
	 * @param dto
	 */
	private void sendErrEmail(EmailInfoDto dto){
		//封装消息参数
		MessageNotifyRequestDto messageNotifyRequestDto = new MessageNotifyRequestDto();
		JSONObject requestJson = new JSONObject();
		EventParam eventParam = new EventParam();
		eventParam.setTemplateParam(requestJson);
		//参数
		requestJson.put("env", env.getProperty("envir"));
		requestJson.put("inteface", dto.getInteface());
		requestJson.put("fileInfo",dto.getFileInfo());
		requestJson.put("param",dto.getParam());
		requestJson.put("res",dto.getRes());
		requestJson.put("name",dto.getName());
		log.info("异常邮件预警参数:{}", requestJson);
		messageNotifyRequestDto.setEventId("EventId_00028");
		messageNotifyRequestDto.setEventContent(String.valueOf(requestJson));
		messageNotifyRequestDto.setEventParam(eventParam);
		messageNotifyFeign.sendNotify(messageNotifyRequestDto, SecurityConstants.FROM_IN);
	}
}
