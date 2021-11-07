import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.constant.enums.GateChnTypeEnum;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.XmlUtils;
import com.sunyard.woopay.common.security.util.JsonUtils;
import com.sunyard.woopay.service.channel.cpcn.WoopayChannelCpcnApplication;
import com.sunyard.woopay.service.channel.cpcn.dto.InteractionDto;
import com.sunyard.woopay.service.channel.cpcn.dto.NotifyRequest;
import com.sunyard.woopay.service.channel.cpcn.service.NotifyService;
import com.sunyard.woopay.service.channel.dto.*;
import com.sunyard.woopay.service.channel.feign.ZjB2CServiceFeign;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import java.math.BigDecimal;
import java.util.Map;

/**
 * @author hongfu
 * @version 1.0
 * @date 2021/7/9 11:04
 */
@Slf4j
@RunWith(SpringJUnit4ClassRunner.class)
@SpringBootTest(classes = WoopayChannelCpcnApplication.class)
public class ZjApiTest {
    @Autowired
    private ZjB2CServiceFeign zjB2CServiceFeign;


    @Autowired
    @Qualifier
    private Map<String, NotifyService> notifyServiceMap;

    @Test
	public void Tx2811(){
    	ScanPayReqDto scanPayReqDto = new ScanPayReqDto();
    	scanPayReqDto.setBizSysId("0001");
    	scanPayReqDto.setSubject("b2c测试");
    	scanPayReqDto.setOutTime(10);
    	scanPayReqDto.setPayOrdId(DateUtils.getDateTime());
    	scanPayReqDto.setOrdAmt(new BigDecimal("98.99"));
    	scanPayReqDto.setGateChnId(GateChnTypeEnum.ZJB2C.getCode());
		ResponseDto<ScanPayRespDto> responseDto = zjB2CServiceFeign.scanCodePay(scanPayReqDto);
		System.out.println("收到的响应结果为："+ JsonUtils.toJsonString(responseDto));
	}


    @Test
    public void Tx2820() {
        ScanPayReqDto scanPayReqDto = new ScanPayReqDto();
        scanPayReqDto.setBizSysId("0001");
        scanPayReqDto.setSubject("b2c测试");
        scanPayReqDto.setOutTime(10);
        scanPayReqDto.setPayOrdId(DateUtils.getDateTime());
        scanPayReqDto.setOrdAmt(new BigDecimal("0.01"));
        scanPayReqDto.setGateChnId(GateChnTypeEnum.ZJB2C.getCode());
        ResponseDto<ScanPayRespDto> responseDto = zjB2CServiceFeign.scanCodePay(scanPayReqDto);
        System.out.println("收到的响应结果为：" + JsonUtils.toJsonString(responseDto));
        System.out.print(responseDto.getSubMsg());
    }


