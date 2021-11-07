package com.sunyard.woopay.credit.dto;

import com.sunyard.woopay.common.core.constant.enums.BizUserTypeEnum;
import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.credit.exception.IntoException;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zhf
 * @program: woopay
 * @description: 用户信息同步
 * @date 2021-03-18 15:32:26
 * @Version 1.0
 */
@Data
@ApiModel(value = "用户信息同步请求参数")
public class UserInfoSyncReqDto implements ApiReqContentDto {
	/**
	 * 主键
	 */
	@ApiModelProperty(value="主键")
	private String userId;
	/**
	 * 业务用户号
	 */
	@ApiModelProperty(value="业务用户号")
	private String bizUsrId;
	/**
	 * 业务用户名称
	 */
	@ApiModelProperty(value="业务用户名称")
	private String refUsrName;
	/**
	 * 用户类型
	 */
	@ApiModelProperty(value="用户类型")
	private String usrType;
	/**
	 * 状态
	 */
	@ApiModelProperty(value="状态")
	private String status;
	/**
	 * 进件标识
	 */
	@ApiModelProperty(value="进件标识")
	private String applyFlag;
	/**
	 * 自定义参数
	 */
	@ApiModelProperty(value="自定义参数")
	private Object metadata;

	@Override
	public void validateParam() {

	}
	public void validateParamList(Integer i) {
		IntoException.isEmpty(i.toString(),"bizUsrId",bizUsrId);
		IntoException.isEmpty(i.toString(),"refUsrName",refUsrName);
		IntoException.isEmpty(i.toString(),"usrType",usrType);

//		if(!ValidatorUtil.isUserId(bizUsrId)){
//			IntoException.noLegal(i.toString(),"bizUsrId",bizUsrId);
//		}
//		if(!ValidatorUtil.isChinese(refUsrName)){
//			IntoException.noLegal(i.toString(),"refUsrName",refUsrName);
//		}
		if(!BizUserTypeEnum.PERSON.getCode().equals(usrType) && !BizUserTypeEnum.MERCHANT.getCode().equals(usrType)){
			IntoException.noLegal(i.toString(),"usrType",usrType);
		}


	}
}
