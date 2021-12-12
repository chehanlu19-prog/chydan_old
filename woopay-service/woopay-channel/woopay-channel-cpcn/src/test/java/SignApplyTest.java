import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.service.channel.cpcn.WoopayChannelCpcnApplication;
import com.sunyard.woopay.service.channel.dto.response.SignApplyResDto;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.stereotype.Component;

/**
 * @ClassName SignApplyTest
 * @PACKAGE_NAME: PACKAGE_NAME
 * @Description: 签约申请测试
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/12/12 12:29
 * @Version: V1.0
 */
@Slf4j
@Component
@SpringBootTest(classes = WoopayChannelCpcnApplication.class)
public class SignApplyTest {

	@Test
	public void test4600() throws Exception {
		//7703-用户签约
		SignApplyResDto signApplyResDto = new SignApplyResDto();

		log.info("请求参数{}", JSONUtil.toJsonStr(signApplyResDto));
		String response = HttpUtil.post("http://localhost:9090/photoCopyCollect", JSONUtil.toJsonStr(signApplyResDto));
		log.info("应答信息:{}", response);
	}
}
