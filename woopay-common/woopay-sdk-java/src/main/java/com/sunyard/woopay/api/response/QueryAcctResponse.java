package com.sunyard.woopay.api.response;

import com.sunyard.woopay.api.WoopayResponseContent;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * @ClassName QueryAcctRespDto
 * @PACKAGE_NAME: com.sunyard.woopay.api.response
 * @Description: 电子账簿查询响应业务参数
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/12/2 19:47
 * @Version: V1.0
 */
@Data
public class QueryAcctResponse extends WoopayResponseContent {

	/**
	 * 所属源类型
	 */
	private String blngSrcTp;

	/**
	 * 所属源编号
	 */
	private String blngSrcId;

	/**
	 * 账户信息
	 */
	private List<Map<String,Object>> acctInfo;
}
