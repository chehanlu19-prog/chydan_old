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
                        R<AcctInfoElecBook> payElecBook1 = queryAndVerify(splitInfo.getPayBookNo(), splitInfo.getSplitAmount(), false);
                        if(payElecBook1.isFail()){
                            log.error("电子账簿（付款）校验失败，原因：{}", payElecBook1.getMsg());
                            return R.failed(payElecBook1.getMsg());
                        }
                        // 2、校验退款分账资金，并冻结退款分账金额
                        R result = verifyAndFrozenSplitAmt(splitInfo, payElecBook1.getData());
                        if(result.isFail()){
                            log.error("退款分账冻结资金失败，原因：{}", result.getMsg());
                            return R.failed(result.getMsg());
                        }

                        // 2、处理付款数据
                        payHandler(splitInfo, payElecBook1.getData(), outMainList, outBookList, acctLogTradeList);
                        // 3、校验收款人电子账簿
                        R<AcctInfoElecBook> recvElecBook1 = queryAndVerify(splitInfo.getPayBookNo(), splitInfo.getSplitAmount(), false);
                        if(recvElecBook1.isFail()){
                            log.error("电子账簿（收款）校验失败，原因：{}", recvElecBook1.getMsg());
                            return R.failed(recvElecBook1.getMsg());
                        }
                        // 4、处理收款数据
                        recvHandler(splitInfo, recvElecBook1.getData(), inMainList, inBookList, acctLogTradeList);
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

        List<AcctLogTrade> acctLogTrades = new ArrayList<>();
        List<AcctInfoElecBook> outBookList = new ArrayList<>();
        List<AcctInfoElecBook> inBookList = new ArrayList<>();

        String acctNo = refundPreBook.getAcctNo();
        BigDecimal splitAmt = new BigDecimal(splitInfo.getSplitAmount());

        // 退款备付金账簿，可用余额大于分账金额，通过备付金划转冻结
        if(refundPreBook.getUsableAmt().compareTo(splitAmt) == 1){
            R result = subStractRefundPreAmt(splitInfo,refundPreBook,acctLogTrades,outBookList);
            if(result.isFail()){
                log.error("商户备付金账簿冻结退款分账资金失败，原因：{}", result.getMsg());
                return R.failed(result.getMsg());
            }
        } else {
            // 退款备付金账簿，可用余额大于0并且小于分账金额，先从退款备付金账簿扣除一部分
            if(refundPreBook.getUsableAmt().compareTo(splitAmt) == 1 && refundPreBook.getUsableAmt().compareTo(splitAmt) == -1){
                splitAmt = splitAmt.subtract(refundPreBook.getUsableAmt());
                R result = subStractRefundPreAmt(splitInfo,refundPreBook,acctLogTrades,outBookList);
                if(result.isFail()){
                    log.error("商户备付金账簿冻结退款分账资金失败，原因：{}", result.getMsg());
                    return R.failed(result.getMsg());
                }
            }
            // 商户余额账簿中的可用余额来进行扣除，退款备付金账簿可用余额不足
            R<AcctInfoElecBook> result = subStractUseAmt(splitInfo,splitAmt,acctNo,acctLogTrades,outBookList);
            if(result.isFail()){
                log.error("商户余额账簿冻结退款分账资金失败，原因：{}", result.getMsg());
                return R.failed(result.getMsg());
            }
            // 校验此时是否已经完成扣除
            splitAmt = result.getData().getUsableAmt();
            if(splitAmt.compareTo(BigDecimal.ZERO) == 1){
                // 商户在途账簿中的可用余额来进行扣除，商户余额账簿可用余额不足
                R result1 = subStractPendAmt(splitInfo,splitAmt,acctNo,acctLogTrades,outBookList);
                if(result1.isFail()){
                    log.error("商户在途账簿冻结退款分账资金失败，原因：{}", result1.getMsg());
                    return R.failed(result1.getMsg());
                }
            }
        }
        // 分账处理
