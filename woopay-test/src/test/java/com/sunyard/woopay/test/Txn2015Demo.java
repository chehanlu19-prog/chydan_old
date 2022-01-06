package com.sunyard.woopay.test;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.api.WoopayClient;
import com.sunyard.woopay.api.WoopayResponse;
import com.sunyard.woopay.api.request.DownloadBillRequest;
import com.sunyard.woopay.api.response.DownloadBillResponse;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

@Slf4j
@RunWith(SpringRunner.class)
@SpringBootTest(classes = WoopayPayTestApplication.class)
public class Txn2015Demo {

    @Autowired
    private WoopayClient woopayClient;

    /**
     * 对账单下载
     * @throws Exception
     */
    @Test
    public void downloadBillRequest() throws Exception {
        DownloadBillRequest downloadBillRequest = new DownloadBillRequest();
        //商户主体号
        downloadBillRequest.setMerchantId("000001");
        //对账单日期
        downloadBillRequest.setChkDate("20211203");
        //账簿号
        downloadBillRequest.setAcctNo("000001");
        WoopayResponse response = woopayClient.execute(downloadBillRequest);
		DownloadBillResponse downloadBillResponse = (DownloadBillResponse) response.getData();
		log.info("应答数据:[{}]", JSONUtil.toJsonStr(downloadBillResponse));
    }
}