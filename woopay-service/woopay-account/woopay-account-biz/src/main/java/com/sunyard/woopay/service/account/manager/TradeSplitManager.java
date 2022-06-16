package com.sunyard.woopay.service.account.manager;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.sunyard.woopay.common.core.constant.enums.*;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.AcctInfoElecBook;
import com.sunyard.woopay.data.entity.AcctInfoMain;
import com.sunyard.woopay.data.entity.AcctLogTrade;
import com.sunyard.woopay.data.po.CollectionPo;
import com.sunyard.woopay.service.account.dto.req.AmtSplitAcctReqDto;
import com.sunyard.woopay.service.account.dto.resp.AmtSplitAcctRespDto;
import com.sunyard.woopay.service.account.service.AcctInfoElecBookService;
import com.sunyard.woopay.service.account.service.AcctInfoMainService;
import com.sunyard.woopay.service.account.service.AcctLogTradeService;
import com.sunyard.woopay.service.account.service.AcctSplitService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.klock.annotation.Klock;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * @author daoq.c
 * @description 资金分账
 * @createTime 2021/11/24 10:10
 */
@Slf4j
@Service
public class TradeSplitManager {

    @Autowired
    @Qualifier("snowflakeSequence")
    private Sequence sequence;

    @Autowired
    private AcctSplitService acctSplitService;

    @Autowired
    private AcctInfoMainService acctInfoMainService;

    @Autowired
    private AcctLogTradeService acctLogTradeService;

    @Autowired
    private AcctInfoElecBookService acctInfoElecBookService;

