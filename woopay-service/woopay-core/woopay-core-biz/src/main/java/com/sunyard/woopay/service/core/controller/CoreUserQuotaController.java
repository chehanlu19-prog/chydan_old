package com.sunyard.woopay.service.core.controller;

import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @description: 用户授信相关Controller
 * @author: jiaB.Jin
 * @create: 2021-11-22 14:03
 **/
@RestController
@Api(value = "用户授信", tags = "开放接口")
@RequestMapping(value = "/core/user/quota")
@Slf4j
public class CoreUserQuotaController {



//    @Autowired
//    private UserQuotaService userQuotaService;

////    @SysLog("用户授信")
//    @ApiOperation("1104-用户授信")
//    @PostMapping("/apply")
//    @ApiSign
//    @Inner(value = false)
//    public ApiRespDto<UserQuotaResultDto> apply(@RequestBody ApiReqDto<UserQuotaDto> apiReqDto) {
//		log.info("核心-用户授信 请求参数 {}", JSONUtil.toJsonStr(apiReqDto));
//		ApiRespDto<UserQuotaResultDto> result = userQuotaService.userApply(apiReqDto);
//		log.info("核心-用户授信 返回参数 {}", JSONUtil.toJsonStr(result));
//		return result;
//    }

	/**
	 * 用户授信信息查询
	 * @param apiReqDto
	 * @return
	 */
//	@ApiSign
//	@Inner(value = false)
//	@ApiOperation(value = "用户授信信息查询", notes = "用户授信信息查询")
//	@PostMapping(value = "/query")
//	public ApiRespDto<UserQuotaResultDto> userCreditQuotaQuery(@RequestBody ApiReqDto<CoreCreditQuotaQueryReqDto> apiReqDto) {
//		log.info("用户授信信息查询请求参数:{}", JSON.toJSON(apiReqDto));
//		ResponseDto<UserQuotaResultDto> result = userQuotaService.userCreditQuotaQuery(apiReqDto);
//		log.info("核心-用户授信 返回参数 {}", JSONUtil.toJsonStr(result));
//		return ApiRespDto.success(result);
//	}

//	/**
//	 * 用户授信信息查询
//	 *
//	 * @param req
//	 * @return
//	 */
//	@Inner(value = false)
//	@ApiOperation(value = "用户授信信息查询", notes = "用户授信信息查询")
//	@PostMapping(value = "/query")
//	public ResponseDto<CreditQuotaQueryRespDto> userCreditQuotaQuery(@RequestBody CreditQuotaQueryReqDto req) {
//		log.info("用户授信信息查询请求参数:{}", JSON.toJSON(req));
//		ResponseDto<CreditQuotaQueryRespDto> result = userQuotaService.userCreditQuotaQuery(req);
//		log.info("用户授信信息查询请求参数:{}", JSON.toJSON(result));
//		return result;
//	}

//	/**
//	 * 支用检查
//	 * @param apiReqDto
//	 * @return
//	 */
//	@ApiSign
//	@Inner(value = false)
//	@ApiOperation(value = "支用检查", notes = "支用检查")
//	@PostMapping(value = "/risk/control")
//	public ApiRespDto<UserQuotaResultDto> riskControl(@RequestBody ApiReqDto<RiskControlDto> apiReqDto) {
//		log.info("支用检查请求参数:{}", JSON.toJSON(apiReqDto));
//		ResponseDto<UserQuotaResultDto> result = userQuotaService.orderRiskControl(apiReqDto);
//		log.info("核心-支用检查 返回参数 {}", JSONUtil.toJsonStr(result));
//		return ApiRespDto.success(result);
//	}
}
