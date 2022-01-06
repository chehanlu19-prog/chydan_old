package com.sunyard.woopay.test;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.api.WoopayClient;
import com.sunyard.woopay.api.WoopayResponse;
import com.sunyard.woopay.api.enums.AccTypeEnum;
import com.sunyard.woopay.api.enums.BlngSrcTpEnum;
import com.sunyard.woopay.api.request.QueryAcctRequest;
import com.sunyard.woopay.api.response.QueryAcctResponse;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

@Slf4j
@RunWith(SpringRunner.class)
@SpringBootTest(classes = WoopayPayTestApplication.class)
public class Txn2010Demo {

    @Autowired
    private WoopayClient woopayClient;

    /**
     * 电子账簿查询
     *
     * @throws Exception
     */
    @Test
    public void queryAcctRequest() throws Exception {
        QueryAcctRequest queryAcctRequest = new QueryAcctRequest();
        //所属源编号
        queryAcctRequest.setBlngSrcId("9999");
        //所属源类型
        queryAcctRequest.setBlngSrcTp(BlngSrcTpEnum.MERCHANT.getCode());
        //账簿类型
        queryAcctRequest.setType(AccTypeEnum.PAYMENT_ACCOUNT.getCode());
        WoopayResponse response = woopayClient.execute(queryAcctRequest);
		QueryAcctResponse queryAcctResponse = (QueryAcctResponse) response.getData();
		log.info("应答数据:[{}]", JSONUtil.toJsonStr(queryAcctResponse));
    }
}