    /**
     * 资金分账
     * @param reqDto
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    public R<AmtSplitAcctRespDto> splitAcctHandler(AmtSplitAcctReqDto reqDto){
        log.info("收到资金分账请求:{}", JSONUtil.toJsonStr(reqDto));
        // 分账处理
        for(AmtSplitAcctReqDto.SplitInfo splitInfo : reqDto.getSplitInfos()){
            log.info("执行分账，数据：{}", JSONUtil.toJsonStr(splitInfo));
            R<AmtSplitAcctRespDto> result = executeSplit(splitInfo);
            if(result.isFail()){
                log.error("执行分账失败，原因：{}", result.getMsg());
                throw new RuntimeException(result.getMsg());
            }
        }
        return R.ok(new AmtSplitAcctRespDto("S", "批量分账执行成功"));
    }

    /**
     * 执行分账任务
     * @param splitInfo
     * @return
     */
    @Klock(keys = {"#splitInfo.payBookNo","#splitInfo.trxScenes"})
    private R<AmtSplitAcctRespDto> executeSplit(AmtSplitAcctReqDto.SplitInfo splitInfo){
        try {
            // 临时数据存放集合
            List<AcctInfoMain> inMainList = new ArrayList<>();// 进账电子账户
            List<AcctInfoMain> outMainList = new ArrayList<>();// 出账电子账户
            List<AcctInfoElecBook> inBookList = new ArrayList<>();// 进账电子账簿
            List<AcctInfoElecBook> outBookList = new ArrayList<>();// 出账电子账簿
            List<AcctLogTrade> acctLogTradeList = new ArrayList<>();// 记账流水数据

            // 查询分账是否已完成
            List<AcctLogTrade> tradeList = acctLogTradeService.list(
                    Wrappers.<AcctLogTrade>query().lambda().eq(AcctLogTrade::getOrderId, splitInfo.getSplitId()));
            if(tradeList.size() > 0){
                return R.ok(new AmtSplitAcctRespDto("S","分账成功"));
            }
            // 校验付款人电子账簿
            R<AcctInfoElecBook> payElecBook = queryAndVerify(splitInfo.getPayBookNo());
            if(payElecBook.isFail()){
                log.error("电子账簿（付款）校验失败，原因：{}", payElecBook.getMsg());
                return R.failed("电子账簿（付款）校验失败，" + payElecBook.getMsg());
            }
            // 校验收款人电子账簿
            R<AcctInfoElecBook> recvElecBook = queryAndVerify(splitInfo.getRecvBookNo());
            if(recvElecBook.isFail()){
                log.error("电子账簿（收款）校验失败，原因：{}", payElecBook.getMsg());
                return R.failed("电子账簿（收款）校验失败，" + recvElecBook.getMsg());
            }
            // 分账：支付分账、退款分账、营销分账、营销退款分账
            if(StringUtils.equals(splitInfo.getTrxScenes(),AcctTrxScenesEnum.SPLIT_PAY.getCode())
                    || StringUtils.equals(splitInfo.getTrxScenes(),AcctTrxScenesEnum.SPLIT_MKT.getCode())
					|| StringUtils.equals(splitInfo.getTrxScenes(),AcctTrxScenesEnum.INNER_SPLIT.getCode())
					||(StringUtils.equals(splitInfo.getTrxScenes(),AcctTrxScenesEnum.SPLIT_MKT_REFUND.getCode())
					&& !AcctBookTypeEnum.REFUND_PRE_BOOK.getCode().equals(payElecBook.getData().getBookType()))){
                //TODO 营销分账 可用余额改冻结余额
                if(StringUtils.equals(splitInfo.getTrxScenes(),AcctTrxScenesEnum.SPLIT_MKT.getCode())){
                    // 校验出账电子账簿可用余额是否满足
                    if(new BigDecimal(splitInfo.getSplitAmount()).compareTo(payElecBook.getData().getFreezeAmt()) == 1){
                        log.error("营销账簿冻结余额资金不足，无法进行分账！【"+splitInfo.getPayBookNo()+"】");
                        return R.failed("营销账簿冻结余额资金不足，无法进行分账！【"+splitInfo.getPayBookNo()+"】");
                    }
                }else {
                    // 校验出账电子账簿可用余额是否满足
                    if(new BigDecimal(splitInfo.getSplitAmount()).compareTo(payElecBook.getData().getUsableAmt()) == 1){
                        log.error("电子账簿可用余额资金不足，无法进行分账！【"+splitInfo.getPayBookNo()+"】");
                        return R.failed("电子账簿可用余额资金不足，无法进行分账！【"+splitInfo.getPayBookNo()+"】");
                    }
                }
                // 处理付款数据
                splitPayAmtOut(splitInfo, payElecBook.getData(), outMainList, outBookList, acctLogTradeList);
                // 处理收款数据
                splitPayAmtIn(splitInfo, recvElecBook.getData(), inMainList, inBookList, acctLogTradeList);

            } else if(StringUtils.equals(splitInfo.getTrxScenes(), AcctTrxScenesEnum.SPLIT_REFUND.getCode())
					||(StringUtils.equals(splitInfo.getTrxScenes(),AcctTrxScenesEnum.SPLIT_MKT_REFUND.getCode())
					&& AcctBookTypeEnum.REFUND_PRE_BOOK.getCode().equals(payElecBook.getData().getBookType()))){

                // 退款分账
                R result = verifyRefundAmtEnough(splitInfo.getSplitAmount(), payElecBook.getData());
                if(result.isFail()){
                    return R.failed(result.getMsg());
                }
                R splitOutResult = splitRefundAmtOut(splitInfo, payElecBook.getData(),acctLogTradeList,outBookList,outMainList);
                if(splitOutResult.isFail()){
                    log.error("退款分账，付款记账数据处理失败，原因：{}", splitOutResult.getMsg());
                    return R.failed("退款分账，付款记账数据处理失败，原因：" + splitOutResult.getMsg());
                }
                R splitInResult = splitRefundAmtIn(splitInfo, recvElecBook.getData(),acctLogTradeList,inBookList,inMainList);
                if(splitInResult.isFail()){
                    log.error("退款分账，收款记账数据处理失败，原因：{}", splitInResult.getMsg());
                    return R.failed("退款分账，收款记账数据处理失败，原因：" + splitInResult.getMsg());
                }
            } else {
                log.error("暂不支持该记账场景进行记账交易");
                return R.failed("暂不支持该记账场景进行记账交易");
            }
            // 更新处理资金分账结果，登记账务流水
            acctSplitService.spilt(acctLogTradeList, inMainList, outMainList, inBookList, outBookList);
            return R.ok(new AmtSplitAcctRespDto("S","分账成功"));

        } catch (Exception e) {
            log.error("资金分账申请，处理异常失败！！！", e);
            return R.failed("资金分账申请，处理异常失败！！！");
        }
    }

