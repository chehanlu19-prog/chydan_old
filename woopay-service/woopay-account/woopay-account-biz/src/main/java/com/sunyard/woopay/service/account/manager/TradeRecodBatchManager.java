package com.sunyard.woopay.service.account.manager;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.AcctInfoElecBook;
import com.sunyard.woopay.data.entity.AcctInfoMain;
import com.sunyard.woopay.data.entity.AcctLogTrade;
import com.sunyard.woopay.service.account.dto.req.AmtTradeAcctBatchReqDto;
import com.sunyard.woopay.service.account.dto.req.AmtTradeAcctReqDto;
import com.sunyard.woopay.service.account.dto.resp.AmtTradeAcctBatchRespDto;
import com.sunyard.woopay.service.account.dto.resp.AmtTradeAcctRespDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author daoq.c
 * @description 批量记账交易
 * @createTime 2021/11/24 10:10
 */
@Slf4j
@Service
public class TradeRecodBatchManager {

    @Autowired
    @Qualifier("snowflakeSequence")
    private Sequence sequence;

    @Autowired
    private TradeRecodManager tradeRecodManager;

    /**
     * 批量记账
     * @param reqDto
     * @return
     */
    @Transactional
    public R<AmtTradeAcctBatchRespDto> recordAcctHandler(AmtTradeAcctBatchReqDto reqDto){
        log.info("接收批量记账请求：{}", JSONUtil.toJsonStr(reqDto));
        List<AmtTradeAcctBatchReqDto.TradeInfo> tradeInfoList = reqDto.getTradeInfos();
        for (AmtTradeAcctBatchReqDto.TradeInfo tradeInfo : tradeInfoList) {
            AmtTradeAcctReqDto amtTradeAcctReqDto = new AmtTradeAcctReqDto();
            BeanUtils.copyProperties(tradeInfo, amtTradeAcctReqDto);
            R<AmtTradeAcctRespDto> result = tradeRecodManager.recordAcctHandler(amtTradeAcctReqDto);
            if(result.isFail()){
                log.error("批量记账失败，失败原因：{}", result.getMsg());
                throw new RuntimeException("批量记账失败，失败原因：" + result.getMsg());
            }
        }
        return R.failed(new AmtTradeAcctBatchRespDto("S", "批量记账成功"));
    }

    /**
     * 记账流水
     * @param reqDto
     * @param acctInfoMain
     * @param acctInfoElecBook
     * @param acctDrctn
     * @return
     */
    private AcctLogTrade buildAcctTradeLog(AmtTradeAcctReqDto reqDto, AcctInfoMain acctInfoMain, AcctInfoElecBook acctInfoElecBook, String acctDrctn){
        // 新增保存记账流水
        AcctLogTrade acctLogTrade = new AcctLogTrade();
        BeanUtils.copyProperties(reqDto, acctLogTrade);
        acctLogTrade.setAcctId(sequence.nextNo());
        acctLogTrade.setAcctNo(acctInfoMain.getAcctNo());
        // 交易场景 01-支付 02-退款 03-充值 04-提现
        acctLogTrade.setTrxScenes(reqDto.getTrxScenes());
        // 账簿类型
        acctLogTrade.setType(acctInfoElecBook.getBookType());
        acctLogTrade.setBookNo(acctInfoElecBook.getBookNo());
        acctLogTrade.setCurrency("CNY");
        acctLogTrade.setAcctDate(DateUtils.getDate());
        acctLogTrade.setAcctAmt(new BigDecimal(reqDto.getAcctAmt()));
        acctLogTrade.setAcctDrctn(acctDrctn);
        return acctLogTrade;
    }

}
