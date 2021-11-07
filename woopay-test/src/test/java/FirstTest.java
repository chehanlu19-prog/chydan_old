import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.api.WoopayClient;
import com.sunyard.woopay.api.WoopayResponse;
import com.sunyard.woopay.api.request.*;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.test.WoopayPayTestApplication;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * @Description 单元测试
 * @Author : zhangxin
 * @Date : 2021/1/29 16:44
 * @Version : 1.0
 */
@RunWith(SpringJUnit4ClassRunner.class)
@SpringBootTest(classes = WoopayPayTestApplication.class)
public class FirstTest {


    @Autowired
    private WoopayClient woopayClient;


    /**
     * 普通支付单元测试
     */
    @Test
    public void generalPay() {
		GeneralPayRequest content = new GeneralPayRequest();
		String reqOrdId = DateUtils.getDateTime();
		content.setReqOrdId(reqOrdId);
//		content.setBizFeeType("01");//
		content.setPlatName("32");
		content.setNotifyUrl("http://10.204.63.156:6062/wechatTest/notify");
		content.setOverTime("1440");
		content.setQuitUrl("https://www.xiaomi.com");
		content.setReturnUrl("http://www.baidu.com");
		GeneralPayRequest.SceneInfo sceneInfo = new GeneralPayRequest.SceneInfo();
		sceneInfo.setAppType("03");//应用类型 01-app  02-公众号 03-小程序  04-生活号 05-电脑网站 06-手机网站
		sceneInfo.setBizType("A");//A-线上支付 （默认） B-线下支付
		sceneInfo.setSettleType("D");//D-担保交易(默认)  C-即时到账
		sceneInfo.setTerminalType("B");//终端类型 A-pc端 B-手机端 C-ipad端;
		sceneInfo.setTerninalIp("10.0.27.0");
		content.setSceneInfoDto(sceneInfo);
		GeneralPayRequest.OrderInfo orderInfo = new GeneralPayRequest.OrderInfo();
		String mchOrdId = "mch_"+reqOrdId;
		orderInfo.setMchOrdId(mchOrdId);
		orderInfo.setMchFeeType("01");
		orderInfo.setTotalAmt(new BigDecimal("1.00"));
		orderInfo.setSubject("10");
		orderInfo.setDescription("普通支付订单创建测试");
		orderInfo.setSellerId("2021001");
		orderInfo.setRemark("备注1");
		content.setGeneralOrderInfoDto(orderInfo);
		content.setPayerInfoDto(new GeneralPayRequest.PayerInfoDto("2021002"));
		WoopayResponse response = woopayClient.execute(content);
		System.out.println("应答数据："+JSONUtil.toJsonStr(response));
    }

	/**
	 * 普通支付订单唤醒单元测试（测试通过）
	 */
	@Test
	public void wakeGeneralPay() {
		GeneralPayWakeRequest content = new GeneralPayWakeRequest();
		content.setReqOrdId("20210729100027");
		content.setOverTime("1440");
		content.setNotifyUrl("http://10.204.63.156:6062/wechatTest/notify");
		content.setOverTime("1440");
		content.setQuitUrl("https://www.xiaomi.com");
		content.setReturnUrl("http://122.224.86.99:8781/#/");
		GeneralPayWakeRequest.SceneInfo sceneInfo = new GeneralPayWakeRequest.SceneInfo();
		sceneInfo.setAppType("01");//应用类型 01-app  02-公众号 03-小程序  04-生活号 05-电脑网站 06-手机网站
		sceneInfo.setBizType("A");
		sceneInfo.setSettleType("D");
		sceneInfo.setTerminalType("B");//终端类型 A-pc端 B-手机端 C-ipad端;

		content.setSceneInfoDto(sceneInfo);
		GeneralPayWakeRequest.OrderInfo orderInfo = new GeneralPayWakeRequest.OrderInfo();
		orderInfo.setMchOrdId("mch_20210729100027");
		orderInfo.setTotalAmt(new BigDecimal("1"));
		orderInfo.setSubject("供应链支付测试");
		orderInfo.setDescription("普通支付订单唤醒测试");
		orderInfo.setSellerId("2021001");
		orderInfo.setRemark("备注1");
		content.setGeneralOrderInfoDto(orderInfo);
		content.setPayerInfoDto(new GeneralPayWakeRequest.PayerInfoDto("2021002"));
		WoopayResponse response = woopayClient.execute(content);
		System.out.println("应答数据："+JSONUtil.toJsonStr(response));
	}

