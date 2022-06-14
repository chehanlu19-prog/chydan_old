package com.sunyard.woopay.exchange.manager;

import com.sunyard.woopay.common.core.constant.SecurityConstants;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.enums.TradeStatus;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.credit.dto.req.DepositCancelNotifyReqDto;
import com.sunyard.woopay.credit.dto.req.DepositNotifyReqDto;
import com.sunyard.woopay.credit.dto.resp.ResultRespDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @author taoye
 * @version 1.0
 * @desc 资方保证金通知
 * @date 2022/5/22 17:12
 */
@Slf4j
@Service
public class DepositManager {

	@Autowired(required = false)
	private IntoFeign intoFeign;

	/**
	 * 资方保证金变动通知
	 *
	 * @param reqDto
	 * @return
	 */
	public ApiRespDto notify(ApiReqDto<DepositNotifyReqDto> reqDto) {
		R<ResultRespDto> res = null;
		try {
			res = intoFeign.depositChangeNotify(reqDto, SecurityConstants.FROM_IN);
		} catch (Exception e) {
			log.error("资方保证金通知发生异常,{}", e.getMessage());
		} finally {
			if (res != null) {
				if (res.isFail()) {
					ResultRespDto respDto = res.getData();
					if (respDto != null) {
						respDto.setResult(TradeStatus.TRADE_STATU_FAIL.value());
						ResultRespDto data = res.getData();
						return ApiRespDto.fail(ResponseDto.failureResp(data.getResult(), data.getResultMsg()));
					}
				} else {
					return ApiRespDto.success().build(res.getData());
				}
			}
			return ApiRespDto.fail(ResponseDto.failureResp(TradeStatus.TRADE_STATU_FAIL.value(), "保证金通知失败"));
		}
	}

	public ApiRespDto depositCancelNotify(ApiReqDto<DepositCancelNotifyReqDto> reqDto) {
		//非空校验
		reqDto.validateParam();
		//调credit,核心业务
		R<ResultRespDto> res = null;
		try {
			res = intoFeign.depositCancelNotify(reqDto, SecurityConstants.FROM_IN);
		} catch (Exception e) {
			log.error("收买撤销通知发生异常,{}", e.getMessage());
		} finally {
			if (res != null) {
				if (res.isFail()) {
					ResultRespDto respDto = res.getData();
					if (respDto != null) {
						respDto.setResult(TradeStatus.TRADE_STATU_FAIL.value());
						ResultRespDto data = res.getData();
						return ApiRespDto.fail(ResponseDto.failureResp(data.getResult(), data.getResultMsg()));
					}
				} else {
					return ApiRespDto.success().build(res.getData());
				}
			}
			return ApiRespDto.fail(ResponseDto.failureResp(TradeStatus.TRADE_STATU_FAIL.value(), "收买撤销通知失败"));
		}
	}

}
