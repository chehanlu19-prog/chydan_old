import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.service.channel.cpcn.WoopayChannelCpcnApplication;
import com.sunyard.woopay.service.channel.cpcn.dto.notice.Notice4608ReqTest;
import com.sunyard.woopay.service.channel.cpcn.service.NotifyService;
import cpcn.institution.tools.util.XmlUtil;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.stereotype.Component;
import org.w3c.dom.Document;
import payment.api.vo.AuthTypeItem;

import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Map;

/**
 * @author Nemo
 * @description 开户/绑卡结果通知测试
 * @createTime 2021/7/1 10:18
 */
@Slf4j
@Component
@SpringBootTest(classes = WoopayChannelCpcnApplication.class)
public class Notify4608ReqTest {

	@Autowired
	@Qualifier
	private Map<String, NotifyService> notifyServiceMap;

	/**
	 * 开户/绑卡结果通知测试
	 * @throws Exception
	 */
	@Test
	public void notice4608ReqTest() throws Exception {
		Notice4608ReqTest request = new Notice4608ReqTest();
		request.setInstitutionID("007441");
		request.setUserID("0001");
		ArrayList<AuthTypeItem> authInfoList = new ArrayList<AuthTypeItem>();
		AuthTypeItem authTypeItem = new AuthTypeItem();
		authTypeItem.setAuthFlag("1");
		authTypeItem.setAuthType("10");
		authInfoList.add(authTypeItem);
		request.setAuthInfoList(authInfoList);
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
	}
}
