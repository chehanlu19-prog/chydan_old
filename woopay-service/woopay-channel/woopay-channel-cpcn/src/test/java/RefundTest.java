import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.service.channel.cpcn.WoopayChannelCpcnApplication;
import com.sunyard.woopay.service.channel.dto.request.RefundDto;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.stereotype.Component;
import payment.api.util.GUIDGenerator;

/**
 * @ClassName SignApplyTest
 * @PACKAGE_NAME: PACKAGE_NAME
 * @Description: 退款测试
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/12/12 12:29
 * @Version: V1.0
 */
@Slf4j
@Component
@SpringBootTest(classes = WoopayChannelCpcnApplication.class)
public class RefundTest {

	@Test
	public void refundTest() throws Exception {
		RefundDto refundDto = new RefundDto();
		//退款交易流水号
		refundDto.setTxSN(GUIDGenerator.genGUID());
		//原支付交易流水号
		refundDto.setPaymentTxSN(GUIDGenerator.genGUID());
		//原支付交易时间
		refundDto.setSourceTxTime("20211212");
		//退款方式
		refundDto.setAmount("100");
		//撤销金额
		refundDto.setCancelAmount("20");
		//后台通知地址
		refundDto.setNoticeURL("http://192.168.3.65:9090/notice/notify");
		log.info("请求参数{}", JSONUtil.toJsonStr(refundDto));
		String response = HttpUtil.post("http://localhost:9090/refund", JSONUtil.toJsonStr(refundDto));
		log.info("应答信息:{}", response);
	}
}
