package com.sunyard.woopay.credit.manager;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.credit.dto.req.*;
import com.sunyard.woopay.credit.dto.resp.PaymentPlanRespDto;
import com.sunyard.woopay.credit.dto.resp.RepayPlanListRespDto;
import com.sunyard.woopay.credit.entity.CrIouInfo;
import com.sunyard.woopay.credit.entity.CrRepaymentPlan;
import com.sunyard.woopay.credit.entity.CrStageDetailRule;
import com.sunyard.woopay.credit.entity.CrStageRule;
import com.sunyard.woopay.credit.exception.IntoException;
import com.sunyard.woopay.credit.service.CrIouInfoService;
import com.sunyard.woopay.credit.service.CrRepaymentPlanService;
import com.sunyard.woopay.credit.service.CrStageDetailRuleService;
import com.sunyard.woopay.credit.service.CrStageRuleService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @description: 还款计划
 * @author: ali.lv
 * @create: 2021/11/22 4:06 下午
 **/
@Slf4j
@Service
@AllArgsConstructor
public class RepaymentPlanManage {

    @Autowired
    @Qualifier("snowflakeSequence")
    private Sequence sequence;

    private final CrRepaymentPlanService crRepaymentPlanService;

    private final CrIouInfoService crIouInfoService;

    private final CrStageRuleService crStageRuleService;

    private final CrStageDetailRuleService crStageDetailRuleService;

    /**
     * 借据还款计划查询
     *
     * @param reqDto
     * @return
     */
    public ResponseDto repaymentPlanQuery(RepaymentPlanReqDto reqDto) {
        try {
            List<CrIouInfo> crIouInfoList = new ArrayList<>();
            if (StringUtils.isNotEmpty(reqDto.getOrderId()) || StringUtils.isNotEmpty(reqDto.getBorrowDate()) || StringUtils.isNotEmpty(reqDto.getCustomerId())) {
                //根据订单编号/借款日期/客户编号 查询借据信息
                crIouInfoList = crIouInfoService.IouInfo(reqDto.getOrderId(), reqDto.getBorrowDate(), reqDto.getCustomerId());
            }
            if (crIouInfoList.size() <= 0) {
                return ResponseDto.successResp(new ApiRespContentDto("F", "未查询到借据信息"));
            }
            List repayPlanList = new ArrayList();
            for (CrIouInfo list : crIouInfoList) {
                CrRepaymentPlan crRepaymentPlan = new CrRepaymentPlan();
                crRepaymentPlan.setPayOrderId(list.getPayOrderNo());
                crRepaymentPlan.setRepayStatus(reqDto.getRepayStatus());
                //查询还款计划
                List<CrRepaymentPlan> crRepaymentPlanList = crRepaymentPlanService.repaymentPlanQuery(crRepaymentPlan);
                if (crRepaymentPlanList.size() <= 0) {
                    return ResponseDto.successResp(new ApiRespContentDto("F", "未查询到还款计划"));
                }
                for (CrRepaymentPlan repaymentPlanlist : crRepaymentPlanList) {
                    RepayPlanListRespDto repayPlanListRespDto = new RepayPlanListRespDto();
                    //复制bean属性至目标bean
                    BeanUtils.copyProperties(repaymentPlanlist, repayPlanListRespDto);
                    repayPlanListRespDto.setCustomerName(list.getCustomerName());
                    repayPlanListRespDto.setFunderName(list.getFunderName());
                    repayPlanListRespDto.setBorrowDate(String.valueOf(list.getBorrowDate()));
                    if ("2".equals(repaymentPlanlist.getRepayStatus()) || "3".equals(repaymentPlanlist.getRepayStatus())) {
                        repayPlanListRespDto.setOverdueDay(String.valueOf(repaymentPlanlist.getOverdueDay()));
                        repayPlanListRespDto.setOverdueAmt(repaymentPlanlist.getOverdueAmt());
                    } else {
                        repayPlanListRespDto.setOverdueDay(String.valueOf(Duration.between(list.getBorrowDate(), LocalDateTime.now()).toDays()));
                        //TODO 计算逾期金额 计费公式计算
                        repayPlanListRespDto.setOverdueAmt(repaymentPlanlist.getOverdueAmt());
                    }
                    repayPlanList.add(repayPlanListRespDto);
                }
            }
            PaymentPlanRespDto paymentPlanRespDto = new PaymentPlanRespDto();
            paymentPlanRespDto.setRepayPlanList(repayPlanList);
            paymentPlanRespDto.setResult("S");
            paymentPlanRespDto.setResultMsg("查询成功");
            return ResponseDto.successResp(paymentPlanRespDto);
        } catch (Exception e) {
            log.info("借据还款计划查询异常", e);
            return ResponseDto.failureResp(RespCode.FAIL.value(), e.getMessage());
        }
    }

