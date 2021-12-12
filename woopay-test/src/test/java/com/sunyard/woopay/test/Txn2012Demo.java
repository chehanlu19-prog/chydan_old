package com.sunyard.woopay.test;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.api.WoopayClient;
import com.sunyard.woopay.api.WoopayResponse;
import com.sunyard.woopay.api.enums.BlngSrcTpEnum;
import com.sunyard.woopay.api.request.AcctWithdrawRequest;
import com.sunyard.woopay.api.response.AcctWithdrawResponse;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.math.BigDecimal;

@Slf4j
@RunWith(SpringRunner.class)
@SpringBootTest(classes = WoopayPayTestApplication.class)
public class Txn2012Demo {

    @Autowired
    private WoopayClient woopayClient;

    /**
     * 提现
     * @throws Exception
     */
    @Test
    public void acctWithdrawRequest() throws Exception {
        AcctWithdrawRequest acctWithdrawRequest = new AcctWithdrawRequest();
		//所属源编号
        acctWithdrawRequest.setBlngSrcId("9999");
        //所属源类型
        acctWithdrawRequest.setBlngSrcTp(BlngSrcTpEnum.MERCHANT.getCode());
		//外部提现订单号
        acctWithdrawRequest.setOutWithdrawId("1111");
        //账簿号
        acctWithdrawRequest.setAcctNo("00001");
        //提现金额
        acctWithdrawRequest.setAmt(new BigDecimal(1000));
		//银行收款账户编号
        acctWithdrawRequest.setBkAcctId("000001");
        WoopayResponse response = woopayClient.execute(acctWithdrawRequest);
		AcctWithdrawResponse acctWithdrawResponse = (AcctWithdrawResponse) response.getData();
		log.info("应答数据:[{}]", JSONUtil.toJsonStr(acctWithdrawResponse));
    }
}