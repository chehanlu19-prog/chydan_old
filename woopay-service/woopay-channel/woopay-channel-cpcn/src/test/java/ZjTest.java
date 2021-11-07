import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.constant.enums.GateChnTypeEnum;
import com.sunyard.woopay.common.core.util.XmlUtils;
import com.sunyard.woopay.common.oss.service.OssService;
import com.sunyard.woopay.service.channel.cpcn.WoopayChannelCpcnApplication;
import com.sunyard.woopay.service.channel.cpcn.config.WoopayConfig;
import com.sunyard.woopay.service.channel.cpcn.dto.NotifyRequest;
import com.sunyard.woopay.service.channel.cpcn.service.SendService;
import com.sunyard.woopay.service.channel.factory.ChannelFeignFactory;
import com.sunyard.woopay.service.channel.feign.ChannelFeign;
import cpcn.institution.tools.util.Base64;
import cpcn.institution.tools.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.Signature;
import java.security.cert.Certificate;
import java.security.cert.CertificateFactory;

/**
 * @author Nemo
 * @description TODO
 * @createTime 2021/7/1 10:18
 */
@Slf4j
@RunWith(SpringJUnit4ClassRunner.class)
@SpringBootTest(classes = WoopayChannelCpcnApplication.class)
public class ZjTest {

    @Autowired
    private SendService sendService;

    @Autowired
    private WoopayConfig woopayConfig;

    @Autowired
    private OssService ossService;

    @Autowired
    private ChannelFeignFactory channelFeignFactory;

    @Test
    public void test2222() {
        ChannelFeign channelFeign = channelFeignFactory.getFeign(GateChnTypeEnum.ALIPAY.getCode());
        log.info("");
    }



    public static void main(String[] args) throws Exception {
        String message = "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"no\"?><Request><Head><TxCode>1118</TxCode></Head><Body><InstitutionID>007211</InstitutionID><PaymentNo>202107090002</PaymentNo><Amount>10098</Amount><Status>20</Status><BankNotificationTime>20210709105520</BankNotificationTime><BankID>700</BankID><PayerAccountName>CFCA</PayerAccountName><PayerAccountNumber>1234567890</PayerAccountNumber><PayerBranchName>北京市宣武区菜市口支行</PayerBranchName><PayerProvince>北京市</PayerProvince><PayerCity>北京市</PayerCity><BankTraceNo>20210709105515</BankTraceNo><OrderType>22</OrderType><CardType/><PayerFee>0</PayerFee></Body></Request>";
        NotifyRequest request = XmlUtils.toBean(message, NotifyRequest.class);
        System.out.println(JSONUtil.toJsonStr(request));

    }

    @Test
    public void verify() throws Exception {
        String message = "PD94bWwgdmVyc2lvbj0iMS4wIiBlbmNvZGluZz0iVVRGLTgiIHN0YW5kYWxvbmU9Im5vIj8+CjxSZXNwb25zZSB2ZXJzaW9uPSIyLjAiPgo8SGVhZD4KPENvZGU+MjAwMDwvQ29kZT4KPE1lc3NhZ2U+T0suPC9NZXNzYWdlPgo8L0hlYWQ+CjxCb2R5Pgo8SW5zdGl0dXRpb25JRD4wMDcyMTE8L0luc3RpdHV0aW9uSUQ+CjxQYXltZW50Tm8+MjAyMTA3MDEwMDA1PC9QYXltZW50Tm8+CjxCYW5rSUQ+NzAwPC9CYW5rSUQ+CjxBbW91bnQ+MTwvQW1vdW50Pgo8UmVmdW5kQW1vdW50PjE8L1JlZnVuZEFtb3VudD4KPFJlbWFyay8+CjxCYW5rTm90aWZpY2F0aW9uVGltZT4yMDIxMDcwNjE1MTUxMTwvQmFua05vdGlmaWNhdGlvblRpbWU+CjxTdGF0dXM+MjA8L1N0YXR1cz4KPFBheWVyQWNjb3VudE5hbWU+Q0ZDQTwvUGF5ZXJBY2NvdW50TmFtZT4KPFBheWVyQWNjb3VudE51bWJlcj4xMjM0NTY3ODkwPC9QYXllckFjY291bnROdW1iZXI+CjxQYXllckJyYW5jaE5hbWU+5YyX5Lqs5biC5a6j5q2m5Yy66I+c5biC5Y+j5pSv6KGMPC9QYXllckJyYW5jaE5hbWU+CjxQYXllclByb3ZpbmNlPuWMl+S6rOW4gjwvUGF5ZXJQcm92aW5jZT4KPFBheWVyQ2l0eT7ljJfkuqzluII8L1BheWVyQ2l0eT4KPEJhbmtUcmFjZU5vPjIwMjEwNzA2MTUxNDU4PC9CYW5rVHJhY2VObz4KPE9yZGVyVHlwZT4yMjwvT3JkZXJUeXBlPgo8Q2FyZFR5cGUvPgo8UGF5ZXJGZWU+MDwvUGF5ZXJGZWU+CjwvQm9keT4KPC9SZXNwb25zZT4=";
        String signatureStr = "1918774CF995C18D9598FCB3482B157C1A9E9C9F6CD6AF104FD0CA74FD335CF39B218206EB36D87074FF2AFCF9C06A1DDB95E4745E4A169779AF0CF52373077EDF142F50F8EA6902966562FDE32CA1AADF648DD08B760A134CAF7F43184A8406BBBBDCA53D554BB4D075841F4DA7E9A7F492A0919EC5DCDB977C93F42D57C5D7";
        byte[] signatureBytes = StringUtil.hex2bytes(signatureStr);
        Signature signature = Signature.getInstance("SHA1withRSA");
        Certificate certificate = getCertificate(woopayConfig.getPaymentFileName());
        signature.initVerify(certificate);
        signature.update(Base64.decode(message));
        boolean result = signature.verify(signatureBytes);
        System.out.println("结果:" + result);
    }

    /**
     * <p>
     * 获得证书
     * </p>
     *
     * @param certificatePath 证书存储路径
     * @return
     * @throws Exception
     */
    private static Certificate getCertificate(String certificatePath) throws Exception {
        InputStream in = null;
        try {
            CertificateFactory certificateFactory = CertificateFactory.getInstance("X.509");
            in = new FileInputStream(certificatePath);
            Certificate certificate = certificateFactory.generateCertificate(in);
            return certificate;
        } catch (Exception e) {
            System.out.println(e.getMessage());
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (IOException e) {
                    System.out.println(e.getMessage());
                }
            }
        }
        return null;
    }
}
