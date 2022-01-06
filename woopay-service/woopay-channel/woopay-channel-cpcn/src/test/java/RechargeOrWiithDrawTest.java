import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.service.channel.cpcn.WoopayChannelCpcnApplication;
import com.sunyard.woopay.service.channel.dto.request.RechargeOrWithDrawalQueryDto;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.stereotype.Component;
import payment.api.util.GUIDGenerator;

/**
 * @ClassName SignApplyTest
 * @PACKAGE_NAME: PACKAGE_NAME
 * @Description: 充值/提现测试
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/12/12 12:29
 * @Version: V1.0
 */
@Slf4j
@Component
@SpringBootTest(classes = WoopayChannelCpcnApplication.class)
public class RechargeOrWiithDrawTest {

	@Test
	public void macIntoPieceQueryTest() throws Exception {
		RechargeOrWithDrawalQueryDto queryDto = new RechargeOrWithDrawalQueryDto();
		//原交易流水号
		queryDto.setSourceTxSN(GUIDGenerator.genGUID());
		//原业务交易编码：
		queryDto.setSourceTxCode("4641");
		log.info("请求参数{}", JSONUtil.toJsonStr(queryDto));
		String response = HttpUtil.post("http://localhost:9090/rechargeOrWithDrawalQuery", JSONUtil.toJsonStr(queryDto));
		log.info("应答信息:{}", response);
	}
}
