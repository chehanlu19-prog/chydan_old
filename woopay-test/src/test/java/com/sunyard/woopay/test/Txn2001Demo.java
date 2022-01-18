package com.sunyard.woopay.test;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.api.WoopayClient;
import com.sunyard.woopay.api.WoopayResponse;
import com.sunyard.woopay.api.dto.*;
import com.sunyard.woopay.api.enums.BizChannelEnum;
import com.sunyard.woopay.api.enums.BizScenesEnum;
import com.sunyard.woopay.api.enums.DisableStgEnum;
import com.sunyard.woopay.api.request.PrecreatePayOrderRequest;
import com.sunyard.woopay.api.response.PrecreatePayOrderResponse;
import com.sunyard.woopay.api.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

@Slf4j
@RunWith(SpringRunner.class)
@SpringBootTest(classes = WoopayPayTestApplication.class)
public class Txn2001Demo {

    @Autowired
    private WoopayClient woopayClient;


    /**
     * 订单预创建
     *
     * @throws Exception
     */
    @Test
    public void test() throws Exception {
        PrecreatePayOrderRequest payOrderRequest = new PrecreatePayOrderRequest();
        // 外部订单号
        String orderId = StringUtil.createId();
        log.info("订单号:{}", orderId);
        payOrderRequest.setOutOrderId(orderId);
        payOrderRequest.setBizChannel(BizChannelEnum.MCH_APP.getCode());
        payOrderRequest.setBizScenes(BizScenesEnum.ONLINE.getCode());
        payOrderRequest.setReturnUrl("http://www.baidu.com");
        payOrderRequest.setQuitUrl("http://www.baidu.com");
        payOrderRequest.setNotifyUrl("http://10.204.63.156:6062/payResult/notify");
        payOrderRequest.setOverTime("60");
        PrecreatePayOrderReqOrderInfoDto orderInfoDto = new PrecreatePayOrderReqOrderInfoDto();
        orderInfoDto.setSubject("测试");
        orderInfoDto.setMerchantId("523578740114980864");
        orderInfoDto.setInAcctNo("20001");
        orderInfoDto.setSumAmt("100");
        payOrderRequest.setCustomerId("535417519008120832");
        // 禁用分期标识
        orderInfoDto.setDisableStg(DisableStgEnum.NON_PROHIBITED_STAGING.getCode());
        payOrderRequest.setOrderInfo(orderInfoDto);
        // 商户备注字段需上传会员及历史消费信息
        payOrderRequest.setMerchantRemark(packMchRemark());
        ScenesInfoDto scenesInfoDto = new ScenesInfoDto();
        scenesInfoDto.setStoreId("10001");
        scenesInfoDto.setStoreName("上海路1号店");
        payOrderRequest.setScenesInfo(scenesInfoDto);
        // 商品列表字段

        payOrderRequest.setGoodInfoList(packGoodInfoList());
		//商品数量字段 非必传
		payOrderRequest.setQuantity("2");
        WoopayResponse response = woopayClient.execute(payOrderRequest);
        System.out.println("应答数据：" + JSONUtil.toJsonStr(response));
        PrecreatePayOrderResponse content = (PrecreatePayOrderResponse) response.getData();
        log.info("token:[{}]", readToken(content.getUrl()));
    }

    // data实际为前端页面解析
    private String readData(String url) throws UnsupportedEncodingException {
        String data = url.substring(url.indexOf("?data=") + 6);
        data = new String(Base64.getDecoder().decode(data.getBytes("UTF8")));
        return data;
    }

    private String readToken(String url) throws UnsupportedEncodingException {
        String data = readData(url);
        JSONObject jsonObject = JSONUtil.parseObj(data);
        return (String) jsonObject.get("token");
    }

    private List packGoodInfoList() throws UnsupportedEncodingException {
        // 商品列表
        List goodInfoList = new ArrayList();
        // 商品1
        JSONObject good = new JSONObject();
        // 品牌名称
        good.set("mrchntName", "耐克");
        // 商品名称
        good.set("goodName", "男运动鞋");
        // 商品图片
        good.set("goodImage", Base64.getEncoder().encodeToString("图片1.jpg".getBytes("UTF-8")));
        // 商品描述
        good.set("goodDesc", "绝对防水登山鞋38码");
        // 商品价格
        good.set("goodPrice", "499");
        // 商品2
        JSONObject good2 = new JSONObject();
        // 品牌名称
        good2.set("mrchntName", "耐克2");
        // 商品名称
        good2.set("goodName", "男运动鞋2");
        // 商品图片
        good2.set("goodImage", Base64.getEncoder().encodeToString("图片1.jpg".getBytes("UTF-8")));
        // 商品描述
        good2.set("goodDesc", "绝对防水登山鞋38码2");
        // 商品价格
        good2.set("goodPrice", "699");
        goodInfoList.add(good);
        goodInfoList.add(good2);
        return goodInfoList;
    }

    /**
     * 组装商户备注数据
     *
     * @return
     */
    private MerchantRemarkDto packMchRemark() {
        // 用户消费信息
        CustHstCspInfo custHstCspInfo = packCustHstCspInfo();
        // 用户会员信息
        MbrInfo mbrInfo = packMbrInfo();
        MerchantRemarkDto remark = new MerchantRemarkDto();
        remark.setCustHstCspInfo(custHstCspInfo);
        remark.setMbrInfo(mbrInfo);
        return remark;
    }

    private MbrInfo packMbrInfo() {
        MbrInfo mbrInfo = new MbrInfo();
        // 会员编号
        mbrInfo.setMbrId("20210000001");
        // 会员手机号
        mbrInfo.setMbrPhn("18900000001");
        // 会员注册时间
        mbrInfo.setMbrRegTime("20211203 143013");
        // 会员最后一次活跃时间
        mbrInfo.setMbrLastActTime("20211204 152811");
        return mbrInfo;
    }

    private CustHstCspInfo packCustHstCspInfo() {
        CustHstCspInfo info = new CustHstCspInfo();
        info.setIsExistHisTrans("1");
        // 客户上次消费时间
        info.setLastCspTime("20211204 132811");
        // 客户上次消费方式
        info.setLastCspMode("4");
        // 年消费频次
        info.setAnnCspCnt("8");
        return info;
    }


}