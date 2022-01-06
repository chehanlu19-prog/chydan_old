import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.service.channel.cpcn.WoopayChannelCpcnApplication;
import com.sunyard.woopay.service.channel.dto.request.SignApplyDto;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.stereotype.Component;
import payment.api.util.GUIDGenerator;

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
	public void signApplyTest() throws Exception {
		//7703-用户签约
		SignApplyDto signApplyDto = new SignApplyDto();
		//申请流水号
		signApplyDto.setApplyNo(GUIDGenerator.genGUID());
		//用户 ID
		signApplyDto.setUserID("user001");
		//协议模板编号
		signApplyDto.setProtocolNumber("00001");
		//协议签署人类型
		signApplyDto.setProtocolSignerType("10");
		//立即签约
		signApplyDto.setImmediatelySign("10");
		//后台通知地址
		signApplyDto.setNoticeURL("http://192.168.3.65:9090/notice/notify");
		log.info("请求参数{}", JSONUtil.toJsonStr(signApplyDto));
		String response = HttpUtil.post("http://localhost:9090/signApply", JSONUtil.toJsonStr(signApplyDto));
		log.info("应答信息:{}", response);
	}
}