    /**
     * 根据还款计划编号查询还款计划
     *
     * @param repayPlanId
     * @return
     */
    public R queryRepaymentById(String repayPlanId) {
        try {
            QueryWrapper wrapper = new QueryWrapper();
            wrapper.eq("repay_plan_id", repayPlanId);
            CrRepaymentPlan crRepaymentPlan = crRepaymentPlanService.getOne(wrapper);
            if (null == crRepaymentPlan) {
                return R.failed("未查询到还款计划");
            }
            RepayPlanListRespDto repayPlanListRespDto = new RepayPlanListRespDto();
            //复制bean属性至目标bean
            BeanUtils.copyProperties(crRepaymentPlan, repayPlanListRespDto);
            //根据借据号查询借据信息
            QueryWrapper iouWrapper = new QueryWrapper();
            iouWrapper.eq("iou_id", crRepaymentPlan.getIouId());
            CrIouInfo crIouInfo = crIouInfoService.getOne(iouWrapper);
            repayPlanListRespDto.setCustomerName(crIouInfo.getCustomerName());
            repayPlanListRespDto.setFunderName(crIouInfo.getFunderName());
            repayPlanListRespDto.setBorrowDate(String.valueOf(crIouInfo.getBorrowDate()));
            if ("2".equals(crRepaymentPlan.getRepayStatus()) || "3".equals(crRepaymentPlan.getRepayStatus())) {
                repayPlanListRespDto.setOverdueDay(String.valueOf(crRepaymentPlan.getOverdueDay()));
                repayPlanListRespDto.setOverdueAmt(crRepaymentPlan.getOverdueAmt());
            } else {
                repayPlanListRespDto.setOverdueDay(String.valueOf(Duration.between(crIouInfo.getBorrowDate(), LocalDateTime.now()).toDays()));
                //计费公式计算
                repayPlanListRespDto.setOverdueAmt(crRepaymentPlan.getOverdueAmt());
            }
            return R.ok(repayPlanListRespDto);
        } catch (Exception e) {
            log.error("根据还款计划编号查询还款计划，处理异常失败！！！", e);
            return R.failed(RespCode.FAIL.value(), e.getMessage());
        }

    }

