import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.service.channel.cpcn.WoopayChannelCpcnApplication;
import com.sunyard.woopay.service.channel.dto.request.AccountOrCardQueryDto;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.stereotype.Component;

/**
 * @ClassName OpenAccOrBindCardQueryTest
 * @PACKAGE_NAME: PACKAGE_NAME
 * @Description: 开户/绑卡查询
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/12/12 12:18
 * @Version: V1.0
 */
@Slf4j
@Component
@SpringBootTest(classes = WoopayChannelCpcnApplication.class)
public class OpenAccOrBindCardQueryTest {

	@Test
	public void test4616() throws Exception {
		//4613-开户/绑卡查询
		String url = "https://test.cpcn.com.cn/Gateway/InterfaceII";
		AccountOrCardQueryDto accountOrCardQueryDto = new AccountOrCardQueryDto();
		accountOrCardQueryDto.setSourceTxSN("202112091711179383055492896");
		accountOrCardQueryDto.setSourceTxCode("4611");
		accountOrCardQueryDto.setOperationFlag("10");
		accountOrCardQueryDto.setUserType("12");
		log.info("请求参数{}", JSONUtil.toJsonStr(accountOrCardQueryDto));
		String response = HttpUtil.post("http://localhost:9090/accountOrCardQuery", JSONUtil.toJsonStr(accountOrCardQueryDto));
		log.info("应答信息:{}", response);
	}
}
