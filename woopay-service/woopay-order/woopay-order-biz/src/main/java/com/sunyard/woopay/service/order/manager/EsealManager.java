package com.sunyard.woopay.service.order.manager;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.constant.enums.CertApplyStatusEnum;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.data.entity.CoreCustomerInf;
import com.sunyard.woopay.data.entity.OrderEsealCustInfo;
import com.sunyard.woopay.service.core.api.feign.CoreFeign;
import com.sunyard.woopay.service.order.bestSign.BestSignManager;
import com.sunyard.woopay.service.order.dto.req.CustEsealQueryReqDto;
import com.sunyard.woopay.service.order.dto.resp.CustEsealQueryRespDto;
import com.sunyard.woopay.service.order.service.OrderEsealCustInfoService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @description:电子签章管理类
 * @author: ali.lv
 * @create: 2022/3/28 6:48 下午
 **/
@Slf4j
@Service
@AllArgsConstructor
public class EsealManager {

	@Autowired
	private OrderEsealCustInfoService orderEsealCustInfoService;

	@Autowired
	private CoreFeign coreFeign;

	@Autowired
	private BestSignManager bestSignManager;

	/**
	 * 注册个人用户并申请证书
	 * 查询注册信息
	 * @param reqDto
	 * @return
	 */
	public R<CustEsealQueryRespDto> custEsealQuery(CustEsealQueryReqDto reqDto){
		try{
			CustEsealQueryRespDto custEsealQueryRespDto = new CustEsealQueryRespDto();
			//查询客户信息
			CoreCustomerInf coreCustomerInf = new CoreCustomerInf();
			coreCustomerInf.setCustomerId(reqDto.getCustomerId());
			R<CoreCustomerInf> custInfo = coreFeign.queryCustomerInfByCondition(coreCustomerInf);
			if(custInfo.isFail() || null == custInfo.getData()){
				return R.failed("查询客户信息失败");
			}
			CoreCustomerInf customerInf = custInfo.getData();
			BeanUtils.copyProperties(customerInf,custEsealQueryRespDto);

			//查询个人电子签章信息表
			QueryWrapper custEseal = new QueryWrapper();
			custEseal.eq("customer_id",reqDto.getCustomerId());
			OrderEsealCustInfo orderEsealCustInfo = orderEsealCustInfoService.getOne(custEseal);
			if(null != orderEsealCustInfo){
				if(CertApplyStatusEnum.ACTIVED.getCode().equals(orderEsealCustInfo.getApplyStatus())){
					custEsealQueryRespDto.setAccount(reqDto.getCustomerId());
					return R.ok(custEsealQueryRespDto);
				}
			}else{
				//新增个人电子签章信息
				OrderEsealCustInfo esealCustInfo = new OrderEsealCustInfo();
				esealCustInfo.setCustomerId(reqDto.getCustomerId());
				esealCustInfo.setApplyId(reqDto.getCustomerId());
				esealCustInfo.setApplyStatus(CertApplyStatusEnum.APPLYING.getCode());
				orderEsealCustInfoService.save(esealCustInfo);
			}
			//注册个人用户并申请证书
//			String taskId = bestSignManager.custEsealCreate(customerInf);
//			if(null == taskId){
//				return R.failed("注册个人用户并申请证书失败");
//			}






		}catch (Exception e){
			log.info("查询个人用户申请证书信息异常",e);
			return R.failed("查询个人用户申请证书信息异常");
		}
		return null;
	}

}
