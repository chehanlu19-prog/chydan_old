import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.api.WoopayClient;
import com.sunyard.woopay.api.WoopayResponse;
import com.sunyard.woopay.api.request.route.AcctRouteQueryRequest;
import com.sunyard.woopay.api.request.route.AcctRouteUpdateRequest;
import com.sunyard.woopay.test.WoopayPayTestApplication;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

/**
 * @Description 单元测试
 * @Author : daoq.c
 * @Date : 2021/1/29 16:44
 * @Version : 1.0
 */
@RunWith(SpringJUnit4ClassRunner.class)
@SpringBootTest(classes = WoopayPayTestApplication.class)
public class AcctRouteTest {


    @Autowired
    private WoopayClient woopayClient;

	/**
	 * 账户路由查询
	 */
	@Test
	public void queryAcctRoute() {
		AcctRouteQueryRequest content = new AcctRouteQueryRequest();
		content.setBizSysId("0001");
		WoopayResponse response = woopayClient.execute(content);
		System.out.println("应答数据："+JSONUtil.toJsonStr(response));
	}

	/**
	 * 账户路由修改
	 */
	@Test
	public void updateAcctRoute() {
		AcctRouteUpdateRequest content = new AcctRouteUpdateRequest();
		content.setBizUserId("2021001");
		content.setAcctRouteId("AT000003");
		WoopayResponse response = woopayClient.execute(content);
		System.out.println("应答数据："+JSONUtil.toJsonStr(response));
	}

}
