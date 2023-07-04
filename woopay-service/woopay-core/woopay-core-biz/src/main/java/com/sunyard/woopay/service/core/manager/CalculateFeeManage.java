package com.sunyard.woopay.service.core.manager;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.kuye.chydan.common.core.constant.R;
import com.kuye.chydan.common.core.constant.Rresult;
import com.kuye.chydan.service.core.dto.req.CalcuFeeReqDto;
import com.kuye.chydan.service.core.dto.resp.CalcuFeeRespDto;
import com.sunyard.woopay.common.core.constant.enums.BizScenesEnum;
import com.sunyard.woopay.common.core.constant.enums.DeletedFlagEnum;
import com.sunyard.woopay.common.core.fee.FeeUtils;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.data.entity.CalcCostRule;
import com.sunyard.woopay.service.core.enums.CalcFeeError;
import com.sunyard.woopay.service.core.service.CalcCostRuleService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static com.sunyard.woopay.common.core.util.StringUtils.isEmpty;
import static com.sunyard.woopay.service.core.constant.BlngSrcTypeConst.SRC_TYPE_MERCHANT;
import static com.sunyard.woopay.service.core.constant.BlngSrcTypeConst.SRC_TYPE_PLATFORM;
import static com.sunyard.woopay.service.core.constant.BlngSrcTypeConst.SRC_TYPE_FUNDER;
import static com.sunyard.woopay.service.core.constant.CalcFeeRuleStatusConst.OPEN;
import static com.sunyard.woopay.service.core.constant.CalcFeeTypeConst.*;

/**
 * @author jiy.fang
 * @description
 * @date 2021/12/4 16:51
 */

@Service
@AllArgsConstructor
@Slf4j
public class CalculateFeeManage {

	@Autowired
	private CalcCostRuleService calcCostRuleService;

