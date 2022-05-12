package com.sunyard.woopay.service.recon.schedule;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.AcctBookTypeEnum;
import com.sunyard.woopay.common.core.constant.errorCodeEnums.ReconBizDealError;
import com.sunyard.woopay.common.core.exception.BusinessProcessFailException;
import com.sunyard.woopay.common.core.util.*;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.builder.OrderLogSettleBuilder;
import com.sunyard.woopay.data.entity.CoreAcqGalleryInfo;
import com.sunyard.woopay.data.entity.CoreOrganInfo;
import com.sunyard.woopay.data.entity.OrderLogSettle;
import com.sunyard.woopay.data.po.CollectionPo;
import com.sunyard.woopay.service.account.api.feign.AccountServiceFeign;
import com.sunyard.woopay.service.account.dto.req.ElecBookBatchQueryReqDto;
import com.sunyard.woopay.service.account.dto.req.SettleBalanceReqDto;
import com.sunyard.woopay.service.account.dto.resp.ElecBookBatchQueryRespDto;
import com.sunyard.woopay.service.account.dto.resp.SettleBalanceRespDto;
import com.sunyard.woopay.service.core.api.feign.CoreFeign;
import com.sunyard.woopay.service.core.dto.req.OrganInfoQueryDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderReconFeign;
import com.sunyard.woopay.service.recon.dto.MessageNotifyDto;
import com.sunyard.woopay.service.recon.manager.SendMessageNotify;
import com.sunyard.woopay.service.recon.service.ReStatisticsCollectMchService;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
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
    @Qualifier("snowflakeSequence")
    private Sequence sequence;

    @Value("${recon.pageUrl}")
    private String pageUrl;

    @Autowired
    private SendMessageNotify sendMessageNotify;

    @Autowired
    private CoreFeign coreFeign;

    @Autowired
    private WoopayOrderReconFeign woopayOrderReconFeign;

    @Autowired
    private AccountServiceFeign accountServiceFeign;

    @Autowired
    private ReStatisticsCollectMchService reStatisticsCollectMchService;

    /**
     * 将T-1日在途资金完成对账后结算至可用金额
     *
     * @param
     */
    @XxlJob("TravelToBalanceHandler")
    public boolean travelToBalanceHandler() {

        String billDate = null;
        try {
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
            billDate = read(param, "billDate");
            if (StringUtils.isEmpty(billDate)) {
                billDate = DateUtils.addDate(DateUtils.getDate(), -1, DateUtils.FORMAT_YYYYMMDD);
            } else if (!DateUtils.isValidDate(billDate, "yyyyMMdd")) {
                return XxlJobHelper.handleFail("传入的billDate参数格式异常"); // v2.3.0 设置任务结果
            }

            List<CoreOrganInfo> organList = r.getData();
            log.info("====》商户资金在途转余额任务，size:{}", organList.size());
            for (CoreOrganInfo organInfo : organList) {
                try {
                    log.info("====》商户资金在途转余额任务，商户：[{}]，账单日期：[{}]", organInfo.getOrganId(), billDate);
                    travelToBalance(organInfo, billDate);
                } catch (Exception e) {
                    log.error("商户资金在途转余额任务，执行异常失败！！！", e);
                    throw new BusinessProcessFailException("",e.getMessage());
                }
            }
            // 设置任务结果
            return XxlJobHelper.handleSuccess();

        } catch (Exception e) {
            log.error("通道对账总流程异常失败！！！", e);
            //发送异常至消息中心
            MessageNotifyDto messageNotifyDto = new MessageNotifyDto();
            messageNotifyDto.setEventId("EventId_00019");
            messageNotifyDto.setEventType("2");
            messageNotifyDto.setBillDate(billDate);
            messageNotifyDto.setReconDate(billDate);
            sendMessageNotify.sendMonthExceToMessage(messageNotifyDto);
            return XxlJobHelper.handleFail();
        }
    }

    /**
     * 资金划转，在途->可用
     * @param organInfo
     * @param billDate
     */
    private void travelToBalance(CoreOrganInfo organInfo, String billDate) throws Exception{

        // 判断机构+日期是否已经做过结算
        R<OrderLogSettle> result = woopayOrderReconFeign.findOne(organInfo.getOrganId(), billDate, SecurityConstants.FROM_IN);
        log.info("====》判断机构+日期是否已经做过结算，结算单数据：【{}】", JSONUtil.toJsonStr(result));
        if(!result.isSuccess()){
            log.error("====》查询商户结算流水,失败原因：{}",result.getMsg());
            throw new BusinessProcessFailException(ReconBizDealError.TR_ORDER_SETTLE_QUERY_FAILD);
        }
        OrderLogSettle orderLogSettle = result.getData();
        // 该日未结算或结算失败的商户需再次进行结算
        if (orderLogSettle == null
                || StringUtils.isEmpty(orderLogSettle.getSettleStatus())
                || StringUtils.equals(orderLogSettle.getSettleStatus(), "0")
                || StringUtils.equals(orderLogSettle.getSettleStatus(), "3")) {
            executeSettle(organInfo, billDate, orderLogSettle);
        } else if (StringUtils.equals(orderLogSettle.getSettleStatus(), "1")) {
            log.info("====》商户:[{}],账单日期[{}],资金正在结算中, 不可重复发起", organInfo.getOrganId(), billDate);
        } else {
            log.info("====》商户:[{}],账单日期[{}],资金已经结算完成, 不可重复发起", organInfo.getOrganId(), billDate);
        }
    }

    private void executeSettle(CoreOrganInfo organInfo, String billDate, OrderLogSettle orderLogSettle) throws Exception{
        log.info("====》开始执行资金划转任务，商户:[{}],账单日期[{}]", organInfo.getOrganId(), billDate);
        // 1. 计算当日入金额， 根据机构号、账单日期, 统计当日该机构所有支付订单信息
        CollectionPo collectionPo = reStatisticsCollectMchService.collectSettle(organInfo.getOrganId(), billDate);
        log.info("====》计算当日商户实收金额，数据：[{}]", JSONUtil.toJsonStr(collectionPo));
        if(collectionPo.getSumAmt().compareTo(BigDecimal.ZERO) < 1){
            log.info("====》商户【{}】当日无可结算资金", organInfo.getOrganId());
            return;
        }
        //调核心接口，查询通道编号
        R<List<CoreAcqGalleryInfo>> result = coreFeign.queryGalleryInfos(SecurityConstants.FROM_IN);
        if(!result.isSuccess()){
            log.info("====》查询收单通道失败,失败原因：{}",result.getMsg());
            throw new BusinessProcessFailException(ReconBizDealError.TR_ACQ_GALLERY_QUERY_FAILD);
        }
        List<CoreAcqGalleryInfo> list = result.getData();
        for(CoreAcqGalleryInfo coreAcqGalleryInfo : list){
            try {
                // 2. 计算当日在途退款出账金额
                R<CollectionPo> r1 = accountServiceFeign.countOutPendAmt(organInfo.getOrganId(), organInfo.getType(), coreAcqGalleryInfo.getGalleryId(), billDate, SecurityConstants.FROM_IN);
                log.info("====》计算当日在途退款出账金额：[{}]", JSONUtil.toJsonStr(r1));
                if (r1.isFail() || r1.getData()==null) {
                    // 当前这笔统计失败, 直接返回结束,继续执行下一条
                    log.error("====》商户[{}]，计算当日在途退款出账金额失败", organInfo.getOrganId());
                    throw new BusinessProcessFailException(ReconBizDealError.TR_CALC_PEND_REFUND_AMT_FAILD);
                }
                // 3. 计算当日应结算金额
                BigDecimal outAmt = r1.getData().getSumAmt() == null ? BigDecimal.ZERO : r1.getData().getSumAmt();
                BigDecimal settleAmt = collectionPo.getSumAmt().subtract(outAmt);
                if (settleAmt.compareTo(BigDecimal.ZERO) < 1) {
                    // 当日无结算金额
                    log.error("====》商户[{}]，当日无结算金额", organInfo.getOrganId());
                    return;
                }
                // 4. 记录结算订单
                if(orderLogSettle == null){
                    orderLogSettle = OrderLogSettleBuilder.instance().logId(sequence.nextNo())
                            .billDate(billDate)
                            .organId(organInfo.getOrganId())
                            .shouldSettleAmt(settleAmt)
                            .actualSettleAmt(BigDecimal.ZERO).build();
                    R<Boolean> r2 = woopayOrderReconFeign.recordSettleLog(orderLogSettle, SecurityConstants.FROM_IN);
                    log.info("====》记录结算订单，数据：【{}】，结果：【{}】",JSONUtil.toJsonStr(orderLogSettle), JSONUtil.toJsonStr(r2));
                    if (r2.isFail() || !r2.getData()) {
                        // 订单记录失败, 结束, 执行下一条
                        log.error("====》商户[{}]，结算订单生成失败", organInfo.getOrganId());
                        throw new BusinessProcessFailException(ReconBizDealError.TR_ORDER_SETTLE_GENERATE_FAILD);
                    }
                }

                // 5. 记录成功后, 调用账户中心分账接口进行分账
                ElecBookBatchQueryReqDto reqDto = new ElecBookBatchQueryReqDto();
                reqDto.setBlngSrcId(organInfo.getOrganId());
                reqDto.setBlngSrcTp(organInfo.getType());
                reqDto.setGalleryId(coreAcqGalleryInfo.getGalleryId());
                R acctResult = accountServiceFeign.queryElecBook(reqDto, SecurityConstants.FROM_IN);
                if(acctResult.isFail()){
                    log.error("====》查询商户的账簿信息失败,失败原因：{}",acctResult.getMsg());
                    throw new BusinessProcessFailException(ReconBizDealError.TR_BALANCE_ACCOUNT_QUERY_FAILD);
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
                // 调用资金结算，在途转余额
                SettleBalanceReqDto settleBalanceReqDto = new SettleBalanceReqDto();
                settleBalanceReqDto.setSettleId(orderLogSettle.getLogId());
                settleBalanceReqDto.setPayBookNo(payBookNo);
                settleBalanceReqDto.setRecvBookNo(recvBookNo);
                settleBalanceReqDto.setDescription("资金结算，在途转余额");
                settleBalanceReqDto.setShouldSettleAmount(orderLogSettle.getShouldSettleAmt().toString());
                log.info("====》调用资金结算，执行在途转余额，请求：{}", JSONUtil.toJsonStr(settleBalanceReqDto));
                R<SettleBalanceRespDto> r3 = accountServiceFeign.tradeAcctSettle(settleBalanceReqDto, SecurityConstants.FROM_IN);
                log.info("====》调用资金结算，执行在途转余额，应答：{}", JSONUtil.toJsonStr(r3));
                if(r3.isFail() || r3.getData().getResult().equals("F")){
                    // 结算失败
                    orderLogSettle.setSettleStatus("3");
                    orderLogSettle.setStatusMsg(r3.getData().getResultMsg());
                } else {
                    // 结算成功
                    orderLogSettle.setSettleStatus("2");
                    orderLogSettle.setStatusMsg("结算成功");
                    orderLogSettle.setActualSettleAmt(new BigDecimal(r3.getData().getActualSettleAmount()));
                }
                // 6. 分账成功, 更新订单状态为完成, 分账失败记录为未结算, 流程结束
                R<Boolean> r4 = woopayOrderReconFeign.updateSettleLog(orderLogSettle, SecurityConstants.FROM_IN);
                if(r4.isFail()){
                    log.error("====》商户:[{}],账单日期[{}],更新结算状态失败！", organInfo.getOrganId(), billDate);
                    throw new BusinessProcessFailException(ReconBizDealError.TR_BALANCE_ACCOUNT_SPLIT_FAILD);
                }

            } catch (Exception e) {
                log.error("====》商户:[{}],账单日期[{}]，资金结算失败！", organInfo.getOrganId(), billDate, e);
                if(orderLogSettle != null){
                    orderLogSettle.setSettleStatus("3");
                    orderLogSettle.setStatusMsg("结算失败");
                    R<Boolean> r4 = woopayOrderReconFeign.updateSettleLog(orderLogSettle, SecurityConstants.FROM_IN);
                    if(r4.isFail()){
                        log.error("====》商户:[{}],账单日期[{}],更新结算状态失败！", organInfo.getOrganId(), billDate);
                    }
                }
                throw new BusinessProcessFailException(ReconBizDealError.TR_BALANCE_PEND_TO_USABLE_FAILD);
            }
        }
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
