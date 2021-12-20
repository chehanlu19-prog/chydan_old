package com.sunyard.woopay.service.account.manager;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.sunyard.woopay.common.core.constant.enums.AcctAmtTypeEnum;
import com.sunyard.woopay.common.core.constant.enums.AcctDrctnEnum;
import com.sunyard.woopay.common.core.constant.enums.AcctTradeEnum;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.enums.RespCode;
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
            AmtSplitAcctRespDto amtSplitAcctRespDto = new AmtSplitAcctRespDto();
            // 参数校验
            amtSplitAcctReqDto.validateParam();
            // 存放集合
            List<AcctInfoMain> inMainList = new ArrayList<>();
            List<AcctInfoMain> outMainList = new ArrayList<>();
            List<AcctInfoElecBook> inBookList = new ArrayList<>();
            List<AcctInfoElecBook> outBookList = new ArrayList<>();
            List<AcctLogTrade> acctLogTradeList = new ArrayList<>();

            // 遍历分账指令串
            for(AmtSplitAcctReqDto.SplitInfo splitInfo : amtSplitAcctReqDto.getSplitInfos()){
                // 1、校验付款人电子账簿
                AcctInfoElecBook payElecBook = acctInfoElecBookService.getOne(
                        Wrappers.<AcctInfoElecBook>query().lambda()
                                .eq(AcctInfoElecBook::getBookNo, splitInfo.getPayBookNo()));
                if(null == payElecBook){
                    return R.failed("未查询到电子账簿【"+splitInfo.getPayBookNo()+"】！！！");
                }
                if(new BigDecimal(splitInfo.getSplitAmount()).compareTo(payElecBook.getUsableAmt()) == 1){
                    return R.failed("电子账簿【"+splitInfo.getPayBookNo()+"】可用余额资金不足，无法进行分账！");
                }
                // 2、处理付款数据
                payHandler(splitInfo, payElecBook, outMainList, outBookList, acctLogTradeList);

                // 3、校验收款人电子账簿
                AcctInfoElecBook recvElecBook = acctInfoElecBookService.getOne(
                        Wrappers.<AcctInfoElecBook>query().lambda()
                                .eq(AcctInfoElecBook::getBookNo, splitInfo.getRecvBookNo()));
                if(null == recvElecBook){
                    return R.failed("未查询到电子账簿【"+splitInfo.getRecvBookNo()+"】！！！");
                }
                // 4、处理收款数据
                recvHandler(splitInfo, recvElecBook, inMainList, inBookList, acctLogTradeList);
            }

            // 更新处理资金分账结果，登记账务流水
            acctSplitService.spilt(acctLogTradeList, inMainList, outMainList, inBookList, outBookList);

            // 解析应答明细数据
            List<AmtSplitAcctRespDto.SplitInfo> splitInfos = amtSplitAcctReqDto.getSplitInfos()
                    .stream()
                    .map(obj -> {
                        AmtSplitAcctRespDto.SplitInfo splitInfo = new AmtSplitAcctRespDto.SplitInfo();
                        BeanUtils.copyProperties(obj, splitInfo);
                        return splitInfo;
                    }).collect(Collectors.toList());

            amtSplitAcctRespDto.setResult("S");
            amtSplitAcctRespDto.setSplitInfos(splitInfos);
            return R.ok(amtSplitAcctRespDto);

        } catch (Exception e) {
            log.error("资金分账申请，处理异常失败！！！", e);
            return R.failed(e.getMessage());
        }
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
        recvAcctLogTrade.setAcctAmt(new BigDecimal(splitInfo.getSplitAmount()));
        recvAcctLogTrade.setAcctDrctn(AcctDrctnEnum.IN.getCode());
        recvAcctLogTrade.setAcctAmtType(AcctAmtTypeEnum.USABLE.getCode());
        recvAcctLogTrade.setBookNo(recvElecBook.getBookNo());
        recvAcctLogTrade.setAcctNo(recvElecBook.getAcctNo());
        recvAcctLogTrade.setTrxScenes(splitInfo.getTrxScenes());
        recvAcctLogTrade.setOrderId(splitInfo.getSplitId());
        recvAcctLogTrade.setType(AcctTradeEnum.SPLIT.getCode());
        recvAcctLogTrade.setRemark(splitInfo.getDescription());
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
        payAcctLogTrade.setAcctAmt(new BigDecimal(splitInfo.getSplitAmount()));
        payAcctLogTrade.setAcctDrctn(AcctDrctnEnum.OUT.getCode());
        payAcctLogTrade.setAcctAmtType(AcctAmtTypeEnum.USABLE.getCode());
        payAcctLogTrade.setBookNo(payElecBook.getBookNo());
        payAcctLogTrade.setAcctNo(payElecBook.getAcctNo());
        payAcctLogTrade.setTrxScenes(splitInfo.getTrxScenes());
        payAcctLogTrade.setOrderId(splitInfo.getSplitId());
        payAcctLogTrade.setType(AcctTradeEnum.SPLIT.getCode());
        payAcctLogTrade.setRemark(splitInfo.getDescription());
        return payAcctLogTrade;
    }

}