    /**
     * 生成借据还款计划
     */
    public R repaymentPlanCreate(CreatePaymentPlanReqDto reqDto) {
        try {
            log.info("生成借据还款计划开始,根据规则id查询分期规则编号");
            //根据支付订单编号查询借据是否生成
            QueryWrapper wrapper = new QueryWrapper();
            wrapper.eq("pay_order_no", reqDto.getPayOrderNo());
            CrIouInfo getIouInfo = crIouInfoService.getOne(wrapper);
            if (null != getIouInfo) {
                return R.failed("该笔订单已经生成借据！");
            }
            //根据规则id查询分期规则
            CrStageRule crStageRule = new CrStageRule();
            crStageRule.setRuleId(reqDto.getRuleId());
            CrStageRule getStageRule = crStageRuleService.getRuleDetailId(crStageRule);
            if (getStageRule == null) {
                return R.failed("分期规则为空，无法生成借据还款计划");
            }
            //根据规则明细ID查询规则内容
            CrStageDetailRule crStageDetailRule = new CrStageDetailRule();
            crStageDetailRule.setRuleDetailId(getStageRule.getRuleDetailId());
            CrStageDetailRule getStageDetailRule = crStageDetailRuleService.getRuleContent(crStageDetailRule);
            if (getStageDetailRule == null) {
                return R.failed("分期规则明细为空，无法生成借据还款计划");
            }
            //获取分期规则内容
            Object ruleContent = getStageDetailRule.getRuleContent();
            String getRuleContent = ruleContent.toString();
            JSONObject jsonObject = JSONUtil.parseObj(getRuleContent);
            //首付比例
            Double downPaymentRatio = Double.valueOf(jsonObject.getStr("downPaymentRatio"));
            //还款期数
            int numOfPayment = Integer.parseInt(jsonObject.getStr("numOfPayment"));
            //账期
            int acctPeriod = Integer.parseInt(jsonObject.getStr("acctPeriod"));
            log.info("生成借据还款计划其中首付比例为：" + downPaymentRatio + ",还款期数为：" + numOfPayment + ",账期为：" + acctPeriod);

            log.info("生成借据");
            //借据信息表
            CrIouInfo crIouInfo = new CrIouInfo();
            //复制bean属性至目标bean
            BeanUtils.copyProperties(reqDto, crIouInfo);
            crIouInfo.setIouId(sequence.nextNo());
            crIouInfo.setBillStatus("1");//借据状态-已生成
            //每期还款金额 = 总付款金额*（1-首付比例）/还款期数
            BigDecimal eachPeriodRepayAmt = reqDto.getPayAmount().multiply(BigDecimal.valueOf(1 - downPaymentRatio)).divide(BigDecimal.valueOf(numOfPayment)).setScale(2, BigDecimal.ROUND_HALF_DOWN);
            crIouInfo.setBorrowAmt(eachPeriodRepayAmt.multiply(BigDecimal.valueOf(numOfPayment)));//借款金额
            crIouInfo.setRepayAmt(BigDecimal.valueOf(0.00));//还款金额
            crIouInfo.setRepayTotalNum(numOfPayment);//还款总期数
            crIouInfo.setRepayNum(0);//还款次数
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Date date = sdf.parse(reqDto.getBorrowDate());
            //date转LocalDateTime
            LocalDateTime borrowDate = dateToLocalDateTime(date);
            //计划开始还款日期
            LocalDateTime planRepayStartTime = borrowDate.plusDays(acctPeriod % numOfPayment);
            //计划结束还款日期
            LocalDateTime planRepayEndTime = borrowDate.plusDays(acctPeriod);
            crIouInfo.setBorrowDate(borrowDate);
            //计划还款日期
            crIouInfo.setPlanRepayStartTime(planRepayStartTime);
            crIouInfo.setPlanRepayEndTime(planRepayEndTime);
            crIouInfo.setCreatedTime(LocalDateTime.now());
            crIouInfo.setDeleteFlag("N");//删除标志
            //插入借据类表后返回借据号iouId
            String iouId = crIouInfoService.iouInfoCreate(crIouInfo);

            log.info("生成借据还款计划");
            for (int i = 0; i < numOfPayment; i++) {
                CrRepaymentPlan crRepaymentPlan = new CrRepaymentPlan();
                //复制bean属性至目标bean;
                BeanUtils.copyProperties(reqDto, crRepaymentPlan);
                crRepaymentPlan.setRepayPlanId(sequence.nextNo());
                crRepaymentPlan.setIouId(iouId);//借据号
                crRepaymentPlan.setPayOrderId(reqDto.getPayOrderNo());//支付订单编号
                crRepaymentPlan.setPlanRepayDate(borrowDate.plusDays((acctPeriod / numOfPayment) * (i + 1)));//计划还款日期
                crRepaymentPlan.setPlanRepayAmt(eachPeriodRepayAmt);//计划还款金额
                crRepaymentPlan.setRepayRemingStartTime(borrowDate.plusDays((acctPeriod / numOfPayment) * (i + 1) - 1));//还款提醒开始时间
                crRepaymentPlan.setCurrentDay(i + 1);//当前期数
                crRepaymentPlan.setOverdueDay(0);//逾期天数
                crRepaymentPlan.setOverdueAmt(BigDecimal.valueOf(0.00));//逾期金额
                crRepaymentPlan.setRepayStatus("0");//还款状态-未还款
                crRepaymentPlan.setCreatedTime(LocalDateTime.now());
                crRepaymentPlanService.repaymentPlanCreate(crRepaymentPlan);
            }
            return R.ok();
        } catch (Exception e) {
            e.printStackTrace();
            log.info("生成借据还款计划异常", e);
            return R.failed(RespCode.FAIL.value(), e.getMessage());
        }
    }

