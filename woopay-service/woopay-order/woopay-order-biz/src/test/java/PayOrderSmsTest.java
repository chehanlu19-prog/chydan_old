import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.service.order.WoopayOrderApplication;
import com.sunyard.woopay.service.order.manager.PayOrderMessage;
import com.sunyard.woopay.service.order.service.OrderLogPayService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.stereotype.Component;

/**
 * @description:
 * @author: hwx
 * @create: 2022/1/19-01-19 19:14:53
 * @version: 1.0.0
 */
@Slf4j
@Component
@SpringBootTest(classes = WoopayOrderApplication.class)
public class PayOrderSmsTest {

	@Autowired
	private PayOrderMessage payOrderMessage;

	@Autowired
	private OrderLogPayService orderLogPayService;

	@Test
	public void mchSendMessage(){
		//5353949074
		OrderLogPay orderLogPay=orderLogPayService.getById("536610793924329472");
		R r= payOrderMessage.sendToMessageNotify(orderLogPay);
		log.info(r.getMsg());
//		R r=payOrderMessage.sendToMessageNotify(orderLogPay);
//		if(r.getData() == null){
//			throw new RuntimeException("不支持该交易类型");
//		}
	}
}
