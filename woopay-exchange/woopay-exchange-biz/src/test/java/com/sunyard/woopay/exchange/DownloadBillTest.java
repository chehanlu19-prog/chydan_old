package com.sunyard.woopay.exchange;

import cn.hutool.core.codec.Base64;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.FileUtils;
import org.springframework.util.Base64Utils;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * @author wd
 * @program: woopay
 * @description:
 * @date 2021-06-01 17:04:24
 * @Version 1.0
 */
public class DownloadBillTest {
    public static void main(String[] args) throws IOException {
        String apiUrl = "http://localhost:8001/exchange/bill/download";
        Map<String, Object> request = new HashMap<>();

        //最外层参数值
        Map<String, Object> bizContent = new HashMap<>();

        bizContent.put("organId", "523578740114980864");//
        bizContent.put("fileType", "01");//
		bizContent.put("billDate", "20220320");//

        //最外层参数
        request.put("reqDate", DateUtils.getDate());
        request.put("reqTime", DateUtils.getTime());
        request.put("signType", "md5");
        request.put("version", "1.0");
        request.put("bizSysId", "0001");
        request.put("transCode", "0001");
        request.put("sourceType", "M");
        request.put("sourceId", "123456");
        request.put("sign", "0001");
		request.put("bizContent", Base64.encode(bizContent.toString().getBytes()));
        request.put("bizContent", JSONUtil.toJsonStr(bizContent));
        System.out.println("请求参数:" + JSONObject.toJSON(request));
        String respMsg = HttpTools.doPost(apiUrl, JSON.toJSONString(request));
        System.out.println("响应结果:" + respMsg);
        System.out.println("=========================================测试解析数据并生成相关对账文件===============================");
        JSONObject respJson = JSON.parseObject(respMsg);
        if (!"10000".equals(respJson.getString("code"))) {
            return;
        }
        JSONObject data = respJson.getJSONObject("data");
        String localUrl = "/home/download/bills/tempBill/" + data.getString("fileName");
        String fileData = data.getString("fileData");

        byte[] fileBytes = Base64Utils.decodeFromUrlSafeString(fileData);
        FileUtils.writeBytesToFile(localUrl, fileBytes);
        System.out.println("对账单文件生成完毕！");

    }
}
