package com.sunyard.woopay.api.request;

import com.sunyard.woopay.api.WoopayRequestContent;
import com.sunyard.woopay.api.response.QueryBankacctResponse;
import com.sunyard.woopay.common.core.exception.ParamValidateMissException;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.ParamValidateError;
import lombok.Data;

/**
 * @ClassName QueryBankacctRequest
 * @PACKAGE_NAME: com.sunyard.woopay.api.request
 * @Description: 机构绑定银行账户查询请求业务参数
 * @Company: 杭州信雅达科技有限公司
 * @Author: guangw.dang
 * @Date: 2021/12/2 19:55
 * @Version: V1.0
 */
@Data
public class QueryBankacctRequest implements WoopayRequestContent<QueryBankacctResponse> {

	/**
	 * 所属源类型
	 */
	private String blngSrcTp;

	/**
	 * 所属源编号
	 */
	private String blngSrcId;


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
		return "2011";
	}

	@Override
	public String getUrl() {
		return "/exchange/bankacct/query";
	}

	@Override
	public Class<QueryBankacctResponse> getResponseClass() {
		return QueryBankacctResponse.class;
	}
}