	/**
	 * 合单支付单元测试(测试通过)
	 */
	@Test
	public void mergePay() {
		MergePayRequest content = new MergePayRequest();
		String seqId = DateUtils.getDateTime();
		content.setReqOrdId(seqId);
		content.setNotifyUrl("http://172.16.0.170:6062/wechatTest/notify");
//		content.setNotifyUrl("http://t7vmqu.natappfree.cc/shop/api/notice/pay/platorder");
		content.setOverTime("1440");
		content.setQuitUrl("https://quitUrl.com");
		content.setReturnUrl("http://122.224.86.99:8781/#/");
		MergePayRequest.SceneInfoDto sceneInfo = new MergePayRequest.SceneInfoDto();
		sceneInfo.setAppType("05");
		sceneInfo.setBizType("A");
		sceneInfo.setSettleType("D");
		sceneInfo.setTerminalType("A");
		content.setSceneInfoDto(sceneInfo);
		MergePayRequest.MergeOrderInfoDto mergeOrderInfo = new MergePayRequest.MergeOrderInfoDto();
		List<MergePayRequest.MergeOrderInfoDto.SubOrderInfoDto> subOrderInfos = new ArrayList<>();
		MergePayRequest.MergeOrderInfoDto.SubOrderInfoDto subOrderInfo1 = new MergePayRequest.MergeOrderInfoDto.SubOrderInfoDto();
		subOrderInfo1.setSellerId("2021001");
		String mchOrdIdA = "merge_A"+seqId;
		subOrderInfo1.setMchOrdId(mchOrdIdA);
		subOrderInfo1.setOrdAmt(new BigDecimal("1.23"));
		subOrderInfo1.setDescription("合单支付订单创建测试");
		subOrderInfo1.setRemark("备注1");
		subOrderInfos.add(subOrderInfo1);

//		MergePayRequest.MergeOrderInfoDto.SubOrderInfoDto subOrderInfo2 = new MergePayRequest.MergeOrderInfoDto.SubOrderInfoDto();
//		subOrderInfo2.setSellerId("00007777");
//		String mchOrdIdB = "merge_B"+seqId;
//		subOrderInfo2.setMchOrdId(mchOrdIdB);
//		subOrderInfo2.setOrdAmt(new BigDecimal("0.05"));
//		subOrderInfo2.setDescription("合单支付订单创建测试");
//		subOrderInfo2.setRemark("备注2");
//		subOrderInfos.add(subOrderInfo2);
//
//		MergePayRequest.MergeOrderInfoDto.SubOrderInfoDto subOrderInfo3 = new MergePayRequest.MergeOrderInfoDto.SubOrderInfoDto();
//		subOrderInfo3.setSellerId("888880000007");
//		subOrderInfo3.setMchOrdId("merge_2021033100053");
//		subOrderInfo3.setOrdAmt(new BigDecimal("0.01"));
//		subOrderInfo3.setDescription("合单支付订单创建测试");
//		subOrderInfo3.setRemark("备注3");
//		subOrderInfos.add(subOrderInfo3);
//
//		MergePayRequest.MergeOrderInfoDto.SubOrderInfoDto subOrderInfo4 = new MergePayRequest.MergeOrderInfoDto.SubOrderInfoDto();
//		subOrderInfo4.setSellerId("888880000008");
//		subOrderInfo4.setMchOrdId("merge_2021033100054");
//		subOrderInfo4.setOrdAmt(new BigDecimal("0.01"));
//		subOrderInfo4.setDescription("合单支付订单创建测试");
//		subOrderInfo4.setRemark("备注4");
//		subOrderInfos.add(subOrderInfo4);

		mergeOrderInfo.setTotalAmt(new BigDecimal("1.23"));
		mergeOrderInfo.setSubject("合单支付测试标题");
		mergeOrderInfo.setSubOrders(subOrderInfos);

		content.setOrderInfo(mergeOrderInfo);
		content.setPayerInfoDto(new MergePayRequest.PayerInfoDto("2021002"));
		WoopayResponse response = woopayClient.execute(content);
		System.out.println("应答数据："+JSONUtil.toJsonStr(response));
	}


