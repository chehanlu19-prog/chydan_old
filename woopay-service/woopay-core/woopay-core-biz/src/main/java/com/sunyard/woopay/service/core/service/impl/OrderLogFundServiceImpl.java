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

import cn.hutool.core.util.ObjectUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import com.kuye.chydan.common.core.dto.v2.WoopayUser;
import com.kuye.chydan.service.order.dto.OrderLogFundDto;
import com.sunyard.woopay.common.core.exception.AuthValidateException;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.OrderPayDealError;
import com.sunyard.woopay.common.security.util.SecurityUtils;
import com.sunyard.woopay.service.core.dto.FundLogExportResp;
import com.sunyard.woopay.data.entity.CapitalLogGallery;
import com.sunyard.woopay.data.entity.OrderLogFund;
import com.sunyard.woopay.data.mapper.OrderLogFundMapper;
import com.sunyard.woopay.data.po.OrderLogFundPo;
import com.sunyard.woopay.data.po.PlatFundOperateLogPo;
import com.sunyard.woopay.data.po.PlatFundOperateLogReqDto;
import com.sunyard.woopay.service.core.dto.resp.PlatFundOperateLogRespDto;
import com.sunyard.woopay.service.core.service.CapitalLogGalleryService;
import com.sunyard.woopay.service.core.service.OrderLogFundService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 资金操作订单流水表
 *
 * @author pigx code generator
 * @date 2021-12-16 17:33:04
 */
@Slf4j
@Service
public class OrderLogFundServiceImpl extends ServiceImpl<OrderLogFundMapper, OrderLogFund> implements OrderLogFundService {

    @Autowired
    private OrderLogFundMapper orderLogFundMapper;

    @Autowired
    private CapitalLogGalleryService capitalLogGalleryService;

    @Override
    public OrderLogFund queryRecharge(String outOrderId) {
        return baseMapper.selectOne(Wrappers.<OrderLogFund>lambdaQuery().eq(OrderLogFund::getOutOrderId, outOrderId).eq(OrderLogFund::getActionType, "0"));
    }

    @Override
    public List<OrderLogFundPo> queryByTypeAndStatus(String actionType, String orderStatus) {
        return orderLogFundMapper.queryByTypeAndStatus(actionType, orderStatus);
    }

