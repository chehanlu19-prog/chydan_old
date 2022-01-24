package com.sunyard.woopay.service.recon.schedule;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.AcctBookTypeEnum;
import com.sunyard.woopay.common.core.constant.enums.AcctTrxScenesEnum;
import com.sunyard.woopay.common.core.util.*;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.builder.OrderLogSettleBuilder;
import com.sunyard.woopay.data.entity.CoreAcqRoute;
import com.sunyard.woopay.data.entity.CoreOrganInfo;
import com.sunyard.woopay.data.entity.OrderLogSettle;
import com.sunyard.woopay.data.po.CollectionPo;
import com.sunyard.woopay.service.account.api.feign.AccountServiceFeign;
import com.sunyard.woopay.service.account.dto.req.AmtSplitAcctReqDto;
import com.sunyard.woopay.service.account.dto.req.ElecBookBatchQueryReqDto;
import com.sunyard.woopay.service.account.dto.resp.AmtSplitAcctRespDto;
import com.sunyard.woopay.service.account.dto.resp.ElecBookBatchQueryRespDto;
import com.sunyard.woopay.service.core.api.feign.CoreFeign;
import com.sunyard.woopay.service.core.dto.req.AcqRuleQueryDto;
import com.sunyard.woopay.service.core.dto.req.OrganInfoQueryDto;
import com.sunyard.woopay.service.order.exception.OrderException;
import com.sunyard.woopay.service.order.feign.WoopayOrderReconFeign;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * @author xin.zh
 * @description 将T-1日在途资金完成对账后结算至可用金额
 * @createTime 2021/12/18 10:10
 */
@Slf4j
@Service
public class TravelToBalanceSchedule {

    @Autowired
    private WoopayOrderReconFeign woopayOrderReconFeign;

    @Autowired
    private AccountServiceFeign accountServiceFeign;

    @Autowired
    private CoreFeign coreFeign;

    @Autowired
    @Qualifier("snowflakeSequence")
    private Sequence sequence;

    /**
     * 将T-1日在途资金完成对账后结算至可用金额
     *
     * @param
     */
    @XxlJob("TravelToBalanceHandler")
    public boolean travelToBalanceHandler() {
        log.info("====》执行T-1日，在途资金完成对账后结算至可用金额");
        String param = XxlJobHelper.getJobParam(); // 获取参数
        String organId = read(param, "organId");
        OrganInfoQueryDto condition = new OrganInfoQueryDto("M", null);
        // 确定本次交易的商户范围
        if (!StringUtils.isEmpty(organId)) {
            condition.setOrganId(organId);
        }
        R<List<CoreOrganInfo>> r = coreFeign.queryOrgInfoListByCondition(SecurityConstants.FROM_IN, condition);
        if (r.isFail() || CollectionUtils.isEmpty(r.getData())) {
            // 不存在待结算商户
            return XxlJobHelper.handleFail("不存在待结算商户");
        }
        // 确定账单日期
        String billDate = read(param, "billDate");
        if (StringUtils.isEmpty(billDate)) {
            billDate = DateUtils.addDate(DateUtils.getDate(), -1, DateUtils.FORMAT_YYYYMMDD);
        } else if (!DateUtils.isValidDate(billDate, "yyyyMMdd")) {
            return XxlJobHelper.handleFail("传入的billDate参数格式异常"); // v2.3.0 设置任务结果
        }
        log.info("====》资金划转任务，size:{}", r.getData().size());
        travelToBalance(r.getData(), billDate);
        // 设置任务结果
        return XxlJobHelper.handleSuccess();
    }

    private void travelToBalance(List<CoreOrganInfo> organList, String billDate) {
        for (CoreOrganInfo organInfo : organList) {
            log.info("====》资金划转任务，商户:[{}],账单日期[{}]", organInfo.getOrganId(), billDate);
            travelToBalance(organInfo, billDate);
        }
    }

