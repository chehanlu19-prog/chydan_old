import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpUtil;
import com.sunyard.woopay.service.order.WoopayOrderApplication;
import com.sunyard.woopay.service.order.schedule.OrderCloseSchedule;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.stereotype.Component;

/**
 * @ClassName: SchrduleTest
 * @Deescription: 定时任务测试
 * @Author: guangw.dang
 * @Date: 2021/12/23 10:59
 * @Version: V1.0
 **/
@Slf4j
@Component
@SpringBootTest(classes = WoopayOrderApplication.class)
public class SchrduleTest {

	@Autowired
	private OrderCloseSchedule orderCloseSchedule;

	@Test
	public void orderCloseTest(){
		orderCloseSchedule.orderClose();
	}

	@Test
	public void repayAcctTest(){
		String apiUrl = "http://localhost:8083/trade/query";
		HttpRequest post = HttpUtil.createPost(apiUrl);
	}
}
