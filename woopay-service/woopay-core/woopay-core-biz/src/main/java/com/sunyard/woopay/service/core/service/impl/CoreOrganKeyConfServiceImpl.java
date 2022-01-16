/*
 *    Copyright (c) 2018-2025, woopay All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * Redistributions of source code must retain the above copyright notice,
 * this list of conditions and the following disclaimer.
 * Redistributions in binary form must reproduce the above copyright
 * notice, this list of conditions and the following disclaimer in the
 * documentation and/or other materials provided with the distribution.
 * Neither the name of the pig4cloud.com developer nor the names of its
 * contributors may be used to endorse or promote products derived from
 * this software without specific prior written permission.
 * Author: woopay
 */
package com.sunyard.woopay.service.core.service.impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import com.sunyard.woopay.common.core.constant.enums.DeletedFlagEnum;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.data.resolver.ParamResolver;
import com.sunyard.woopay.common.security.util.SecurityUtils;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.common.sign.util.MD5Utils;
import com.sunyard.woopay.common.sign.util.RsaUtils;
import com.sunyard.woopay.data.entity.CoreOrganKeyConf;
import com.sunyard.woopay.data.mapper.CoreOrganKeyConfMapper;
import com.sunyard.woopay.service.core.service.CoreOrganKeyConfService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 机构密钥配置表
 *
 * @author pigx code generator
 * @date 2021-11-19 15:28:47
 */
@Service
public class CoreOrganKeyConfServiceImpl extends ServiceImpl<CoreOrganKeyConfMapper, CoreOrganKeyConf> implements CoreOrganKeyConfService {

    @Autowired
    @Qualifier("snowflakeSequence")
    private Sequence sequence;

    @Value("${security.api.private-key}")
    private String privateKey;

    @Value("${security.api.public-key}")
    private String publicKey;

    @Override
    public R saveInfo(CoreOrganKeyConf coreOrganKeyConf) {
		//校验密钥是否存在
		QueryWrapper queryWrapper=new QueryWrapper();
		queryWrapper.eq("organ_id",coreOrganKeyConf.getOrganId());
		queryWrapper.eq("organ_type",coreOrganKeyConf.getOrganType());
		queryWrapper.eq("sign_type",coreOrganKeyConf.getSignType());
		queryWrapper.eq("DELETED_FLAG", DeletedFlagEnum.DEFAULT.getCode());
		if (SqlHelper.retBool(baseMapper.selectCount(queryWrapper))){
			return R.failed("该机构已经存在相同密钥信息");
		}
        coreOrganKeyConf.setConfId(sequence.nextNo());
        Map<String, String> mapSys = new HashMap<String, String>();
        Map<String, String> mapOrgan = new HashMap<String, String>();
        try {
            if (coreOrganKeyConf.getSignType().equals("RSA")) {
                //RSA
                Map<String, Object> keyOrgan = RsaUtils.generateKeyPair();
                //机构密钥
                mapOrgan.put("organ_pri_key", RsaUtils.getPrivateKey(keyOrgan));
                mapOrgan.put("organ_pub_key", RsaUtils.getPublicKey(keyOrgan));
                //系统密钥
                mapSys.put("sys_pri_key", this.privateKey);
                mapSys.put("sys_pub_key", this.publicKey);

                coreOrganKeyConf.setSysKey(JSONUtil.toJsonStr(mapSys));
                coreOrganKeyConf.setOrganKey(JSONUtil.toJsonStr(mapOrgan));
                //暂时先给扩展参数字段存放密钥信息
                coreOrganKeyConf.setExtParam(JSONUtil.toJsonStr(mapOrgan));
            } else if (coreOrganKeyConf.getSignType().equals("MD5")) {
                //MD5
                Map<String, Object> md5Data = new HashMap<>();
                md5Data.put("signType", "MD5");
                md5Data.put("key", MD5Utils.MD5(MD5Utils.MD5(StringUtils.createId())));
                coreOrganKeyConf.setOrganKey(JSONUtil.toJsonStr(md5Data));
                //暂时先给扩展参数字段存放密钥信息
//                coreOrganKeyConf.setExtParam(JSONUtil.toJsonStr(md5Data));
                //生成系统秘钥
//                Map<String, Object> sysKeyMap = new HashMap<>();
//				sysKeyMap.put("key",MD5Utils.MD5(StringUtils.createId()));
//                sysKeyMap.put("signType","MD5");
//				coreOrganKeyConf.setSysKey(JSONUtil.toJsonStr(sysKeyMap));
            }
        } catch (Exception e) {
            throw new RuntimeException("生成秘钥对出现异常:", e);
        } finally {

        }
        coreOrganKeyConf.setCreatedTime(LocalDateTime.now());
        coreOrganKeyConf.setUpdatedTime(LocalDateTime.now());
        coreOrganKeyConf.setCreatedUserId(SecurityUtils.getUser().getId().toString());
        coreOrganKeyConf.setUpdatedUserId(SecurityUtils.getUser().getId().toString());
        coreOrganKeyConf.setDeletedFlag(DeletedFlagEnum.DEFAULT.getCode());
		boolean result = SqlHelper.retBool(baseMapper.insert(coreOrganKeyConf));
		if(result){
			return R.ok(null,"添加成功");
		}else {
			return R.failed("添加失败");
		}
	}

