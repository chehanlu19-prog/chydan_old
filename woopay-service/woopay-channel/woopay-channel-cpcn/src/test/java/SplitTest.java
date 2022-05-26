import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.service.channel.dto.request.PayApiDto;
import com.sunyard.woopay.service.channel.dto.request.UserInfoQueryDto;
import com.sunyard.woopay.service.channel.dto.response.UserAccountQueryResDto;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.stereotype.Component;
import payment.api.util.GUIDGenerator;

/**
 * @ClassName SignApplyTest
 * @PACKAGE_NAME: PACKAGE_NAME
 * @Description: 退款查询测试
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/12/12 12:29
 * @Version: V1.0
 */
@Slf4j
@Component
public class SplitTest {

	@Test
	public void splitTest() throws Exception {
		PayApiDto payApiDto = new PayApiDto();
		payApiDto.setTxSN(GUIDGenerator.genGUID());//交易流水号
		payApiDto.setPayerUserID("523587051950440449");//付款用户id
		payApiDto.setPayeeUserID("524246468471554049");//收款用户id
		payApiDto.setPayeeAccountNumber("");//收款用户账号
		payApiDto.setPaymentWay("00");//00=余额支付
		payApiDto.setNoticeURL("");//后台通知地址
		payApiDto.setDeductionSettlementFlag("");//实时扣收手续费挂账的结算标识
		payApiDto.setAmount("30");//分账金额
		//退款交易流水号
		log.info("请求参数{}", JSONUtil.toJsonStr(payApiDto));
		String response = HttpUtil.post("http://localhost:9090/payApi", JSONUtil.toJsonStr(payApiDto));
		log.info("应答信息:{}", response);

	}
	@Test
	public void userAccountQuery() throws Exception {
		UserAccountQueryResDto payApiDto = new UserAccountQueryResDto();
		payApiDto.setUserID("533703987589808128");
		//商户收款户
		log.info("请求参数{}", JSONUtil.toJsonStr(payApiDto));
		String response = HttpUtil.post("http://localhost:9090/userAccountQuery", JSONUtil.toJsonStr(payApiDto));
		log.info("应答信息:{}", response);

	}


	@Test
	public void userInfoQuery() throws Exception {
		UserInfoQueryDto payApiDto = new UserInfoQueryDto();
		payApiDto.setUserID("523587051950440449");
		//商户收款户
		log.info("请求参数{}", JSONUtil.toJsonStr(payApiDto));
		String response = HttpUtil.post("http://localhost:9090/userInfoQuery", JSONUtil.toJsonStr(payApiDto));
		log.info("应答信息:{}", response);

	}
	@Test
	public void platUserInfoQuery() throws Exception {
		UserInfoQueryDto payApiDto = new UserInfoQueryDto();
		payApiDto.setUserID("524246468471554049");
		//资方账户
		log.info("请求参数{}", JSONUtil.toJsonStr(payApiDto));
		String response = HttpUtil.post("http://localhost:9090/userInfoQuery", JSONUtil.toJsonStr(payApiDto));
		log.info("应答信息:{}", response);

	}
}