    @Override
    public List<OrderLogFundPo> queryByTypeAndStatusDelay(String actionType, String orderStatus, int second) {
        return orderLogFundMapper.queryByTypeAndStatusDelay(actionType, orderStatus, second);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void close(List<OrderLogFundPo> result) {
        for (OrderLogFundPo orderLogFundPo : result) {
            this.close(orderLogFundPo, "5", "已关闭");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateOrderStatus(OrderLogFundPo orderLogFundPo) {
        updateById(orderLogFundPo);
        CapitalLogGallery condition = new CapitalLogGallery();
        condition.setTradeNo(orderLogFundPo.getTradeNo());
        condition.setTrxStatus(orderLogFundPo.getTrxStatus());
        condition.setUpdatedTime(orderLogFundPo.getUpdatedTime());
        condition.setRespTime(orderLogFundPo.getUpdatedTime());
        condition.setRespCode(orderLogFundPo.getRespCode());
        condition.setRespMsg(orderLogFundPo.getRespMsg());
        capitalLogGalleryService.updateById(condition);
    }

    @Override
    public void close(OrderLogFundPo orderLogFundPo, String orderStatus, String orderStatusDesc) {
        // 关闭充值订单
        orderLogFundPo.setOrderStatus(orderStatus);
        orderLogFundPo.setOrderStatusDesc(orderStatusDesc);
        orderLogFundPo.setUpdatedTime(LocalDateTime.now());
        orderLogFundPo.setCompTime(LocalDateTime.now());
        updateById(orderLogFundPo);
        // 关闭通道订单
        if (StringUtils.isEmpty(orderLogFundPo.getTradeNo())) {
            log.info("充值订单不存在通道流水:{}", orderLogFundPo.getOrderId());
            return;
        }
        CapitalLogGallery condition = new CapitalLogGallery();
        condition.setTradeNo(orderLogFundPo.getTradeNo());
        condition.setUpdatedTime(orderLogFundPo.getUpdatedTime());
        // 支付失败
        condition.setTrxStatus("4");
        capitalLogGalleryService.updateById(condition);
    }

    @Override
    public Page<OrderLogFund> pageInfo(Page page, OrderLogFundDto orderLogFund) {
        // eq相等   ne、neq不相等，   gt大于， lt小于 gte、ge大于等于   lte、le 小于等于
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq((orderLogFund.getOrderId() != null && !orderLogFund.getOutOrderId().isEmpty()), "order_id", orderLogFund.getOrderId())
                .eq((orderLogFund.getActionType() != null && !orderLogFund.getActionType().isEmpty()), "action_type", orderLogFund.getActionType())
                .eq(orderLogFund.getBlngSrcId() != null && !orderLogFund.getBlngSrcId().isEmpty(), "blng_src_id", orderLogFund.getBlngSrcId())
                .eq(orderLogFund.getBlngSrcTp() != null && !orderLogFund.getBlngSrcTp().isEmpty(), "blng_src_tp", orderLogFund.getBlngSrcTp())
                .eq(orderLogFund.getAcctNo() != null && !orderLogFund.getAcctNo().isEmpty(), "acct_no", orderLogFund.getAcctNo())
                .eq(orderLogFund.getOperatorSource() != null && !orderLogFund.getOperatorSource().isEmpty(), "operator_source", orderLogFund.getOperatorSource())
                .eq(orderLogFund.getOrderStatus() != null && !orderLogFund.getOrderStatus().isEmpty(), "order_status", orderLogFund.getOrderStatus())
                .eq(orderLogFund.getRequestDate() != null && !orderLogFund.getRequestDate().isEmpty(), "request_date", orderLogFund.getRequestDate())
                .ge(StringUtils.isNotEmpty(orderLogFund.getStartDate()), "request_date", orderLogFund.getStartDate())
                .le(StringUtils.isNotEmpty(orderLogFund.getEndDate()), "request_date", orderLogFund.getEndDate())
                .ge(orderLogFund.getStartAmt() != null, "action_amt", orderLogFund.getStartAmt())
                .le(orderLogFund.getEndAmt() != null, "action_amt", orderLogFund.getEndAmt())
                .like(StringUtils.isNotEmpty(orderLogFund.getOperatorName()), "operator_name", orderLogFund.getOperatorName())
                .orderByDesc("order_id");
        return this.page(page, queryWrapper);
    }

    @Override
    public OrderLogFund queryWithdraw(String outOrderId) {
        return baseMapper.selectOne(Wrappers.<OrderLogFund>lambdaQuery().eq(OrderLogFund::getOutOrderId, outOrderId));
    }

	@Override
	public PlatFundOperateLogRespDto platFundOperateLog(PlatFundOperateLogReqDto reqDto) {
		PlatFundOperateLogRespDto platFundOperateLogRespDto = new PlatFundOperateLogRespDto();
    	Page page= new Page();
    	page.setCurrent(reqDto.getCurrent());
    	page.setSize(reqDto.getSize());
		Page<PlatFundOperateLogPo> listPage = baseMapper.platFundOperateLog(page,reqDto);
		List<PlatFundOperateLogPo> list = listPage.getRecords();
		platFundOperateLogRespDto.setList(list);
		platFundOperateLogRespDto.setTotal(listPage.getTotal());
		platFundOperateLogRespDto.setCurrent(listPage.getCurrent());
		platFundOperateLogRespDto.setSize(listPage.getSize());
		return platFundOperateLogRespDto;
	}

    @Override
    public OrderLogFundPo queryByGalleryId(String galleryOrderId) {
        return baseMapper.queryByGalleryId(galleryOrderId);
    }

	@Override
	public OrderLogFund queryWithdrawandRecharge(String outOrderId, String type) {
		LambdaQueryWrapper<OrderLogFund> queryWrapper = Wrappers.lambdaQuery();
		queryWrapper.eq(OrderLogFund::getOutOrderId, outOrderId);
		if (StringUtils.isNotEmpty(type)) {
			queryWrapper.eq(OrderLogFund::getActionType, type);
		}
		return baseMapper.selectOne(queryWrapper);
	}

    @Override
    public R saveFundLog(OrderLogFund orderLogFund) {
        return R.ok(SqlHelper.retBool(baseMapper.insert(orderLogFund)));
    }

    @Override
    public R<Boolean> updateFundLog(OrderLogFund orderLogFund) {
        return R.ok(SqlHelper.retBool(baseMapper.updateById(orderLogFund)));
    }

    @Override
    public OrderLogFundPo queryByTradeNo(String tradeNo) {
        return baseMapper.queryByTradeNo(tradeNo);
    }

    @Override
    public void fundLogExport(PlatFundOperateLogReqDto req, HttpServletResponse httpServletResponse) {
        WoopayUser user = SecurityUtils.getUser();
        if(ObjectUtil.isEmpty(user)){
            throw new AuthValidateException(OrderPayDealError.USER_NOT_LOGIN);
        }
        req.setBlngSrcTp(user.getOrganType());
        req.setBlngSrcId(user.getOrganId());
        try {
            httpServletResponse.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            httpServletResponse.setCharacterEncoding("utf-8");

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
            LocalDateTime now = LocalDateTime.now();
            String nowStr = formatter.format(now);
            String tempfileName = "资金操作记录" + nowStr;
            String fileName = URLEncoder.encode(tempfileName, "UTF-8").replaceAll("\\+", "%20");
            httpServletResponse.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");

            //查询商户订单列表
            Page page = new Page();
            page.setCurrent(1L);
            page.setSize(10000L);
            Page<PlatFundOperateLogPo> listPage = baseMapper.platFundOperateLog(page,req);

            List<PlatFundOperateLogPo> platFundOperateLogPos = listPage.getRecords();
            List<FundLogExportResp> fundLogExportResps = new ArrayList<>();

            if(platFundOperateLogPos.size()>0){
                for(PlatFundOperateLogPo respDo:platFundOperateLogPos){
                    FundLogExportResp exportRespDto = new FundLogExportResp();
                    BeanUtils.copyProperties(respDo,exportRespDto);
                    fundLogExportResps.add(exportRespDto);
                }
                log.info("资金操作记录导出结果,共{}条记录！", platFundOperateLogPos.size());
                EasyExcel.write(httpServletResponse.getOutputStream(), FundLogExportResp.class).autoCloseStream(Boolean.TRUE).sheet("资金操作记录")
                        .doWrite(fundLogExportResps);
            }

        } catch (Exception e) {
            // 重置response
            log.error("资金操作记录导出异常报错！",e);
            httpServletResponse.reset();
            httpServletResponse.setContentType("application/json");
            httpServletResponse.setCharacterEncoding("utf-8");
            Map<String, String> map = new HashMap<>();
            map.put("code", "FAIL");
            map.put("msg", "导出文件失败" + e.getMessage());
            map.put("data", "");
            try {
                httpServletResponse.getWriter().println(JSON.toJSONString(map));
            } catch (IOException ioException) {
                log.error("发生异常,{}", ioException.getMessage());
            }
        }
    }

    @Override
    public List<OrderLogFund> listByTypeAndStatus(String actionType, String orderStatus, String remark) {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq(StringUtils.isNotEmpty(actionType),"action_type",actionType)
                .eq(StringUtils.isNotEmpty(orderStatus),"order_status",orderStatus)
                .eq(StringUtils.isNotEmpty(remark),"remark",remark);
        return baseMapper.selectList(queryWrapper);
    }
}
