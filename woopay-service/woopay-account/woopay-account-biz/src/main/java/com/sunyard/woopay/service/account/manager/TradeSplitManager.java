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
import com.sunyard.woopay.service.account.dto.req.AmtSplitAcctReqDto;
import com.sunyard.woopay.service.account.dto.resp.AmtSplitAcctRespDto;
import com.sunyard.woopay.service.account.service.AcctInfoElecBookService;
import com.sunyard.woopay.service.account.service.AcctSplitService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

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
    private AcctInfoElecBookService acctInfoElecBookService;

    /**
     * 资金分账
     * @param amtSplitAcctReqDto
     * @return
     */
    public R<AmtSplitAcctRespDto> splitAcctHandler(AmtSplitAcctReqDto amtSplitAcctReqDto){
        try {
            log.info("收到资金分账请求:{}", JSONUtil.toJsonStr(amtSplitAcctReqDto));
            // 参数校验
            amtSplitAcctReqDto.validateParam();

            List<AcctInfoMain> inMainList = new ArrayList<>();// 进账电子账户
            List<AcctInfoMain> outMainList = new ArrayList<>();// 出账电子账户
            List<AcctInfoElecBook> inBookList = new ArrayList<>();// 进账电子账簿
            List<AcctInfoElecBook> outBookList = new ArrayList<>();// 出账电子账簿
            List<AcctLogTrade> acctLogTradeList = new ArrayList<>();// 记账流水数据

            for(AmtSplitAcctReqDto.SplitInfo splitInfo : amtSplitAcctReqDto.getSplitInfos()){
                switch (AcctTrxScenesEnum.get(splitInfo.getTrxScenes())) {
                    case SPLIT_PAY:
                        log.info("执行支付分账，数据：{}", JSONUtil.toJsonStr(splitInfo));
                        // 1、校验付款人电子账簿
                        R<AcctInfoElecBook> payElecBook = queryAndVerify(splitInfo.getPayBookNo(), splitInfo.getSplitAmount(), true);
                        if(payElecBook.isFail()){
                            log.error("电子账簿（付款）校验失败，原因：{}", payElecBook.getMsg());
                            return R.failed(payElecBook.getMsg());
                        }
                        // 2、处理付款数据
                        payHandler(splitInfo, payElecBook.getData(), outMainList, outBookList, acctLogTradeList);
                        // 3、校验收款人电子账簿
                        R<AcctInfoElecBook> recvElecBook = queryAndVerify(splitInfo.getPayBookNo(), splitInfo.getSplitAmount(), false);
                        if(recvElecBook.isFail()){
                            log.error("电子账簿（收款）校验失败，原因：{}", payElecBook.getMsg());
                            return R.failed(recvElecBook.getMsg());
                        }
                        // 4、处理收款数据
                        recvHandler(splitInfo, recvElecBook.getData(), inMainList, inBookList, acctLogTradeList);
                        break;

                    case SPLIT_REFUND:
                        log.info("执行退款分账，数据：{}", JSONUtil.toJsonStr(splitInfo));
                        // 1、校验付款人电子账簿
                        R<AcctInfoElecBook> elecBookR = queryAndVerify(splitInfo.getPayBookNo(), splitInfo.getSplitAmount(), false);
                        if(elecBookR.isFail()){
                            log.error("电子账簿（付款）校验失败，原因：{}", elecBookR.getMsg());
                            return R.failed(elecBookR.getMsg());
                        }
                        // 2、校验退款分账资金，并冻结退款分账金额
                        R result = verifyAndFrozenSplitAmt(splitInfo, elecBookR.getData());
                        if(result.isFail()){
                            log.error("电子账簿（付款）校验失败，原因：{}", result.getMsg());
                            return R.failed(result.getMsg());
                        }

                        // 2、进行退款资金分账


                        break;

                    default:
                        return R.failed("分账类型错误，不允许分账！！！");
                }
            }

            // 更新处理资金分账结果，登记账务流水
            acctSplitService.spilt(acctLogTradeList, inMainList, outMainList, inBookList, outBookList);

            // 应答回执明细
            List<AmtSplitAcctRespDto.SplitInfo> splitInfos = amtSplitAcctReqDto.getSplitInfos()
                    .stream()
                    .map(obj -> {
                        AmtSplitAcctRespDto.SplitInfo splitInfo = new AmtSplitAcctRespDto.SplitInfo();
                        BeanUtils.copyProperties(obj, splitInfo);
                        return splitInfo;
                    }).collect(Collectors.toList());
            return R.ok(new AmtSplitAcctRespDto("S", "分账成功", splitInfos));

        } catch (Exception e) {
            log.error("资金分账申请，处理异常失败！！！", e);
            return R.failed(e.getMessage());
        }
    }

    /**
     * 冻结退款分账金额
     * @param splitInfo
     * @param refundPreBook
     * @return
     */
    private R verifyAndFrozenSplitAmt(AmtSplitAcctReqDto.SplitInfo splitInfo, AcctInfoElecBook refundPreBook) {

        if(refundPreBook.getUsableAmt().compareTo(new BigDecimal(splitInfo.getSplitAmount())) == 1){
            // 退款备付金账簿，可用余额大于分账金额，直接通过备付金划转冻结

        } else {
            if(refundPreBook.getUsableAmt().compareTo(new BigDecimal(splitInfo.getSplitAmount())) == 1
                    && refundPreBook.getUsableAmt().compareTo(new BigDecimal(splitInfo.getSplitAmount())) == -1){
                // 退款备付金账簿，可用余额大于0，但小于分账金额，先扣除一部分

            }
            // 退款备付金账簿，可用余额只够一部分，则需要从商户余额账簿去完成扣除
            AcctInfoElecBook recvBook = acctInfoElecBookService.queryElecBook(refundPreBook.getAcctNo(), AcctBookTypeEnum.RECV_BOOK.getCode());
            if(null == recvBook){
                return R.failed("未查询到电子账簿，无法进行退款分账！");
            }
            if(recvBook.getUsableAmt().compareTo(new BigDecimal(splitInfo.getSplitAmount())) == 1){
                // 商户余额账簿，可用余额大于分账金额，进行扣除

                return R.ok();

            } else {
                // 商户余额账簿，可用余额

            }

            // 商户余额账簿不能完成扣除，就从
            AcctInfoElecBook pendBook = acctInfoElecBookService.queryElecBook(refundPreBook.getAcctNo(), AcctBookTypeEnum.PEND_BOOK.getCode());
            if(null == pendBook){
                return R.failed("未查询到电子账簿，无法进行退款分账！");
            }


        }



        return null;

    }

    /**
     * 处理付款数据
     * @param splitInfo
     * @param payElecBook
     * @param outMainList
     * @param outBookList
     * @param acctLogTradeList
     */
    private void payHandler(AmtSplitAcctReqDto.SplitInfo splitInfo, AcctInfoElecBook payElecBook,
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
    private void recvHandler(AmtSplitAcctReqDto.SplitInfo splitInfo, AcctInfoElecBook recvElecBook,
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
        recvAcctLogTrade.setType(AcctTradeEnum.SPLIT.getCode());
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
        payAcctLogTrade.setType(AcctTradeEnum.SPLIT.getCode());
        payAcctLogTrade.setRemark(splitInfo.getDescription());
        payAcctLogTrade.setAcctAmtType(AcctAmtTypeEnum.USABLE.getCode());
        payAcctLogTrade.setAcctAmt(new BigDecimal(splitInfo.getSplitAmount()));
        return payAcctLogTrade;
    }


    /**
     * 查询校验电子账簿
     * @param bookNo
     * @param splitAmount
     * @param isVerifyAmt
     * @return
     */
    private R<AcctInfoElecBook> queryAndVerify(String bookNo, String splitAmount, boolean isVerifyAmt){
        AcctInfoElecBook recvElecBook = acctInfoElecBookService.getOne(
                Wrappers.<AcctInfoElecBook>query().lambda()
                        .eq(AcctInfoElecBook::getBookNo, bookNo));
        if(null == recvElecBook){
            return R.failed("未查询到电子账簿！【"+bookNo+"】");
        }
        if(!StringUtils.equals(recvElecBook.getStatus(), AcctBookStatusEnum.NORMAL.getCode())){
            return R.failed("电子账簿状态异常，不允许记账！【"+bookNo+"】");
        }
        if(isVerifyAmt){
            if(new BigDecimal(splitAmount).compareTo(recvElecBook.getUsableAmt()) == 1){
                return R.failed("电子账簿可用余额资金不足，无法进行分账！【"+bookNo+"】");
            }
        }
        return R.ok(recvElecBook);
    }
}
