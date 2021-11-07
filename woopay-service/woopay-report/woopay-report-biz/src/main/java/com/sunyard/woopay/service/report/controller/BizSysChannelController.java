package com.sunyard.woopay.service.report.controller;

import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.security.annotation.Inner;
import com.sunyard.woopay.service.report.entity.BizSysMchChannelConf;
import com.sunyard.woopay.service.report.service.BizSysMchChannelConfService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Description 支付渠道
 * @Author : daoq.c
 * @Date : 2021/1/29 10:30
 * @Version : 1.0
 */
@RestController
@RequestMapping("/channel")
public class BizSysChannelController {

    @Autowired
    private BizSysMchChannelConfService bizSysMchChannelConfService;

	/**
	 * 查询支付渠道
	 * @param bizSysId
	 * @param gateChnId
	 * @return
	 */
	@Inner(value = false)
    @PostMapping("/findChannel")
    public ResponseDto findOne(@RequestParam("bizSysId") String bizSysId,
                               @RequestParam("gateChnId") String gateChnId){
		BizSysMchChannelConf bizSysMchChannelConf = bizSysMchChannelConfService.getOne(bizSysId,gateChnId);
		if(null != bizSysMchChannelConf){
			return ResponseDto.successResp(bizSysMchChannelConf);
		}else{
			return ResponseDto.failureResp("410001","查询无记录！");
		}
    }

	/**
	 * 查询网关支付渠道
	 * @param bizSysId
	 * @return
	 */
	@Inner(value = false)
	@PostMapping("/findBizSysMchChannelConf")
	public R findBizSysMchChannelConf(@RequestParam("bizSysId") String bizSysId){
		return R.ok(bizSysMchChannelConfService.findBizSysMchChannelConf(bizSysId));
	}
}
