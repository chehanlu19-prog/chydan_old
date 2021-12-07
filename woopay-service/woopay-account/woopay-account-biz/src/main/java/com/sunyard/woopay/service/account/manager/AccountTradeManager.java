package com.sunyard.woopay.service.account.manager;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.data.entity.AcctInfoElecBook;
import com.sunyard.woopay.data.entity.AcctInfoMain;
import com.sunyard.woopay.data.entity.AcctLogTrade;
import com.sunyard.woopay.service.account.dto.req.AmtTradeAcctReqDto;
import com.sunyard.woopay.service.account.service.AcctInfoElecBookService;
import com.sunyard.woopay.service.account.service.AcctInfoMainService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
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
    private AcctInfoMainService acctInfoMainService;

    @Autowired
    private AcctInfoElecBookService acctInfoElecBookService;

    /**
     * 记账
     * @param amtTradeAcctReqDto
     * @return
     */
    public R recordAcctTradeAmt(AmtTradeAcctReqDto amtTradeAcctReqDto){
        try {
            log.info("收到记账请求:{}", JSONUtil.toJsonStr(amtTradeAcctReqDto));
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

            if(StringUtils.equals(amtTradeAcctReqDto.getAcctType(), "01")){
                // 支付记账




            } else if(StringUtils.equals(amtTradeAcctReqDto.getAcctType(), "02")){
                // 退款记账
                if(StringUtils.equals(amtTradeAcctReqDto.getAcctAmtType(), "01")){

                } else {

                }
            } else if(StringUtils.equals(amtTradeAcctReqDto.getAcctType(), "04")){
                // 退款记账
                if(StringUtils.equals(amtTradeAcctReqDto.getAcctAmtType(), "01")){

                } else {

                }
            } else if(StringUtils.equals(amtTradeAcctReqDto.getAcctType(), "05")){
                // 退款记账
                if(StringUtils.equals(amtTradeAcctReqDto.getAcctAmtType(), "01")){

                } else {

                }
            } else {
                return R.failed("记账类型暂不支持，请检查！！！");
            }

            // TODO 根据账务类型（支付、退款），更新账户、账簿资金余额，完成更新后，生成记账流水

            return null;

        } catch (Exception e) {
            log.error("支付记账，处理异常失败！！！", e);
            return R.failed(RespCode.FAIL.value(), e.getMessage());
        }
    }

}
