package com.sunyard.woopay.api.response;

import com.sunyard.woopay.api.WoopayResponseContent;
import lombok.Data;

/**
 * @ClassName QueryBankacctResponse
 * @PACKAGE_NAME: com.sunyard.woopay.api.response
 * @Description: 机构绑定银行账户查询响应业务参数
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/12/2 19:53
 * @Version: V1.0
 */
@Data
public class QueryBankacctResponse extends WoopayResponseContent {

	/**
	 * 银行账户编号
	 */
	private String bkAcctId;
	/**
	 * 所属源类型
	 */
	private String blngSrcTp;

	/**
	 * 所属源编号
	 */
	private String blngSrcId;

	/**
	 * 通道编号
	 */
	private String galleryId;

	/**
	 * 银行账户号
	 */
	private String bkAcctNo;

	/**
	 * 银行账户名称
	 */
	private String bkAcctName;

	/**
	 * 银行预留手机号
	 */
	private String mobile;

	/**
	 * 开户银行所在地
	 */
	private String acctLssrAddr;

	/**
	 * 开户银行分支行名称
	 */
	private String branchName;

	/**
	 * 人民银行联行号
	 */
	private String interbkNo;

	/**
	 * 省份
	 */
	private String prvnc;

	/**
	 * 城市
	 */
	private String city;

	/**
	 * 状态
	 */
	private String status;
}
