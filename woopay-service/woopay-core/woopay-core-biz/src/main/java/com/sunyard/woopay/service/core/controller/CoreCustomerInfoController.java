package com.sunyard.woopay.service.core.controller;

import cn.hutool.json.JSONUtil;
import com.kuye.chydan.service.core.dto.req.CustomerLoginDto;
import com.kuye.chydan.service.core.dto.req.CustomerPhoneUpdDto;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.log.annotation.SysLog;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.common.sign.annotation.ApiSign;
import com.sunyard.woopay.data.entity.CoreCustomerInf;
import com.sunyard.woopay.data.po.CustResultDto;
import com.sunyard.woopay.service.core.dto.req.CustomerAuthDto;
import com.sunyard.woopay.service.core.dto.req.CustomerFaceDto;
import com.sunyard.woopay.service.core.dto.req.CustomerQueryDto;
import com.sunyard.woopay.service.core.dto.req.CustomerSyncDto;
import com.sunyard.woopay.service.core.manager.CustomerManager;
import com.sunyard.woopay.service.core.service.CoreCustomerInfService;
import com.sunyard.woopay.service.core.service.CustomerService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @description: 客户相关请求
 * @author: jiaB.Jin
 * @create: 2021-11-22 10:29
 **/
@RestController
@RequestMapping("/core/customer")
@Api(value = "客户相关操作", tags = "开放接口")
@Slf4j
public class CoreCustomerInfoController {

    @Autowired
    private CustomerService customerService;

    @Autowired
	private CoreCustomerInfService coreCustomerInfService;

	@Autowired
	private CustomerManager customerManager;

	@SysLog("客户信息同步")
	@ApiOperation("1101-客户信息同步")
	@PostMapping(value = "/sync")
	@Inner(value = false)
	@ApiSign
	public ApiRespDto<ApiRespContentDto> sync(@RequestBody ApiReqDto<CustomerSyncDto> apiReqDto) {
		log.info("客户信息同步 请求參数{}", JSONUtil.toJsonStr(apiReqDto));
		ApiRespDto<ApiRespContentDto> result = customerService.sync(apiReqDto);
		log.info("客户信息同步 返回參数{}", JSONUtil.toJsonStr(result));
		return result;
	}


//    @SysLog("客户实名认证")
    @ApiOperation("1102-客户实名认证")
    @PostMapping(value = "/auth")
    @Inner(value = false)
    @ApiSign
    public ApiRespDto<ApiRespContentDto> auth(@RequestBody ApiReqDto<CustomerAuthDto> apiReqDto) {
		log.info("客户实名认证 请求参数{}", JSONUtil.toJsonStr(apiReqDto));
//		ApiRespDto<ApiRespContentDto> result = customerService.auth(apiReqDto);
        ApiRespDto<ApiRespContentDto> result = customerService.authRisk(apiReqDto);
        log.info("客户实名认证 返回参数{}", JSONUtil.toJsonStr(result));
		return result;
    }

//    @SysLog("客户人脸识别")
    @ApiOperation("1103-客户人脸识别")
    @PostMapping(value = "/face/recon")
    @Inner(value = false)
    @ApiSign
    public ApiRespDto<ApiRespContentDto> face(@RequestBody ApiReqDto<CustomerFaceDto> apiReqDto) {
		log.info("客户人脸识别 请求参数{}", JSONUtil.toJsonStr(apiReqDto));
//		ApiRespDto<ApiRespContentDto> result = customerService.face(apiReqDto);
        ApiRespDto<ApiRespContentDto> result = customerService.faceRisk(apiReqDto);
		log.info("客户人脸识别 返回参数{}", JSONUtil.toJsonStr(result));
		return result;
    }

//    @SysLog("查询客户信息")
    @ApiOperation("1106-查询客户信息")
    @PostMapping(value = "/query")
    @Inner(value = false)
    @ApiSign
    public ApiRespDto<CustResultDto> query(@RequestBody ApiReqDto<CustomerQueryDto> apiReqDto) {
		log.info("查询客户信息 请求参数{}", JSONUtil.toJsonStr(apiReqDto));
//		ApiRespDto<CustomerResultDto> result = customerService.query(apiReqDto);
        ApiRespDto<CustResultDto> result = customerService.queryRisk(apiReqDto);
		log.info("查询客户信息 返回参数{}", JSONUtil.toJsonStr(result));
		return result;
    }

	/**
	 * 更新客户信息
	 */
	@ApiOperation("更新客户信息")
	@PostMapping(value = "/update")
	@Inner(value = false)
	public R customerInfoUpdate(@RequestBody CoreCustomerInf customerInf) {
		log.info("更新客户信息 请求参数{}", JSONUtil.toJsonStr(customerInf));
		return R.ok(coreCustomerInfService.updateById(customerInf));
	}

	/**
	 * 更新客户信息
	 */
	@ApiOperation("客户修改手机号-1108")
	@PostMapping(value = "/phone/update")
	@Inner(value = false)
	public R<ApiRespContentDto> customerPhoneUpdate(@RequestBody CustomerPhoneUpdDto customerPhoneUpdDto) {
		log.info("客户修改手机号 请求参数{}", JSONUtil.toJsonStr(customerPhoneUpdDto));
		return R.ok(customerService.phoneUpd(customerPhoneUpdDto));
	}

	@Inner(value = false)
	@ApiOperation("用户登录-2014")
	@PostMapping(value = "/login")
	public R customerLogin(@RequestBody CustomerLoginDto dto) {
		log.info("用户关联订单请求入参：{}", JSONUtil.toJsonStr(dto));
		return customerManager.customerLogin(dto);
	}
}
