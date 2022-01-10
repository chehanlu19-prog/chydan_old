package com.sunyard.woopay.test;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.api.WoopayClient;
import com.sunyard.woopay.api.WoopayResponse;
import com.sunyard.woopay.api.enums.QueryTypeEnum;
import com.sunyard.woopay.api.request.PagingQueryPayOrderRequest;
import com.sunyard.woopay.api.response.PagingQueryPayOrderResponse;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

@Slf4j
@RunWith(SpringRunner.class)
@SpringBootTest(classes = WoopayPayTestApplication.class)
public class Txn3003Demo {

    @Autowired
    private WoopayClient woopayClient;

    /**
     * 用户订单列表查询
     * @throws Exception
     */
    @Test
    public void pagingQueryPayOrderRequest() throws Exception {
		PagingQueryPayOrderRequest parameterRequest = new PagingQueryPayOrderRequest();
		//用户ID
		parameterRequest.setUserId("9b9fbaa569f44620bc1a2ee6869d1bb2");
		//商户号
		parameterRequest.setMerchantId("523578740114980864");
		//查询类型
		parameterRequest.setQueryType(QueryTypeEnum.WAIT_REIMBURSEMENT.getCode());
		//当前页数
		parameterRequest.setPageNo(1);
		//查询笔数
		parameterRequest.setPageSize(100);
        WoopayResponse response = woopayClient.execute(parameterRequest);
		PagingQueryPayOrderResponse pagingQueryPayOrderResponse = (PagingQueryPayOrderResponse) response.getData();
		log.info("应答数据:[{}]", JSONUtil.toJsonStr(pagingQueryPayOrderResponse));
    }
}