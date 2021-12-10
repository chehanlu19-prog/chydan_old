import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.service.channel.cpcn.WoopayChannelCpcnApplication;
import com.sunyard.woopay.service.channel.cpcn.dto.notice.Notice4618ReqTest;
import com.sunyard.woopay.service.channel.cpcn.service.NotifyService;
import cpcn.institution.tools.util.XmlUtil;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.stereotype.Component;
import org.w3c.dom.Document;
import payment.api.util.GUIDGenerator;

import java.net.URLEncoder;
import java.util.Map;

/**
 * @author Nemo
 * @description 通道测试
 * @createTime 2021/7/1 10:18
 */
@Slf4j
@Component
@SpringBootTest(classes = WoopayChannelCpcnApplication.class)
public class NotifyTest {

	@Autowired
	@Qualifier
	private Map<String, NotifyService> notifyServiceMap;

	/**
	 * 开户/绑卡结果通知测试
	 * @throws Exception
	 */
	@Test
	public void notice4618ReqTest() throws Exception {
		Notice4618ReqTest request = new Notice4618ReqTest();
		request.setInstitutionID("007441");
		request.setSourceTxSN(GUIDGenerator.genGUID());
		request.setSourceTxCode("4611");
		request.setUserID("0001");
		request.setUserType("12");
		request.setStatus("30");
		log.info("请求参数{}", JSONUtil.toJsonStr(request));
		request.process();
		String requestSignature = URLEncoder.encode(request.getRequestSignature(), "UTF-8");
		String requestMessage = URLEncoder.encode(request.getRequestMessage(), "UTF-8");
		log.debug("request Message={}",requestMessage);
		log.debug("request plaintext={}",request.getRequestPlainText());
		String requestPlainText = request.getRequestPlainText();
		Document document = XmlUtil.createDocument(requestPlainText);
		String txCode = XmlUtil.getNodeText(document, "TxCode");
		log.info("TxCode={}",txCode);
		//发送通知
		NotifyService notifyService = notifyServiceMap.get(txCode);
		if(notifyService == null){
			throw new RuntimeException("不支持该交易类型");
		}
		notifyService.execute(document);
	}

	@Test
	public void test01() throws Exception {
		log.info("接收到的报文={}",testPlainText);
		Document document = XmlUtil.createDocument(testPlainText);
		String txCode = XmlUtil.getNodeText(document, "TxCode");
		log.info("TxCode={}",txCode);
		//发送通知
		NotifyService notifyService = notifyServiceMap.get(txCode);
		if(notifyService == null){
			throw new RuntimeException("不支持该交易类型");
		}
		notifyService.execute(document);
		//String response = HttpUtil.post("http://192.168.3.65:9090/notice/notify", JSONUtil.toJsonStr(interactionDto));
		//log.info("应答信息:{}", response);
	}




	//测试报文
	private String testPlainText = "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"no\"?>\n" +
			"<Request version=\"2.1\">\n" +
			"<Head>\n" +
			"<TxCode>4618</TxCode>\n" +
			"</Head>\n" +
			"<Body>\n" +
			"<InstitutionID>oo7441</InstitutionID>\n" +
			"<SourceTxSN/>\n" +
			"<SourceTxCode>001</SourceTxCode>\n" +
			"<UserID/>\n" +
			"<UserType/>\n" +
			"<ParentUserID/>\n" +
			"<Status/>\n" +
			"<BindingStatus>10</BindingStatus>\n" +
			"<BankAccountNumber>1212312</BankAccountNumber>\n" +
			"<EAccountName>asda</EAccountName>\n" +
			"<EAccountNumber/>\n" +
			"<TransferChargeStatus/>\n" +
			"<BindingTxSN/>\n" +
			"<RejectImageType/>\n" +
			"<ResponseCode/>\n" +
			"<ResponseMessage/>\n" +
			"</Body>\n" +
			"</Request>";


}
