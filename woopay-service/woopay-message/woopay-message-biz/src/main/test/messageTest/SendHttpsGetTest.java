package messageTest;

import com.sunyard.woopay.common.core.util.HttpTools;
import com.sunyard.woopay.common.core.util.enums.RequestMethodEnum;

/**
 * @author wd
 * @program: woopay
 * @description: 获取小程序全局唯一后台接口调用凭据（access_token）
 * @date 2022-01-18 15:28:58
 * @Version 1.0
 */
public class SendHttpsGetTest {
	public static void main(String[] args) {
		String apiUrl = "https://api.weixin.qq.com/cgi-bin/token";
		String appid = "wxd6c1b326a0ad386d";
		String secret = "49ba5b5ed336e181be5ddf0e94a13354";
		String params = "grant_type=client_credential&appid="+appid+"&secret="+secret;
		System.out.println("请求参数:" + params);
		String respMsg = HttpTools.httpsRequest(apiUrl, RequestMethodEnum.GET.getCode(),params);
		System.out.println("响应结果:" + respMsg);
	}
}
