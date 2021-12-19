package com.sunyard.woopay.service.account.manager;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.sunyard.woopay.common.core.constant.enums.AcctTradeEnum;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.AcctInfoElecBook;
import com.sunyard.woopay.data.entity.AcctInfoMain;
import com.sunyard.woopay.data.entity.AcctLogTrade;
import com.sunyard.woopay.service.account.dto.req.AmtTradeAcctReqDto;
import com.sunyard.woopay.service.account.dto.resp.AmtTradeAcctRespDto;
import com.sunyard.woopay.service.account.service.AcctInfoElecBookService;
import com.sunyard.woopay.service.account.service.AcctInfoMainService;
import com.sunyard.woopay.service.account.service.AcctLogTradeService;
import com.sunyard.woopay.service.account.service.AcctTradeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * @author daoq.c
 * @description 记账交易
 * @createTime 2021/11/24 10:10
 */
@Slf4j
@Service
public class AccountTradeManager {

    @Autowired
    @Qualifier("snowflakeSequence")
    private Sequence sequence;

    @Autowired
    private AcctTradeService acctTradeService;

    @Autowired
    private AcctLogTradeService acctLogTradeService;

    @Autowired
    private AcctInfoMainService acctInfoMainService;

    @Autowired
    private AcctInfoElecBookService acctInfoElecBookService;

    /**
     * 记账
     * @param amtTradeAcctReqDto
     * @return
     */
    public R recordAcctHandler(AmtTradeAcctReqDto amtTradeAcctReqDto){
        try {
            log.info("收到记账请求:{}", JSONUtil.toJsonStr(amtTradeAcctReqDto));
            AmtTradeAcctRespDto amtTradeAcctRespDto = new AmtTradeAcctRespDto();
            // 参数校验
            amtTradeAcctReqDto.validateParam();
            // 校验记账交易是否已完成
            AcctLogTrade acctLogTrade = acctLogTradeService.getOne(
                    Wrappers.<AcctLogTrade>lambdaQuery()
                            .eq(AcctLogTrade::getOrderId, amtTradeAcctReqDto.getOrderId()));
            if(null != acctLogTrade){
                return R.failed("交易订单【"+amtTradeAcctReqDto.getOrderId()+"】已完成记账！");
            }
            // 查询电子账户
            AcctInfoMain acctInfoMain = acctInfoMainService.getOne(
                    Wrappers.<AcctInfoMain>query().lambda()
                            .eq(AcctInfoMain::getBlngSrcTp, amtTradeAcctReqDto.getBlngSrcTp())
                            .eq(AcctInfoMain::getBlngSrcId, amtTradeAcctReqDto.getBlngSrcId())
                            .eq(AcctInfoMain::getGalleryId, amtTradeAcctReqDto.getGalleryId()));
            log.info("查询电子账户，回执：{}", JSONUtil.toJsonStr(acctInfoMain));
            if(null == acctInfoMain){
                return R.failed("未查询到电子账户【"+amtTradeAcctReqDto+"】！");
            }
            // 查询电子账簿
            AcctInfoElecBook acctInfoElecBook = acctInfoElecBookService.getOne(
                    Wrappers.<AcctInfoElecBook>query().lambda()
                            .eq(AcctInfoElecBook::getAcctNo, acctInfoMain.getAcctNo())
                            .eq(AcctInfoElecBook::getBookType, amtTradeAcctReqDto.getBookType()));
            if(null == acctInfoElecBook){
                return R.failed("未查询到电子账簿【"+amtTradeAcctReqDto+"】！");
            }
            // 执行记账
            R result = executeRecordAcct(amtTradeAcctReqDto, acctInfoElecBook, acctInfoMain);
            if(result.isFail()){
                log.error("执行记账失败，失败描述：{}", JSONUtil.toJsonStr(result));
                amtTradeAcctRespDto.setResult("F");
                amtTradeAcctRespDto.setResultMsg(result.getMsg());
                return R.failed(amtTradeAcctRespDto);
            }
            // 回执明细
            acctLogTrade = new AcctLogTrade();
            BeanUtils.copyProperties(result.getData(), acctLogTrade);
            BeanUtils.copyProperties(amtTradeAcctReqDto, amtTradeAcctRespDto);
            amtTradeAcctRespDto.setAcctId(acctLogTrade.getAcctId());
            amtTradeAcctRespDto.setResult("S");
            return R.ok(amtTradeAcctRespDto);

        } catch (Exception e) {
            log.error("电子账簿记账，处理异常失败！！！", e);
            return R.failed(RespCode.FAIL.value(), e.getMessage());
        }
    }

    /**
     * 执行记账
     * @param reqDto
     * @param acctInfoElecBook
     * @param acctInfoMain
     * @return
     */
    private R executeRecordAcct(AmtTradeAcctReqDto reqDto, AcctInfoElecBook acctInfoElecBook, AcctInfoMain acctInfoMain) {
        // 账务记账流水
        AcctLogTrade acctLogTrade = buildAcctTradeLog(reqDto, acctInfoMain, acctInfoElecBook);
        // 根据账务类型，进行账簿资金变更
        switch (AcctTradeEnum.get(reqDto.getAcctType())) {
            case PAY:
                acctTradeService.pay(acctLogTrade, acctInfoMain, acctInfoElecBook);
                break;
            case REFUND:
                // 校验提现金额，是否大于电子账簿可用余额
                if(new BigDecimal(reqDto.getAcctAmt()).compareTo(acctInfoElecBook.getUsableAmt()) == 1){
                    return R.failed("电子账簿【"+acctInfoElecBook.getBookNo()+"】可用余额资金不足，无法进行退款记账！");
                }
                acctTradeService.refund(acctLogTrade, acctInfoMain, acctInfoElecBook);
                break;
            case WITHDRAWAL:
                // 校验提现金额，是否大于电子账簿可用余额
                if(new BigDecimal(reqDto.getAcctAmt()).compareTo(acctInfoElecBook.getUsableAmt()) == 1){
                    return R.failed("电子账簿【"+acctInfoElecBook.getBookNo()+"】可用余额资金不足，无法进行提现记账！");
                }
                acctTradeService.withdrawal(acctLogTrade, acctInfoMain, acctInfoElecBook);
                break;
            case RECHARGE:
                acctTradeService.recharge(acctLogTrade, acctInfoMain, acctInfoElecBook);
                break;
            default:
                return R.failed("记账类型错误，不支持记账交易！！！");
        }
        return R.ok(acctLogTrade);
    }

    /**
     * 构建记账流水
     * @param reqDto
     * @return
     */
    private AcctLogTrade buildAcctTradeLog(AmtTradeAcctReqDto reqDto, AcctInfoMain acctInfoMain, AcctInfoElecBook acctInfoElecBook){
        // 新增保存记账流水
        AcctLogTrade acctLogTrade = new AcctLogTrade();
        BeanUtils.copyProperties(reqDto, acctLogTrade);
        acctLogTrade.setAcctNo(acctInfoMain.getAcctNo());
        acctLogTrade.setBookNo(acctInfoElecBook.getBookNo());
        acctLogTrade.setTrxScenes(reqDto.getTrxScenes());
        acctLogTrade.setType(reqDto.getAcctType());
        acctLogTrade.setAcctId(sequence.nextNo());
        acctLogTrade.setCurrency("CNY");
        acctLogTrade.setAcctDate(DateUtils.getDate());
        acctLogTrade.setAcctAmt(new BigDecimal(reqDto.getAcctAmt()));
        return acctLogTrade;
    }

}
