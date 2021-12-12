import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.service.channel.cpcn.WoopayChannelCpcnApplication;
import com.sunyard.woopay.service.channel.dto.request.WithDrawalDto;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.stereotype.Component;
import payment.api.util.GUIDGenerator;

/**
 * @ClassName SignApplyTest
 * @PACKAGE_NAME: PACKAGE_NAME
 * @Description: 提现测试
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/12/12 12:29
 * @Version: V1.0
 */
@Slf4j
@Component
@SpringBootTest(classes = WoopayChannelCpcnApplication.class)
public class WiithDrawTest {

	@Test
	public void wiithDrawTest() throws Exception {
		WithDrawalDto withDrawalDto = new WithDrawalDto();
		//交易流水号
		withDrawalDto.setTxSN(GUIDGenerator.genGUID());
		//用户ID
		withDrawalDto.setUserID("0001");
		//已绑定银行账户流水号
		withDrawalDto.setBindingTxSN(GUIDGenerator.genGUID());
		//交易金额
		withDrawalDto.setAmount("100000");
		//后台通知地址
		withDrawalDto.setNoticeURL("http://192.168.3.65:9090/notice/notify");
		//到账类型
		withDrawalDto.setArrivalType("10");
		log.info("请求参数{}", JSONUtil.toJsonStr(withDrawalDto));
		String response = HttpUtil.post("http://localhost:9090/withDrawal", JSONUtil.toJsonStr(withDrawalDto));
		log.info("应答信息:{}", response);
	}
}
