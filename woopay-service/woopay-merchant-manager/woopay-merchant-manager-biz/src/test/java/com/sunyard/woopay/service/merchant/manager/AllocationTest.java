package com.sunyard.woopay.service.merchant.manager;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.service.account.dto.detail.TransferParam;
import com.sunyard.woopay.service.account.dto.detail.info.Extra;
import com.sunyard.woopay.service.account.dto.detail.info.ProductInfo;
import com.sunyard.woopay.service.account.dto.provide.trade.SeparateAccountProvideReqDto;
import com.sunyard.woopay.service.merchant.manager.service.SeparateAccountService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Created by Administrator on 2021/7/2 0002.
 */
@RunWith(SpringJUnit4ClassRunner.class)
@SpringBootTest(classes = WoopayMerchantApplication.class)
public class AllocationTest {

    @Autowired
    private SeparateAccountService separateAccountService;

    @Test
    public void allocation(){
        SeparateAccountProvideReqDto provideReqDto = new SeparateAccountProvideReqDto();
        provideReqDto.setReqOrderId("202108120000112");
        provideReqDto.setPayBalanceAcctId("2004260279121940556");
        provideReqDto.setPassword("3333");
        // 分账信息
        List<TransferParam> transferParams = new ArrayList<>();
        TransferParam transferParam = new TransferParam();
        transferParam.setAmount(new BigDecimal("30"));
        transferParam.setRecvBalanceId("2004234471106484250");// 2004188111980599348
        transferParam.setMetadata(null);
        // 扩展参数
        String extraStr = "{\"productInfos\": [{\"orderNo\": \"merge_A20210702142348\", \"orderAmount\": 1.0, \"productName\": \"70991317668200448\", \"productCount\": \"1\"}]}";
//        String extraJsonStr = JSONObject.toJSONString(vAcctTransferLog.getExtra());
//        String extraStr = extraJsonStr.replace("\\", "").substring(1, extraJsonStr.replace("\\", "").length() - 1);
        JSONArray extraDetailsArray = JSONObject.parseObject(extraStr).getJSONArray("productInfos");
        Extra extra = new Extra();
        List<ProductInfo> productInfos = new ArrayList<>();
        if(null != extraDetailsArray){
            productInfos  = JSON.parseArray(extraDetailsArray.toJSONString(), ProductInfo.class);
        }
        extra.setProductInfos(productInfos);
        transferParam.setExtra(extra);
        transferParams.add(transferParam);
        provideReqDto.setTransferParams(transferParams);

        ResponseDto responseDto = separateAccountService.create(provideReqDto);
        System.out.println(JSONObject.toJSON(responseDto));
    }
}
