package com.sunyard.woopay.test;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.api.WoopayClient;
import com.sunyard.woopay.api.WoopayResponse;
import com.sunyard.woopay.api.request.*;
import com.sunyard.woopay.common.core.util.DateUtils;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.math.BigDecimal;

@Slf4j
//@SpringBootTest
@RunWith(SpringRunner.class)
@SpringBootTest(classes = WoopayPayTestApplication.class)
public class WoopayPayTestApplicationTest {
    //@BeforeEach
    //void setUp() {
    //}
	//
    //@AfterEach
    //void tearDown() {
    //}

    @Autowired
    private WoopayClient woopayClient;

	/**
	 * 订单预创建
	 * @throws Exception
	 */
	@Test
	public void precreatePayOrderTest() throws Exception {
		PrecreatePayOrderRequest payOrderRequest = new PrecreatePayOrderRequest();
		String reqOrdId = DateUtils.getDateTime();
		payOrderRequest.setOutOrderId("outOrderId_"+reqOrdId);
		payOrderRequest.setBizChannel("00");
		payOrderRequest.setBizScenes("01");
		payOrderRequest.setDevcInfo("{\"ip\":\"www.devcInfo.com\"}");
		payOrderRequest.setReturnUrl("http://www.baidu.com");
		payOrderRequest.setQuitUrl("http://www.baidu.com");
		payOrderRequest.setNotifyUrl("http://10.204.63.156:6062/wechatTest/notify");
		payOrderRequest.setOverTime("60");
		payOrderRequest.setCustomerId("10002");
		PrecreatePayOrderRequest.PrecreatePayOrderReqOrderInfoDto orderInfoDto = new PrecreatePayOrderRequest.PrecreatePayOrderReqOrderInfoDto();
		orderInfoDto.setSubject("subject-test");
		orderInfoDto.setMerchantId("20000");
		orderInfoDto.setInAcctNo("zhangbu_01");
		orderInfoDto.setSumAmt(new BigDecimal(100));
		orderInfoDto.setDisableStg("测试商品");
		payOrderRequest.setOrderInfo(orderInfoDto);
		payOrderRequest.setMerchantRemark("{\"version\":\"1.0\"}");
		PrecreatePayOrderRequest.ScenesInfoDto scenesInfoDto = new PrecreatePayOrderRequest.ScenesInfoDto();
		scenesInfoDto.setStoreId("mendian_001");
		scenesInfoDto.setStoreName("store001");
		payOrderRequest.setScenesInfo(scenesInfoDto);
		payOrderRequest.validateParam();
		WoopayResponse response = woopayClient.execute(payOrderRequest);
		System.out.println("应答数据：" + JSONUtil.toJsonStr(response));
	}

	/**
	 * 订单查询
	 * @throws Exception
	 */
	@Test
	public void queryPayOrderRequest() throws Exception {
		QueryPayOrderRequest queryPayOrderRequest = new QueryPayOrderRequest();
		queryPayOrderRequest.setOutOrderId("13482397402349208");
		queryPayOrderRequest.setOrderId("519283276116918272");
		WoopayResponse response = woopayClient.execute(queryPayOrderRequest);
		System.out.println("应答数据：" + JSONUtil.toJsonStr(response));
	}

	/**
	 * 订单退款
	 * @throws Exception
	 */
	@Test
	public void refundOrderRequest() throws Exception {
		RefundOrderRequest refundOrderRequest = new RefundOrderRequest();
		refundOrderRequest.setSource("01");
		refundOrderRequest.setOperatorId("1000001");
		refundOrderRequest.setOperatorName("xxxxxxxx");
		refundOrderRequest.setOrderId("519283276116918272");
		refundOrderRequest.setOutOrderId("13482397402349208");
		refundOrderRequest.setOutRfndOrdId("20211204000001");
		refundOrderRequest.setNotifyUrl("http://www.sunyard.com");
		refundOrderRequest.setReason("因为想退款，所以就退款");
		WoopayResponse response = woopayClient.execute(refundOrderRequest);
		System.out.println("应答数据：" + JSONUtil.toJsonStr(response));
	}

	/**
	 * 订单退款查询
	 * @throws Exception
	 */
	@Test
	public void queryRefundOrderRequest() throws Exception {
		QueryRefundOrderRequest queryRefundOrderRequest = new QueryRefundOrderRequest();
		queryRefundOrderRequest.setRfndOrdId("519283276116918272");
		queryRefundOrderRequest.setOutRfndOrdId("20211204000001");
		WoopayResponse response = woopayClient.execute(queryRefundOrderRequest);
		System.out.println("应答数据：" + JSONUtil.toJsonStr(response));
	}