    /**
     * 校验电子账户、电子账簿，退款资金是否充足
     * @param SplitAmount
     * @param elecBook
     * @return
     */
    private R verifyRefundAmtEnough(String SplitAmount, AcctInfoElecBook elecBook) {
        AcctInfoMain acctInfoMain = acctInfoMainService.getById(elecBook.getAcctNo());
        if(acctInfoMain==null || acctInfoMain.getUsableAmt().compareTo(new BigDecimal(SplitAmount)) == -1){
            return R.failed("电子账户可用余额资金不足，无法进行分账！【"+elecBook.getAcctNo()+"】");
        }
		// 校验电子账簿资金，是否满足退款分账：退款备付金+可用余额+在途余额
		CollectionPo collectionPo = acctInfoElecBookService.countRefundAmt(elecBook.getAcctNo());
		if(collectionPo.getSumAmt().compareTo(new BigDecimal(SplitAmount)) == -1){
			return R.failed("电子账簿可用余额资金不足，无法进行分账！【"+elecBook.getBookNo()+"】");
		}
        return R.ok();
    }

    /**
     * 处理退款分账-付款方
     * @param splitInfo
     * @param pendBook
     * @param acctLogTrades
     * @param outBookList
     * @param outMainList
     * @return
     */
    private R splitRefundAmtOut(AmtSplitAcctReqDto.SplitInfo splitInfo, AcctInfoElecBook pendBook, List<AcctLogTrade> acctLogTrades, List<AcctInfoElecBook> outBookList, List<AcctInfoMain> outMainList) {
        try {
            // 分账资金
            BigDecimal splitAmt = new BigDecimal(splitInfo.getSplitAmount());
            // 在途账簿，可用余额大于分账金额，通过备付金划转冻结
            if(pendBook.getUsableAmt().compareTo(splitAmt) == 1) {
                log.info("在途账簿，满足，扣除：{} 元", splitAmt);
                // 记账流水
                AcctLogTrade acctLogTrade2 = packAcctLogTrade(splitInfo,pendBook,AcctDrctnEnum.OUT.getCode(),splitAmt);
                acctLogTrades.add(acctLogTrade2);
                // 电子账簿
				pendBook.setUsableAmt(splitAmt);
                outBookList.add(pendBook);
                // 电子账户
                AcctInfoMain outAcctInfoMain = new AcctInfoMain();
                outAcctInfoMain.setAcctNo(pendBook.getAcctNo());
                outAcctInfoMain.setUsableAmt(splitAmt);
                outMainList.add(outAcctInfoMain);
                splitAmt = BigDecimal.ZERO;

            } else if(pendBook.getUsableAmt().compareTo(BigDecimal.ZERO) == 1) {
                log.info("在途账簿，只满足部分，扣除：{} 元", pendBook.getUsableAmt());
                splitAmt = splitAmt.subtract(pendBook.getUsableAmt());
                log.info("在途账簿扣除后，剩余分账金额：{} 元", splitAmt);
                // 记账流水
                AcctLogTrade acctLogTrade2 = packAcctLogTrade(splitInfo,pendBook,AcctDrctnEnum.OUT.getCode(),pendBook.getUsableAmt());
                acctLogTrades.add(acctLogTrade2);
                // 电子账簿
				pendBook.setUsableAmt(pendBook.getUsableAmt());
                outBookList.add(pendBook);
                // 电子账户
                AcctInfoMain outAcctInfoMain = new AcctInfoMain();
                outAcctInfoMain.setAcctNo(pendBook.getAcctNo());
                outAcctInfoMain.setUsableAmt(pendBook.getUsableAmt());
                outMainList.add(outAcctInfoMain);
            }
            if(splitAmt.compareTo(BigDecimal.ZERO) == 1){
                // 商户余额账簿中的可用余额来进行扣除，退款备付金账簿可用余额不足
                AcctInfoElecBook recvBook = acctInfoElecBookService.queryElecBook(pendBook.getAcctNo(), AcctBookTypeEnum.RECV_BOOK.getCode());
                if(null == recvBook){
                    return R.failed("未查询到商户余额电子账簿，无法进行退款分账！【"+recvBook.getAcctNo()+"】");
                }
				if(recvBook.getUsableAmt().compareTo(splitAmt) == -1){
					return R.failed("商户余额电子账簿资金不足，无法进行退款分账！【"+recvBook.getBookNo()+"】");
				}
				log.info("余额账簿，满足剩余分账金额，继续扣除：{} 元", splitAmt);
				// 记账流水
				AcctLogTrade acctLogTrade3 = packAcctLogTrade(splitInfo,recvBook,AcctDrctnEnum.OUT.getCode(),splitAmt);
				acctLogTrades.add(acctLogTrade3);
				// 电子账簿
				recvBook.setUsableAmt(splitAmt);
				outBookList.add(recvBook);
				// 电子账户
				AcctInfoMain outAcctInfoMain = new AcctInfoMain();
				outAcctInfoMain.setAcctNo(recvBook.getAcctNo());
				outAcctInfoMain.setUsableAmt(splitAmt);
				outMainList.add(outAcctInfoMain);

           /*     // 商户余额账簿中的可用余额，大于退款分账金额，继续进行扣除
                if(recvBook.getUsableAmt().compareTo(splitAmt) == 1){
                    log.info("可用余额账簿，满足剩余分账金额，继续扣除：{} 元", splitAmt);
                    // 记账流水
                    AcctLogTrade acctLogTrade3 = packAcctLogTrade(splitInfo,recvBook,AcctDrctnEnum.OUT.getCode(),splitAmt);
                    acctLogTrades.add(acctLogTrade3);
                    // 电子账簿
                    recvBook.setUsableAmt(splitAmt);
                    outBookList.add(recvBook);
                    // 电子账户
                    AcctInfoMain outAcctInfoMain = new AcctInfoMain();
                    outAcctInfoMain.setAcctNo(recvBook.getAcctNo());
                    outAcctInfoMain.setUsableAmt(splitAmt);
                    outMainList.add(outAcctInfoMain);
                    splitAmt = BigDecimal.ZERO;
                } else if(recvBook.getUsableAmt().compareTo(BigDecimal.ZERO) == 1){
                    log.info("可用余额账簿，部分满足剩余分账金额，继续扣除：{} 元", splitAmt);
                    splitAmt = splitAmt.subtract(recvBook.getUsableAmt());
                    // 记账流水
                    AcctLogTrade acctLogTrade3 = packAcctLogTrade(splitInfo,recvBook,AcctDrctnEnum.OUT.getCode(),recvBook.getUsableAmt());
                    acctLogTrades.add(acctLogTrade3);
                    // 电子账簿
                    recvBook.setUsableAmt(recvBook.getUsableAmt());
                    outBookList.add(recvBook);
                    // 电子账户
                    AcctInfoMain outAcctInfoMain = new AcctInfoMain();
                    outAcctInfoMain.setAcctNo(recvBook.getAcctNo());
                    outAcctInfoMain.setUsableAmt(recvBook.getUsableAmt());
                    outMainList.add(outAcctInfoMain);
                }*/
          /*      if(splitAmt.compareTo(BigDecimal.ZERO) == 1){
                    // 商户在途账簿中的可用余额来进行扣除，商户余额账簿可用余额不足
                    AcctInfoElecBook pendBook = acctInfoElecBookService.queryElecBook(refundPreBook.getAcctNo(), AcctBookTypeEnum.PEND_BOOK.getCode());
                    if(null == pendBook){
                        return R.failed("未查询到商户在途电子账簿，无法进行退款分账！【"+pendBook.getAcctNo()+"】");
                    }
                    if(pendBook.getUsableAmt().compareTo(splitAmt) == -1){
                        return R.failed("商户在途电子账簿资金不足，无法进行退款分账！【"+pendBook.getBookNo()+"】");
                    }
                    log.info("在途余额账簿，满足剩余分账金额，继续扣除：{} 元", splitAmt);
                    // 记账流水
                    AcctLogTrade acctLogTrade3 = packAcctLogTrade(splitInfo,pendBook,AcctDrctnEnum.OUT.getCode(),splitAmt);
                    acctLogTrades.add(acctLogTrade3);
                    // 电子账簿
                    pendBook.setUsableAmt(splitAmt);
                    outBookList.add(pendBook);
                    // 电子账户
                    AcctInfoMain outAcctInfoMain = new AcctInfoMain();
                    outAcctInfoMain.setAcctNo(pendBook.getAcctNo());
                    outAcctInfoMain.setUsableAmt(splitAmt);
                    outMainList.add(outAcctInfoMain);
                }*/
            }
            return R.ok();
        } catch (Exception e) {
            log.error("退款分账申请，处理异常失败！！！", e);
            return R.failed(e.getMessage());
        }
    }