	public R<String> calculate(CalcuFeeReqDto reqDto) {
		// 参数校验
		if (reqDto == null || isEmpty(reqDto.getType())) {
			return R.failed(CalcFeeError.MISSING_TYPE.getMsg());
		}
		if (isEmpty(reqDto.getBlingSrcId())) {
			return R.failed(CalcFeeError.MISSING_BLNG_SRC_ID.getMsg());
		}
		if (isEmpty(reqDto.getOrderPayAmt())) {
			return R.failed(CalcFeeError.MISSING_ORDER_PAY_AMT.getMsg());
		}
		if (GALLERY_FEE_TYPE.equals(reqDto.getType()) || WITHDRAWAL_FEE_TYPE.equals(reqDto.getType())) {
			if (isEmpty(reqDto.getPayMethId())) {
				return R.failed(CalcFeeError.MISSING_PAY_METH_ID.getMsg());
			}
			if ("00".equals(reqDto.getPayMethId())) {
				if (isEmpty(reqDto.getPayChannel())) {
					return R.failed(CalcFeeError.MISSING_PAY_CHANNEL.getMsg());
				}
			}
		}
		if (GALLERY_FEE_TYPE.equals(reqDto.getType())) {
			if (isEmpty(reqDto.getBlngGalleryNo())) {
				return R.failed(CalcFeeError.MISSING_PAY_GALLERY_ID.getMsg());
			}
		}
		BigDecimal feeAmount = null;
		CalcCostRule calcCostRule = null;
		QueryWrapper<CalcCostRule> queryWrapper = new QueryWrapper<>();

		// 根据计费类型选择不同计费规则
		if (PALT_FEE_TYPE.equals(reqDto.getType())) {
			queryWrapper.eq("BLNG_SRC_TYPE", SRC_TYPE_MERCHANT);
			queryWrapper.eq("BLNG_SRC_ID", reqDto.getBlingSrcId());
			queryWrapper.eq("TYPE", reqDto.getType());
			queryWrapper.eq("STATUS", OPEN);
			queryWrapper.eq("DELETED_FLAG", "0");
			//TODO 新增：使用计费类目字段区分不同场景下的计费规则，没有则使用平台
//			calcCostRule = calcCostRuleService.getOne(queryWrapper);
			calcCostRule=checkCalc(queryWrapper,reqDto.getCategory());
			if (calcCostRule == null || isEmpty(calcCostRule.getFormula())) {
				log.info("商户 {} 计费规则未配置，使用平台默认计费规则", reqDto.getBlingSrcId());
				queryWrapper.clear();
				queryWrapper.eq("BLNG_SRC_TYPE", SRC_TYPE_PLATFORM);
				queryWrapper.eq("TYPE", PALT_FEE_TYPE);
				queryWrapper.eq("STATUS", OPEN);
				queryWrapper.eq("DELETED_FLAG", "0");
//				calcCostRule = calcCostRuleService.getOne(queryWrapper);
				calcCostRule=checkCalc(queryWrapper,reqDto.getCategory());
			}

		} else if (REFUND_FEE_TYPE.equals(reqDto.getType())) {
			//退款备付金不存在，直接报错
			return R.failed(CalcFeeError.NO_CALC_RULE.getMsg());
		} else if (GALLERY_FEE_TYPE.equals(reqDto.getType())) {
			//如果商户配置了通道手续费，优先用商户的通道手续费，没有再采用平台的
			//先查商户配了通道手续费
			if (StringUtils.isNotEmpty(reqDto.getBlingSrcId())){
				log.info("查询通道手续费,根据商户id:{}",reqDto.getBlingSrcId());
				queryWrapper.eq("BLNG_SRC_TYPE", SRC_TYPE_MERCHANT);
				queryWrapper.eq("TYPE", GALLERY_FEE_TYPE);
				queryWrapper.eq("STATUS", OPEN);
				queryWrapper.eq("DELETED_FLAG", "0");
				queryWrapper.eq("BLNG_GALLERY_NO", reqDto.getBlngGalleryNo());
				queryWrapper.eq("PAY_METH_ID", reqDto.getPayMethId());
				queryWrapper.eq("PAY_CHANNEL", reqDto.getPayChannel());
				queryWrapper.eq("BLNG_SRC_ID",reqDto.getBlingSrcId()); //商户id
				queryWrapper.last(" limit 1 ");
				calcCostRule = calcCostRuleService.getOne(queryWrapper);
			}

			if(calcCostRule == null|| isEmpty(calcCostRule.getFormula())){
				//再查平台的通道手续费
				log.info("商户未配置通道手续费,再根据平台规格查询通道手续费");
				queryWrapper.clear();
				queryWrapper.eq("BLNG_SRC_TYPE", SRC_TYPE_PLATFORM);
				queryWrapper.eq("TYPE", GALLERY_FEE_TYPE);
				queryWrapper.eq("STATUS", OPEN);
				queryWrapper.eq("DELETED_FLAG", "0");
				queryWrapper.eq("BLNG_GALLERY_NO", reqDto.getBlngGalleryNo());
				queryWrapper.eq("PAY_METH_ID", reqDto.getPayMethId());
				queryWrapper.eq("PAY_CHANNEL", reqDto.getPayChannel());
				queryWrapper.last(" limit 1 ");
				calcCostRule = calcCostRuleService.getOne(queryWrapper);
			}

		} else if (WITHDRAWAL_FEE_TYPE.equals(reqDto.getType())){
			queryWrapper.eq("BLNG_SRC_TYPE", SRC_TYPE_PLATFORM);
			queryWrapper.eq("TYPE", reqDto.getType());
			queryWrapper.eq("PAY_METH_ID", reqDto.getPayMethId());
			queryWrapper.eq("PAY_CHANNEL", reqDto.getPayChannel());
			queryWrapper.eq("STATUS", OPEN);
			queryWrapper.eq("DELETED_FLAG", "0");
			calcCostRule = calcCostRuleService.getOne(queryWrapper);
		//资方息费
		} else if (BENEFIT_FEE_TYPE.equals(reqDto.getType())){
			calcCostRule = calcCostRuleService.getOne(Wrappers.lambdaQuery(CalcCostRule.class)
					.eq(CalcCostRule::getBlngSrcType,SRC_TYPE_FUNDER)
					.eq(CalcCostRule::getType,reqDto.getType())
					.eq(CalcCostRule::getBlngSrcId,reqDto.getBlingSrcId())
					.eq(CalcCostRule::getStatus,OPEN)
					.eq(CalcCostRule::getDeletedFlag, DeletedFlagEnum.DEFAULT.getCode()));

		}else {
			log.info("计费类型不存在 {},计费类型 {}", reqDto.getBlingSrcId(), reqDto.getType());
			return R.failed(CalcFeeError.NO_CALC_TYPE.getMsg());
		}

		if (calcCostRule == null || isEmpty(calcCostRule.getFormula())) {
			log.info("计费规则不存在 所属源编号 {},计费类型 {}", reqDto.getBlingSrcId(), reqDto.getType());
			//return R.failed(CalcFeeError.NO_CALC_RULE.getMsg());
			return R.ok("0.00");
		}

		// 根据公式计算费用
		log.info("计费规则 {}", JSONUtil.toJsonStr(calcCostRule));
		BigDecimal payAmt = new BigDecimal(reqDto.getOrderPayAmt());
		feeAmount = FeeUtils.getFeeAmt(calcCostRule.getFormula(), payAmt);
		log.info("商户 {} 计费成功，计费金额 {}", reqDto.getBlingSrcId(), feeAmount.toPlainString());
		return R.ok(feeAmount.toPlainString(), "计费成功");

	}

