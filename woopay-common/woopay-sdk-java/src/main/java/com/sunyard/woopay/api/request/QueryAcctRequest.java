package com.sunyard.woopay.api.request;

import com.sunyard.woopay.api.WoopayRequestContent;
import com.sunyard.woopay.api.response.QueryAcctResponse;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.ParamValidateError;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @ClassName QueryAcctRequest
 * @PACKAGE_NAME: com.sunyard.woopay.api.request
 * @Description: 电子账簿查询请求业务参数
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/12/2 19:48
 * @Version: V1.0
 */
@Data
public class QueryAcctRequest implements WoopayRequestContent<QueryAcctResponse> {

	/**
	 * 所属源类型
	 */
	private String blngSrcTp;

	/**
	 * 所属源编号
	 */
	private String blngSrcId;

	/**
	 * 账簿类型
	 */
	private String type;

	/**
	 * 账簿号
	 */
	@ApiModelProperty(value="账簿号")
	private String acctNo;



	@Override
	public void validateParam() {
		//必输性校验
		//所属源类型
		if(StringUtils.isEmpty(blngSrcTp)){
			throw new ParamValidateMissException(ParamValidateError.BLNG_SRC_TP_NO_ERROR);
		}
		//所属源编号
		if( StringUtils.isEmpty(blngSrcId)){
			throw new ParamValidateMissException(ParamValidateError.BLNG_SRC_ID_NO_ERROR);
		}

	}

	@Override
	public String getTxnCode() {
		return "2010";
	}

	@Override
	public String getUrl() {
		return "/exchange/acct/query";
	}

	@Override
	public Class<QueryAcctResponse> getResponseClass() {
		return QueryAcctResponse.class;
	}
}
