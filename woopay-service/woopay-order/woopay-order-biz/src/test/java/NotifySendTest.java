import com.sunyard.woopay.service.order.WoopayOrderApplication;
import com.sunyard.woopay.service.order.service.NotifyService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @ClassName: NotifySendTest
 * @PackageName: PACKAGE_NAME
 * @Author: zhix.huang
 * @Date: 2021/12/21 11:24
 * @Version: V1.0
 **/
@Slf4j
@Component
@SpringBootTest(classes = WoopayOrderApplication.class)
public class NotifySendTest {

	@Autowired
	@Qualifier
	private Map<String, NotifyService> notifyServiceMap;

	@Test
	public void mchSendMessage(){
		String message = "商户退款消息发送测试";
		NotifyService notifyService = notifyServiceMap.get("mch");
		if(notifyService == null){
			throw new RuntimeException("不支持该交易类型");
		}
		notifyService.sendMessage(message);
	}

	@Test
	public void custSendMessage(){
		String message = "客户退款消息发送测试";
		NotifyService notifyService = notifyServiceMap.get("cust");
		if(notifyService == null){
			throw new RuntimeException("不支持该交易类型");
		}
		notifyService.sendMessage(message);
	}

	@Test
	public void loanSendMessage(){
		String message = "放款消息发送测试";
		NotifyService notifyService = notifyServiceMap.get("loan");
		if(notifyService == null){
			throw new RuntimeException("不支持该交易类型");
		}
		notifyService.sendMessage(message);
	}

	@Test
	@RabbitListener(bindings = @QueueBinding(
			value = @Queue(value = "woopay_queue_biz_order_cust_refund_notify", durable = "true"),
			exchange = @Exchange(name = "woopay_exchange", type = "x-delayed-message")))
	@RabbitHandler
	public void getMessage(String message) {
		try{
			System.out.println("--------------收到消息,开始消费--------------");
			System.out.println("message"+message);
		}catch (Exception e){
			e.printStackTrace();
		}
	}

}
