package com.sunyard.woopay.service.core.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.kuye.chydan.service.core.dto.req.PayMethQueryReqDto;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespContentDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.data.entity.CoreOrganBizConf;
import com.sunyard.woopay.data.entity.CorePayMethInfo;
import com.sunyard.woopay.data.mapper.CoreOrganBizConfMapper;
import com.sunyard.woopay.data.mapper.CorePayMethInfoMapper;
import com.sunyard.woopay.data.po.PayMethResultDto;
import com.sunyard.woopay.service.core.dto.req.PayMethQueryDto;
import com.sunyard.woopay.service.core.service.PayMethodService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @description: 支付方式查询ServiceImpl
 * @author: jiaB.Jin
 * @create: 2021-11-22 15:17
 **/
@Slf4j
@Service
public class CorePayMethodServiceImpl implements PayMethodService {

    @Autowired
    private CoreOrganBizConfMapper coreOrganBizConfMapper;

	@Autowired
	private CorePayMethInfoMapper corePayMethInfoMapper;

    @Override
    public ApiRespDto<PayMethResultDto> queryPayMethods(ApiReqDto<PayMethQueryDto> apiReqDto) {

        PayMethQueryDto payMethQueryDto = apiReqDto.getContent();

        //根据机构号查询支付方式
		CoreOrganBizConf coreOrganBizConf = new CoreOrganBizConf();
		BeanUtil.copyProperties(payMethQueryDto, coreOrganBizConf);
		List<CorePayMethInfo> resultDto = coreOrganBizConfMapper.queryPayMeth(coreOrganBizConf);
        if(!resultDto.isEmpty()){
            PayMethResultDto payMethResultDto = new PayMethResultDto();
            payMethResultDto.setResult("S");
            payMethResultDto.setResultMsg("查询成功");
            payMethResultDto.setPayMethList(resultDto);
            //如果分类为商户
            //TODO 后续还有协议支付相关的需要添加
            if("M".equals(payMethQueryDto.getType())){

            }
            return ApiRespDto.success(ResponseDto.successResp(payMethResultDto));
        }
        return ApiRespDto.success(ResponseDto.successResp(new ApiRespContentDto("F", "查询失败")));

    }

	@Override
	public String queryPayMethName(PayMethQueryReqDto reqDto) {
		QueryWrapper qw = new QueryWrapper();
		qw.eq("pay_meth_id",reqDto.getPayMethId());
		CorePayMethInfo corePayMethInfo = corePayMethInfoMapper.selectOne(qw);
		return corePayMethInfo.getPayMethName();
	}
}
