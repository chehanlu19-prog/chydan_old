package com.sunyard.woopay.test;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.api.WoopayClient;
import com.sunyard.woopay.api.WoopayResponse;
import com.sunyard.woopay.api.enums.QueryTypeEnum;
import com.sunyard.woopay.api.request.PagingQueryPayOrderRequest;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

@Slf4j
@RunWith(SpringRunner.class)
@SpringBootTest(classes = WoopayPayTestApplication.class)
public class PagingQueryPayOrderDemo {

    @Autowired
    private WoopayClient woopayClient;

    /**
     * 用户订单列表查询
     * @throws Exception
     */
    @Test
    public void pagingQueryPayOrderRequest() throws Exception {
		PagingQueryPayOrderRequest ParameterRequest = new PagingQueryPayOrderRequest();
		//用户ID
		ParameterRequest.setUserId("123456789");
		//查询类型
		ParameterRequest.setQueryType(QueryTypeEnum.QUERY_ALL.getCode());
		//当前页数
		ParameterRequest.setPageNo(1);
		//查询笔数
		ParameterRequest.setPageSize(100);
        WoopayResponse response = woopayClient.execute(ParameterRequest);
        System.out.println("应答数据：" + JSONUtil.toJsonStr(response));
    }
}