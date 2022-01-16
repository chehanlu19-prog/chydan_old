import com.rabbitmq.client.Channel;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.service.order.WoopayOrderApplication;
import com.sunyard.woopay.service.order.manager.PayOrderMessage;
import com.sunyard.woopay.service.order.service.NotifyService;
import com.sunyard.woopay.service.order.service.OrderLogPayService;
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
public class PayNotifySendTest {

	@Autowired
	private PayOrderMessage payOrderMessage;

	@Autowired
	private OrderLogPayService orderLogPayService;

	@Test
	public void mchSendMessage(){
		String message = "支付成功结果通知";
		OrderLogPay orderLogPay = orderLogPayService.queryByOrderId("534112623084437504",null);
		String[] str = new String[]{"1","2","3"};
		log.info("log",str);
//		R r=payOrderMessage.sendToMessageNotify(orderLogPay);
//		if(r.getData() == null){
//			throw new RuntimeException("不支持该交易类型");
//		}
	}
}
