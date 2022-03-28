package com.sunyard.woopay.service.account.manager;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.sunyard.woopay.common.core.constant.enums.AcctAmtTypeEnum;
import com.sunyard.woopay.common.core.constant.enums.AcctBookTypeEnum;
import com.sunyard.woopay.common.core.constant.enums.AcctDrctnEnum;
import com.sunyard.woopay.common.core.constant.enums.AcctTrxScenesEnum;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.AcctInfoElecBook;
import com.sunyard.woopay.data.entity.AcctInfoMain;
import com.sunyard.woopay.data.entity.AcctLogTrade;
import com.sunyard.woopay.data.po.ElecBookPo;
import com.sunyard.woopay.service.account.dto.req.SettleBalanceReqDto;
import com.sunyard.woopay.service.account.dto.resp.SettleBalanceRespDto;
import com.sunyard.woopay.service.account.service.AcctInfoElecBookService;
import com.sunyard.woopay.service.account.service.AcctInfoMainService;
import com.sunyard.woopay.service.account.service.AcctLogTradeService;
import com.sunyard.woopay.service.account.service.AcctSplitService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.klock.annotation.Klock;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * @author daoq.c
 * @description 资金结算
 * @createTime 2021/11/24 10:10
 */
@Slf4j
@Service
public class TradeSettleManager {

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
     * 商户资金结算，在途->可用
     * @param settleBalanceReqDto
     * @return
     */
    @Klock(keys = {"#settleBalanceReqDto.payBookNo"})
    public R<SettleBalanceRespDto> executeSettle(SettleBalanceReqDto settleBalanceReqDto){
        try {
            // 查询结算是否已完成
            AcctLogTrade acctLogTrade = acctLogTradeService.getOne(
                    Wrappers.<AcctLogTrade>query().lambda().eq(AcctLogTrade::getOrderId, settleBalanceReqDto.getSettleId()));
            if(null != acctLogTrade){
                return R.ok(new SettleBalanceRespDto("S","资金结算成功",acctLogTrade.getAcctAmt().toString()));
            }
            // 分账结算处理
            R splitOutResult = splitSettle(settleBalanceReqDto);
            if(splitOutResult.isFail()){
                log.error("商户资金结算处理失败，原因：{}", splitOutResult.getMsg());
                return R.failed("商户资金结算处理失败，原因：" + splitOutResult.getMsg());
            }
            String actualAmt = splitOutResult.getData().toString();
            return R.ok(new SettleBalanceRespDto("S","资金结算成功", actualAmt));

        } catch (Exception e) {
            log.error("商户资金结算，处理异常失败！！！", e);
            return R.failed("商户资金结算，处理异常失败！！！");
        }
    }

    /**
     * 资金分账
     * @param settleBalanceReqDto
     * @return
     */
    private R splitSettle(SettleBalanceReqDto settleBalanceReqDto) throws Exception{
        try {
            // 临时数据存放集合
            List<AcctInfoMain> inMainList = new ArrayList<>();// 进账电子账户
            List<AcctInfoMain> outMainList = new ArrayList<>();// 出账电子账户
            List<AcctInfoElecBook> inBookList = new ArrayList<>();// 进账电子账簿
            List<AcctInfoElecBook> outBookList = new ArrayList<>();// 出账电子账簿
            List<AcctLogTrade> acctLogTrades = new ArrayList<>();// 记账流水数据

            // 校验付款人电子账簿
            R<AcctInfoElecBook> r1 = queryAndVerify(settleBalanceReqDto.getPayBookNo());
            if(r1.isFail()){
                log.error("电子账簿（付款）校验失败，原因：{}", r1.getMsg());
                return R.failed("电子账簿（付款）校验失败，" + r1.getMsg());
            }
            // 校验收款人电子账簿
            R<AcctInfoElecBook> r2 = queryAndVerify(settleBalanceReqDto.getRecvBookNo());
            if(r2.isFail()){
                log.error("电子账簿（收款）校验失败，原因：{}", r2.getMsg());
                return R.failed("电子账簿（收款）校验失败，" + r2.getMsg());
            }
            // 校验出账电子账簿可用余额是否满足
            AcctInfoElecBook payElecBook = r1.getData();
            if(payElecBook.getUsableAmt().compareTo(BigDecimal.ZERO) == 0){
                log.error("电子账簿可用余额资金不足，无法进行结算！【"+payElecBook.getBookNo()+"】");
                return R.failed("电子账簿可用余额资金不足，无法进行结算！【"+payElecBook.getBookNo()+"】");
            }
            // 应结分账金额
            BigDecimal splitAmt = new BigDecimal(settleBalanceReqDto.getShouldSettleAmount());
            // 实结金额
            BigDecimal actualAmt = BigDecimal.ZERO;
            // 在途账簿，可用余额大于等于结算金额
            if(payElecBook.getUsableAmt().compareTo(splitAmt) > -1) {
                log.info("在途账簿，满足结算金额，扣除：{} 元", splitAmt);
                AcctLogTrade acctLogTrade2 = packAcctLogTrade(settleBalanceReqDto,payElecBook,AcctDrctnEnum.OUT.getCode(),splitAmt);
                acctLogTrades.add(acctLogTrade2);
                payElecBook.setUsableAmt(splitAmt);
                outBookList.add(payElecBook);
                // 电子账户
                AcctInfoMain outAcctInfoMain = new AcctInfoMain();
                outAcctInfoMain.setAcctNo(payElecBook.getAcctNo());
                outAcctInfoMain.setUsableAmt(splitAmt);
                outMainList.add(outAcctInfoMain);
                actualAmt = splitAmt;
            } else if(payElecBook.getUsableAmt().compareTo(BigDecimal.ZERO) == 1) {
                log.info("在途账簿，只满足部分结算金额，扣除：{} 元", payElecBook.getUsableAmt());
                AcctLogTrade acctLogTrade2 = packAcctLogTrade(settleBalanceReqDto,payElecBook,AcctDrctnEnum.OUT.getCode(),payElecBook.getUsableAmt());
                acctLogTrades.add(acctLogTrade2);
                payElecBook.setUsableAmt(payElecBook.getUsableAmt());
                outBookList.add(payElecBook);
                // 电子账户
                AcctInfoMain outAcctInfoMain = new AcctInfoMain();
                outAcctInfoMain.setAcctNo(payElecBook.getAcctNo());
                outAcctInfoMain.setUsableAmt(payElecBook.getUsableAmt());
                outMainList.add(outAcctInfoMain);
                actualAmt = payElecBook.getUsableAmt();
            }
            // 收款电子账簿
            AcctInfoElecBook recvElecBook = r2.getData();
            recvElecBook.setUsableAmt(new BigDecimal(settleBalanceReqDto.getShouldSettleAmount()));
            inBookList.add(recvElecBook);
            AcctLogTrade acctLogTrade3 = packAcctLogTrade(settleBalanceReqDto,recvElecBook,AcctDrctnEnum.IN.getCode(),recvElecBook.getUsableAmt());
            acctLogTrades.add(acctLogTrade3);
            AcctInfoMain inAcctInfoMain = new AcctInfoMain();
            inAcctInfoMain.setAcctNo(recvElecBook.getAcctNo());
            inAcctInfoMain.setUsableAmt(new BigDecimal(settleBalanceReqDto.getShouldSettleAmount()));
            inMainList.add(inAcctInfoMain);

            // 更新处理资金分账结果，登记账务流水
            acctSplitService.spilt(acctLogTrades, inMainList, outMainList, inBookList, outBookList);
            return R.ok(actualAmt);

        } catch (Exception e) {
            log.error("资金结算分账申请，处理异常失败！！！", e);
            return R.failed(e.getMessage());
        }
    }