//        acctSplitService.spilt(acctLogTrades,null,null,null,outBookList);
        return R.ok("冻结退款分账资金成功");
    }

    /**
     * 退款备付金
     * @param splitInfo
     * @param elecBook
     * @param acctLogTrades
     * @param acctInfoElecBooks
     * @return
     */
    private R subStractRefundPreAmt(AmtSplitAcctReqDto.SplitInfo splitInfo, AcctInfoElecBook elecBook, List<AcctLogTrade> acctLogTrades, List<AcctInfoElecBook> acctInfoElecBooks){
        // 记账流水
        AcctLogTrade acctLogTrade2 = packAcctLogTrade(elecBook,splitInfo,AcctDrctnEnum.OUT.getCode());
        acctLogTrade2.setAcctAmt(elecBook.getUsableAmt());
        acctLogTrades.add(acctLogTrade2);
        // 电子账簿出账
        elecBook.setUsableAmt(new BigDecimal(splitInfo.getSplitAmount()));
        acctInfoElecBooks.add(elecBook);
        return null;
    }

    /**
     * 扣除商户余额账簿中的可用余额
     * @param splitInfo
     * @param splitAmt
     * @param acctNo
     * @param acctLogTrades
     * @param acctInfoElecBooks
     * @return
     */
    private R<AcctInfoElecBook> subStractUseAmt(AmtSplitAcctReqDto.SplitInfo splitInfo, BigDecimal splitAmt, String acctNo, List<AcctLogTrade> acctLogTrades, List<AcctInfoElecBook> acctInfoElecBooks){
        // 查询电子账簿
        AcctInfoElecBook recvBook = acctInfoElecBookService.queryElecBook(acctNo, AcctBookTypeEnum.RECV_BOOK.getCode());
        if(null == recvBook){
            return R.failed("未查询到商户余额电子账簿，无法进行退款分账！【"+acctNo+"】");
        }
        // 商户余额账簿中的可用余额，大于0，继续进行扣除
        if(recvBook.getUsableAmt().compareTo(BigDecimal.ZERO) == 1){
            splitAmt = splitAmt.subtract(recvBook.getUsableAmt());
            // 记账流水
            String acctDrctn = AcctDrctnEnum.OUT.getCode();
            AcctLogTrade acctLogTrade = packAcctLogTrade(recvBook,splitInfo,acctDrctn);
            acctLogTrades.add(acctLogTrade);
            // 电子账簿出账
            recvBook.setUsableAmt(splitAmt);
            acctInfoElecBooks.add(recvBook);
        }
        // TODO
        recvBook.setUsableAmt(splitAmt);
        return R.ok(recvBook);
    }

    /**
     * 商户在途账簿，扣除退款分账资金
     * @param splitInfo
     * @param splitAmt
     * @param acctNo
     * @param acctLogTrades
     * @param acctInfoElecBooks
     * @return
     */
    private R subStractPendAmt(AmtSplitAcctReqDto.SplitInfo splitInfo, BigDecimal splitAmt, String acctNo, List<AcctLogTrade> acctLogTrades, List<AcctInfoElecBook> acctInfoElecBooks){
        // 商户余额账簿中的可用余额，不能够完成扣除，继续使用商户在途账簿进行扣除
        AcctInfoElecBook pendBook = acctInfoElecBookService.queryElecBook(acctNo, AcctBookTypeEnum.PEND_BOOK.getCode());
        if(null == pendBook){
            return R.failed("未查询到电子账簿，无法进行退款分账！");
        }
        if(pendBook.getUsableAmt().compareTo(splitAmt) == 1){
            return R.failed("电子账簿资金不足，无法进行退款分账！");
        }
        splitAmt = splitAmt.subtract(pendBook.getUsableAmt());
        // 记账流水
        AcctLogTrade acctLogTrade = packAcctLogTrade(pendBook,splitInfo,AcctDrctnEnum.OUT.getCode());
        acctLogTrades.add(acctLogTrade);
        // 电子账簿出账
        pendBook.setUsableAmt(splitAmt);
        acctInfoElecBooks.add(pendBook);
        return R.ok();
    }

    private AcctLogTrade packAcctLogTrade(AcctInfoElecBook elecBook, AmtSplitAcctReqDto.SplitInfo splitInfo, String acctDrctn){
        AcctLogTrade acctLogTrade = new AcctLogTrade();
        BeanUtils.copyProperties(elecBook, acctLogTrade);
        acctLogTrade.setAcctId(sequence.nextNo());
        acctLogTrade.setCurrency("CNY");
        acctLogTrade.setAcctDrctn(acctDrctn);
        acctLogTrade.setBookNo(elecBook.getBookNo());
        acctLogTrade.setAcctNo(elecBook.getAcctNo());
        acctLogTrade.setTrxScenes(splitInfo.getTrxScenes());
        acctLogTrade.setOrderId(splitInfo.getSplitId());
        acctLogTrade.setType(AcctTradeEnum.SPLIT.getCode());
        acctLogTrade.setRemark(splitInfo.getDescription());
        acctLogTrade.setAcctAmtType(AcctAmtTypeEnum.USABLE.getCode());
        acctLogTrade.setAcctAmt(new BigDecimal(splitInfo.getSplitAmount()));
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
