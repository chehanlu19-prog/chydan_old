package com.sunyard.woopay.api.response;

import com.sunyard.woopay.api.WoopayResponseContent;
import lombok.Data;

/**
 * @ClassName QueryMktAcctResponse
 * @PACKAGE_NAME: com.sunyard.woopay.api.response
 * @Description: 营销账户信息查询响应业务参数
 * @Company: 杭州信雅达科技有限公司
 * @Author: zyf
 * @Date: 2022/01/13
 * @Version: V1.0
 */
@Data
public class QueryMktAcctResponse extends WoopayResponseContent {

	/**
	 * 账户号
	 */
	private String acctNo;

	/**
	 * 账户名称
	 */
	private String acctName;

	/**
	 * 账户营销余额
	 */
	private String mktUsableAmt;

	/**
	 * 账户状态
	 */
	private String acctStatus;

	/**
	 * 处理结果
	 */
	private String result;

	/**
	 * 结果描述
	 */
	private String resultMsg;
}
