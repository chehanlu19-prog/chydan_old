package com.sunyard.woopay.test;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.api.WoopayClient;
import com.sunyard.woopay.api.WoopayResponse;
import com.sunyard.woopay.api.enums.BlngSrcTpEnum;
import com.sunyard.woopay.api.request.QueryBankacctRequest;
import com.sunyard.woopay.api.response.QueryBankacctResponse;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

@Slf4j
@RunWith(SpringRunner.class)
@SpringBootTest(classes = WoopayPayTestApplication.class)
public class Txn2011Demo {

    @Autowired
    private WoopayClient woopayClient;

    /**
     * 机构绑定银行账户查询
     * @throws Exception
     */
    @Test
    public void queryBankacctRequest() throws Exception {
        QueryBankacctRequest queryBankacctRequest = new QueryBankacctRequest();
        //所属源编号 商户号/平台编号/资方编号
        queryBankacctRequest.setBlngSrcId("mch_20210415092633");
        //所属源类型
        queryBankacctRequest.setBlngSrcTp(BlngSrcTpEnum.MERCHANT.getCode());
        WoopayResponse response = woopayClient.execute(queryBankacctRequest);
		QueryBankacctResponse queryBankacctResponse = (QueryBankacctResponse) response.getData();
		log.info("应答数据:[{}]", JSONUtil.toJsonStr(queryBankacctResponse));
    }
}