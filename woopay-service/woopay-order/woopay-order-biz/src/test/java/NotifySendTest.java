import com.sunyard.woopay.service.order.WoopayOrderApplication;
import com.sunyard.woopay.service.order.service.NotifyService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.stereotype.Component;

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
	NotifyService notifyService;

	@Test
	public void sendMessage(){
		String message = "订单消息发送测试";
		notifyService.sendMessage(message);
	}
}