    /**
     * 处理退款分账-收款方
     * @param splitInfo
     * @param acctInfoElecBook
     * @param acctLogTrades
     * @param inBookList
     * @param inMainList
     * @return
     */
    private R splitRefundAmtIn(AmtSplitAcctReqDto.SplitInfo splitInfo, AcctInfoElecBook acctInfoElecBook, List<AcctLogTrade> acctLogTrades, List<AcctInfoElecBook> inBookList, List<AcctInfoMain> inMainList) {
        try {
            // 收款电子账簿
            AcctInfoElecBook recvBook = new AcctInfoElecBook();
            // 退款分为退营销、退支付
            if(acctInfoElecBook.getBookType().equals(AcctBookTypeEnum.MKT_BOOK.getCode())){
                recvBook = acctInfoElecBook;
            } else {
                AcctInfoMain acctInfoMain = acctInfoMainService.getById(acctInfoElecBook.getAcctNo());
                if(null == acctInfoMain){
                    return R.failed("未查询到电子账户记录！【"+recvBook.getAcctNo()+"】");
                }
                if(StringUtils.equals(acctInfoMain.getBlngSrcTp(), BlngSrcTpEnum.MERCHANT.getCode())){
                    // 查询商户冻结电子账簿
                    recvBook = acctInfoElecBookService.queryElecBook(acctInfoElecBook.getAcctNo(), AcctBookTypeEnum.FREE_BOOK.getCode());
                    if(null == recvBook){
                        return R.failed("未查询到商户冻结电子账簿，无法进行退款分账！【"+recvBook.getAcctNo()+"】");
                    }
                } else {
                    // 查询资方资金电子账簿
                    recvBook = acctInfoElecBookService.queryElecBook(acctInfoElecBook.getAcctNo(), AcctBookTypeEnum.FUNDER_BOOK.getCode());
                    if(null == recvBook){
                        return R.failed("未查询到资方资金电子账簿，无法进行退款分账！【"+recvBook.getAcctNo()+"】");
                    }
                }
            }
            //如果是营销账簿的话，仍用原有逻辑。划转字段用可用字段改成冻结字段
            recvBook.setUsableAmt(new BigDecimal(splitInfo.getSplitAmount()));
            inBookList.add(recvBook);
            AcctLogTrade acctLogTrade3 = packAcctLogTrade(splitInfo,recvBook,AcctDrctnEnum.IN.getCode(),recvBook.getUsableAmt());
            acctLogTrades.add(acctLogTrade3);
            AcctInfoMain inAcctInfoMain = new AcctInfoMain();
            inAcctInfoMain.setAcctNo(recvBook.getAcctNo());
            inAcctInfoMain.setUsableAmt(new BigDecimal(splitInfo.getSplitAmount()));
            inMainList.add(inAcctInfoMain);
            return R.ok();

        } catch (Exception e) {
            log.error("退款分账申请，处理异常失败！！！", e);
            return R.failed(e.getMessage());
        }
    }

