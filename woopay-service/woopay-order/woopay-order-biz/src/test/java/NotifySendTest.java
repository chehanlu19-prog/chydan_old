import com.rabbitmq.client.Channel;
import com.sunyard.woopay.service.order.WoopayOrderApplication;
import com.sunyard.woopay.service.order.service.NotifyService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.stereotype.Component;

import java.io.IOException;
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
	public void asyncConfirm(Message message, Channel channel) throws IOException {
		try {
			System.out.println("接收消息: " + new String(message.getBody(), "UTF-8"));
			channel.basicAck(message.getMessageProperties().getDeliveryTag(), true);
			System.out.println("消费消息确认" + message.getMessageProperties().getConsumerQueue() + "，接收到了回调方法");
		} catch (Exception e) {
			e.printStackTrace();
			//重新回到队列
			//requeue =true 重回队列，false 丢弃
			channel.basicReject(message.getMessageProperties().getDeliveryTag(), false);
		}
	}

}
