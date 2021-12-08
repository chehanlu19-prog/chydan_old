package com.sunyard.woopay.service.account.manager;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.sunyard.woopay.common.core.constant.enums.AcctDrctnEnum;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.RespCode;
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
import org.springframework.stereotype.Service;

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
     * @param amtTradeAcctReqDto
     * @param acctInfoElecBook
     * @param acctInfoMain
     * @return
     */
    private R executeRecordAcct(AmtTradeAcctReqDto amtTradeAcctReqDto, AcctInfoElecBook acctInfoElecBook, AcctInfoMain acctInfoMain) {

        AcctLogTrade acctLogTrade = new AcctLogTrade();
        if(StringUtils.equals(amtTradeAcctReqDto.getAcctType(), "01")){
            // 支付
            acctLogTrade.setAcctDrctn(AcctDrctnEnum.IN.getCode());
            acctLogTrade.setAcctAmtType("02");
            //
            Boolean status = acctLogTradeService.saveAcctTradeInfo(acctLogTrade, acctInfoElecBook, acctInfoMain);
            if(!status){
                return R.failed("");
            }
        } else if(StringUtils.equals(amtTradeAcctReqDto.getAcctType(), "02")){
            // 退款
            acctLogTrade.setAcctDrctn(AcctDrctnEnum.OUT.getCode());
            acctLogTrade.setAcctAmtType("01");
            //
            Boolean status = acctLogTradeService.saveAcctTradeInfo(acctLogTrade, acctInfoElecBook, acctInfoMain);
            if(!status){
                return R.failed("");
            }
        } else if(StringUtils.equals(amtTradeAcctReqDto.getAcctType(), "04")){
            // 提现
            acctLogTrade.setAcctDrctn(AcctDrctnEnum.OUT.getCode());
            acctLogTrade.setAcctAmtType("01");
            //
            Boolean status = acctLogTradeService.saveAcctTradeInfo(acctLogTrade, acctInfoElecBook, acctInfoMain);
            if(!status){
                return R.failed("");
            }
        } else if(StringUtils.equals(amtTradeAcctReqDto.getAcctType(), "05")){
            // 充值
            acctLogTrade.setAcctDrctn(AcctDrctnEnum.IN.getCode());
            acctLogTrade.setAcctAmtType("01");
            //
            Boolean status = acctLogTradeService.saveAcctTradeInfo(acctLogTrade, acctInfoElecBook, acctInfoMain);
            if(!status){
                return R.failed("");
            }
        } else {
            return R.failed("记账类型错误，不支持该记账类型交易！！！");
        }

        return R.ok(acctLogTrade);

    }


}
