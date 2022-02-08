package com.sunyard.woopay.service.account.manager;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.constant.enums.AcctDrctnEnum;
import com.sunyard.woopay.common.core.constant.enums.AcctTrxScenesEnum;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.R;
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
import org.springframework.boot.autoconfigure.klock.annotation.Klock;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * @author daoq.c
 * @description 记账交易
 * @createTime 2021/11/24 10:10
 */
@Slf4j
@Service
public class TradeRecodManagerNew {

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
     * @param reqDto
     * @return
     */
    public R<AmtTradeAcctRespDto> executeRecord(AmtTradeAcctReqDto reqDto){
        log.info("执行记账，参数：{}", JSONUtil.toJsonStr(reqDto));
        // 记账处理
        switch (AcctTrxScenesEnum.get(reqDto.getTrxScenes())) {
            case PAY:
                // 支付记账
                executePay(reqDto);
                break;
            case REFUND:
                // 退款记账
                executeRefund(reqDto);
                break;
            case RECHARGE:
                // 充值记账
                executeRecharge(reqDto);
                break;
            case WITHDRAWAL:
                // 提现记账
                executeWithdrawal(reqDto);
                break;
            case REPAY:
                // 还款记账
                executeRepay(reqDto);
                break;
            case REFUND_REPAY:
                // 退还款记账
                executeRefundRepay(reqDto);
                break;
            default:
                return R.failed("记账类型错误，不允许记账！！！");
        }
        // 返回记账结果
        return R.ok(new AmtTradeAcctRespDto("S","记账成功"));
    }

    /**
     * 退还款
     * @param reqDto
     */
    @Klock(keys = {"#reqDto.blngSrcId","#reqDto.trxScenes"})
    private void executeRefundRepay(AmtTradeAcctReqDto reqDto) {
        // 查询电子账户
        AcctInfoMain acctInfoMain = acctInfoMainService.findOne(reqDto.getBlngSrcId(),reqDto.getBlngSrcTp(),reqDto.getGalleryId());
        log.info("查询电子账户，回执：{}", JSONUtil.toJsonStr(acctInfoMain));
        if(null == acctInfoMain){
            throw new RuntimeException("未查询到电子账户记录！【"+reqDto+"】");
        }
        // 查询电子账簿
        AcctInfoElecBook acctInfoElecBook = acctInfoElecBookService.queryElecBook(acctInfoMain.getAcctNo(),reqDto.getBookType());
        if(null == acctInfoElecBook){
            throw new RuntimeException("未查询到电子账簿记录！【"+reqDto+"】");
        }
        // 校验记账交易是否已完成
        AcctLogTrade acctLogTrade = acctLogTradeService.findByCondition(acctInfoElecBook.getBookNo(), reqDto.getTrxScenes(), reqDto.getOrderId());
        if(null != acctLogTrade){
            return;
        }
        if(new BigDecimal(reqDto.getAcctAmt()).compareTo(acctInfoElecBook.getUsableAmt()) == 1){
            // 校验退还款金额，是否大于电子账簿可用余额
            throw new RuntimeException("电子账簿可用余额资金不足，无法进行退还款记账！【"+acctInfoElecBook.getBookNo()+"】");
        }
        String acctDrctn = AcctDrctnEnum.OUT.getCode();
        // 记账流水
        AcctLogTrade tradeLog = buildAcctTradeLog(reqDto, acctInfoMain, acctInfoElecBook, acctDrctn);
        log.info("生成记账流水：{}", JSONUtil.toJsonStr(tradeLog));
        // 发起记账
        acctTradeService.trade(tradeLog, acctInfoMain, acctInfoElecBook);
    }

