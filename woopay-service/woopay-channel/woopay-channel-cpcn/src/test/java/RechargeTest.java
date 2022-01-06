import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.service.channel.cpcn.WoopayChannelCpcnApplication;
import com.sunyard.woopay.service.channel.dto.request.RechargeDto;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.stereotype.Component;
import payment.api.util.GUIDGenerator;

/**
 * @ClassName SignApplyTest
 * @PACKAGE_NAME: PACKAGE_NAME
 * @Description: 充值测试
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/12/12 12:29
 * @Version: V1.0
 */
@Slf4j
@Component
@SpringBootTest(classes = WoopayChannelCpcnApplication.class)
public class RechargeTest {

	@Test
	public void macIntoPieceQueryTest() throws Exception {
		RechargeDto rechargeDto = new RechargeDto();
		//交易流水号
		rechargeDto.setTxSN(GUIDGenerator.genGUID());
		//用户ID
		rechargeDto.setUserID("0001");
		//交易金额
		rechargeDto.setAmount("100000");
		//后台通知地址
		rechargeDto.setNoticeURL("http://192.168.3.65:9090/notice/notify");
		//回调 URL 地址
		rechargeDto.setPageURL("http://192.168.3.65:9090/notice/notify");
		//银行ID
		rechargeDto.setBankID("100");
		//账户类型
		rechargeDto.setBankAccountType("12");
		log.info("请求参数{}", JSONUtil.toJsonStr(rechargeDto));
		String response = HttpUtil.post("http://localhost:9090/recharge", JSONUtil.toJsonStr(rechargeDto));
		log.info("应答信息:{}", response);
	}
}
