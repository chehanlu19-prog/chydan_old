import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.service.channel.cpcn.WoopayChannelCpcnApplication;
import com.sunyard.woopay.service.channel.cpcn.dto.notice.*;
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
public class Notify4618ReqTest {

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
}