	/**
	 * 电子账簿查询
	 * @throws Exception
	 */
	@Test
	public void QueryAcctRequest() throws Exception {
		QueryAcctRequest queryAcctRequest = new QueryAcctRequest();
		queryAcctRequest.setBlngSrcId("mch_20210415092633");
		queryAcctRequest.setBlngSrcTp("M");
		queryAcctRequest.setType("01");
		WoopayResponse response = woopayClient.execute(queryAcctRequest);
		System.out.println("应答数据：" + JSONUtil.toJsonStr(response));
	}

	/**
	 * 机构绑定银行账户查询
	 * @throws Exception
	 */
	@Test
	public void queryBankacctRequest() throws Exception {
		QueryBankacctRequest queryBankacctRequest = new QueryBankacctRequest();
		queryBankacctRequest.setBlngSrcId("mch_20210415092633");
		queryBankacctRequest.setBlngSrcTp("M");
		WoopayResponse response = woopayClient.execute(queryBankacctRequest);
		System.out.println("应答数据：" + JSONUtil.toJsonStr(response));
	}

	/**
	 * 提现
	 * @throws Exception
	 */
	@Test
	public void acctWithdrawRequest() throws Exception {
		AcctWithdrawRequest acctWithdrawRequest = new AcctWithdrawRequest();
		acctWithdrawRequest.setBlngSrcId("mch_20210415092633");
		acctWithdrawRequest.setBlngSrcTp("M");
		acctWithdrawRequest.setOutWithdrawId("1111");
		acctWithdrawRequest.setAcctNo("00001");
		acctWithdrawRequest.setAmt(new BigDecimal(1000));
		acctWithdrawRequest.setBkAcctId("000001");
		WoopayResponse response = woopayClient.execute(acctWithdrawRequest);
		System.out.println("应答数据：" + JSONUtil.toJsonStr(response));
	}

	/**
	 * 提现查询
	 * @throws Exception
	 */
	@Test
	public void queryWithdrawRequest() throws Exception {
		QueryWithdrawRequest queryWithdrawRequest = new QueryWithdrawRequest();
		queryWithdrawRequest.setWithdrawId("000001");
		queryWithdrawRequest.setOutWithdrawId("000001");
		WoopayResponse response = woopayClient.execute(queryWithdrawRequest);
		System.out.println("应答数据：" + JSONUtil.toJsonStr(response));
	}

	/**
	 * 对账单下载
	 * @throws Exception
	 */
	@Test
	public void downloadBillRequest() throws Exception {
		DownloadBillRequest downloadBillRequest = new DownloadBillRequest();
		downloadBillRequest.setMerchantId("000001");
		downloadBillRequest.setChkDate("20211203");
		downloadBillRequest.setAcctNo("000001");
		WoopayResponse response = woopayClient.execute(downloadBillRequest);
		System.out.println("应答数据：" + JSONUtil.toJsonStr(response));
	}




    @Test
    public void generalPay() throws Exception {
        DemoRequest content = new DemoRequest();
        String reqOrdId = DateUtils.getDateTime();
        content.setReqOrdId(reqOrdId);
//		content.setBizFeeType("01");//
        content.setPlatName("32");
        content.setNotifyUrl("http://10.204.63.156:6062/wechatTest/notify");
        content.setOverTime("1440");
        content.setQuitUrl("https://www.xiaomi.com");
        content.setReturnUrl("http://www.baidu.com");
        DemoRequest.SceneInfo sceneInfo = new DemoRequest.SceneInfo();
        sceneInfo.setAppType("03");//应用类型 01-app  02-公众号 03-小程序  04-生活号 05-电脑网站 06-手机网站
        sceneInfo.setBizType("A");//A-线上支付 （默认） B-线下支付
        sceneInfo.setSettleType("D");//D-担保交易(默认)  C-即时到账
        sceneInfo.setTerminalType("B");//终端类型 A-pc端 B-手机端 C-ipad端;
        sceneInfo.setTerninalIp("10.0.27.0");
        content.setSceneInfoDto(sceneInfo);
        DemoRequest.OrderInfo orderInfo = new DemoRequest.OrderInfo();
        String mchOrdId = "mch_" + reqOrdId;
        orderInfo.setMchOrdId(mchOrdId);
        orderInfo.setMchFeeType("01");
        orderInfo.setTotalAmt(new BigDecimal("1.00"));
        orderInfo.setSubject("10");
        orderInfo.setDescription("普通支付订单创建测试");
        orderInfo.setSellerId("2021001");
        orderInfo.setRemark("备注1");
        content.setGeneralOrderInfoDto(orderInfo);
        content.setPayerInfoDto(new DemoRequest.PayerInfoDto("2021002"));
        WoopayResponse response = woopayClient.execute(content);
        System.out.println("应答数据：" + JSONUtil.toJsonStr(response));
    }
}