    /**
     * 构建记账流水
     * @param splitInfo
     * @param elecBook
     * @param acctDrctn
     * @param acctAmount
     * @return
     */
    private AcctLogTrade packAcctLogTrade(AmtSplitAcctReqDto.SplitInfo splitInfo, AcctInfoElecBook elecBook, String acctDrctn, BigDecimal acctAmount){
        AcctLogTrade acctLogTrade = new AcctLogTrade();
        BeanUtils.copyProperties(elecBook, acctLogTrade);
        acctLogTrade.setAcctId(sequence.nextNo());
        acctLogTrade.setCurrency("CNY");
        acctLogTrade.setBookNo(elecBook.getBookNo());
        acctLogTrade.setAcctNo(elecBook.getAcctNo());
        acctLogTrade.setAcctDrctn(acctDrctn);
        acctLogTrade.setAcctAmt(acctAmount);
        acctLogTrade.setTrxScenes(splitInfo.getTrxScenes());
        acctLogTrade.setOrderId(splitInfo.getSplitId());
        acctLogTrade.setType(elecBook.getBookType());
        acctLogTrade.setRemark(splitInfo.getDescription());
        acctLogTrade.setAcctAmtType(AcctAmtTypeEnum.USABLE.getCode());
        return acctLogTrade;
    }

