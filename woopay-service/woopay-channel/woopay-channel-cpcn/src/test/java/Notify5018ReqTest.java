import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.service.channel.cpcn.WoopayChannelCpcnApplication;
import com.sunyard.woopay.service.channel.cpcn.dto.notice.Notice5018ReqTest;
import com.sunyard.woopay.service.channel.cpcn.service.NotifyService;
import cpcn.institution.tools.util.XmlUtil;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.stereotype.Component;
import org.w3c.dom.Document;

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
public class Notify5018ReqTest {

	@Autowired
	@Qualifier
	private Map<String, NotifyService> notifyServiceMap;

	/**
	 * 开户/绑卡结果通知测试
	 * @throws Exception
	 */
	@Test
	public void notice5018ReqTest() throws Exception {
		String jsonStr = "{\"institutionID\":\"007441\",\"traceNo\":\"4200001300202112229670776928\",\"qRPaymentType\":\"31\",\"responseCode\":\"SUCCESS\",\"actualCardType\":\"40\",\"payAmount\":\"5000\",\"actualPayType\":\"\",\"applyCodeNO\":\"\",\"supplementRegion\":\"\",\"udID\":\"\",\"amount\":\"5000\",\"payeeAccountNumber\":\"50007441000239935\",\"orderNo\":\"2112221155168484795184063\",\"responseTime\":\"20211222115530820\",\"payerID\":\"o1clR5LtVCR6C5GtQPnARa5OOscA\",\"txSN\":\"526004798667882496\",\"payerUserFee\":\"0\",\"paymentWay\":\"80\",\"payeeUserFee\":\"0\",\"expireTime\":\"20211222120516839\",\"qRPaymentWay\":\"51\",\"bankTraceNo\":\"4200001300202112229670776928\",\"subOpenID\":\"\",\"availableSplitAmount\":\"0\",\"responseMessage\":\"支付成功\",\"status\":\"30\"}";
		Notice5018ReqTest request = JSONUtil.toBean(jsonStr, Notice5018ReqTest.class);
		request.setOrderNo("525046146909863936");
		request.setTxSN("525046156258967552");
		request.setStatus("40");
		log.info("请求参数{}", JSONUtil.toJsonStr(request));
		request.process();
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
		notifyService.execute(document);
	}
}