    /**
     * 还款
     * @param reqDto
     */
    private void executeRepay(AmtTradeAcctReqDto reqDto) {
        // 查询电子账户
        AcctInfoMain acctInfoMain = acctInfoMainService.findOne(reqDto.getBlngSrcId(),reqDto.getBlngSrcTp(),reqDto.getGalleryId());
        log.info("查询电子账户，回执：{}", JSONUtil.toJsonStr(acctInfoMain));
        if(null == acctInfoMain){
            throw new RuntimeException("未查询到电子账户记录！【"+reqDto+"】");
        }
        // 查询电子账簿
        AcctInfoElecBook acctInfoElecBook = acctInfoElecBookService.queryElecBook(acctInfoMain.getAcctNo(),reqDto.getBookType());
        if(null == acctInfoElecBook){
            throw new RuntimeException("未查询到电子账簿记录！【"+reqDto+"】");
        }
        // 校验记账交易是否已完成
        AcctLogTrade acctLogTrade = acctLogTradeService.findByCondition(acctInfoElecBook.getBookNo(), reqDto.getTrxScenes(), reqDto.getOrderId());
        if(null != acctLogTrade){
            return;
        }
        String acctDrctn = AcctDrctnEnum.IN.getCode();
        // 记账流水
        AcctLogTrade tradeLog = buildAcctTradeLog(reqDto, acctInfoMain, acctInfoElecBook, acctDrctn);
        log.info("生成记账流水：{}", JSONUtil.toJsonStr(tradeLog));
        // 发起记账
        acctTradeService.trade(tradeLog, acctInfoMain, acctInfoElecBook);
    }

    /**
     * 提现
     * @param reqDto
     */
    @Klock(keys = {"#reqDto.blngSrcId","#reqDto.trxScenes"})
    private void executeWithdrawal(AmtTradeAcctReqDto reqDto) {
        // 查询电子账户
        AcctInfoMain acctInfoMain = acctInfoMainService.findOne(reqDto.getBlngSrcId(),reqDto.getBlngSrcTp(),reqDto.getGalleryId());
        log.info("查询电子账户，回执：{}", JSONUtil.toJsonStr(acctInfoMain));
        if(null == acctInfoMain){
            throw new RuntimeException("未查询到电子账户记录！【"+reqDto+"】");
        }
        // 查询电子账簿
        AcctInfoElecBook acctInfoElecBook = acctInfoElecBookService.queryElecBook(acctInfoMain.getAcctNo(),reqDto.getBookType());
        if(null == acctInfoElecBook){
            throw new RuntimeException("未查询到电子账簿记录！【"+reqDto+"】");
        }
        // 校验记账交易是否已完成
        AcctLogTrade acctLogTrade = acctLogTradeService.findByCondition(acctInfoElecBook.getBookNo(), reqDto.getTrxScenes(), reqDto.getOrderId());
        if(null != acctLogTrade){
            return;
        }
        if(new BigDecimal(reqDto.getAcctAmt()).compareTo(acctInfoElecBook.getUsableAmt()) == 1){
            // 校验提现金额，是否大于电子账簿可用余额
            throw new RuntimeException("电子账簿可用余额资金不足，无法进行提现记账！【"+acctInfoElecBook.getBookNo()+"】");
        }
        String acctDrctn = AcctDrctnEnum.OUT.getCode();
        // 记账流水
        AcctLogTrade tradeLog = buildAcctTradeLog(reqDto, acctInfoMain, acctInfoElecBook, acctDrctn);
        log.info("生成记账流水：{}", JSONUtil.toJsonStr(tradeLog));
        // 发起记账
        acctTradeService.trade(tradeLog, acctInfoMain, acctInfoElecBook);
    }

    /**
     * 支付
     * @param reqDto
     */
    private void executePay(AmtTradeAcctReqDto reqDto){
        // 查询电子账户
        AcctInfoMain acctInfoMain = acctInfoMainService.findOne(reqDto.getBlngSrcId(),reqDto.getBlngSrcTp(),reqDto.getGalleryId());
        log.info("查询电子账户，回执：{}", JSONUtil.toJsonStr(acctInfoMain));
        if(null == acctInfoMain){
            throw new RuntimeException("未查询到电子账户记录！【"+reqDto+"】");
        }
        // 查询电子账簿
        AcctInfoElecBook acctInfoElecBook = acctInfoElecBookService.queryElecBook(acctInfoMain.getAcctNo(),reqDto.getBookType());
        if(null == acctInfoElecBook){
            throw new RuntimeException("未查询到电子账簿记录！【"+reqDto+"】");
        }
        // 校验记账交易是否已完成
        AcctLogTrade acctLogTrade = acctLogTradeService.findByCondition(acctInfoElecBook.getBookNo(), reqDto.getTrxScenes(), reqDto.getOrderId());
        if(null != acctLogTrade){
            return;
        }
        // 支付
        String acctDrctn = AcctDrctnEnum.IN.getCode();
        // 记账流水
        AcctLogTrade tradeLog = buildAcctTradeLog(reqDto, acctInfoMain, acctInfoElecBook, acctDrctn);
        log.info("生成记账流水：{}", JSONUtil.toJsonStr(tradeLog));
        // 发起记账
        acctTradeService.trade(tradeLog, acctInfoMain, acctInfoElecBook);
    }

