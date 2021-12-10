package com.sunyard.woopay.credit.manager;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.enums.RespCode;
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
import java.text.SimpleDateFormat;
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
    public R caclStageRule(CaclStageRuleReqDto reqDto) {
        try {
            //校验参数
            reqDto.validateParam();
            CrStageRule crStageRule = crStageRuleService.queryByRuleSource(reqDto.getRuleSourceType(), reqDto.getMerchantId());
            if (null == crStageRule) {
                return R.failed("未查询到分期规则");
            }
            //根据规则明细ID查询规则内容
            CrStageDetailRule crStageDetailRule = new CrStageDetailRule();
            crStageDetailRule.setRuleDetailId(crStageRule.getRuleDetailId());
            CrStageDetailRule stageDetailRule = crStageDetailRuleService.getRuleContent(crStageDetailRule);
            if (stageDetailRule == null) {
                return R.failed("未查询到分期规则明细");
            }
            //获取分期规则内容
            Object ruleContent = stageDetailRule.getRuleContent();
            String getRuleContent = ruleContent.toString();
            JSONObject jsonObject = JSON.parseObject(getRuleContent);
            //首付比例
            Double downPaymentRatio = Double.valueOf(jsonObject.getString("downPaymentRatio"));
            //还款期数
            int numOfPayment = Integer.parseInt(jsonObject.getString("numOfPayment"));
            //账期
            int acctPeriod = Integer.parseInt(jsonObject.getString("acctPeriod"));

            BigDecimal amt = new BigDecimal(reqDto.getAmt());
            //每期还款金额 = 总付款金额*（1-首付比例）/还款期数
            BigDecimal eachPeriodRepayAmt = amt.multiply(BigDecimal.valueOf(1 - downPaymentRatio)).divide(BigDecimal.valueOf(numOfPayment)).setScale(2, BigDecimal.ROUND_HALF_DOWN);
            //首付金额
            BigDecimal downPayment = amt.subtract(eachPeriodRepayAmt.multiply(BigDecimal.valueOf(numOfPayment)));
            //返回参数
            CaclStageRuleRespDto stageRuleQueryRespDto = new CaclStageRuleRespDto();
            List<CaclStageRuleRespDto.RepayListDto> repayList = new ArrayList<>();
            CaclStageRuleRespDto.RepayListDto downPaymentDto = new CaclStageRuleRespDto.RepayListDto();
            downPaymentDto.setRepayType("00");//首付
            downPaymentDto.setPayAmt(String.valueOf(downPayment));
            downPaymentDto.setRepayDate((new SimpleDateFormat("yyyy-MM-dd").format(new Date())));
            repayList.add(downPaymentDto);
            for (int i = 0; i < numOfPayment; i++) {
                CaclStageRuleRespDto.RepayListDto repayListDto = new CaclStageRuleRespDto.RepayListDto();
                repayListDto.setRepayType("01");//还款
                repayListDto.setPayAmt(String.valueOf(eachPeriodRepayAmt));
                Date repayDate = DateUtils.addDate(new Date(), (acctPeriod / numOfPayment) * (i + 1));
                repayListDto.setRepayDate((new SimpleDateFormat("yyyy-MM-dd").format(repayDate)));
                repayList.add(repayListDto);
            }
            stageRuleQueryRespDto.setRepayList(repayList);
            return R.ok(stageRuleQueryRespDto);
        } catch (Exception e) {
            log.error("查询分期内容失败！！！", e);
            return R.failed(RespCode.FAIL.value(), e.getMessage());
        }
    }
}