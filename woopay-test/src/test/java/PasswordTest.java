import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.api.WoopayClient;
import com.sunyard.woopay.api.WoopayResponse;
import com.sunyard.woopay.api.request.into.ResetBalancePwdRequest;
import com.sunyard.woopay.api.request.into.ResetPwdSmsCodeRequest;
import com.sunyard.woopay.api.request.into.UpdateBalancePwdRequest;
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
public class PasswordTest {


    @Autowired
    private WoopayClient woopayClient;

	/**
	 * 交易授权码重置-获取短信验证码
	 */
	@Test
	public void resetSmsCode() {
		ResetPwdSmsCodeRequest content = new ResetPwdSmsCodeRequest();
		content.setBizUserId("2021002");
		content.setBalanceAcctId("65641027687415808");
		WoopayResponse response = woopayClient.execute(content);
		System.out.println("应答数据："+JSONUtil.toJsonStr(response));
	}

	/**
	 * 交易授权码重置
	 */
	@Test
	public void resetPassword() {
		ResetBalancePwdRequest content = new ResetBalancePwdRequest();
		content.setBizUserId("2021002");
		content.setBalanceAcctId("65641027687415808");
		content.setNewPassword("123456");
		content.setSmsCode("480253");
		WoopayResponse response = woopayClient.execute(content);
		System.out.println("应答数据："+JSONUtil.toJsonStr(response));
	}


	/**
	 * 交易授权码修改
	 */
	@Test
	public void updatePassword() {
		UpdateBalancePwdRequest content = new UpdateBalancePwdRequest();
		content.setBizUserId("2021002");
		content.setBalanceAcctId("65641027687415808");
		content.setNewPassword("999111");
		content.setOriginalPassword("123456");
		WoopayResponse response = woopayClient.execute(content);
		System.out.println("应答数据："+JSONUtil.toJsonStr(response));
	}









}