    @Test
    public void tx() {
        String a = "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"no\"?>\n" +
                "<Response version=\"2.0\">\n" +
                "<Head>\n" +
                "<Code>2000</Code>\n" +
                "<Message>OK.</Message>\n" +
                "</Head>\n" +
                "<Body>\n" +
                "<InstitutionID>007211</InstitutionID>\n" +
                "<PaymentNo>202107010005</PaymentNo>\n" +
                "<BankID>700</BankID>\n" +
                "<Amount>1</Amount>\n" +
                "<RefundAmount>1</RefundAmount>\n" +
                "<Remark/>\n" +
                "<BankNotificationTime>20210706151511</BankNotificationTime>\n" +
                "<Status>20</Status>\n" +
                "<PayerAccountName>CFCA</PayerAccountName>\n" +
                "<PayerAccountNumber>1234567890</PayerAccountNumber>\n" +
                "<PayerBranchName>北京市宣武区菜市口支行</PayerBranchName>\n" +
                "<PayerProvince>北京市</PayerProvince>\n" +
                "<PayerCity>北京市</PayerCity>\n" +
                "<BankTraceNo>20210706151458</BankTraceNo>\n" +
                "<OrderType>22</OrderType>\n" +
                "<CardType/>\n" +
                "<PayerFee>0</PayerFee>\n" +
                "</Body>\n" +
                "</Response>\n";
        try {
//            Tx1120Res res = XmlUtils.toBean(a, Tx1120Res.class);
//            System.out.print(res);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 订单查询
     */
    @Test
    public void tx2102() {
        OrderQueryReqDto toBRefReqDto = new OrderQueryReqDto();
        toBRefReqDto.setPayOrdId("202108040002");
        toBRefReqDto.setTxnDate("20210804");
        toBRefReqDto.setAppType("");
        ResponseDto<OrderQueryRespDto> responseDto = zjB2CServiceFeign.orderQuery(toBRefReqDto);
        System.out.print("返回的信息====================》" + responseDto.getBizContent());
    }

    /**
     * h5支付
     */
    @Test
    public void tx2101h5() {
        H5PayReqDto toCPayReqDto = new H5PayReqDto();
        toCPayReqDto.setOrdAmt(new BigDecimal("1"));
        toCPayReqDto.setAppID("11");
//        toCPayReqDto.setBankId("100");
        toCPayReqDto.setLimitPay("10");
        toCPayReqDto.setCustomerIp("172.16.8.96");
        toCPayReqDto.setExpirePeriod(10);
        toCPayReqDto.setPayOrdId("202108020010");
        toCPayReqDto.setOpenID("12345678");
        toCPayReqDto.setAccountNumber("12345678");
        toCPayReqDto.setOrdAmt(new BigDecimal(10));
        toCPayReqDto.setNote("xxx");
        toCPayReqDto.setOrgId("202108020001");
        toCPayReqDto.setBizSysId("0001");
        toCPayReqDto.setGateChnId("ZJB2C_ALIPAY");
        toCPayReqDto.setAppType("01");
        toCPayReqDto.setFeeMode("10");
        toCPayReqDto.setSubject("10");
        toCPayReqDto.setPlatformName("32");
        ResponseDto responseDto = zjB2CServiceFeign.h5Pay(toCPayReqDto);
        System.out.print(responseDto.toString());
    }

    /**
     * app支付
     */
    @Test
    public void tx2101App() {
        AppPayReqDto appPayReqDto = new AppPayReqDto();
        appPayReqDto.setOrdAmt(new BigDecimal("1"));
        appPayReqDto.setAppID("11");
//        toCPayReqDto.setBankId("100");
        appPayReqDto.setLimitPay("10");
        appPayReqDto.setCustomerIp("172.16.8.96");
        appPayReqDto.setExpirePeriod(10);
        appPayReqDto.setPayOrdId("202108040001");
        appPayReqDto.setOpenID("app123456");
        appPayReqDto.setAccountNumber("app123456");
        appPayReqDto.setOrdAmt(new BigDecimal(10));
        appPayReqDto.setBizSysId("0001");
        appPayReqDto.setGateChnId("ZJB2C_ALIPAY");
        appPayReqDto.setAppType("01");
        appPayReqDto.setFeeMode("10");
        appPayReqDto.setSubject("20");
        appPayReqDto.setPlatformName("32");
        ResponseDto responseDto = zjB2CServiceFeign.appPay(appPayReqDto);
        System.out.print(responseDto.toString());
    }

    /**
     * 公众号
     */
    @Test
    public void tx2101Pub() {
        PubPayReqDto pubPayReqDto = new PubPayReqDto();
        pubPayReqDto.setOrdAmt(new BigDecimal("1"));
        pubPayReqDto.setSubAppId("11");
//        toCPayReqDto.setBankId("100");
        pubPayReqDto.setLimitPay("10");
        pubPayReqDto.setCustomerIp("172.16.8.96");
        pubPayReqDto.setExpirePeriod(10);
//        pubPayReqDto.setPayOrdId("202108040002");
        pubPayReqDto.setPayOrdId("20210804011999");
        pubPayReqDto.setOpenid("pub123456");
        pubPayReqDto.setAccountNumber("pub123456");
        pubPayReqDto.setOrdAmt(new BigDecimal(10));
        pubPayReqDto.setBizSysId("0001");
        pubPayReqDto.setGateChnId("ZJB2C_WXPAY");
        pubPayReqDto.setAppType("02");
        pubPayReqDto.setFeeMode("10");
        pubPayReqDto.setSubject("10");
        pubPayReqDto.setPlatformName("31");
        ResponseDto responseDto = zjB2CServiceFeign.pubPay(pubPayReqDto);
        System.out.print(responseDto.toString());
    }

    /**
     * 退款
     */
    @Test
    public void tx2111() {
        OrderRefundReqDto dto = new OrderRefundReqDto();
        dto.setAppType("01");
        dto.setRefAmt(new BigDecimal(10));
        dto.setRefOrdId("202108040002");
        dto.setPayOrdId("202108040002");
        dto.setTxnDate("20210804");
        ResponseDto<OrderRefundRespDto> responseDto = zjB2CServiceFeign.refund(dto, SecurityConstants.FROM);
        System.out.print(responseDto.getSubMsg());
    }

    /**
     * 2021-08-02 20:22:59.954  INFO 51569 --- [  XNIO-1 task-2] c.s.e.s.c.z.s.impl.DefaultSendService
     * <Request version="2.1">
     * <Head>
     * <TxCode>2111</TxCode>
     * </Head>
     * <Body>
     * <InstitutionID>007211</InstitutionID>
     * <RefundNo>20210802000001</RefundNo>
     * <PaymentNo>202108020007</PaymentNo>
     * <Amount>10</Amount>
     * <SourceTxTime>20210802</SourceTxTime>
     * </Body>
     * </Request>
     * 2021-08-02 20:23:00.279  INFO 51569 --- [  XNIO-1 task-2] c.s.e.s.c.z.s.impl.DefaultSendService    : 生成的发送中金的报文：{"signature":"9A8345DA2A433147DD9C2E7891C2FD2E8DDFCABED66C4C464DE475C40AC9900BD063A8530732415F168D2A0E38139AD3CFB3673B7E8BB36E78A29C58B6F1F10FAD96983A9E32F3BF416A8A0D76B138B9867B02BA4DFEB9113B2E259C55EE5D77BCD25AD6BCCFAD5B02162D5284A29CC6FEF7F3E9BCD0C0E65994496754680ED6","message":"PD94bWwgdmVyc2lvbj0iMS4wIiBlbmNvZGluZz0iVVRGLTgiIHN0YW5kYWxvbmU9Im5vIj8+CjxSZXF1ZXN0IHZlcnNpb249IjIuMSI+CiAgPEhlYWQ+CiAgICA8VHhDb2RlPjIxMTE8L1R4Q29kZT4KICA8L0hlYWQ+CiAgPEJvZHk+CiAgICA8SW5zdGl0dXRpb25JRD4wMDcyMTE8L0luc3RpdHV0aW9uSUQ+CiAgICA8UmVmdW5kTm8+MjAyMTA4MDIwMDAwMDE8L1JlZnVuZE5vPgogICAgPFBheW1lbnRObz4yMDIxMDgwMjAwMDc8L1BheW1lbnRObz4KICAgIDxBbW91bnQ+MTA8L0Ftb3VudD4KICAgIDxTb3VyY2VUeFRpbWU+MjAyMTA4MDI8L1NvdXJjZVR4VGltZT4KICA8L0JvZHk+CjwvUmVxdWVzdD4="}
     * 2021-08-02 20:23:00.730  INFO 51569 --- [  XNIO-1 task-2] c.s.e.s.c.z.s.impl.DefaultSendService    : ======================收到中金系统返回数据:PD94bWwgdmVyc2lvbj0iMS4wIiBlbmNvZGluZz0iVVRGLTgiIHN0YW5kYWxvbmU9Im5vIj8+CjxSZXNwb25zZSB2ZXJzaW9uPSIyLjAiPgo8SGVhZD4KPENvZGU+MjAwMDwvQ29kZT4KPE1lc3NhZ2U+T0suPC9NZXNzYWdlPgo8L0hlYWQ+CjxCb2R5Pgo8U3RhdHVzPjEwPC9TdGF0dXM+CjxSZXNwb25zZUNvZGU+MjAwMDwvUmVzcG9uc2VDb2RlPgo8UmVzcG9uc2VNZXNzYWdlPk9LLjwvUmVzcG9uc2VNZXNzYWdlPgo8L0JvZHk+CjwvUmVzcG9uc2U+,B3D06D796FC7E2A91FDB1CBD9B3D51BB387EF540D4A82503A2532629ABA75AE2F682AA967C89BF31282724CC8E836A86611763AB6C303DD4C318FE857D5EA1A8CAEA996856F5079C22F84EE0FF15E715E1A90379E61959D2098AC413A2B7C5FF3BAEFD6DA74B5EC2D86770A4C93ADD5182AC6FE5D250AB54B0EB62E63EFCF7CB
     * <p>
     * 2021-08-02 20:23:00.740  INFO 51569 --- [  XNIO-1 task-2] c.s.e.s.c.z.s.impl.DefaultSendService    : 返回报文：<?xml version="1.0" encoding="UTF-8" standalone="no"?>
     * <Response version="2.0">
     * <Head>
     * <Code>2000</Code>
     * <Message>OK.</Message>
     * </Head>
     * <Body>
     * <Status>10</Status>
     * <ResponseCode>2000</ResponseCode>
     * <ResponseMessage>OK.</ResponseMessage>
     * </Body>
     * </Response>
     */

    /**
     * 退款查询
     */
    @Test
    public void tx2112() {
        OrdRefQueryReqDto dto = new OrdRefQueryReqDto();
        dto.setAppType("01");
        dto.setRefOrdId("202108040002");
//        dto.setRefOrdId("20210802000001");
//        dto.setOrgId("202108040001");
        ResponseDto<OrdRfdQueryRespDto> responseDto = zjB2CServiceFeign.orderRfdQuery(dto, SecurityConstants.FROM);
        System.out.print(responseDto.getSubMsg());
    }

    /**
     * <Request version="2.1">
     * <Head>
     * <TxCode>2112</TxCode>
     * </Head>
     * <Body>
     * <InstitutionID>007211</InstitutionID>
     * <RefundNo>20210802000001</RefundNo>
     * </Body>
     * </Request>
     * 2021-08-02 20:44:54.574  INFO 53203 --- [  XNIO-1 task-1] c.s.e.s.c.z.s.impl.DefaultSendService    : 生成的发送中金的报文：{"signature":"64E30A922B72BE7FF14AF1D95F516E68420E58AC7B4A2466F49F87973C6C8E5B741657E2A4B42153877F8FD2481EEF501F2DAF83D92238AA20AEEEDFABF181A44E21EE0EC8B30FE05A3126DCF2D037FF778C33105483B61EF024B73553ED3BE086E922C4286B66940CC8E484A9F92D034C18F4AF405FC56859E1E0D7E5DA04B3","message":"PD94bWwgdmVyc2lvbj0iMS4wIiBlbmNvZGluZz0iVVRGLTgiIHN0YW5kYWxvbmU9Im5vIj8+CjxSZXF1ZXN0IHZlcnNpb249IjIuMSI+CiAgPEhlYWQ+CiAgICA8VHhDb2RlPjIxMTI8L1R4Q29kZT4KICA8L0hlYWQ+CiAgPEJvZHk+CiAgICA8SW5zdGl0dXRpb25JRD4wMDcyMTE8L0luc3RpdHV0aW9uSUQ+CiAgICA8UmVmdW5kTm8+MjAyMTA4MDIwMDAwMDE8L1JlZnVuZE5vPgogIDwvQm9keT4KPC9SZXF1ZXN0Pg=="}
     * 2021-08-02 20:44:54.765  INFO 53203 --- [  XNIO-1 task-1] c.s.e.s.c.z.s.impl.DefaultSendService    : ======================收到中金系统返回数据:PD94bWwgdmVyc2lvbj0iMS4wIiBlbmNvZGluZz0iVVRGLTgiIHN0YW5kYWxvbmU9Im5vIj8+CjxSZXNwb25zZSB2ZXJzaW9uPSIyLjAiPgo8SGVhZD4KPENvZGU+MjAwMDwvQ29kZT4KPE1lc3NhZ2U+T0suPC9NZXNzYWdlPgo8L0hlYWQ+CjxCb2R5Pgo8SW5zdGl0dXRpb25JRD4wMDcyMTE8L0luc3RpdHV0aW9uSUQ+CjxSZWZ1bmRObz4yMDIxMDgwMjAwMDAwMTwvUmVmdW5kTm8+CjxQYXltZW50Tm8+MjAyMTA4MDIwMDA3PC9QYXltZW50Tm8+CjxBbW91bnQ+MTA8L0Ftb3VudD4KPFN0YXR1cz4xMDwvU3RhdHVzPgo8UmVzcG9uc2VDb2RlLz4KPFJlc3BvbnNlTWVzc2FnZS8+CjwvQm9keT4KPC9SZXNwb25zZT4=,AA84880B5F9A0AF9FCA1272BDAA078EE47239E7F4384B663CE0ACC3F8A8480A2603E0534DB53CDD5A442C6A29EC8A1FEF559287EB42E6FD523DB5C6FEC49D1C9C20849B1D3846ACAD083A1895FC2D60B9E1CC3AA72B487837D7572EF02BE4650B8B4ADAFBCE3E8CF0F4AE4CF6486CD7A5ECADAB146CA8C3BB62787409016B9AF
     *
     * <Response version="2.0">
     * <Head>
     * <Code>2000</Code>
     * <Message>OK.</Message>
     * </Head>
     * <Body>
     * <InstitutionID>007211</InstitutionID>
     * <RefundNo>20210802000001</RefundNo>
     * <PaymentNo>202108020007</PaymentNo>
     * <Amount>10</Amount>
     * <Status>10</Status>
     * <ResponseCode/>
     * <ResponseMessage/>
     * </Body>
     * </Response>
     */

    /**
     * 关单
     */
    @Test
    public void tx2121() {
        OrderCloseReqDto orderCloseReqDto = new OrderCloseReqDto();
        orderCloseReqDto.setPayOrdId("202108040003");
        orderCloseReqDto.setAppType("02");
        ResponseDto<OrderCloseRespDto> responseDto = zjB2CServiceFeign.orderClose(orderCloseReqDto);
        System.out.println("收到的响应结果为：" + JsonUtils.toJsonString(responseDto));
    }


    @Test
    public void tx2108() throws Exception {
        String message = " <Request version=\"2.1\">\n" +
                "        <Head>\n" +
                "          <TxCode>2108</TxCode>\n" +
                "       </Head>\n" +
                "        <Body>\n" +
                "          <InstitutionID>007211</InstitutionID>\n" +
                "          <RefundNo>20210802000001</RefundNo>\n" +
                "          <PaymentNo>202108020007</PaymentNo>\n" +
                "           <Status>20</Status>\n" +
                "           <CardType>30</CardType>\n" +
                "           <Amount>10</Amount>\n" +
                "          <CouponAmount>1000</CouponAmount>\n" +
                "          <PayerFee>1</PayerFee>\n" +
                "         <SplitType>10</SplitType>\n" +
                "        </Body>\n" +
                "      </Request>";
        log.info("收到消息明文:{}", message);
        // 验证签名
        String signatureStr = "1918774CF995C18D9598FCB3482B157C1A9E9C9F6CD6AF104FD0CA74FD335CF39B218206EB36D87074FF2AFCF9C06A1DDB95E4745E4A169779AF0CF52373077EDF142F50F8EA6902966562FDE32CA1AADF648DD08B760A134CAF7F43184A8406BBBBDCA53D554BB4D075841F4DA7E9A7F492A0919EC5DCDB977C93F42D57C5D7";
        InteractionDto interactionDto=new InteractionDto(message,signatureStr);
        // 解析报文, 识别交易码
        NotifyRequest notifyRequest = XmlUtils.toBean(message, NotifyRequest.class);
        NotifyService notifyService = notifyServiceMap.get(notifyRequest.getTxCode());
        if(notifyService == null){
            throw new RuntimeException("不支持该交易类型");
        }
        notifyService.execute(message);

    }

//      <Request version="2.1">
//        <Head>
//          <TxCode>2108</TxCode>
//       </Head>
//        <Body>
//          <InstitutionID>007211</InstitutionID>
//          <RefundNo>20210802000001</RefundNo>
//          <PaymentNo>202108020007</PaymentNo>
//           <Status>20</Status>
//           <CardType>30</CardType>
//           <Amount>10</Amount>
//          <CouponAmount>1000</CouponAmount>
//          <PayerFee>1</PayerFee>
//         <SplitType>10</SplitType>
//        </Body>
//      </Request>

}
