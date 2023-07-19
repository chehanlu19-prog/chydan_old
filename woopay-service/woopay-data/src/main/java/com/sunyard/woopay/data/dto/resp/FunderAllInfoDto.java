package com.sunyard.woopay.data.dto.resp;

import com.baomidou.mybatisplus.annotation.TableId;
import com.sunyard.woopay.common.core.annotation.MaxLength;
import com.sunyard.woopay.common.core.annotation.Pattern;
import com.sunyard.woopay.common.core.annotation.RangeLength;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author hanlu.che
 * @date 2023/5/30 17:36
 */
@Data
public class FunderAllInfoDto {

	/**
	 * 编号
	 */
	@TableId
	@ApiModelProperty(value="编号")
	private String organId;
	/**
	 * 类型
	 */
	@ApiModelProperty(value="类型 M-商户 P-平台 F-资方")
	private String type;
	/**
	 * 名称
	 */
	@ApiModelProperty(value="名称")
	private String name;
	/**
	 * 级别
	 */
	@ApiModelProperty(value="级别")
	private String level;
	/**
	 * 星级
	 */
	@ApiModelProperty(value="星级")
	private String starLevel;
	/**
	 * 唯一识别号
	 */
	@ApiModelProperty(value="唯一识别号")
	private String uniqueId;
	/**
	 * 联系人
	 */
	@ApiModelProperty(value="联系人")
	private String contactPerson;
	/**
	 * 联系人手机号
	 */
	@ApiModelProperty(value="联系人手机号")
	private String contactPersonPhone;
	/**
	 * 状态
	 */
	@ApiModelProperty(value="状态")
	private String status;

	/**
	 * 开户状态
	 */
	@ApiModelProperty(value="开户状态 0-未开户，1-已开户")
	private String acctStatus;

	/**
	 * 用户类型
	 */
	@ApiModelProperty(value="用户类型：01-个体工商户 00-企业用户")
	private String userType;


	@ApiModelProperty(value="配置编号")
	private String confId;

	/**
	 * 机构编号
	 */
	/**
	 * 加密方式
	 */
	@ApiModelProperty(value="加密方式 0-不加密 1-MD5")
	private String encryptType;
	/**
	 * 签名类型
	 */
	@ApiModelProperty(value="签名类型 RSA/MD5/NA")
	private String signType;
	/**
	 * 机构密钥
	 */
	@ApiModelProperty(value="机构密钥")
	private Object organKey;
	/**
	 * 系统密钥
	 */
	@ApiModelProperty(value="系统密钥")
	private Object sysKey;
	/**
	 * 签名规则
	 */
	@ApiModelProperty(value="签名规则")
	private String signRule;
	/**
	 * 扩展参数
	 */
	@ApiModelProperty(value="扩展参数")
	private Object extParam;
	/**
	 * 描述
	 */
	@ApiModelProperty(value="描述")
	private String description;

	private String versionType;

	/**
	 * 创建时间
	 */
	@ApiModelProperty(value="创建时间")
	private LocalDateTime createdTime;
	/**
	 * 更新时间
	 */
	@ApiModelProperty(value="更新时间")
	private LocalDateTime updatedTime;

}
