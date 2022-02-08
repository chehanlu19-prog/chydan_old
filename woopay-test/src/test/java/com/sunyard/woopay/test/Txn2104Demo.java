package com.sunyard.woopay.test;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.api.WoopayClient;
import com.sunyard.woopay.api.WoopayResponse;
import com.sunyard.woopay.api.enums.SourceEnum;
import com.sunyard.woopay.api.request.QueryCodeStoreRequest;
import com.sunyard.woopay.api.request.RefundOrderRequest;
import com.sunyard.woopay.api.response.QueryCodeStoreResponse;
import com.sunyard.woopay.api.response.RefundOrderResponse;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

@Slf4j
@RunWith(SpringRunner.class)
@SpringBootTest(classes = WoopayPayTestApplication.class)
public class Txn2104Demo {

    @Autowired
    private WoopayClient woopayClient;

    /**
     * 二维码查询
     * @throws Exception
     */
    @Test
    public void refundOrderRequest() throws Exception {
        QueryCodeStoreRequest queryCodeStoreRequest = new QueryCodeStoreRequest();
        //二维码编号
        queryCodeStoreRequest.setCodeId("534302117662294016");

        WoopayResponse response = woopayClient.execute(queryCodeStoreRequest);
		QueryCodeStoreResponse refundOrderResponse = (QueryCodeStoreResponse) response.getData();
		log.info("应答数据:[{}]", JSONUtil.toJsonStr(refundOrderResponse));
    }
}