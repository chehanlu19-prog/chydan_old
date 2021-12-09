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
import com.sunyard.woopay.service.account.dto.req.AmtTradeAcctReqDto;
import com.sunyard.woopay.service.account.dto.resp.AmtTradeAcctRespDto;
import com.sunyard.woopay.service.account.service.AcctInfoElecBookService;
import com.sunyard.woopay.service.account.service.AcctInfoMainService;
import com.sunyard.woopay.service.account.service.AcctLogTradeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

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
    private AcctInfoMainService acctInfoMainService;

    @Autowired
    private AcctInfoElecBookService acctInfoElecBookService;

    @Autowired
    private AcctLogTradeService acctLogTradeService;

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
            // 查询电子账户
            AcctInfoMain acctInfoMain = acctInfoMainService.getOne(
                    Wrappers.<AcctInfoMain>query().lambda()
                            .eq(AcctInfoMain::getAcctNo, amtTradeAcctReqDto.getAcctNo()));
            log.info("查询电子账户，回执：{}", JSONUtil.toJsonStr(acctInfoMain));
            if(null == acctInfoMain){
                return R.failed("未查询到电子账户！");
            }
            // 查询电子账簿
            AcctInfoElecBook acctInfoElecBook = acctInfoElecBookService.getOne(
                    Wrappers.<AcctInfoElecBook>query().lambda()
                            .eq(AcctInfoElecBook::getBookNo, amtTradeAcctReqDto.getBookNo()));
            if(null == acctInfoElecBook){
                return R.failed("未查询到电子账簿！");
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
            AcctLogTrade acctLogTrade = new AcctLogTrade();
            BeanUtils.copyProperties(result.getData(), acctLogTrade);
            BeanUtils.copyProperties(amtTradeAcctReqDto, amtTradeAcctRespDto);
            amtTradeAcctRespDto.setAcctId(acctLogTrade.getAcctId());
            amtTradeAcctRespDto.setResult("S");
            return R.ok(amtTradeAcctRespDto);

        } catch (Exception e) {
            log.error("支付记账，处理异常失败！！！", e);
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
    @Transactional
    private R executeRecordAcct(AmtTradeAcctReqDto reqDto, AcctInfoElecBook acctInfoElecBook, AcctInfoMain acctInfoMain) {
        String acctDrctn = null;// 动账方向
        String acctAmtType = null;// 记账余额类型

        // 根据账务类型，进行账簿资金变更
        switch (AcctTradeEnum.get(reqDto.getAcctType())) {
            case PAY:
                acctDrctn = AcctDrctnEnum.IN.getCode();
                acctAmtType = AcctAmtTypeEnum.PEND.getCode();
                handlerPay(reqDto.getAcctAmt(), acctInfoElecBook, acctInfoMain);
                break;
            case REFUND:
                // TODO 校验原记账流水

                // 校验提现金额，是否大于电子账簿可用余额
                if(new BigDecimal(reqDto.getAcctAmt()).compareTo(acctInfoElecBook.getUsableAmt()) == -1){
                    return R.failed("电子账簿可用余额资金不足，无法进行退款记账！");
                }
                acctDrctn = AcctDrctnEnum.OUT.getCode();
                acctAmtType = AcctAmtTypeEnum.USABLE.getCode();
                handlerRefund(reqDto.getAcctAmt(), acctInfoElecBook, acctInfoMain);
                break;
            case WITHDRAWAL:
                // 校验提现金额，是否大于电子账簿可用余额
                if(new BigDecimal(reqDto.getAcctAmt()).compareTo(acctInfoElecBook.getUsableAmt()) == -1){
                    return R.failed("电子账簿可用余额资金不足，无法进行提现记账！");
                }
                acctDrctn = AcctDrctnEnum.OUT.getCode();
                acctAmtType = AcctAmtTypeEnum.USABLE.getCode();
                handlerWithdrawal(reqDto.getAcctAmt(), acctInfoElecBook, acctInfoMain);
                break;
            case RECHARGE:
                acctDrctn = AcctDrctnEnum.IN.getCode();
                acctAmtType = AcctAmtTypeEnum.USABLE.getCode();
                handlerRecharge(reqDto.getAcctAmt(), acctInfoElecBook, acctInfoMain);
                break;
            default:
                return R.failed("记账类型错误，不支持记账交易！！！");
        }

        // 新增保存记账流水
        AcctLogTrade acctLogTrade = new AcctLogTrade();
        BeanUtils.copyProperties(reqDto, acctLogTrade);
        acctLogTrade.setAcctDrctn(acctDrctn);
        acctLogTrade.setType(reqDto.getAcctType());
        acctLogTrade.setAcctAmtType(acctAmtType);
        acctLogTrade.setAcctId(sequence.nextNo());
        acctLogTrade.setAcctAmt(new BigDecimal(reqDto.getAcctAmt()));
        log.info("新增保存记账流水：{}", JSONUtil.toJsonStr(acctLogTrade));

        Boolean status = acctLogTradeService.insert(acctLogTrade);
        if(!status){
            return R.failed("保存记账流水失败！！！");
        }
        return R.ok(acctLogTrade);
    }

    /**
     * 支付记账
     * @param acctAmt
     * @param acctInfoElecBook
     * @param acctInfoMain
     */
    private void handlerPay(String acctAmt, AcctInfoElecBook acctInfoElecBook, AcctInfoMain acctInfoMain){
        List<AcctInfoMain> acctInfoMainList = new ArrayList<>();
        List<AcctInfoElecBook> acctInfoElecBookList = new ArrayList<>();
        // 电子账簿
        acctInfoElecBook.setPendAmt(new BigDecimal(acctAmt));
        acctInfoElecBookList.add(acctInfoElecBook);
        acctInfoElecBookService.updatePendAmtIn(acctInfoElecBookList);
        // 电子账户
        acctInfoMain.setUsableAmt(new BigDecimal(acctAmt));
        acctInfoMainList.add(acctInfoMain);
        acctInfoMainService.updatePendAmtIn(acctInfoMainList);
    }

    /**
     * 退款记账
     * @param acctAmt
     * @param acctInfoElecBook
     * @param acctInfoMain
     */
    private void handlerRefund(String acctAmt, AcctInfoElecBook acctInfoElecBook, AcctInfoMain acctInfoMain){
        List<AcctInfoMain> acctInfoMainList = new ArrayList<>();
        List<AcctInfoElecBook> acctInfoElecBookList = new ArrayList<>();
        // 电子账簿
        acctInfoElecBook.setUsableAmt(new BigDecimal(acctAmt));
        acctInfoElecBookList.add(acctInfoElecBook);
        acctInfoElecBookService.updateUsableAmtOut(acctInfoElecBookList);
        // 电子账户
        acctInfoMain.setUsableAmt(new BigDecimal(acctAmt));
        acctInfoMainList.add(acctInfoMain);
        acctInfoMainService.updateUsableAmtOut(acctInfoMainList);
    }

    /**
     * 提现记账
     * @param acctAmt
     * @param acctInfoElecBook
     * @param acctInfoMain
     */
    private void handlerWithdrawal(String acctAmt, AcctInfoElecBook acctInfoElecBook, AcctInfoMain acctInfoMain){
        List<AcctInfoMain> acctInfoMainList = new ArrayList<>();
        List<AcctInfoElecBook> acctInfoElecBookList = new ArrayList<>();
        // 电子账簿
        acctInfoElecBook.setUsableAmt(new BigDecimal(acctAmt));
        acctInfoElecBookService.updateUsableAmtOut(acctInfoElecBookList);
        // 电子账户
        acctInfoMain.setUsableAmt(new BigDecimal(acctAmt));
        acctInfoMainList.add(acctInfoMain);
        acctInfoMainService.updateUsableAmtOut(acctInfoMainList);
    }

    /**
     * 充值记账
     * @param acctAmt
     * @param acctInfoElecBook
     * @param acctInfoMain
     */
    private void handlerRecharge(String acctAmt, AcctInfoElecBook acctInfoElecBook, AcctInfoMain acctInfoMain){
        List<AcctInfoMain> acctInfoMainList = new ArrayList<>();
        List<AcctInfoElecBook> acctInfoElecBookList = new ArrayList<>();
        // 电子账簿
        acctInfoElecBook.setUsableAmt(new BigDecimal(acctAmt));
        acctInfoElecBookService.updateUsableAmtIn(acctInfoElecBookList);
        // 电子账户
        acctInfoMain.setUsableAmt(new BigDecimal(acctAmt));
        acctInfoMainList.add(acctInfoMain);
        acctInfoMainService.updateUsableAmtIn(acctInfoMainList);
    }

}
