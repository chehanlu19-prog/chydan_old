package com.sunyard.woopay.credit.dto.resp;

import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @Description:用户授信信息查询
 * @Auther: li.xiang
 * @create: 2021/11/22
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreditQuotaQueryRespDto extends ApiRespContentDto implements Serializable {
	/**
	 * 授信额度
	 */
	@ApiModelProperty(value="授信额度")
	private String defaultQuota;
	/**
	 * 可用额度
	 */
	@ApiModelProperty(value="可用额度")
	private String usableQuota;
	/**
	 * 是否可分期
	 */
	@ApiModelProperty(value="是否可分期")
	private String canStage;

	/**
	 * 描述
	 */
	@ApiModelProperty(value="描述")
	private String msg;


}
