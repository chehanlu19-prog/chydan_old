package com.sunyard.woopay.exchange;

import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.security.service.SignService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

/**
 * @author wd
 * @program: woopay
 * @description: 合单支付测试
 * @date 2021-03-05 10:45:21
 * @Version 1.0
 */
@RunWith(SpringJUnit4ClassRunner.class)
@SpringBootTest(classes = WoopayExchangeApplication.class)
public class MergePayTest {

    @Autowired
    private SignService signService;

    @Test
    public void test() {
		String apiUrl = "http://117.187.201.107:8781/trade/merge/firstCreate";//电商支付测试环境外网
//		String apiUrl = "http://122.224.86.99:8781/trade/merge/firstCreate";
//        String apiUrl = "http://localhost:8083/trade/merge/firstCreate";

        JSONObject request = new JSONObject();

        //1.合单支付
        JSONObject orderInfo = new JSONObject();
        //最外层参数值
        JSONObject bizContent = new JSONObject();

        JSONArray subOrders = new JSONArray();
        JSONObject subOrder1 = new JSONObject();
        subOrder1.put("sellerId", "888880000004");
        subOrder1.put("mchOrdId", "999999999999990209");
        subOrder1.put("ordAmt", "1111111.11");
        subOrder1.put("description", "商品简单描述");
        subOrder1.put("remark", "备注数据");


        JSONObject subOrder2 = new JSONObject();
        subOrder2.put("sellerId", "888322234004");
        subOrder2.put("mchOrdId", "8888888888888880209");
        subOrder2.put("ordAmt", "2222222.22");
        subOrder2.put("description", "商品简单描述");
        subOrder2.put("remark", "备注数据");

        JSONObject subOrder3 = new JSONObject();
        subOrder3.put("sellerId", "888322234006");
        subOrder3.put("mchOrdId", "6666666666666660209");
        subOrder3.put("ordAmt", "2333333.33");
        subOrder3.put("description", "商品简单描述");
        subOrder3.put("remark", "备注数据");

        JSONObject subOrder4 = new JSONObject();
        subOrder4.put("sellerId", "888322234007");
        subOrder4.put("mchOrdId", "5555555555555550209");
        subOrder4.put("ordAmt", "4333333.33");
        subOrder4.put("description", "商品简单描述");
        subOrder4.put("remark", "备注数据");

        subOrders.add(subOrder1);
        subOrders.add(subOrder2);
        subOrders.add(subOrder3);
        subOrders.add(subOrder4);


        orderInfo.put("subject", "合单支付订单测试");
        orderInfo.put("totalAmt", "9999999.99");
        orderInfo.put("subOrders", subOrders);


        JSONObject payerInfoDto = new JSONObject();
        payerInfoDto.put("payerId", "88888000000004");

        JSONObject sceneInfoDto = new JSONObject();
        sceneInfoDto.put("bizType", "A");


        sceneInfoDto.put("terminalType", "B");
        sceneInfoDto.put("appType", "01");
        sceneInfoDto.put("settleType", "D");
        sceneInfoDto.put("terninalIp", "172.16.16.101");

        bizContent.put("reqOrdId", "orderId_000000000000000000209");//请求订单号
        bizContent.put("sceneInfoDto", sceneInfoDto);
        bizContent.put("orderInfo", orderInfo);
        bizContent.put("returnUrl", "www.returnUrl.com");
        bizContent.put("quitUrl", "www.quitUrl.com");
        bizContent.put("notifyUrl", "www.notifyUrl.com");
        bizContent.put("payerInfoDto", payerInfoDto);
        bizContent.put("overTime", "180");

        request.put("reqDate", DateUtils.getDate());
        request.put("reqTime", DateUtils.getTime());
        request.put("signType", "RSA2");
        request.put("version", "1.0");
        request.put("bizSysId", "0001");
        request.put("transCode", "0001");
        request.put("bizContent", bizContent);

//        String sign = signService.signRequest(request, "sign", "MIIEvQIBADANBgkqhkiG9w0BAQEFAASCBKcwggSjAgEAAoIBAQCcW/MCgE9ELqPJoH04MXlqXZ48OV1Lv2Kj76jrHwSxrywvRkEBvad4GZIfw3P3xOWezC94lzwkxfDbaISIbDGjSV9+5STVtSzl61+HgJmB2oa4s/a7wzuoeRVhaE59/ND4K5ZICqCX1wedNCyQtxME0Dqyr+ZsBrOtjDy0ODAvqfddScouBUt6YsCgF+T2GSrtKr0Ap8THAhZHciS/NP9+ePJjSkpr3Tt1nyfZPUcVYueKii5f1SXgkYNTukA2s5/CHKNEY7UqUYK8xx4k5Q+XyIKf3Yreb3mr0snzD+XSN6g11flTUcMy+z/DnQXISltxt0N4o4IKUNzDNLGfEydDAgMBAAECggEAM0y/uCxc1WPv/PEY5FznFwzMI7o2b+nE9UBmTW4J3jo45vHH1khhL7hEBwPbgokpRSZ81LXZ177RvUrXYOMOjiI+oKWRpkQhDPZii1SYCNCnruXsp8HwSuAfMaxFRHS0Ixg54D0MX4T/TIaXsItARC4FdCbeFMdGIESIjiB5PsmjilLEork2MogAicgEOP6FjuUNd6Ht7kZI07wPMnImTm2OOJmirUF4hkNKN9JB+81AJ8VIRuboEpnGSJ43NFQnN0WQI8Eo0EtqDXJR4+P+L9cDLRX565BfPX+PuLJYRiQMr7n7kbxE5hveKWZR02fbeA2LtZuegXmvnQ2+YoRgAQKBgQDUL3qYHGnRdFOe9ZmWxI8Iukm4P0+btJrgIvGsKoGGHeKLDQPvW2Q1xZSnQLgafnaWe7oLF+B0iJUZPLFdEm40VWnY2B59MjN12CZmMCYLaNwjsVN/ljxLGRkFbOqURqyXquubqd22rRRIwbkUimoy5+c8YfT7/R2liEErrE2oAQKBgQC8pWNjb8LBS5ZGMh5R/cmuN/3BSdcnVMmo8FHcQDN0CV3kA298uTmK8PpUFBLbOWA7kUjEe/6D8MmpO+nEdzcRCsZ3WhYo7TuSoiQYiLCb/DCmmpzqMG6tifQRbs86QF2fOalwjEkuJAbej7svlYfIVwitu7R/wJJUpxyhBOgvQwKBgQC0E+dzmQmlnZgqXD4RWpgZzCAsom6pssmOV5nLh/eNH2fYox8n0ORnTlwu5hpZQeLbK/5k08rGm/QOCxhr6OxmteazBhg6IJTT+rH8H/jpzgCmuiQnMBXTlmVJ2XnshV6NCZ4T6kIkexev99lfuWkP8wiokmocQmEaz1yf+AegAQKBgAT4msDhDhHH6yLYaUIh3PGxWgeA6aGIs3O3OYEDVBfHs2ixyntP6jtGFGKo0MJkJawMLQ24csGJU9cY1BUwSwww63/zqMfVUI+RpD/dQkIqCCIrytzE//WkwADBmcZgMddjTpq/p6IGowO0Z+teFmDqIjlpy9zd9z0x1ihMF84/AoGAcBu3PKCgzt2vUR1umZ2VEg7Zbyul8cMkjdo+VwH61su5dST+jc/6Z97LhoGdErKRyPWz8IkqkTr5BH6ZIsGh6wcp2TLxCbhZhHr21d3WijTgmZjKZZ1YHSioa+wjY84Eb8oOCUBoltKatBbopDlDkYIAyY47zcCTGOE/eb/v2lg=");
        request.put("sign", "sign");


        String respMsg = HttpTools.doPost(apiUrl, request.toString());
        JSONObject respJson = JSONUtil.parseObj(respMsg);
        System.out.println("响应结果:" + respMsg);
        // 判断返回码
        if (!"10000".equals(respJson.get("code"))) {
            // 查看错误原因
            return;
        }

    }
}