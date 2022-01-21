//package com.sunyard.woopay.service.account.manager;
//
//import cn.hutool.json.JSONUtil;
//import com.sunyard.woopay.common.core.constant.enums.AcctDrctnEnum;
//import com.sunyard.woopay.common.core.constant.enums.AcctTrxScenesEnum;
//import com.sunyard.woopay.common.core.util.BeanUtils;
//import com.sunyard.woopay.common.core.util.DateUtils;
//import com.sunyard.woopay.common.core.util.R;
//import com.sunyard.woopay.common.sequence.sequence.Sequence;
//import com.sunyard.woopay.data.entity.AcctInfoElecBook;
//import com.sunyard.woopay.data.entity.AcctInfoMain;
//import com.sunyard.woopay.data.entity.AcctLogTrade;
//import com.sunyard.woopay.service.account.dto.req.AmtTradeAcctBatchReqDto;
//import com.sunyard.woopay.service.account.dto.req.AmtTradeAcctReqDto;
//import com.sunyard.woopay.service.account.dto.resp.AmtTradeAcctBatchRespDto;
//import com.sunyard.woopay.service.account.dto.resp.AmtTradeAcctRespDto;
//import com.sunyard.woopay.service.account.service.AcctInfoElecBookService;
//import com.sunyard.woopay.service.account.service.AcctInfoMainService;
//import com.sunyard.woopay.service.account.service.AcctLogTradeService;
//import com.sunyard.woopay.service.account.service.AcctTradeService;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.beans.factory.annotation.Qualifier;
//import org.springframework.boot.autoconfigure.klock.annotation.Klock;
//import org.springframework.stereotype.Service;
//
//import java.math.BigDecimal;
//
///**
// * @author daoq.c
// * @description 批量记账交易
// * @createTime 2021/11/24 10:10
// */
//@Slf4j
//@Service
//public class TradeRecodBatchManager {
//
//    @Autowired
//    @Qualifier("snowflakeSequence")
//    private Sequence sequence;
//
//    @Autowired
//    private AcctTradeService acctTradeService;
//
//    @Autowired
//    private AcctLogTradeService acctLogTradeService;
//
//    @Autowired
//    private AcctInfoMainService acctInfoMainService;
//
//    @Autowired
//    private AcctInfoElecBookService acctInfoElecBookService;
//
//    /**
//     * 批量记账
//     * @param reqDto
//     * @return
//     */
//    @Klock(keys = {"#reqDto.blngSrcId","#reqDto.trxScenes"})
//    public R<AmtTradeAcctBatchRespDto> recordAcctHandler(AmtTradeAcctBatchReqDto reqDto){
//        try {
//            log.info("收到批量记账请求:{}", JSONUtil.toJsonStr(reqDto));
//            // 参数校验
//            reqDto.validateParam();
//            // 校验记账交易是否已完成
//            AcctLogTrade acctLogTrade = acctLogTradeService.findByOrderId(reqDto.getOrderId());
//            if(null != acctLogTrade){
//                return R.ok(new AmtTradeAcctRespDto("S","记账成功"));
//            }
//            // 查询电子账户
//            AcctInfoMain acctInfoMain = acctInfoMainService.findOne(reqDto.getBlngSrcId(),reqDto.getBlngSrcTp(),reqDto.getGalleryId());
//            log.info("查询电子账户，回执：{}", JSONUtil.toJsonStr(acctInfoMain));
//            if(null == acctInfoMain){
//                return R.failed("未查询到电子账户记录！【"+reqDto+"】");
//            }
//            // 查询电子账簿
//            AcctInfoElecBook acctInfoElecBook = acctInfoElecBookService.queryElecBook(acctInfoMain.getAcctNo(),reqDto.getBookType());
//            if(null == acctInfoElecBook){
//                return R.failed("未查询到电子账簿记录！【"+reqDto+"】");
//            }
//            // 记账处理
//            String acctDrctn;
//            switch (AcctTrxScenesEnum.get(reqDto.getTrxScenes())) {
//                case PAY:
//                    // 支付
//                    acctDrctn = AcctDrctnEnum.IN.getCode();
//                    break;
//                case REFUND:
//                    // 退款
//                    if(new BigDecimal(reqDto.getAcctAmt()).compareTo(acctInfoElecBook.getUsableAmt()) == 1){
//                        return R.failed("电子账簿可用余额资金不足，无法进行退款记账！【"+acctInfoElecBook.getBookNo()+"】");
//                    }
//                    acctDrctn = AcctDrctnEnum.OUT.getCode();
//                    break;
//                case RECHARGE:
//                    // 充值
//                    acctDrctn = AcctDrctnEnum.IN.getCode();
//                    break;
//                case WITHDRAWAL:
//                    // 提现
//                    if(new BigDecimal(reqDto.getAcctAmt()).compareTo(acctInfoElecBook.getUsableAmt()) == 1){
//                        // 校验提现金额，是否大于电子账簿可用余额
//                        return R.failed("电子账簿可用余额资金不足，无法进行提现记账！【"+acctInfoElecBook.getBookNo()+"】");
//                    }
//                    acctDrctn = AcctDrctnEnum.OUT.getCode();
//                    break;
//                case REPAY:
//                    // 还款
//                    acctDrctn = AcctDrctnEnum.IN.getCode();
//                    break;
//                case REFUND_REPAY:
//                    // 退还款
//                    if(new BigDecimal(reqDto.getAcctAmt()).compareTo(acctInfoElecBook.getUsableAmt()) == 1){
//                        // 校验退还款金额，是否大于电子账簿可用余额
//                        return R.failed("电子账簿可用余额资金不足，无法进行退还款记账！【"+acctInfoElecBook.getBookNo()+"】");
//                    }
//                    acctDrctn = AcctDrctnEnum.OUT.getCode();
//                    break;
//                default:
//                    return R.failed("记账类型错误，不允许记账！！！");
//            }
//            // 记账流水
//            AcctLogTrade tradeLog = buildAcctTradeLog(reqDto, acctInfoMain, acctInfoElecBook, acctDrctn);
//            log.info("生成记账流水：{}", JSONUtil.toJsonStr(tradeLog));
//            // 发起记账
//            acctTradeService.trade(tradeLog, acctInfoMain, acctInfoElecBook);
//            // 返回记账结果
//            return R.ok(new AmtTradeAcctRespDto("S","记账成功"));
//
//        } catch (Exception e) {
//            log.error("电子账簿记账，执行异常失败！！！", e);
//            return R.failed(e.getMessage());
//        }
//    }
//
//    /**
//     * 记账流水
//     * @param reqDto
//     * @param acctInfoMain
//     * @param acctInfoElecBook
//     * @param acctDrctn
//     * @return
//     */
//    private AcctLogTrade buildAcctTradeLog(AmtTradeAcctReqDto reqDto, AcctInfoMain acctInfoMain, AcctInfoElecBook acctInfoElecBook, String acctDrctn){
//        // 新增保存记账流水
//        AcctLogTrade acctLogTrade = new AcctLogTrade();
//        BeanUtils.copyProperties(reqDto, acctLogTrade);
//        acctLogTrade.setAcctId(sequence.nextNo());
//        acctLogTrade.setAcctNo(acctInfoMain.getAcctNo());
//        // 交易场景 01-支付 02-退款 03-充值 04-提现
//        acctLogTrade.setTrxScenes(reqDto.getTrxScenes());
//        // 账簿类型
//        acctLogTrade.setType(acctInfoElecBook.getBookType());
//        acctLogTrade.setBookNo(acctInfoElecBook.getBookNo());
//        acctLogTrade.setCurrency("CNY");
//        acctLogTrade.setAcctDate(DateUtils.getDate());
//        acctLogTrade.setAcctAmt(new BigDecimal(reqDto.getAcctAmt()));
//        acctLogTrade.setAcctDrctn(acctDrctn);
//        return acctLogTrade;
//    }
//
//}
