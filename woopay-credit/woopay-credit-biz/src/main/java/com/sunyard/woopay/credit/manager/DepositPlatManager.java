package com.sunyard.woopay.credit.manager;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.OrganTypeEnum;
import com.sunyard.woopay.common.core.constant.enums.credit.PlatDepositEnum;
import com.sunyard.woopay.common.core.util.*;
import com.sunyard.woopay.credit.dto.command.CrDepositFunderFlowCommand;
import com.sunyard.woopay.credit.dto.req.CrFunderCntFeeRuleDto;
import com.sunyard.woopay.credit.entity.CrDepositFunderFlow;
import com.sunyard.woopay.credit.entity.CrDepositFunderInfo;
import com.sunyard.woopay.credit.event.CreditConstants;
import com.sunyard.woopay.credit.event.DepositDTO;
import com.sunyard.woopay.credit.service.CrDepositFunderFlowService;
import com.sunyard.woopay.credit.service.CrDepositFunderInfoService;
import com.sunyard.woopay.data.entity.CoreOrganExpandInfo;
import com.sunyard.woopay.data.entity.CoreOrganInfo;
import com.sunyard.woopay.service.core.api.feign.CoreFeign;
import com.sunyard.woopay.service.core.dto.req.OrganExpendInfoQueryDto;
import com.sunyard.woopay.service.core.dto.req.OrganInfoQueryDto;
import com.sunyard.woopay.service.order.dto.req.PayOrderQueryReqDto;
import com.sunyard.woopay.service.order.dto.resp.PayOrderQueryInfoRespDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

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


}
