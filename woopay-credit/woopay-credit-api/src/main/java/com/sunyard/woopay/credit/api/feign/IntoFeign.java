package com.sunyard.woopay.credit.api.feign;

import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.credit.dto.req.*;
import com.sunyard.woopay.credit.dto.resp.CaclStageRuleRespDto;
import com.sunyard.woopay.credit.dto.resp.CreditQuotaQueryRespDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author li.xiang
 * @date 2021-11-26 15:21:53
 */
@FeignClient(value = "woopay-credit-biz", contextId = "3")
public interface IntoFeign {
    /**
     * 客户额度授信
     *
     * @return
     */
    @PostMapping("/cr/customer/credit/quota")
    R customerCreditQuota(@RequestBody CustomerCreditQuotaReqDto req);

    /**
     * 商户额度授信
     *
     * @return
     */
    @PostMapping("/cr/merchant/credit/quota")
    R merchantCreditQuota(@RequestBody MerchantCreditQuotaReqDto req);

    /**
     * 用户授信信息查询
     *
     * @return
     */
    @PostMapping("/cr/user/quota/query")
    R userCreditQuotaQuery(@RequestBody ApiReqDto<CreditQuotaQueryReqDto> req);

    /**
     * 借据还款计划查询(外部）
     *
     * @return
     */
    @PostMapping("/credit/repayment/plan/query")
    R repaymentPlanQuery(@RequestBody ApiReqDto<RepaymentPlanReqDto> req);

    /**
     * 借据还款计划查询(内部）
     *
     * @return
     */
    @PostMapping("/credit/repayment/plan/query/inner")
    ResponseDto repaymentPlanQueryInner(@RequestBody RepaymentPlanReqDto req);

    /**
     * 额度变更
     *
     * @return
     */
    @PostMapping("/cr/change/quota")
    R quotaChange(@RequestBody QuotaChangeReqDto req);

    /**
     * 用户授信信息查询(内部)
     *
     * @return
     */
    @PostMapping("/cr/inner/user/quota/query")
    ResponseDto<CreditQuotaQueryRespDto> userCreditQuotaQuery(@RequestBody CreditQuotaQueryReqDto req);

    /**
     * 发起放款
     *
     * @return
     */
    @PostMapping("/credit/make/loan")
    R makeLoan(@RequestBody MakeLoanReqDto req);

    /**
     * 更新借据还款计划
     *
     * @return
     */
    @PostMapping("/credit/plan/update")
    R repaymentPlanUpdate(@RequestBody UpdatePaymentPlanReqDto req);

    /**
     * 生成借据还款计划
     *
     * @return
     */
    @PostMapping("/credit/plan/create")
    R repaymentPlanCreate(@RequestBody CreatePaymentPlanReqDto req);

    /**
     * 向资方推送放款结果
     *
     * @return
     */
    @PostMapping("/credit/loanresult/funder/notice")
    R noticeLoanResultToFunder(@RequestBody NoticeLoanResultToFunderReqDto req);

    /**
     * 根据还款计划编号查询还款计划
     *
     * @return
     */
    @PostMapping("/credit/repayment/query/repayPlanId")
    ResponseDto queryRepaymentById(@RequestParam("repayPlanId") String repayPlanId);

    /**
     * 风控接口
     *
     * @param riskReqDto
     * @return
     */
    @PostMapping("/credit/risk")
    R risk(@RequestBody RiskReqDto riskReqDto);

    /**
     * 获取分期明细规则
     *
     * @return
     */
    @PostMapping("/credit/getRuleContent")
    R getRuleContent();

    /**
     * 计算分期规则
     */
    @PostMapping("/credit/stage/cacl")
    R<CaclStageRuleRespDto> caclStageRule(@RequestBody CaclStageRuleReqDto req);

}
