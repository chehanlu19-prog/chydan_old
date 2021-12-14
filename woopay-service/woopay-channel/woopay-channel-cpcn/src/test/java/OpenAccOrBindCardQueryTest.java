import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.service.channel.cpcn.WoopayChannelCpcnApplication;
import com.sunyard.woopay.service.channel.dto.request.AccountOrCardQueryDto;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.stereotype.Component;

/**
 * @ClassName OpenAccOrBindCardQueryTest
 * @PACKAGE_NAME: PACKAGE_NAME
 * @Description: 开户/绑卡查询
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/12/12 12:18
 * @Version: V1.0
 */
@Slf4j
@Component
@SpringBootTest(classes = WoopayChannelCpcnApplication.class)
public class OpenAccOrBindCardQueryTest {

	/*@Test
	public void test4616() throws Exception {
		//4613-开户/绑卡查询
		String url = "https://test.cpcn.com.cn/Gateway/InterfaceII";
		AccountOrCardQueryDto accountOrCardQueryDto = new AccountOrCardQueryDto();
		//原业务流水号
		accountOrCardQueryDto.setSourceTxSN("522718503682179072");
		//原业务交易编码 4601=开户 4611=绑卡
		accountOrCardQueryDto.setSourceTxCode("4611");
		//操作标识,10:绑卡,20:解绑,30:升级
		accountOrCardQueryDto.setOperationFlag("10");
		//用户类型,11:个人用户,12:企业用户,13:个体工商
		accountOrCardQueryDto.setUserType("12");
		log.info("请求参数{}", JSONUtil.toJsonStr(accountOrCardQueryDto));
		String response = HttpUtil.post("http://localhost:9090/accountOrCardQuery", JSONUtil.toJsonStr(accountOrCardQueryDto));
		log.info("应答信息:{}", response);
	}*/

	public static void main(String[] args) {
		//4613-开户/绑卡查询
		String url = "https://test.cpcn.com.cn/Gateway/InterfaceII";
		AccountOrCardQueryDto accountOrCardQueryDto = new AccountOrCardQueryDto();
		//原业务流水号
		accountOrCardQueryDto.setSourceTxSN("522718503682179072");
		//原业务交易编码 4601=开户 4611=绑卡
		accountOrCardQueryDto.setSourceTxCode("4611");
		//操作标识,10:绑卡,20:解绑,30:升级
		accountOrCardQueryDto.setOperationFlag("10");
		//用户类型,11:个人用户,12:企业用户,13:个体工商
		accountOrCardQueryDto.setUserType("12");
		log.info("请求参数{}", JSONUtil.toJsonStr(accountOrCardQueryDto));
		String response = HttpUtil.post("http://localhost:9090/accountOrCardQuery", JSONUtil.toJsonStr(accountOrCardQueryDto));
		log.info("应答信息:{}", response);
	}
}