	/**
	 * 批量查询计费信息
	 * @param calcList
	 * @return
	 */
	public Rresult<List<CalcuFeeRespDto>> calculateBatch(List<CalcuFeeReqDto> calcList) {
		List<CalcuFeeRespDto> respDtos = new ArrayList<>();
		for (CalcuFeeReqDto calcDto: calcList) {
			R<String> result = calculate(calcDto);
			if (!result.isSuccess()){
				return Rresult.failed(result.getMsg());
			}
			CalcuFeeRespDto respDto = new CalcuFeeRespDto();
			respDto.setCaleType(calcDto.getType());
			respDto.setFeeAmt(result.getData());
			respDtos.add(respDto);
		}
		return Rresult.ok(respDtos);

	}

	/**
	 * 查询计费信息
	 */
/*	public R feeQuery(QueryFeeReqDto reqDto){
		try{
			log.info("查询计费信息入参{}",reqDto);
			QueryFeeRespDto queryFeeRespDto = new QueryFeeRespDto();
			QueryWrapper<CalcCostRule> queryWrapper = new QueryWrapper<>();
			queryWrapper.eq("BLNG_SRC_TYPE", reqDto.getBlingSrcType());
			queryWrapper.eq("BLNG_SRC_ID", reqDto.getBlingSrcId());
			queryWrapper.eq("TYPE", reqDto.getType());
			queryWrapper.eq("STATUS", OPEN);
			queryWrapper.eq("DELETED_FLAG", "0");
			CalcCostRule calcCostRule = calcCostRuleService.getOne(queryWrapper);
			BeanUtils.copyProperties(calcCostRule,queryFeeRespDto);
			return R.ok(queryFeeRespDto);
		}catch (Exception e){
			log.info("查询计费信息异常");
			return R.failed("查询计费信息异常");
		}
	}*/

	public CalcCostRule checkCalc(QueryWrapper<CalcCostRule> queryWrapper,String category){
		CalcCostRule calcCostRule=null;
		List<CalcCostRule> calcListMer=calcCostRuleService.list(queryWrapper);
		for(CalcCostRule info:calcListMer){
			if(BizScenesEnum.All.getCode().equals(info.getCategory())|| StringUtils.isEmpty(info.getCategory())){
				calcCostRule=info;
				continue;
			}else if(category.equals(info.getCategory())) {
//				calcCostRule=info;
				return info;
			}
		}
		return calcCostRule;
	}
}
