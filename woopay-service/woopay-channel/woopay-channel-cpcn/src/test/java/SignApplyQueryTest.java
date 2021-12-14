import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.service.channel.cpcn.WoopayChannelCpcnApplication;
import com.sunyard.woopay.service.channel.dto.request.SignStatusQuerySto;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.stereotype.Component;
import payment.api.util.GUIDGenerator;

/**
 * @ClassName SignApplyTest
 * @PACKAGE_NAME: PACKAGE_NAME
 * @Description: 签约状态查询测试
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/12/12 12:29
 * @Version: V1.0
 */
@Slf4j
@Component
@SpringBootTest(classes = WoopayChannelCpcnApplication.class)
public class SignApplyQueryTest {

//	@Test
//	public void signApplyQueryTest() throws Exception {
//		//7703-用户签约
//		SignStatusQuerySto signStatusQuerySto = new SignStatusQuerySto();
//		//申请流水号
//		signStatusQuerySto.setApplyNo("523099193154207744");
//		log.info("请求参数{}", JSONUtil.toJsonStr(signStatusQuerySto));
//		String response = HttpUtil.post("http://localhost:9090/signStatusQuery", JSONUtil.toJsonStr(signStatusQuerySto));
//		log.info("应答信息:{}", response);
//	}


	public static void main(String[] args) {
		//7703-用户签约
		SignStatusQuerySto signStatusQuerySto = new SignStatusQuerySto();
		//申请流水号
		signStatusQuerySto.setApplyNo("523101059145531392");
		log.info("请求参数{}", JSONUtil.toJsonStr(signStatusQuerySto));
		String response = HttpUtil.post("http://localhost:9090/signStatusQuery", JSONUtil.toJsonStr(signStatusQuerySto));
		log.info("应答信息:{}", response);
	}
}
