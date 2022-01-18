package com.sunyard.woopay.test;

import cn.hutool.core.lang.Assert;
import cn.hutool.json.JSONObject;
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
     * 用户订单列表查询-查询所有待还款
     *
     * @throws Exception
     */
    @Test
    public void pagingQueryPayOrderRequest() throws Exception {
        PagingQueryPayOrderRequest parameterRequest = new PagingQueryPayOrderRequest();
        //用户ID
        parameterRequest.setUserId("3b5b884183cd4a059f06854923def918");
        //商户号
        parameterRequest.setMerchantId("523578740114980864");
        //查询类型
        parameterRequest.setQueryType(QueryTypeEnum.QUERY_REPAY_ALL.getCode());
        //当前页数
        parameterRequest.setPageNo(1);
        //查询笔数
        parameterRequest.setPageSize(100);
        WoopayResponse response = woopayClient.execute(parameterRequest);
        PagingQueryPayOrderResponse pagingQueryPayOrderResponse = (PagingQueryPayOrderResponse) response.getData();
        Assert.notNull(pagingQueryPayOrderResponse, "查询所有待还款出现异常");
        Assert.notEmpty(pagingQueryPayOrderResponse.getOrderInfoList(), "未查询到数据");
        log.info("应答数据:[{}]", JSONUtil.toJsonStr(pagingQueryPayOrderResponse));

    }

    @Test
    public void pagingQueryPayOrderRequestNoMchnt() throws Exception {
        PagingQueryPayOrderRequest parameterRequest = new PagingQueryPayOrderRequest();
        //用户ID
        parameterRequest.setUserId("3b5b884183cd4a059f06854923def918");
        //查询类型
        parameterRequest.setQueryType(QueryTypeEnum.QUERY_REPAY_ALL.getCode());
        //当前页数
        parameterRequest.setPageNo(1);
        //查询笔数
        parameterRequest.setPageSize(100);
        WoopayResponse response = woopayClient.execute(parameterRequest);
        PagingQueryPayOrderResponse pagingQueryPayOrderResponse = (PagingQueryPayOrderResponse) response.getData();
        Assert.notNull(pagingQueryPayOrderResponse, "查询所有待还款出现异常");
        log.info("应答数据:[{}]", JSONUtil.toJsonStr(pagingQueryPayOrderResponse));

    }

    @Test
    public void pagingQueryPayOrderRequestNoPage() throws Exception {
        PagingQueryPayOrderRequest parameterRequest = new PagingQueryPayOrderRequest();
        //用户ID
        parameterRequest.setUserId("3b5b884183cd4a059f06854923def918");
        //查询类型
        parameterRequest.setQueryType(QueryTypeEnum.QUERY_REPAY_ALL.getCode());
        WoopayResponse response = woopayClient.execute(parameterRequest);
        PagingQueryPayOrderResponse pagingQueryPayOrderResponse = (PagingQueryPayOrderResponse) response.getData();
        Assert.notNull(pagingQueryPayOrderResponse, "查询所有待还款出现异常");
        log.info("应答数据:[{}]", JSONUtil.toJsonStr(pagingQueryPayOrderResponse));
    }

    @Test
    public void pagingQueryPayOrderRequestNoPageNo() throws Exception {
        PagingQueryPayOrderRequest parameterRequest = new PagingQueryPayOrderRequest();
        //用户ID
        parameterRequest.setUserId("3b5b884183cd4a059f06854923def918");
        //查询类型
        parameterRequest.setQueryType(QueryTypeEnum.QUERY_REPAY_ALL.getCode());
        //查询笔数
        parameterRequest.setPageSize(100);
        WoopayResponse response = woopayClient.execute(parameterRequest);
        PagingQueryPayOrderResponse pagingQueryPayOrderResponse = (PagingQueryPayOrderResponse) response.getData();
        Assert.notNull(pagingQueryPayOrderResponse, "查询所有待还款出现异常");
        log.info("应答数据:[{}]", JSONUtil.toJsonStr(pagingQueryPayOrderResponse));
    }

    @Test
    public void pagingQueryPayOrderRequestNoPageSize() throws Exception {
        PagingQueryPayOrderRequest parameterRequest = new PagingQueryPayOrderRequest();
        //用户ID
        parameterRequest.setUserId("3b5b884183cd4a059f06854923def918");
        //查询类型
        parameterRequest.setQueryType(QueryTypeEnum.QUERY_REPAY_ALL.getCode());
        //当前页数
        parameterRequest.setPageNo(1);
        WoopayResponse response = woopayClient.execute(parameterRequest);
        PagingQueryPayOrderResponse pagingQueryPayOrderResponse = (PagingQueryPayOrderResponse) response.getData();
        Assert.notNull(pagingQueryPayOrderResponse, "查询所有待还款出现异常");
        log.info("应答数据:[{}]", JSONUtil.toJsonStr(pagingQueryPayOrderResponse));
    }

    @Test
    public void pagingQueryPayOrderRequestPageNoIsNegative() throws Exception {
        PagingQueryPayOrderRequest parameterRequest = new PagingQueryPayOrderRequest();
        //用户ID
        parameterRequest.setUserId("3b5b884183cd4a059f06854923def918");
        //查询类型
        parameterRequest.setQueryType(QueryTypeEnum.QUERY_REPAY_ALL.getCode());
        //当前页数
        parameterRequest.setPageNo(-1);
        WoopayResponse response = woopayClient.execute(parameterRequest);
        PagingQueryPayOrderResponse pagingQueryPayOrderResponse = (PagingQueryPayOrderResponse) response.getData();
        Assert.notNull(pagingQueryPayOrderResponse, "查询所有待还款出现异常");
        log.info("应答数据:[{}]", JSONUtil.toJsonStr(pagingQueryPayOrderResponse));
    }

    @Test
    public void queryAll() throws Exception {
        PagingQueryPayOrderRequest parameterRequest = new PagingQueryPayOrderRequest();
        //用户ID
        parameterRequest.setUserId("3b5b884183cd4a059f06854923def918");
        //商户号
        parameterRequest.setMerchantId("523578740114980864");
        //查询类型
        parameterRequest.setQueryType(QueryTypeEnum.QUERY_ALL.getCode());
        //当前页数
        parameterRequest.setPageNo(1);
        //查询笔数
        parameterRequest.setPageSize(100);
        WoopayResponse response = woopayClient.execute(parameterRequest);
        PagingQueryPayOrderResponse pagingQueryPayOrderResponse = (PagingQueryPayOrderResponse) response.getData();
        log.info("应答数据:[{}]", JSONUtil.toJsonStr(pagingQueryPayOrderResponse));
    }


    @Test
    public void waitPayment() throws Exception {
        PagingQueryPayOrderRequest parameterRequest = new PagingQueryPayOrderRequest();
        //用户ID
        parameterRequest.setUserId("3b5b884183cd4a059f06854923def918");
        //商户号
        parameterRequest.setMerchantId("523578740114980864");
        //查询类型
        parameterRequest.setQueryType(QueryTypeEnum.WAIT_PAYMENT.getCode());
        //当前页数
        parameterRequest.setPageNo(1);
        //查询笔数
        parameterRequest.setPageSize(100);
        WoopayResponse response = woopayClient.execute(parameterRequest);
        PagingQueryPayOrderResponse pagingQueryPayOrderResponse = (PagingQueryPayOrderResponse) response.getData();
        log.info("应答数据:[{}]", JSONUtil.toJsonStr(pagingQueryPayOrderResponse));
    }

    @Test
    public void queryRepayDays() throws Exception {
        PagingQueryPayOrderRequest parameterRequest = new PagingQueryPayOrderRequest();
        //用户ID
        parameterRequest.setUserId("3b5b884183cd4a059f06854923def918");
        //商户号
        parameterRequest.setMerchantId("523578740114980864");
        //查询类型
        parameterRequest.setQueryType(QueryTypeEnum.QUERY_REPAY_DAYS.getCode());
        //当前页数
        parameterRequest.setPageNo(1);
        //查询笔数
        parameterRequest.setPageSize(100);
        WoopayResponse response = woopayClient.execute(parameterRequest);
        PagingQueryPayOrderResponse pagingQueryPayOrderResponse = (PagingQueryPayOrderResponse) response.getData();
        log.info("应答数据:[{}]", JSONUtil.toJsonStr(pagingQueryPayOrderResponse));
    }

    @Test
    public void completed() throws Exception {
        PagingQueryPayOrderRequest parameterRequest = new PagingQueryPayOrderRequest();
        //用户ID
        parameterRequest.setUserId("3b5b884183cd4a059f06854923def918");
        //商户号
        parameterRequest.setMerchantId("523578740114980864");
        //查询类型
        parameterRequest.setQueryType(QueryTypeEnum.COMPLETED.getCode());
        //当前页数
        parameterRequest.setPageNo(1);
        //查询笔数
        parameterRequest.setPageSize(100);
        WoopayResponse response = woopayClient.execute(parameterRequest);
        PagingQueryPayOrderResponse pagingQueryPayOrderResponse = (PagingQueryPayOrderResponse) response.getData();
        log.info("应答数据:[{}]", JSONUtil.toJsonStr(pagingQueryPayOrderResponse));
    }

    @Test
    public void overdue() throws Exception {
        PagingQueryPayOrderRequest parameterRequest = new PagingQueryPayOrderRequest();
        //用户ID
        parameterRequest.setUserId("3b5b884183cd4a059f06854923def918");
        //商户号
        parameterRequest.setMerchantId("523578740114980864");
        //查询类型
        parameterRequest.setQueryType(QueryTypeEnum.OVERDUE.getCode());
        //当前页数
        parameterRequest.setPageNo(1);
        //查询笔数
        parameterRequest.setPageSize(100);
        WoopayResponse response = woopayClient.execute(parameterRequest);
        PagingQueryPayOrderResponse pagingQueryPayOrderResponse = (PagingQueryPayOrderResponse) response.getData();
        log.info("应答数据:[{}]", JSONUtil.toJsonStr(pagingQueryPayOrderResponse));
    }


    public static void main2(String[] args) {
        String contentJson = "{\"eventId\":\"EventId_00001\",\"eventParam\":{\"address\":\"https://api.weixin.qq.com/cgi-bin/message/subscribe/send\",\"signKey\":\"\",\"templateParam\":{\"value\":\"594564654465465465465\"}}}";
        JSONObject jsonObject = JSONUtil.parseObj(contentJson);
        //获取加密字段名
        String encryptColumn = "eventParam.templateParam.value";
        JSONObject lastObj = null;
        String last = null;
        //开始加密
        if (encryptColumn.contains(".")) {
            //加密字段不在json最外层
            String[] arr = encryptColumn.split("\\.");
            last = arr[arr.length - 1];
            lastObj = readLastObj(jsonObject, arr);
        } else {
            lastObj = jsonObject;
            last = encryptColumn;
        }
        log.info("read:{}", lastObj.getStr(last));
        lastObj.set(last, "abc0");
        log.info("write:{}", jsonObject.toString());
    }

    private static JSONObject readLastObj(JSONObject jsonObject, String[] arr) {
        JSONObject result = jsonObject;
        for (int i = 0; i < arr.length - 1; i++) {
            if (result.containsKey(arr[i])) {
                if (i < arr.length - 1) {
                    //未到json报文指定目录层级
                    result = result.getJSONObject(arr[i]);
                }
            }
        }
        return result;
    }
}