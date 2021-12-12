import cn.hutool.core.io.FileUtil;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.service.channel.cpcn.WoopayChannelCpcnApplication;
import com.sunyard.woopay.service.channel.dto.request.ImageInfo;
import com.sunyard.woopay.service.channel.dto.request.PhotoCopyCollectDto;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.stereotype.Component;
import payment.api.util.GUIDGenerator;

import java.util.ArrayList;
import java.util.Base64;

/**
 * @ClassName PhotoCopyCollectTest
 * @PACKAGE_NAME: PACKAGE_NAME
 * @Description: 影硬件采集
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/12/12 12:20
 * @Version: V1.0
 */
@Slf4j
@Component
@SpringBootTest(classes = WoopayChannelCpcnApplication.class)
public class PhotoCopyCollectTest {

	@Test
	public void test4600() throws Exception {
		//4600-影硬件采集
		PhotoCopyCollectDto postReqBody = new PhotoCopyCollectDto();
		//影印件采集流水号
		postReqBody.setTxSN(GUIDGenerator.genGUID());//202111211724180132744288257
		//业务类型：
		postReqBody.setBusinessType("10");
		//用户类型：12=企业
		postReqBody.setUserType("11");
		//影印件明细，出现次数大于等于 1 次，
		ArrayList<ImageInfo> list = new ArrayList<>();
		ImageInfo imageInfo = new ImageInfo();
		imageInfo.setImageType("01");
		imageInfo.setImageType("10");
		String imageContent = new String(Base64.getEncoder().encode(FileUtil.readBytes("C:\\Users\\zhix.huang\\Pictures\\b1.png")));
		imageInfo.setImageContent(imageContent);
		list.add(imageInfo);
		postReqBody.setImageInfoList(list);
		log.info("请求参数{}", JSONUtil.toJsonStr(postReqBody));
		String response = HttpUtil.post("http://localhost:9090/photoCopyCollect", JSONUtil.toJsonStr(postReqBody));
		log.info("应答信息:{}", response);
	}
}