    /**
     * 更新还款计划
     *
     * @param reqDto
     * @return
     */
    public R repaymentPlanUpdate(UpdatePaymentPlanReqDto reqDto) {
        try {
            log.info("更新借据还款计划");
            //根据还款计划编号查询还款计划
            CrRepaymentPlan crRepaymentPlanQuery = crRepaymentPlanService.queryRepayPlanById(reqDto.getRepayPlanId());
            if (null == crRepaymentPlanQuery) {
                return R.failed("未查询到还款计划");
            }
            //根据借据号查询借据信息
            QueryWrapper wrapper = new QueryWrapper();
            wrapper.eq("iou_id", crRepaymentPlanQuery.getIouId());
            CrIouInfo getIouInfo = crIouInfoService.getOne(wrapper);
            if (null == getIouInfo) {
                throw IntoException.IOUINFO_NO_EXIST;//借据信息不存在
            }
            //date转LocalDateTime
            LocalDateTime repayDate = dateToLocalDateTime(reqDto.getRepayDate());
            //借据实体类
            CrIouInfo crIouInfo = new CrIouInfo();
            //已还款金额
            BigDecimal repayAmt = getIouInfo.getRepayAmt();
            if (BigDecimal.valueOf(0.00) == repayAmt) {
                crIouInfo.setActualRepayStartTime(repayDate);//借据表实际开始还款日期
            }
            crIouInfo.setUpdatedTime(LocalDateTime.now());//更新时间

            //还款计划表实体类
            CrRepaymentPlan crRepaymentPlan = new CrRepaymentPlan();
            crRepaymentPlan.setUpdatedTime(LocalDateTime.now());//更新时间

            //当订单类型为还款 则所有还款订单的还款状态为-已退款
            if ("2".equals(reqDto.getOrderType())) {
                crIouInfo.setBillStatus("6");//借据状态 -已撤销
                crIouInfoService.updateIouInfo(crIouInfo, crRepaymentPlanQuery.getIouId());//更新借据表

                //根据借据号修改所有还款订单 -已退款
                crRepaymentPlan.setRefundOrderId(reqDto.getOrderId());
                crRepaymentPlan.setRepayStatus("3");//已退款
                crRepaymentPlanService.refundOrderUpdate(crRepaymentPlan, crRepaymentPlanQuery.getIouId());//更新还款表
                return R.ok();
            }
            LocalDateTime planRepayDate = crRepaymentPlanQuery.getPlanRepayDate();
            BigDecimal planRepayAmt = crRepaymentPlanQuery.getPlanRepayAmt();
            crRepaymentPlan.setActualRepayDate(repayDate);//实际还款日期
            crRepaymentPlan.setActualRepayAmt(reqDto.getActualRepayAmt());//实际还款金额
            crRepaymentPlan.setRepayOrderId(reqDto.getOrderId());//还款订单编号
            crRepaymentPlan.setRepayStatus("2");//还款状态-已还款
            //逾期金额=实际还款金额-计划还款金额
            crRepaymentPlan.setOverdueAmt(reqDto.getActualRepayAmt().subtract(planRepayAmt));
            //逾期天数=实际还款日期-计划还款日期
            crRepaymentPlan.setOverdueDay(Math.toIntExact(Duration.between(planRepayDate, repayDate).toDays()));
            crRepaymentPlanService.updateRepaymentPlan(crRepaymentPlan, reqDto.getOrderId(), reqDto.getRepayPlanId());

            //当还款金额等于借款金额时，借据状态为已还款
            repayAmt = repayAmt.add(reqDto.getActualRepayAmt());
            if (repayAmt == getIouInfo.getBorrowAmt()) {
                crIouInfo.setBillStatus("5");//还款状态 -已还款
                crIouInfo.setActualRepayEndTime(repayDate);
            } else {
                crIouInfo.setBillStatus("4");//借据状态-部分还款
            }
            crIouInfo.setRepayAmt(repayAmt);//还款金额
            crIouInfo.setRepayNum(getIouInfo.getRepayNum() + 1);//还款次数
            crIouInfoService.updateIouInfo(crIouInfo, crRepaymentPlanQuery.getIouId());
            return R.ok();
        } catch (Exception e) {
            e.printStackTrace();
            log.info("更新还款计划异常", e);
            return R.failed(RespCode.FAIL.value(), e.getMessage());
        }
    }

