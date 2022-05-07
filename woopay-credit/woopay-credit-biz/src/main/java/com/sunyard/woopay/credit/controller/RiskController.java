package com.sunyard.woopay.credit.controller;

import com.alibaba.fastjson.JSON;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.credit.dto.req.CustOperateLogReqDto;
import com.sunyard.woopay.credit.dto.req.CustOperateReqDto;
import com.sunyard.woopay.credit.dto.req.RiskInterfaceReqDto;
import com.sunyard.woopay.credit.dto.req.RiskSpendReqDto;
import com.sunyard.woopay.credit.dto.resp.RiskInterfaceRespDto;
import com.sunyard.woopay.credit.dto.resp.RiskSpendRespDto;
import com.sunyard.woopay.credit.manager.RiskManager;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @description:风控
 * @author: ali.lv
 * @create: 2021/12/6 3:14 下午
 **/
@Slf4j
@RestController
@RequestMapping("/credit" )
public class RiskController {
	@Autowired
	private RiskManager riskManage;

	@Inner(value = false)
	@RequestMapping("/risk")
	public R risk(@RequestBody RiskInterfaceReqDto riskReqDto){
		try {
			return R.ok(riskManage.risk(riskReqDto));
		} catch (Exception e) {
			log.info("调风控失败");
			return R.failed("调风控失败");
		}
	}

	/**
	 * 风控支用接口
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "风控支用接口", notes = "风控支用接口")
	@PostMapping(value = "/risk/spend")
	public R<RiskSpendRespDto> riskSpend(@RequestBody RiskSpendReqDto req) {
		log.info("风控支用接口入参:{}", JSON.toJSON(req));
		return riskManage.riskSpend(req);
	}

	/**
	 * 新增客户操作流水记录
	 * @param req
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "新增客户操作流水记录", notes = "新增客户操作流水记录")
	@PostMapping(value = "/risk/customer/operate")
	public R custOperate(@RequestBody CustOperateLogReqDto req) {
		log.info("新增客户操作流水记录请求参数:{}", JSON.toJSON(req));
		return riskManage.custOperate(req);
	}

	/**
	 * 查询客户操作流水日志
	 * @param req
	 * @return
	 */
	@Inner(value = false)
	@ApiOperation(value = "查询客户操作流水日志", notes = "查询客户操作流水日志")
	@PostMapping(value = "/risk/customer/operate/query")
	public R<List> custOperateSearch(@RequestBody CustOperateLogReqDto req) {
		log.info("查询客户操作流水日志:{}", JSON.toJSON(req));
		return riskManage.custOperateSearch(req);
	}
}
