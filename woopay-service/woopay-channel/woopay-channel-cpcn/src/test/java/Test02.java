import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.service.channel.cpcn.WoopayChannelCpcnApplication;
import com.sunyard.woopay.service.channel.cpcn.dto.InteractionDto;
import com.sunyard.woopay.service.channel.cpcn.dto.notice.Notice4618ReqTest;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.stereotype.Component;

import java.net.URLEncoder;

/**
 * @author Nemo
 * @description 通道测试
 * @createTime 2021/7/1 10:18
 */
@Slf4j
@Component
@SpringBootTest(classes = WoopayChannelCpcnApplication.class)
public class Test02 {

    /*@Test
    public void test4616() throws Exception {
        //4600-影硬件采集
		Notice4618ReqTest request = new Notice4618ReqTest();
		request.setInstitutionID("oo7441");
		request.setSourceTxCode("001");
		request.setBankAccountNumber("1212312");
		request.setBindingStatus("10");
		request.setEAccountName("asda");
		log.info("请求参数{}", JSONUtil.toJsonStr(request));
		request.process();
		String requestSignature = URLEncoder.encode(request.getRequestSignature(), "UTF-8");
		String requestMessage = URLEncoder.encode(request.getRequestMessage(), "UTF-8");
		InteractionDto interactionDto = new InteractionDto(requestMessage,requestSignature);
		log.debug("request plaintext={}",request.getRequestPlainText());
		log.info("请求报文={}",JSONUtil.toJsonStr(interactionDto));
		String sendMessage = new StringBuffer().append("message=").append(requestMessage).append("&signature=").append(requestSignature).toString();
		String response = HttpUtil.post("http://localhost:9090/notice/notify", sendMessage);
		log.info("应答信息:{}", response);
    }*/

	@Test
	public void test() throws Exception {
		//4600-影硬件采集
		Notice4618ReqTest request = new Notice4618ReqTest();
		request.setInstitutionID("007441");
		request.setSourceTxCode("001");
		request.setBankAccountNumber("1212312");
		request.setBindingStatus("10");
		request.setEAccountName("asda");
		log.info("请求参数{}", JSONUtil.toJsonStr(request));
		request.process();
		String requestSignature = URLEncoder.encode(request.getRequestSignature(), "UTF-8");
		String requestMessage = URLEncoder.encode(request.getRequestMessage(), "UTF-8");
		log.debug("request plaintext={}",request.getRequestPlainText());
		//String sendMessage = new StringBuffer().append("message=").append(requestMessage).append("&signature=").append(requestSignature).toString();
		InteractionDto interactionDto = new InteractionDto(requestMessage,requestSignature);
		String response = HttpUtil.post("http://localhost:9090/notice/test", JSONUtil.toJsonStr(interactionDto));
		log.info("应答信息:{}", response);
	}

}
