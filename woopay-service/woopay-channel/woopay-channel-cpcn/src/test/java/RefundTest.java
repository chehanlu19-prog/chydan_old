import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONUtil;
import com.kuye.chydan.common.core.util.StringUtils;
import com.kuye.chydan.service.channel.dto.request.RefundDto;
import com.kuye.chydan.service.channel.dto.request.SplitItem;
import com.sunyard.woopay.service.channel.cpcn.WoopayChannelCpcnApplication;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.stereotype.Component;
import payment.api.util.GUIDGenerator;

import java.util.ArrayList;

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
		String guid = GUIDGenerator.genGUID();
		//退款交易流水号
		refundDto.setTxSN(guid);
		//原支付交易流水号 pay_no
		refundDto.setPaymentTxSN("637685278043013120");
		//原支付交易时间 resp_time
		refundDto.setSourceTxTime("20221026");
		//退款方式
		refundDto.setAmount("2.5");

		//后台通知地址
		refundDto.setNoticeURL("http://192.168.3.65:9090/notice/notify");
		log.info("请求参数{}", JSONUtil.toJsonStr(refundDto));
		String response = HttpUtil.post("http://localhost:9090/refund", JSONUtil.toJsonStr(refundDto));
		log.info("应答信息:{}", response);
	}

	@Test
	public void refundSpiltTest() throws Exception {
		RefundDto refundDto = new RefundDto();
		String guid = GUIDGenerator.genGUID();
		//退款交易流水号
		refundDto.setTxSN(guid);
		//原支付交易流水号：pay_id
		refundDto.setPaymentTxSN("637686952631468032");
		//原支付交易时间
		refundDto.setSourceTxTime("20221026");
		//退款方式
		refundDto.setAmount("2.40");

		ArrayList<SplitItem> splitItems = new ArrayList<>();
		//查询资方账户信息
		SplitItem splitMchFee = new SplitItem();
		splitMchFee.setSplitTxSN(guid);
		// 对应字段：pay_split_id
		splitMchFee.setSplitPaymentTxSN("63768695263146803200");
		//payee_acct_no
		splitMchFee.setSplitUserID("529044898469380097");
		splitMchFee.setSplitAmount("2.4");
		splitItems.add(splitMchFee);
		refundDto.setSplitItemsList(splitItems);
		//后台通知地址
		refundDto.setNoticeURL("http://192.168.3.65:9090/notice/notify");
		log.info("请求参数{}", JSONUtil.toJsonStr(refundDto));
		String response = HttpUtil.post("http://139.224.188.233:9105/refund", JSONUtil.toJsonStr(refundDto));
		log.info("应答信息:{}", response);
	}
}
