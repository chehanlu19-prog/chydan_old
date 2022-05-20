package com.sunyard.woopay.credit.manager;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.OrganTypeEnum;
import com.sunyard.woopay.common.core.constant.enums.credit.PlatDepositEnum;
import com.sunyard.woopay.common.core.util.*;
import com.sunyard.woopay.credit.dto.command.CrDepositFunderFlowCommand;
import com.sunyard.woopay.credit.entity.CrDepositFunderFlow;
import com.sunyard.woopay.credit.entity.CrDepositFunderInfo;
import com.sunyard.woopay.credit.entity.CrFunderCntFeeRule;
import com.sunyard.woopay.credit.event.DepositDTO;
import com.sunyard.woopay.credit.service.CrDepositFunderFlowService;
import com.sunyard.woopay.credit.service.CrDepositFunderInfoService;
import com.sunyard.woopay.credit.service.CrFunderCntFeeRuleService;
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

	@Autowired
	private CrFunderCntFeeRuleService crFunderCntFeeRuleService;

	/**
	 * 增加平台保证金变动信息
	 *
	 * @param dto: 如果是资方调用，则设置funderId,noticeType,usableAmt,frozenAmt,changeUsableAmt,changeFrozenAmt属性,
	 *             order 可选属性;
	 *             <p>
	 *             如果是内部调用，则设置changeType属性，因为要对金额做处理。
	 * @return
	 */
	@Transactional(rollbackFor = Exception.class)
	public void saveDepositPlat(DepositDTO dto) {
		log.info("平台保证金变动记录入参:{}", JSONObject.toJSONString(dto));

		PayOrderQueryInfoRespDto orderLogPay = null;
		// 获取到那个资方：如果是内部调用。则从订单中获取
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

		if (StringUtils.isEmpty(dto.getFunderName())) {
			CoreOrganInfo organInfo = queryFunderInfo(dto.getFunderId());
			dto.setFunderName(organInfo != null ? organInfo.getName() : null);
		}

		// 先查询出平台的可用余额和冻结余额。
		CrDepositFunderInfo depositFunderInfo = depositFunderInfoService.getOne(new LambdaQueryWrapper<CrDepositFunderInfo>()
				.eq(CrDepositFunderInfo::getOperator, OrganTypeEnum.PLATFORM.getType())
				.eq(CrDepositFunderInfo::getFunderId, dto.getFunderId()).last(LIMIT));
		if (depositFunderInfo == null) {
			// 如果平台保证金为空，则插入一条数据，根据资方的保证金信息插入。
			CrDepositFunderInfo depositPlat = saveInfo(dto);
			if (null == depositPlat) {
				return;
			}
			depositFunderInfo = new CrDepositFunderInfo();
			BeanUtils.copyProperties(depositPlat, depositFunderInfo);
		}

		if (StringUtils.isNotEmpty(dto.getChangeType())) {
			dto.setNoticeType(PlatDepositEnum.caleEnum(dto.getChangeType()));
		}

		CrDepositFunderFlowCommand command = new CrDepositFunderFlowCommand();
		command.init(depositFunderInfo, dto);

		// 如果是内部事件，则需要计算出资比例
		if (StringUtils.isNotEmpty(dto.getChangeType()) && orderLogPay != null) {
			dealType(dto, command, orderLogPay);
		}

		CrDepositFunderFlow crDepositFunderFlow = new CrDepositFunderFlow();
		BeanUtils.copyProperties(command, crDepositFunderFlow);
		depositFunderFlowService.save(crDepositFunderFlow);

		BigDecimal totalAmt = command.getUsableAmt().add(command.getFrozenAmt())
				.add(command.getChangeUsableAmt()).add(command.getChangeFrozenAmt());
		log.info("资方：{}保证金可用余额：{}，冻结余额：{},可用变更金额：{},冻结变更金额：{},", command.getFunderId(), command.getUsableAmt(), command.getFrozenAmt(),
				command.getChangeUsableAmt(), command.getChangeFrozenAmt());
		// 修改保证金余额
		depositFunderInfoService.update(Wrappers.lambdaUpdate(CrDepositFunderInfo.class)
				.set(CrDepositFunderInfo::getUsableAmt, command.getUsableAmt())
				.set(CrDepositFunderInfo::getFrozenAmt, command.getFrozenAmt())
				.set(CrDepositFunderInfo::getTotalAmt, totalAmt)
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
		BigDecimal dealAmt = dto.getAmt();
		// 出资比例
		CrFunderCntFeeRule one = crFunderCntFeeRuleService.getOne(Wrappers.lambdaQuery(CrFunderCntFeeRule.class)
				.eq(CrFunderCntFeeRule::getFunderId, orderLogPay.getFunderId())
				.eq(CrFunderCntFeeRule::getDeletedFlag, "0").last(LIMIT));
		// 如果比例为空，则默认1
		BigDecimal rate = one == null ? new BigDecimal("1") : one.getDepositRatio();
		command.setDepositRatio(rate);

		if (PlatDepositEnum.BORROW_CANCEL.getCode().equals(dto.getChangeType())) {
			// 如果是借款申请取消，是没有金额的，所以需要获取到资方垫付金额
			dealAmt = orderLogPay.getFunderPayAmt();
		}
		//保证调整金额等于金额*出资比例
		dealAmt = dealAmt.multiply(rate);
		// 计算金额:设置可用和冻结金额
		command.caleAmt(dto.getChangeType(), dealAmt);

	}

	public CrDepositFunderInfo saveInfo(DepositDTO dto) {
		// 插入一条记录。数据铺底方式,查询出资方的保证金金额。
		CrDepositFunderInfo info = depositFunderInfoService.getOne(new LambdaQueryWrapper<CrDepositFunderInfo>()
				.eq(CrDepositFunderInfo::getOperator, OrganTypeEnum.FUNDER.getType())
				.eq(CrDepositFunderInfo::getFunderId, dto.getFunderId()).last(LIMIT));
		if (info == null) {
			// 如果连资方的信息都没有，那就记录不了
			log.info("资方信息都没有，不记录平台保证金信息。");
			return null;
		}
		CrDepositFunderInfo var1 = new CrDepositFunderInfo();
		var1.setFunderId(dto.getFunderId());
		var1.setFunderName(dto.getFunderName());
		if (dto.getUsableAmt() != null && BigDecimal.ZERO.compareTo(dto.getUsableAmt()) < 0) {
			var1.setTotalAmt(dto.getUsableAmt().add(dto.getFrozenAmt()));
			var1.setUsableAmt(dto.getUsableAmt());
			var1.setFrozenAmt(dto.getFrozenAmt());
		} else {
			var1.setTotalAmt(info.getTotalAmt());
			var1.setUsableAmt(info.getUsableAmt());
			var1.setFrozenAmt(info.getFrozenAmt());
		}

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
