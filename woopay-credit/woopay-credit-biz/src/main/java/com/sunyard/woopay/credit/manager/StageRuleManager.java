package com.sunyard.woopay.credit.manager;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.credit.dto.req.CaclStageRuleReqDto;
import com.sunyard.woopay.credit.dto.resp.CaclStageRuleRespDto;
import com.sunyard.woopay.credit.entity.CrStageDetailRule;
import com.sunyard.woopay.credit.entity.CrStageRule;
import com.sunyard.woopay.credit.service.CrStageDetailRuleService;
import com.sunyard.woopay.credit.service.CrStageRuleService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @description:分期
 * @author: ali.lv
 * @create: 2021/12/8 4:18 下午
 **/
@Slf4j
@Service
@AllArgsConstructor
public class StageRuleManager {

    private final CrStageRuleService crStageRuleService;

    private final CrStageDetailRuleService crStageDetailRuleService;

    /**
     * 查询分期内容
     */
    public CaclStageRuleRespDto caclStageRule(CaclStageRuleReqDto reqDto) {
        // 校验参数
        reqDto.validateParam();
        // 查询商户分期规则
        CrStageRule crStageRule = crStageRuleService.queryByRuleSource(reqDto.getRuleSourceType(), reqDto.getMerchantId());
        // 商户分期规则不存在时查询平台默认分期规则
        if (crStageRule == null) {
            crStageRule = crStageRuleService.queryByRuleSource("P", "");
        }
        // 根据规则明细ID查询规则内容
        CrStageDetailRule crStageDetailRule = new CrStageDetailRule();
        crStageDetailRule.setRuleDetailId(crStageRule.getRuleDetailId());
        CrStageDetailRule stageDetailRule = crStageDetailRuleService.getRuleContent(crStageDetailRule);
        //获取分期规则内容
        Object ruleContent = stageDetailRule.getRuleContent();
        String getRuleContent = ruleContent.toString();
        JSONObject jsonObject = JSON.parseObject(getRuleContent);
        // 首付比例
        BigDecimal downPaymentRatio = new BigDecimal(jsonObject.getString("downPaymentRatio"));
        // 还款期数
        int numOfPayment = Integer.parseInt(jsonObject.getString("numOfPayment"));
        // 账期
        int acctPeriod = Integer.parseInt(jsonObject.getString("acctPeriod"));
        // 总金额
        BigDecimal amt = new BigDecimal(reqDto.getAmt());
        // 先计算总还款金额
        BigDecimal sumRepayAmt = BigDecimal.ONE.subtract(downPaymentRatio).multiply(amt);
        // 平均到每期还款可能除不尽,2位以上小数直接舍弃, 舍弃的钱放在首付里承担
        BigDecimal eachRepayAmt = sumRepayAmt.divide(BigDecimal.valueOf(numOfPayment), 2, BigDecimal.ROUND_DOWN);
        // 重新计算总还款金额
        sumRepayAmt = eachRepayAmt.multiply(BigDecimal.valueOf(numOfPayment));
        // 计算首付金额
        BigDecimal firstPayAmt = amt.subtract(sumRepayAmt);
		List<CaclStageRuleRespDto.RepayListDto> repayList = null;
        if(BigDecimal.ZERO.compareTo(eachRepayAmt)>-1){
			return CaclStageRuleRespDto.build(repayList,"1","分期金额为0，不可分期");
		}
        // 预生成还款计划
        repayList = createRepayInfo(firstPayAmt, eachRepayAmt, numOfPayment, acctPeriod);
        return CaclStageRuleRespDto.build(repayList,"0","可分期");
    }

    private List<CaclStageRuleRespDto.RepayListDto> createRepayInfo(BigDecimal firstPayAmt, BigDecimal eachRepayAmt, int numOfPayment, int acctPeriod) {
        List<CaclStageRuleRespDto.RepayListDto> repayList = new ArrayList<>();
        Date currentDate = new Date();
        for (int i = 0; i <= numOfPayment; i++) {
            BigDecimal currentAmt = eachRepayAmt;
            if (i == 0) {
                currentAmt = firstPayAmt;
            }
            // 还款日期
            Date repayDate = DateUtils.addDate(currentDate, i * acctPeriod);
            CaclStageRuleRespDto.RepayListDto repayListDto = CaclStageRuleRespDto.build(i + "", currentAmt.toString(), DateUtils.toDateStr(repayDate));
            repayList.add(repayListDto);
        }
        return repayList;
    }
}