	/**
	 * 合单支付订单唤醒单元测试(测试通过)
	 */
	@Test
	public void mergePayWake() {
		MergePayWakeRequest content = new MergePayWakeRequest();
		content.setReqOrdId("20210715121920");
		content.setNotifyUrl("http://172.16.8.93:6062/wechatTest/notify");
//		content.setNotifyUrl("http://t7vmqu.natappfree.cc/shop/api/notice/pay/platorder");
		content.setOverTime("1440");
		content.setQuitUrl("https://quitUrl.com");
		content.setReturnUrl("https://www.baidu.com");
		MergePayWakeRequest.SceneInfoDto sceneInfo = new MergePayWakeRequest.SceneInfoDto();
		sceneInfo.setAppType("05");
		sceneInfo.setBizType("A");
		sceneInfo.setSettleType("D");
		sceneInfo.setTerminalType("A");
		content.setSceneInfoDto(sceneInfo);
		MergePayWakeRequest.MergeOrderInfoDto mergeOrderInfo = new MergePayWakeRequest.MergeOrderInfoDto();
		List<MergePayWakeRequest.MergeOrderInfoDto.SubOrderInfoDto> subOrderInfos = new ArrayList<>();
		MergePayWakeRequest.MergeOrderInfoDto.SubOrderInfoDto subOrderInfo1 = new MergePayWakeRequest.MergeOrderInfoDto.SubOrderInfoDto();
		subOrderInfo1.setSellerId("2021003");
		subOrderInfo1.setMchOrdId("merge_A20210715130740");
		subOrderInfo1.setOrdAmt(new BigDecimal("100.99"));
		subOrderInfo1.setDescription("合单支付订单唤醒单元测试");
		subOrderInfo1.setRemark("备注1");
		subOrderInfos.add(subOrderInfo1);

//		MergePayWakeRequest.MergeOrderInfoDto.SubOrderInfoDto subOrderInfo2 = new MergePayWakeRequest.MergeOrderInfoDto.SubOrderInfoDto();
//		subOrderInfo2.setSellerId("8888888888");
//		subOrderInfo2.setMchOrdId("merge_2021033100032");
//		subOrderInfo2.setOrdAmt(new BigDecimal("0.01"));
//		subOrderInfo2.setDescription("合单支付订单唤醒单元测试");
//		subOrderInfo2.setRemark("备注2");
//		subOrderInfos.add(subOrderInfo2);

//		MergePayWakeRequest.MergeOrderInfoDto.SubOrderInfoDto subOrderInfo3 = new MergePayWakeRequest.MergeOrderInfoDto.SubOrderInfoDto();
//		subOrderInfo3.setSellerId("66666666666");
//		subOrderInfo3.setMchOrdId("merge_2021033100033");
//		subOrderInfo3.setOrdAmt(new BigDecimal("0.01"));
//		subOrderInfo3.setDescription("合单支付订单唤醒单元测试");
//		subOrderInfo3.setRemark("备注3");
//		subOrderInfos.add(subOrderInfo3);

//		MergePayWakeRequest.MergeOrderInfoDto.SubOrderInfoDto subOrderInfo4 = new MergePayWakeRequest.MergeOrderInfoDto.SubOrderInfoDto();
//		subOrderInfo4.setSellerId("99999999999");
//		subOrderInfo4.setMchOrdId("merge_2021033100034");
//		subOrderInfo4.setOrdAmt(new BigDecimal("0.01"));
//		subOrderInfo4.setDescription("合单支付订单唤醒单元测试");
//		subOrderInfo4.setRemark("备注4");
//		subOrderInfos.add(subOrderInfo4);

		mergeOrderInfo.setTotalAmt(new BigDecimal("100.99"));
		mergeOrderInfo.setSubject("合单支付订单唤醒测试标题");
		mergeOrderInfo.setSubOrders(subOrderInfos);

		content.setOrderInfo(mergeOrderInfo);
		content.setPayerInfoDto(new MergePayWakeRequest.PayerInfoDto("2021002"));
		WoopayResponse response = woopayClient.execute(content);
		System.out.println("应答数据："+JSONUtil.toJsonStr(response));
	}

