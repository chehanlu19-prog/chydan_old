import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.service.channel.cpcn.WoopayChannelCpcnApplication;
import com.sunyard.woopay.service.channel.dto.request.StatementDownloadDto;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.stereotype.Component;

/**
 * @ClassName SignApplyTest
 * @PACKAGE_NAME: PACKAGE_NAME
 * @Description: 对账单下载测试
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/12/12 12:29
 * @Version: V1.0
 */
@Slf4j
@Component
@SpringBootTest(classes = WoopayChannelCpcnApplication.class)
public class StatementDownLoadTest {

	@Test
	public void statementDownLoadTest() throws Exception {
		StatementDownloadDto downloadDto = new StatementDownloadDto();
		//退款交易流水号
		downloadDto.setBillDate("20211201");
		//收款用户 ID
		downloadDto.setPayeeUserID("0001");
		log.info("请求参数{}", JSONUtil.toJsonStr(downloadDto));
		String response = HttpUtil.post("http://localhost:9090/statementDownload", JSONUtil.toJsonStr(downloadDto));
		log.info("应答信息:{}", response);
	}
}
