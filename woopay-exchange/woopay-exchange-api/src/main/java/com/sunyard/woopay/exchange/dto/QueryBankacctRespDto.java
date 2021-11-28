package com.sunyard.woopay.exchange.dto;


import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;
import java.util.Map;


/**
 * @Description 机构绑定银行账户查询
 * @Author : zyf
 * @Date : 2021/11/26 15:41
 * @Version : 1.0
 */
@Data
@ApiModel(value = "机构绑定银行账户查询响应业务参数")
public class QueryBankacctRespDto extends ApiRespContentDto {

	/**
	 * 银行账户编号
	 */
	@ApiModelProperty(value="银行账户编号")
	private String bkAcctId;
	/**
	 * 所属源类型
	 */
	@ApiModelProperty(value="所属源类型")
	private String blngSrcTp;

	/**
	 * 所属源编号
	 */
	@ApiModelProperty(value="所属源编号")
	private String blngSrcId;

	/**
	 * 通道编号
	 */
	@ApiModelProperty(value="通道编号")
	private String galleryId;

	/**
	 * 银行账户号
	 */
	@ApiModelProperty(value="银行账户号")
	private String bkAcctNo;

	/**
	 * 银行账户名称
	 */
	@ApiModelProperty(value="银行账户名称")
	private String bkAcctName;

	/**
	 * 银行预留手机号
	 */
	@ApiModelProperty(value="银行预留手机号")
	private String mobile;

	/**
	 * 开户银行所在地
	 */
	@ApiModelProperty(value="开户银行所在地")
	private String acctLssrAddr;

	/**
	 * 开户银行分支行名称
	 */
	@ApiModelProperty(value="开户银行分支行名称")
	private String branchName;

	/**
	 * 人民银行联行号
	 */
	@ApiModelProperty(value="人民银行联行号")
	private String interbkNo;

	/**
	 * 省份
	 */
	@ApiModelProperty(value="省份")
	private String prvnc;

	/**
	 * 城市
	 */
	@ApiModelProperty(value="城市")
	private String city;

	/**
	 * 状态
	 */
	@ApiModelProperty(value="状态")
	private String status;


}