    /**
     * 处理付款数据
     * @param splitInfo
     * @param payElecBook
     * @param outMainList
     * @param outBookList
     * @param acctLogTradeList
     */
    private void splitPayAmtOut(AmtSplitAcctReqDto.SplitInfo splitInfo, AcctInfoElecBook payElecBook,
                                List<AcctInfoMain> outMainList, List<AcctInfoElecBook> outBookList, List<AcctLogTrade> acctLogTradeList){
        // 电子账簿出账资金
        payElecBook.setUsableAmt(new BigDecimal(splitInfo.getSplitAmount()));
        outBookList.add(payElecBook);
        // 电子账户出账资金
        AcctInfoMain outAcctInfoMain = new AcctInfoMain();
        outAcctInfoMain.setAcctNo(payElecBook.getAcctNo());
        outAcctInfoMain.setUsableAmt(new BigDecimal(splitInfo.getSplitAmount()));
        outMainList.add(outAcctInfoMain);
        // 付款记账流水
        AcctLogTrade payAcctLogTrade = buildOutAcctLogTrade(splitInfo, payElecBook);
        acctLogTradeList.add(payAcctLogTrade);
    }

    /**
     * 处理收款数据
     * @param splitInfo
     * @param recvElecBook
     * @param inMainList
     * @param inBookList
     * @param acctLogTradeList
     */
    private void splitPayAmtIn(AmtSplitAcctReqDto.SplitInfo splitInfo, AcctInfoElecBook recvElecBook,
                               List<AcctInfoMain> inMainList, List<AcctInfoElecBook> inBookList, List<AcctLogTrade> acctLogTradeList){
        // 电子账簿入账资金
        recvElecBook.setUsableAmt(new BigDecimal(splitInfo.getSplitAmount()));
        inBookList.add(recvElecBook);
        // 电子账户入账资金
        AcctInfoMain inAcctInfoMain = new AcctInfoMain();
        inAcctInfoMain.setAcctNo(recvElecBook.getAcctNo());
        inAcctInfoMain.setUsableAmt(new BigDecimal(splitInfo.getSplitAmount()));
        inMainList.add(inAcctInfoMain);
        // 收款记账流水
        AcctLogTrade recvAcctLogTrade = buildInAcctLogTrade(splitInfo, recvElecBook);
        acctLogTradeList.add(recvAcctLogTrade);
    }