    /**
     * 处理退款分账-收款方
     * @param settleBalanceReqDto
     * @param acctInfoElecBook
     * @param acctLogTrades
     * @param inBookList
     * @param inMainList
     * @return
     */
    private R splitRefundAmtIn(SettleBalanceReqDto settleBalanceReqDto, AcctInfoElecBook acctInfoElecBook, List<AcctLogTrade> acctLogTrades, List<AcctInfoElecBook> inBookList, List<AcctInfoMain> inMainList) {
        try {
            // 收款电子账簿
            AcctInfoMain acctInfoMain = acctInfoMainService.getById(acctInfoElecBook.getAcctNo());
            if(null == acctInfoMain){
                return R.failed("未查询到电子账户记录！【"+acctInfoElecBook.getAcctNo()+"】");
            }
            // 查询商户余额电子账簿
            ElecBookPo recvBook = acctInfoElecBookService.queryElecBook(acctInfoElecBook.getAcctNo(), AcctBookTypeEnum.RECV_BOOK.getCode());
            if(null == recvBook){
                return R.failed("未查询到商户余额电子账簿，无法进行资金分账！【"+recvBook.getAcctNo()+"】");
            }
            recvBook.setUsableAmt(new BigDecimal(settleBalanceReqDto.getShouldSettleAmount()));
            inBookList.add(recvBook);
            AcctLogTrade acctLogTrade3 = packAcctLogTrade(settleBalanceReqDto,recvBook,AcctDrctnEnum.IN.getCode(),recvBook.getUsableAmt());
            acctLogTrades.add(acctLogTrade3);
            AcctInfoMain inAcctInfoMain = new AcctInfoMain();
            inAcctInfoMain.setAcctNo(recvBook.getAcctNo());
            inAcctInfoMain.setUsableAmt(new BigDecimal(settleBalanceReqDto.getShouldSettleAmount()));
            inMainList.add(inAcctInfoMain);
            return R.ok();

        } catch (Exception e) {
            log.error("退款分账申请，处理异常失败！！！", e);
            return R.failed(e.getMessage());
        }
    }

    /**
     * 构建记账流水
     * @param settleBalanceReqDto
     * @param elecBook
     * @param acctDrctn
     * @param acctAmount
     * @return
     */
    private AcctLogTrade packAcctLogTrade(SettleBalanceReqDto settleBalanceReqDto, AcctInfoElecBook elecBook, String acctDrctn, BigDecimal acctAmount){
        AcctLogTrade acctLogTrade = new AcctLogTrade();
        BeanUtils.copyProperties(elecBook, acctLogTrade);
        acctLogTrade.setAcctId(sequence.nextNo());
        acctLogTrade.setCurrency("CNY");
        acctLogTrade.setBookNo(elecBook.getBookNo());
        acctLogTrade.setAcctNo(elecBook.getAcctNo());
        acctLogTrade.setAcctDrctn(acctDrctn);
        acctLogTrade.setAcctAmt(acctAmount);
        acctLogTrade.setTrxScenes(AcctTrxScenesEnum.SETTLE.getCode());
        acctLogTrade.setOrderId(settleBalanceReqDto.getSettleId());
        acctLogTrade.setType(elecBook.getBookType());
        acctLogTrade.setRemark(settleBalanceReqDto.getDescription());
        acctLogTrade.setAcctAmtType(AcctAmtTypeEnum.USABLE.getCode());
        return acctLogTrade;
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