	/**
	 * 订单退款单元测试 (验证通过)
	 */
	@Test
	public void orderRefund() {
		OrderRefundRequest content = new OrderRefundRequest();
		content.setReqRefOrdId(DateUtils.getDateTime());
		content.setSellerId("2021001");//888880000006-B 888880000008-A
		content.setMchOrdId("mch_20210726101925");//merge_A20210617142652
		content.setRefAmt(new BigDecimal("500"));
		content.setMchPayOrdId("");
		content.setReason("因为想退款，所以要退款");
//		content.setSellerId("888880000008");//888880000006-B 888880000008-A
//		content.setMchOrdId("merge_A20210607161458");
//		content.setRefAmt(new BigDecimal("0.02"));
		WoopayResponse response = woopayClient.execute(content);
		System.out.println("应答数据："+ JSONUtil.toJsonStr(response));
	}

	/**
	 * 订单信息查询单元测试(测试通过)
	 */
	@Test
	public void orderQuery() {
		OrderQueryRequest content = new OrderQueryRequest();
//		content.setReqOrdId("20210628161820");
		content.setPayOrdId("70643635799982080");
//		content.setSellerId("2021001");
//		content.setMchOrdId("merge_A20210628161820");
		content.setMchPayOrdId("");
		WoopayResponse response = woopayClient.execute(content);
		System.out.println("应答数据："+JSONUtil.toJsonStr(response));
	}


	/**
	 * 退款订单信息查询单元测试(测试通过)
	 */
	@Test
	public void refundOrderQuery() {
		RefundOrderQueryRequest content = new RefundOrderQueryRequest();
		content.setReqRefOrdId("999999");
		content.setRefOrdId("");
		content.setSellerId("147258369");
		WoopayResponse response = woopayClient.execute(content);
		System.out.println("应答数据："+JSONUtil.toJsonStr(response));
	}

	/**
	 * 担保交易确认单元测试（测试通过）
	 */
	@Test
	public void guaranteeConfirm() {
		GuaranteeRequest content = new GuaranteeRequest();
		content.setReqConfirmId(DateUtils.getDateTime());
		content.setMchOrdId("merge_A20210705163917");
//		content.setMchPayOrdId("");
		content.setSellerId("2021001");//
		WoopayResponse response = woopayClient.execute(content);
		System.out.println("应答数据："+JSONUtil.toJsonStr(response));
	}

	/**
	 * 二级商户提现接口测试
	 */
	@Test
	public void withdrawal() {
		WithdrawalRequest content = new WithdrawalRequest();
		content.setReqWithdrawalsId(DateUtils.getDateTime());
		BigDecimal amount = new BigDecimal("0.01");
		content.setAmount(amount);
		content.setBalanceId("67386208912670720");
		content.setBizUsrId("2021001");
		content.setBusinessType("0");
		content.setMobileNumber("13888888888");
		content.setUseDafultBank("0");
		BigDecimal amountFee = new BigDecimal("0.00");
		content.setFeeAmount(amountFee);
		System.out.println("二级商户提现接口请求参数："+JSONUtil.toJsonStr(content));
		WoopayResponse response = woopayClient.execute(content);
		System.out.println("二级商户提现接口应答数据："+JSONUtil.toJsonStr(response));
	}

	/**
	 * 二级商户提现查询接口测试
	 */
	@Test
	public void withdrawalQuery() {
		WithdrawalQueryRequest content = new WithdrawalQueryRequest();
		content.setReqWithdrawalsId("20210705171823");
//		content.setWithdrawalsId("");
		WoopayResponse response = woopayClient.execute(content);
		System.out.println("应答数据："+JSONUtil.toJsonStr(response));
	}

	/**
	 * 对账单下载接口测试
	 */
	@Test
	public void downloadBill() {
		BillDownloadRequest content = new BillDownloadRequest();
		content.setBillType("ALIPAY");
		content.setBoaDate("20210513");
		WoopayResponse response = woopayClient.execute(content);
		System.out.println("应答数据："+JSONUtil.toJsonStr(response));
	}

	/**
	 * 电子账簿查询接口测试
	 */
	@Test
	public void balanceQuery() {
		BalanceQueryRequest content = new BalanceQueryRequest();
		content.setBizUserId("2021001");
		WoopayResponse response = woopayClient.execute(content);
		System.out.println("应答数据："+JSONUtil.toJsonStr(response));
	}











}