    @Override
    public Boolean updateInfo(CoreOrganKeyConf coreOrganKeyConf) {
        coreOrganKeyConf.setUpdatedTime(LocalDateTime.now());
        coreOrganKeyConf.setUpdatedUserId(SecurityUtils.getUser().getId().toString());
		Map<String, String> mapSys = new HashMap<String, String>();
		Map<String, String> mapOrgan = new HashMap<String, String>();
		try {
			if (coreOrganKeyConf.getSignType().equals("RSA")) {
				//RSA
				Map<String, Object> keyOrgan = RsaUtils.generateKeyPair();
				//机构密钥
				mapOrgan.put("organ_pri_key", RsaUtils.getPrivateKey(keyOrgan));
				mapOrgan.put("organ_pub_key", RsaUtils.getPublicKey(keyOrgan));
				//系统密钥
				mapSys.put("sys_pri_key", this.privateKey);
				mapSys.put("sys_pub_key", this.publicKey);

				coreOrganKeyConf.setSysKey(JSONUtil.toJsonStr(mapSys));
				coreOrganKeyConf.setOrganKey(JSONUtil.toJsonStr(mapOrgan));
				//暂时先给扩展参数字段存放密钥信息
				coreOrganKeyConf.setExtParam(JSONUtil.toJsonStr(mapOrgan));
			} else if (coreOrganKeyConf.getSignType().equals("MD5")) {
				//MD5
				Map<String, Object> md5Data = new HashMap<>();
				md5Data.put("signType", "MD5");
				md5Data.put("key", MD5Utils.MD5(StringUtils.createId()));
				coreOrganKeyConf.setOrganKey(JSONUtil.toJsonStr(md5Data));
				//暂时先给扩展参数字段存放密钥信息
				coreOrganKeyConf.setExtParam(JSONUtil.toJsonStr(md5Data));
			}
		} catch (Exception e) {
			throw new RuntimeException("生成秘钥对出现异常:", e);
		} finally {

		}
        return SqlHelper.retBool(baseMapper.updateById(coreOrganKeyConf));
    }

    @Override
    public Boolean deleteInfo(String id) {
        CoreOrganKeyConf coreOrganKeyConf = new CoreOrganKeyConf();
        coreOrganKeyConf.setConfId(id);
        coreOrganKeyConf.setDeletedFlag(DeletedFlagEnum.DELETED.getCode());
        return SqlHelper.retBool(baseMapper.updateById(coreOrganKeyConf));
    }

}