    /**
     * 退款
     * @param reqDto
     */
    @Klock(keys = {"#reqDto.blngSrcId","#reqDto.trxScenes"})
    private void executeRefund(AmtTradeAcctReqDto reqDto){
        // 查询电子账户
        AcctInfoMain acctInfoMain = acctInfoMainService.findOne(reqDto.getBlngSrcId(),reqDto.getBlngSrcTp(),reqDto.getGalleryId());
        log.info("查询电子账户，回执：{}", JSONUtil.toJsonStr(acctInfoMain));
        if(null == acctInfoMain){
            throw new RuntimeException("未查询到电子账户记录！【"+reqDto+"】");
        }
        // 查询电子账簿
        AcctInfoElecBook acctInfoElecBook = acctInfoElecBookService.queryElecBook(acctInfoMain.getAcctNo(),reqDto.getBookType());
        if(null == acctInfoElecBook){
            throw new RuntimeException("未查询到电子账簿记录！【"+reqDto+"】");
        }
        // 校验记账交易是否已完成
        AcctLogTrade acctLogTrade = acctLogTradeService.findByCondition(acctInfoElecBook.getBookNo(), reqDto.getTrxScenes(), reqDto.getOrderId());
        if(null != acctLogTrade){
            return;
        }
        if(new BigDecimal(reqDto.getAcctAmt()).compareTo(acctInfoElecBook.getUsableAmt()) == 1){
            throw new RuntimeException("电子账簿可用余额资金不足，无法进行退款记账！【"+acctInfoElecBook.getBookNo()+"】");
        }
        // 退款
        String acctDrctn = AcctDrctnEnum.OUT.getCode();
        // 记账流水
        AcctLogTrade tradeLog = buildAcctTradeLog(reqDto, acctInfoMain, acctInfoElecBook, acctDrctn);
        log.info("生成记账流水：{}", JSONUtil.toJsonStr(tradeLog));
        // 发起记账
        acctTradeService.trade(tradeLog, acctInfoMain, acctInfoElecBook);
    }

    /**
     * 充值
     * @param reqDto
     */
    private void executeRecharge(AmtTradeAcctReqDto reqDto){
        // 查询电子账户
        AcctInfoMain acctInfoMain = acctInfoMainService.findOne(reqDto.getBlngSrcId(),reqDto.getBlngSrcTp(),reqDto.getGalleryId());
        log.info("查询电子账户，回执：{}", JSONUtil.toJsonStr(acctInfoMain));
        if(null == acctInfoMain){
            throw new RuntimeException("未查询到电子账户记录！【"+reqDto+"】");
        }
        // 查询电子账簿
        AcctInfoElecBook acctInfoElecBook = acctInfoElecBookService.queryElecBook(acctInfoMain.getAcctNo(),reqDto.getBookType());
        if(null == acctInfoElecBook){
            throw new RuntimeException("未查询到电子账簿记录！【"+reqDto+"】");
        }
        // 校验记账交易是否已完成
        AcctLogTrade acctLogTrade = acctLogTradeService.findByCondition(acctInfoElecBook.getBookNo(), reqDto.getTrxScenes(), reqDto.getOrderId());
        if(null != acctLogTrade){
            return;
        }
        // 充值
        String acctDrctn = AcctDrctnEnum.IN.getCode();
        // 记账流水
        AcctLogTrade tradeLog = buildAcctTradeLog(reqDto, acctInfoMain, acctInfoElecBook, acctDrctn);
        log.info("生成记账流水：{}", JSONUtil.toJsonStr(tradeLog));
        // 发起记账
        acctTradeService.trade(tradeLog, acctInfoMain, acctInfoElecBook);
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
