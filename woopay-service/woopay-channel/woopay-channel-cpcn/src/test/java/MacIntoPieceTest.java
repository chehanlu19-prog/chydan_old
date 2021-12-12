import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.service.channel.cpcn.WoopayChannelCpcnApplication;
import com.sunyard.woopay.service.channel.dto.request.AttachInfo;
import com.sunyard.woopay.service.channel.dto.request.MerchantIntoPieceDto;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.stereotype.Component;
import payment.api.util.GUIDGenerator;

import java.util.ArrayList;

/**
 * @ClassName SignApplyTest
 * @PACKAGE_NAME: PACKAGE_NAME
 * @Description: 商户签约测试
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/12/12 12:29
 * @Version: V1.0
 */
@Slf4j
@Component
@SpringBootTest(classes = WoopayChannelCpcnApplication.class)
public class MacIntoPieceTest {

	@Test
	public void signApplyQueryTest() throws Exception {
		MerchantIntoPieceDto merchantIntoPieceDto = new MerchantIntoPieceDto();
		//申请流水号
		merchantIntoPieceDto.setApplyNo(GUIDGenerator.genGUID());
		//用户ID
		merchantIntoPieceDto.setUserID("0001");
		//银行账户绑定流水号
		merchantIntoPieceDto.setBindingTxSN(GUIDGenerator.genGUID());
		//支付方式
		merchantIntoPieceDto.setPayWay("10");
		//行业类型
		merchantIntoPieceDto.setCategory("176");
		//客服电话
		merchantIntoPieceDto.setServicePhone("12134563452");
		ArrayList<AttachInfo> attachInfoList = new ArrayList<>();
		AttachInfo attachInfo1 = new AttachInfo();
		//支付类别
		attachInfo1.setPayType("00");
		attachInfoList.add(attachInfo1);
		AttachInfo attachInfo2 = new AttachInfo();
		//支付类别
		attachInfo2.setPayType("12");
		//appleID
		attachInfo2.setAppID("123456");
		attachInfoList.add(attachInfo2);
		merchantIntoPieceDto.setAttachInfoList(attachInfoList);
		log.info("请求参数{}", JSONUtil.toJsonStr(merchantIntoPieceDto));
		String response = HttpUtil.post("http://localhost:9090/signApply", JSONUtil.toJsonStr(merchantIntoPieceDto));
		log.info("应答信息:{}", response);
	}
}