    private void travelToBalance(CoreOrganInfo organInfo, String billDate) {
        // 判断机构+日期是否已经做过结算
        OrderLogSettle orderLogSettle = woopayOrderReconFeign.findOne(organInfo.getOrganId(), billDate, SecurityConstants.FROM_IN);
        log.info("====》判断机构+日期是否已经做过结算，结算单数据：【{}】", JSONUtil.toJsonStr(orderLogSettle));
        // 该日未结算或结算失败的商户需再次进行结算
        if (orderLogSettle == null || StringUtils.isEmpty(orderLogSettle.getSettleStatus()) || StringUtils.equals(orderLogSettle.getSettleStatus(), "0")) {
            executeSettle(organInfo, billDate);
        } else if (StringUtils.equals(orderLogSettle.getSettleStatus(), "1")) {
            log.error("====》商户:[{}],账单日期[{}],资金正在结算中, 不可重复发起", organInfo.getOrganId(), billDate);
        } else {
            log.error("====》商户:[{}],账单日期[{}],资金已经结算完成, 不可重复发起", organInfo.getOrganId(), billDate);
        }
    }

    private void executeSettle(CoreOrganInfo organInfo, String billDate) {
        log.info("====》开始执行资金划转任务，商户:[{}],账单日期[{}]", organInfo.getOrganId(), billDate);
        // 1. 计算当日入金额， 根据机构号、账单日期, 统计当日该机构所有支付订单信息
        R<CollectionPo> r = woopayOrderReconFeign.calcInAmt(organInfo.getOrganId(), billDate, SecurityConstants.FROM_IN);
        log.info("====》计算当日入金额，数据：[{}]", JSONUtil.toJsonStr(r));
        if (r.isFail()) {
            // 当前这笔统计失败, 直接返回结束,继续执行下一条
            return;
        }
        if (r.getData().getCount() == 0) {
            // 当日无入金,该笔不做处理,继续下一条
            log.info("====》当日无入金,该笔不做处理,继续下一条");
            return;
        }
        BigDecimal inAmt = r.getData().getSumAmt();
        // 通道编号
        AcqRuleQueryDto acqRuleQueryDto = new AcqRuleQueryDto();
        acqRuleQueryDto.setMerchantId(organInfo.getOrganId());
        R<CoreAcqRoute> coreAcqRouteR = coreFeign.queryAcqRouteInfo(acqRuleQueryDto, SecurityConstants.FROM_IN);
        log.info("====》查询通道数据：[{}]", JSONUtil.toJsonStr(coreAcqRouteR));
        if(coreAcqRouteR.isFail() || coreAcqRouteR.getData()==null){
            log.info("====》查询通道失败,失败原因：{}",coreAcqRouteR.getMsg());
            throw new OrderException(coreAcqRouteR.getMsg());
        }
        // 2. 计算当日在途退款出账金额
        R<CollectionPo> r1 = accountServiceFeign.countOutPendAmt(organInfo.getOrganId(), organInfo.getType(), coreAcqRouteR.getData().getGalleryId(), billDate, SecurityConstants.FROM_IN);
        log.info("====》计算当日在途退款出账金额：[{}]", JSONUtil.toJsonStr(r1));
        if (r1.isFail()) {
            // 当前这笔统计失败, 直接返回结束,继续执行下一条
            return;
        }
        if (r1.getData().getCount() == 0) {
            // 当日无出金,该笔不做处理,继续下一条
            return;
        }
        BigDecimal outAmt = r1.getData().getSumAmt();
        // 3. 计算当日应结算金额
        BigDecimal settleAmt = inAmt.subtract(outAmt);
        if (settleAmt.compareTo(BigDecimal.ZERO) <= 0) {
            // 当日无结算金额
            log.info("====》商户[{}]，当日无结算金额");
            return;
        }
        // 4. 记录结算订单
        OrderLogSettle orderLogSettle = OrderLogSettleBuilder.instance().logId(sequence.nextNo())
                .billDate(billDate)
                .organId(organInfo.getOrganId())
                .settleAmt(settleAmt).build();
        R<Boolean> r2 = woopayOrderReconFeign.recordSettleLog(orderLogSettle, SecurityConstants.FROM_IN);
        log.info("====》记录结算订单，数据：【{}】，结果：【{}】",JSONUtil.toJsonStr(orderLogSettle), JSONUtil.toJsonStr(r2));
        if (r2.isFail() || !r2.getData()) {
            // 订单记录失败, 结束, 执行下一条
            return;
        }
        // 5. 记录成功后, 调用账户中心分账接口进行分账
        ElecBookBatchQueryReqDto reqDto = new ElecBookBatchQueryReqDto();
        reqDto.setBlngSrcId(organInfo.getOrganId());
        reqDto.setBlngSrcTp(organInfo.getType());
        reqDto.setGalleryId(coreAcqRouteR.getData().getGalleryId());
        R acctResult = accountServiceFeign.queryElecBook(reqDto, SecurityConstants.FROM_IN);
        if(acctResult.isFail()){
            log.info("====》查询商户的账簿信息失败,失败原因：{}",acctResult.getMsg());
            throw new OrderException(acctResult.getMsg());
        }
        ElecBookBatchQueryRespDto elecBookBatchQueryRespDto = ConvertUtils.convertData(acctResult.getData(), ElecBookBatchQueryRespDto.class);
        List<ElecBookBatchQueryRespDto.ElecBook> mElecBookList = elecBookBatchQueryRespDto.getElecBooks();
        log.info("====》查询商户的账簿信息返回结果：{}",acctResult.getData());

        String recvBookNo = null;
        String payBookNo = null;
        for(ElecBookBatchQueryRespDto.ElecBook elecBook : mElecBookList){
            if(StringUtils.equals(AcctBookTypeEnum.PEND_BOOK.getCode(), elecBook.getBookType())){
                payBookNo = elecBook.getBookNo();
            }
            if(StringUtils.equals(AcctBookTypeEnum.RECV_BOOK.getCode(), elecBook.getBookType())){
                recvBookNo = elecBook.getBookNo();
            }
        }
        // 组装分账参数
        AmtSplitAcctReqDto amtSplitAcctReqDto = new AmtSplitAcctReqDto();
        List<AmtSplitAcctReqDto.SplitInfo> splitInfos = new ArrayList<>();
        AmtSplitAcctReqDto.SplitInfo splitInfo = new AmtSplitAcctReqDto.SplitInfo();
        splitInfo.setSplitId(orderLogSettle.getLogId());
        splitInfo.setTrxScenes(AcctTrxScenesEnum.SPLIT_PAY.getCode());
        splitInfo.setSplitAmount(orderLogSettle.getSettleAmt().toString());
        splitInfo.setDescription("在途转余额");
        splitInfo.setRecvBookNo(recvBookNo);
        splitInfo.setPayBookNo(payBookNo);
        splitInfos.add(splitInfo);
        amtSplitAcctReqDto.setSplitInfos(splitInfos);
        // 调用分账接口，在途转余额
        R<AmtSplitAcctRespDto> r3 = accountServiceFeign.tradeAcctSplit(amtSplitAcctReqDto, SecurityConstants.FROM_IN);
        log.info("====》调用分账，执行资金在途转余额，结果：{}", JSONUtil.toJsonStr(r3));
        if(r3.isFail()){
            // 分账异常，结束，执行下一条
            return;
        }
        List<AmtSplitAcctRespDto.SplitInfo> splitInfoList = r3.getData().getSplitInfos();
        for(AmtSplitAcctRespDto.SplitInfo splitInfo1 : splitInfoList){
            if(splitInfo1.getSplitStatus().equals("S")){
                // 分账成功
                orderLogSettle.setSettleStatus("2");
            } else {
                // 分账失败
                orderLogSettle.setSettleStatus("1");
            }
            orderLogSettle.setStatusMsg(splitInfo1.getDescription());
        }
        // 6. 分账成功, 更新订单状态为完成, 分账失败记录为未结算, 流程结束
        R<Boolean> r4 = woopayOrderReconFeign.updateSettleLog(orderLogSettle, SecurityConstants.FROM_IN);
        if(r4.isFail()){
            log.error("====》商户:[{}],账单日期[{}],更新结算状态失败！", organInfo.getOrganId(), billDate);
        }
        log.info("====》结束执行资金划转任务，商户:[{}],账单日期[{}]", organInfo.getOrganId(), billDate);
    }

    private String read(String param, String organId) {
        if (StringUtils.isEmpty(param)) {
            return null;
        }
        if (JSONUtil.isJson(param)) {
            return JSONUtil.parseObj(param).get(organId, String.class);
        }
        return null;
    }
}
