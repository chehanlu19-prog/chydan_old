package com.sunyard.woopay.service.core.manager;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.kuye.chydan.service.order.dto.req.CustOperateLogReqDto;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.CrCustomerOperateLog;
import com.sunyard.woopay.service.core.service.CrCustomerOperateLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * @Description:风控相关接口
 * @Auther: li.xiang
 * @create: 2021/11/26
 */
@Slf4j
@Service
public class CustomerOperateManager {

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	@Autowired
	private CrCustomerOperateLogService crCustomerOperateLogService;

	/**
	 * 新增客户操作流水日志
	 */
	public R custOperate(CustOperateLogReqDto req) {
		try{
			log.info("新增客户操作流水日志入参{}"+req);
			//req.validateParam();
			CrCustomerOperateLog customerOperateLog = new CrCustomerOperateLog();
			BeanUtils.copyProperties(req,customerOperateLog);
			customerOperateLog.setOperateId(sequence.nextNo());
			if(null != req.getHeadInfo()){
				customerOperateLog.setHeadInfo(JSONUtil.toJsonStr(req.getHeadInfo()));
			}
			if(null != req.getReqInfo()){
				customerOperateLog.setReqInfo(JSONUtil.toJsonStr(req.getReqInfo()));
			}
			if(null != req.getRespInfo()){
				customerOperateLog.setRespInfo(JSONUtil.toJsonStr(req.getRespInfo()));
			}
			crCustomerOperateLogService.save(customerOperateLog);
			return R.ok();
		}catch (Exception e){
			log.error("新增客户操作流水异常！！！", e);
			return R.failed("新增客户操作流水异常"+e.getMessage());
		}
	}

	/**
	 * 查询客户操作流水日志
	 */
	public R<List> custOperateSearch(CustOperateLogReqDto req) {
		try{
			log.info("查询客户操作流水日志入参{}"+req);
			//req.validateParam();
			QueryWrapper<CrCustomerOperateLog> queryWrapper=new QueryWrapper<>();
			queryWrapper.eq(req.getCustomerId()!=null,"customer_id",req.getCustomerId())
					.eq(req.getInvokeType()!=null,"invoke_type",req.getInvokeType())
					.ge("DATE_FORMAT(created_time,'%Y%m%d')",LocalDateTime.now().minus(30, ChronoUnit.DAYS ).format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
			List<CrCustomerOperateLog> list=new ArrayList<>();
			list=crCustomerOperateLogService.list(queryWrapper);
			return R.ok(list);
		}catch (Exception e){
			log.error("查询客户操作流水日志操作异常！！！", e);
			return R.failed("查询客户操作流水日志操作异常"+e.getMessage());
		}
	}
}
