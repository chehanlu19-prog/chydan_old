import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.service.channel.cpcn.WoopayChannelCpcnApplication;
import com.sunyard.woopay.service.channel.dto.request.MerchantIntoPieceQueryDto;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.stereotype.Component;
import payment.api.util.GUIDGenerator;

/**
 * @ClassName SignApplyTest
 * @PACKAGE_NAME: PACKAGE_NAME
 * @Description: 商户进件状态测试
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/12/12 12:29
 * @Version: V1.0
 */
@Slf4j
@Component
@SpringBootTest(classes = WoopayChannelCpcnApplication.class)
public class MacIntoPieceQueryTest {

	@Test
	public void macIntoPieceQueryTest() throws Exception {
		MerchantIntoPieceQueryDto merchantIntoPieceQueryDto = new MerchantIntoPieceQueryDto();
		//申请流水号
		merchantIntoPieceQueryDto.setApplyNo(GUIDGenerator.genGUID());
		log.info("请求参数{}", JSONUtil.toJsonStr(merchantIntoPieceQueryDto));
		String response = HttpUtil.post("http://localhost:9090/merchantIntoPiece", JSONUtil.toJsonStr(merchantIntoPieceQueryDto));
		log.info("应答信息:{}", response);
	}
}
