package com.sunyard.woopay.service.account.manager;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.data.entity.AcctInfoElecBook;
import com.sunyard.woopay.data.entity.AcctLogTrade;
import com.sunyard.woopay.service.account.dto.req.AmtSplitAcctReqDto;
import com.sunyard.woopay.service.account.service.AcctInfoElecBookService;
import com.sunyard.woopay.service.account.service.AcctInfoMainService;
import com.sunyard.woopay.service.account.service.AcctLogTradeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author daoq.c
 * @description 资金分账
 * @createTime 2021/11/24 10:10
 */
@Slf4j
@Service
public class AccountSplitManager {

    @Autowired
    private AcctLogTradeService acctLogTradeService;

    @Autowired
    private AcctInfoMainService acctInfoMainService;

    @Autowired
    private AcctInfoElecBookService acctInfoElecBookService;

    /**
     * 资金分账
     * @param amtSplitAcctReqDto
     * @return
     */
    public R splitAcctTradeAmt(AmtSplitAcctReqDto amtSplitAcctReqDto){
        try {
            log.info("收到资金分账请求:{}", JSONUtil.toJsonStr(amtSplitAcctReqDto));
            // 参数校验
            amtSplitAcctReqDto.validateParam();
            // 查询记账交易流水
            AcctLogTrade acctLogTrade = acctLogTradeService.getOne(
                    Wrappers.<AcctLogTrade>query().lambda()
                            .eq(AcctLogTrade::getOrderId, amtSplitAcctReqDto.getOrderId()));
            log.info("查询记账交易记录:{}", JSONUtil.toJsonStr(acctLogTrade));

            // 遍历分账指令串
            for(AmtSplitAcctReqDto.SplitInfo splitInfo : amtSplitAcctReqDto.getSplitInfos()){
                if(StringUtils.equals(splitInfo.getTrxScenes(), "")){

                }
                //
                AcctInfoElecBook payElecBook = acctInfoElecBookService.getOne(
                        Wrappers.<AcctInfoElecBook>query().lambda()
                                .eq(AcctInfoElecBook::getBookNo, splitInfo.getPayBookNo()));

                AcctInfoElecBook recvElecBook = acctInfoElecBookService.getOne(
                        Wrappers.<AcctInfoElecBook>query().lambda()
                                .eq(AcctInfoElecBook::getBookNo, splitInfo.getRecvBookNo()));


            }

            return null;

        } catch (Exception e) {
            log.error("资金分账申请，处理异常失败！！！", e);
            return R.failed(RespCode.FAIL.value(), e.getMessage());
        }
    }
}
