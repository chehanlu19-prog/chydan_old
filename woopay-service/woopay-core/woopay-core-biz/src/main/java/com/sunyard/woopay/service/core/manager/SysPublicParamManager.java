package com.sunyard.woopay.service.core.manager;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.kuye.chydan.common.core.constant.Rresult;
import com.sunyard.woopay.admin.api.entity.SysPublicParam;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.service.core.service.SysPublicParamService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * Description:核心公共参数相关
 * User: li.xiang
 * Date:2023/5/22 11:12
 */
@Service
@Slf4j
public class SysPublicParamManager {

	@Autowired
	private SysPublicParamService sysPublicParamService;

	public Rresult checkCamera(String flag){
		//线上：online时，查询生产使用的版本
		String publicKey = (StringUtils.isEmpty(flag)||flag.equals("online")) ? "sys.face.audit":"sys.face.audit.check";
		//查询版本过审相关信息
		SysPublicParam sysPublicParam=sysPublicParamService.getOne(Wrappers.lambdaQuery(SysPublicParam.class)
				.eq(SysPublicParam::getPublicKey,publicKey));
		//返回结果
		Map map= JSONUtil.toBean(sysPublicParam.getPublicValue(), HashMap.class);
		map.put("timestamp",System.currentTimeMillis());
		return Rresult.ok(map);
	}


}