    /**
     * 组装记账流水（入账）
     * @param splitInfo
     * @param recvElecBook
     * @return
     */
    private AcctLogTrade buildInAcctLogTrade(AmtSplitAcctReqDto.SplitInfo splitInfo, AcctInfoElecBook recvElecBook) {
        AcctLogTrade recvAcctLogTrade = new AcctLogTrade();
        recvAcctLogTrade.setAcctId(sequence.nextNo());
        recvAcctLogTrade.setCurrency("CNY");
        recvAcctLogTrade.setAcctDrctn(AcctDrctnEnum.IN.getCode());
        recvAcctLogTrade.setBookNo(recvElecBook.getBookNo());
        recvAcctLogTrade.setAcctNo(recvElecBook.getAcctNo());
        recvAcctLogTrade.setTrxScenes(splitInfo.getTrxScenes());
        recvAcctLogTrade.setOrderId(splitInfo.getSplitId());
        recvAcctLogTrade.setType(recvElecBook.getBookType());
        recvAcctLogTrade.setRemark(splitInfo.getDescription());
        recvAcctLogTrade.setAcctAmtType(AcctAmtTypeEnum.USABLE.getCode());
        recvAcctLogTrade.setAcctAmt(new BigDecimal(splitInfo.getSplitAmount()));
        return recvAcctLogTrade;
    }

    /**
     * 组装记账流水（出账）
     * @param splitInfo
     * @param payElecBook
     * @return
     */
    private AcctLogTrade buildOutAcctLogTrade(AmtSplitAcctReqDto.SplitInfo splitInfo, AcctInfoElecBook payElecBook) {
        AcctLogTrade payAcctLogTrade = new AcctLogTrade();
        payAcctLogTrade.setAcctId(sequence.nextNo());
        payAcctLogTrade.setCurrency("CNY");
        payAcctLogTrade.setAcctDrctn(AcctDrctnEnum.OUT.getCode());
        payAcctLogTrade.setBookNo(payElecBook.getBookNo());
        payAcctLogTrade.setAcctNo(payElecBook.getAcctNo());
        payAcctLogTrade.setTrxScenes(splitInfo.getTrxScenes());
        payAcctLogTrade.setOrderId(splitInfo.getSplitId());
        payAcctLogTrade.setType(payElecBook.getBookType());
        payAcctLogTrade.setRemark(splitInfo.getDescription());
        payAcctLogTrade.setAcctAmtType(AcctAmtTypeEnum.USABLE.getCode());
        payAcctLogTrade.setAcctAmt(new BigDecimal(splitInfo.getSplitAmount()));
        return payAcctLogTrade;
    }

    /**
     * 查询校验电子账簿
     * @param bookNo
     * @return
     */
    private R<AcctInfoElecBook> queryAndVerify(String bookNo){
        AcctInfoElecBook recvElecBook = acctInfoElecBookService.getOne(
                Wrappers.<AcctInfoElecBook>query().lambda()
                        .eq(AcctInfoElecBook::getBookNo, bookNo));
        if(null == recvElecBook){
            return R.failed("未查询到电子账簿！【"+bookNo+"】");
        }
        return R.ok(recvElecBook);
    }
}
