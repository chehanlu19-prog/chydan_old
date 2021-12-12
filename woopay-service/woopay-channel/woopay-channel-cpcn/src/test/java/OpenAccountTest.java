import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.service.channel.cpcn.WoopayChannelCpcnApplication;
import com.sunyard.woopay.service.channel.dto.request.OpenAccountDto;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.stereotype.Component;
import payment.api.util.GUIDGenerator;

/**
 * @ClassName OpenAccountTest
 * @PACKAGE_NAME: PACKAGE_NAME
 * @Description: 开户测试
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/12/12 10:53
 * @Version: V1.0
 */
@Slf4j
@Component
@SpringBootTest(classes = WoopayChannelCpcnApplication.class)
public class OpenAccountTest {

	@Test
	public void test4601() throws Exception {
		//4600-开户
		String url = "https://test.cpcn.com.cn/Gateway/InterfaceII";
		OpenAccountDto openAccountDto = new OpenAccountDto();
		//开户交易流水号
		openAccountDto.setTxSN(GUIDGenerator.genGUID());
		//用户ID
		openAccountDto.setUserID("bindcard001");
		//用户类型
		openAccountDto.setUserType("12");
		//账户层级:
		openAccountDto.setAccountLevel("10");
		//影印件采集交易流水号
		openAccountDto.setImageCollectionTxSN("202111221713130814205490616");
		//业务类型
		openAccountDto.setBusinessType("10");
		//企业开户选择域,企业名称
		openAccountDto.setCorporationName("峡谷电风扇");
		//客户简称
		openAccountDto.setCorporationShort("XM");
		//分类类别
		openAccountDto.setCategoryType("501 ");
		//企业邮箱
		openAccountDto.setCorEmail("123@qq.com");
		//企业地址
		openAccountDto.setCorAddress("浙江省杭州滨江区江南大道");
		//省
		openAccountDto.setProvince("33");
		//市
		openAccountDto.setCity("330100");
		//区/县
		openAccountDto.setDistrict("330108");
		//行业代码
		openAccountDto.setIndustryBelongType("176");
		//通用行业代码
		openAccountDto.setIndustry("C3852");
		//企业规模：
		openAccountDto.setScale("03");
		//企业银行账户
		openAccountDto.setBasicAcctNo("6255861839201749130");
		//企业类型
		openAccountDto.setCorType("01");
		//统一社会信息证代码
		openAccountDto.setUnifiedSocialCreditCode("91320105302556223H");
		//统一社会信息证代码有效期
		openAccountDto.setAllLicenceExpiryDate("20991231");
		//法人姓名
		openAccountDto.setLegalPersonName("二环路");
		//法人证件类型：
		openAccountDto.setLegalCredentialType("0");
		//法人证件号码：
		openAccountDto.setLegalCredentialNumber("320102199203079892");
		//法人证件发证日
		openAccountDto.setLegalPersonIssDate("20190809");
		//法人证件到期日
		openAccountDto.setLegalPersonExpiryDate("20991231");
		//法人联系电话
		openAccountDto.setLegalPersonContactNumber("18362918300");
		//法人邮箱
		openAccountDto.setLegalPersonEmail("123@qq.com");

		log.info("请求参数{}", JSONUtil.toJsonStr(openAccountDto));
		String response = HttpUtil.post("http://localhost:9090/openAccount", JSONUtil.toJsonStr(openAccountDto));
		log.info("应答信息:{}", response);

	}
}
