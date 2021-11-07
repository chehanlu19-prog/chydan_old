package com.sunyard.woopay.service.merchant.manager;

import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.service.account.dto.provide.trade.WithdrawalsProvideReqDto;
import com.sunyard.woopay.service.merchant.manager.service.WithdrawalsService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import java.math.BigDecimal;

/**
 * Created by Administrator on 2021/7/2 0002.
 */
@RunWith(SpringJUnit4ClassRunner.class)
@SpringBootTest(classes = WoopayMerchantApplication.class)
public class WithdrawalsTest {

    @Autowired
    private WithdrawalsService withdrawalsService;

    @Test
    public void withdrawals(){
        WithdrawalsProvideReqDto provideReqDto = new WithdrawalsProvideReqDto();
        provideReqDto.setReqOrderId("202108100000013");
        provideReqDto.setBalanceId("2004260279121940556");
        provideReqDto.setPassword("3333");
        provideReqDto.setAmount(new BigDecimal("5.15"));
        provideReqDto.setFeeAmount(BigDecimal.ZERO);
        provideReqDto.setBankAcctNo("2402005809200050076");
        provideReqDto.setBankMemo("提现手续费");

        ResponseDto responseDto = withdrawalsService.create(provideReqDto);
        System.out.println(JSONObject.toJSON(responseDto));
    }
}