    /**
     * 发起放款
     *
     * @param reqDto
     * @return
     */
    public R makeLoan(MakeLoanReqDto reqDto) {
        try {
            //TODO 向资金方申请放款
            CrRepaymentPlan crRepaymentPlan = new CrRepaymentPlan();
            //复制bean属性至目标bean;
            BeanUtils.copyProperties(reqDto, crRepaymentPlan);
            CrIouInfo crIouInfo = new CrIouInfo();
            crIouInfo.setBillStatus("1");//借据状态 -放款中
            crIouInfo.setUpdatedTime(LocalDateTime.now());


            //TODO 轮询放款状态

            crIouInfo.setBillStatus("2");//借据状态 -已放款
            crIouInfoService.makeLoanUpdate(crIouInfo, reqDto.getPayOrderId());
            return R.ok();
        } catch (Exception e) {
            log.info("发起放款异常", e);
            return R.failed(RespCode.FAIL.value(), e.getMessage());
        }

    }

    /**
     * 轮询借据状态
     *
     * @return
     */
    public R pollingIouStatus() {
        try {
            //查询还款计划 -还款中
            List<CrRepaymentPlan> crRepaymentPlanList = crRepaymentPlanService.getRepayStatus();
            if (crRepaymentPlanList.size() > 0) {
                for (CrRepaymentPlan repaymentPlanlist : crRepaymentPlanList) {
                    //TODO 去订单中心查询还款状态

                    //更新还款状态
                    CrRepaymentPlan crRepaymentPlan = new CrRepaymentPlan();
                    crRepaymentPlan.setRepayStatus("");//还款状态
                    crRepaymentPlanService.updateRepaymentPlan(crRepaymentPlan, repaymentPlanlist.getPayOrderId(), repaymentPlanlist.getRepayPlanId());
                }
            } else {
                throw IntoException.REPAYMENT_IN_PROGRESS_NO_EXIST;//没有还款中的借据状态
            }
            return R.ok();
        } catch (Exception e) {
            log.info("轮询借据状态异常", e);
            return R.failed(RespCode.FAIL.value(), e.getMessage());
        }
    }

    /**
     * 向资方推送放款结果
     *
     * @return
     */
    public R noticeLoanResultToFunder(NoticeLoanResultToFunderReqDto req) {
        try {
            //TODO 向资方推送结果


            //更新借据状态
            CrIouInfo crIouInfo = new CrIouInfo();
            crIouInfo.setBillStatus(req.getLoanResult());
            crIouInfoService.updateIouInfoStatus(crIouInfo, req.getLoanResult());
            return R.ok();
        } catch (Exception e) {
            log.info("向资方推送放款结果，发送请求失败", e);
            return R.failed(RespCode.FAIL.value(), e.getMessage());
        }
    }

    /**
     * 通知客户还款
     *
     * @return
     */
    public R noticeCustomerRepay() {
        try {
            //TODO 还款前一日通知客户还款
            //1.查询需要提醒的还款计划表
            List<CrRepaymentPlan> crRepaymentPlanList = crRepaymentPlanService.queryDayBeforeRepay();


            return R.ok();
        } catch (Exception e) {
            log.info("通知客户还款，发送请求失败", e);
            return R.failed(RespCode.FAIL.value(), e.getMessage());
        }
    }

    /**
     * 将Date转为LocalDateTime
     *
     * @param date
     * @return
     */
    public LocalDateTime dateToLocalDateTime(Date date) {
        Instant instant = date.toInstant();
        ZoneId zoneId = ZoneId.systemDefault();
        LocalDateTime localDateTime = instant.atZone(zoneId).toLocalDateTime();
        return localDateTime;
    }

}
