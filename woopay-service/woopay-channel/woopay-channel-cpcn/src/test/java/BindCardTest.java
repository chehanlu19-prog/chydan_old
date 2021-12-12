import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.service.channel.cpcn.WoopayChannelCpcnApplication;
import com.sunyard.woopay.service.channel.dto.request.CardBindConfirmDto;
import com.sunyard.woopay.service.channel.dto.request.CardBindDto;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.stereotype.Component;
import payment.api.util.GUIDGenerator;

/**
 * @ClassName BindCardTest
 * @PACKAGE_NAME: PACKAGE_NAME
 * @Description: 绑卡
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/12/12 11:19
 * @Version: V1.0
 */
@Slf4j
@Component
@SpringBootTest(classes = WoopayChannelCpcnApplication.class)
public class BindCardTest {

	@Test
	public void test4611() throws Exception {
		//4600-绑卡
		CardBindDto cardBindDto = new CardBindDto();
		//绑卡流水号
		cardBindDto.setBindingTxSN(GUIDGenerator.genGUID());
		//用户ID
		cardBindDto.setUserID("bindcard001");
		//卡类型
		cardBindDto.setBankCardType("10");
		//操作标识:10=绑卡
		cardBindDto.setOperationFlag("10");
		//绑卡验证方式：20=小额打款-提现绑卡
		cardBindDto.setBindingWay("20");
		//证件类型
		cardBindDto.setCredentialType("0");
		//身份证号
		cardBindDto.setCredentialNumber("620444199709071914");
		//绑定银行 ID
		cardBindDto.setBankID("100");
		//账户类型：
		cardBindDto.setBankAccountType("12");
		//银行账户名
		cardBindDto.setBankAccountName("100");
		//银行账户号
		cardBindDto.setBankAccountNumber("6255861839201749110");
		//银行卡预留手机号
		cardBindDto.setBankPhoneNumber("18362918308");
		//分支行名称
		cardBindDto.setBranchName("邮政银行");
		//省
		cardBindDto.setProvince("33");
		//市
		cardBindDto.setCity("330100");
		//后台通知地址
		cardBindDto.setNoticeURL("http://192.168.3.65:9090/notice/notify");
		log.info("请求参数{}", JSONUtil.toJsonStr(cardBindDto));
		String response = HttpUtil.post("http://localhost:9090/cardBind", JSONUtil.toJsonStr(cardBindDto));
		log.info("应答信息:{}", response);
	}

	@Test
	public void test4613() throws Exception {
		//4613-绑卡确认
		CardBindConfirmDto cardBindConfirmDto = new CardBindConfirmDto();
		cardBindConfirmDto.setTxSN("202112121203393001124866286");
		cardBindConfirmDto.setVerifyWay("20");
		//tx4613Request.setSMSCode("134679");
		cardBindConfirmDto.setAmount("3");
//        tx4613Request.process();
		log.info("请求参数{}", JSONUtil.toJsonStr(cardBindConfirmDto));
		String response = HttpUtil.post("http://localhost:9090/cardBindConfirm", JSONUtil.toJsonStr(cardBindConfirmDto));
		log.info("应答信息:{}", response);

	}
}
