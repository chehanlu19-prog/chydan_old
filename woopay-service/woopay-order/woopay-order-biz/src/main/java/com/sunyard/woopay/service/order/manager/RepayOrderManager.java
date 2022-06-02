package com.sunyard.woopay.service.order.manager;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.data.entity.OrderLogAdjust;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.service.order.dto.req.AdjustCreateReqDto;
import com.sunyard.woopay.service.order.dto.req.AdjustDto;
import com.sunyard.woopay.service.order.dto.req.RePayOrderQueryReqDto;
import com.sunyard.woopay.service.order.dto.resp.AdjustCreateRespDto;
import com.sunyard.woopay.service.order.dto.resp.RePayOrderQueryInfoRespDto;
import com.sunyard.woopay.service.order.service.OrderLogAdjustService;
import com.sunyard.woopay.service.order.service.OrderLogPayService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * @ClassName: RepayOrderManager
 * @Deescription: 还款订单相关业务
 * @Author: guangw.dang
 * @Date: 2022/1/6 17:33
 * @Version: V1.0
 **/
@Slf4j
@Service
@AllArgsConstructor
public class RepayOrderManager {

	private final OrderLogPayService orderLogPayService;
	private final OrderLogAdjustService orderLogAdjustService;

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;

	/**
	 * 查询还款订单信息
	 * @param reqDto
	 * @return
	 */
	public R rePayOrderQueryInfo(RePayOrderQueryReqDto reqDto) {
		try {
			log.info("还款订单信息查询入参:{}", JSONUtil.toJsonStr(reqDto));
			if (StringUtils.isEmpty(reqDto.getOrderId()) && StringUtils.isEmpty(reqDto.getOutOrderId())) {
				return R.failed("平台编号和外部订单号不能同时为空！");
			}
			OrderLogPay orderLogPay = orderLogPayService.queryByOrderId(reqDto.getOrderId(), reqDto.getOutOrderId());
			if (orderLogPay == null) {
				return R.failed("未查询到订单信息！");
			}
			QueryWrapper queryWrapper = new QueryWrapper();
			queryWrapper.eq("prnt_order_id",orderLogPay.getOrderId());
			int childNum = orderLogPayService.count(queryWrapper)-1;
			RePayOrderQueryInfoRespDto respDto = orderRespDto(orderLogPay);
			respDto.setSubOrderSize(String.valueOf(childNum));
			log.info("还款订单信息查询出参respDto:{}", respDto);
			return R.ok(respDto);
		} catch (Exception e) {
			log.error("查询订单信息，发送请求失败！！！", e);
			return R.failed(RespCode.FAIL.value(), e.getMessage());
		}
	}

	public RePayOrderQueryInfoRespDto orderRespDto(OrderLogPay orderLogPay) {
		RePayOrderQueryInfoRespDto resDto = new RePayOrderQueryInfoRespDto();
		BeanUtils.copyProperties(orderLogPay, resDto);
		resDto.setCreatedTime(orderLogPay.getCreatedTime().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")));
		resDto.setRequestTime(orderLogPay.getRequestTime().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")));
		return resDto;
	}



	/**
	 * 登记订单调整表
	 * 1.计算订单实付金额
	 * 2.登记订单调整表
	 * 3.更新支付订单信息表
	 *
	 * @param reqDto
	 * @return
	 */
	public R repayAdjustCreate(AdjustCreateReqDto reqDto) {
		try {
			//参数校验
			log.info("订单中心开始进行还款订单营销调整");
			reqDto.validateParam();
			for (AdjustDto adjustDto : reqDto.getAdjustList()) {
				adjustDto.validateParam();
			}

		/*	//根据订单号，查询该笔订单是否已被调整过
			List<OrderLogAdjust> list = orderLogAdjustService.queryByOrderId(reqDto.getOrderId());
			if (list.size() != 0) {
				return R.failed("该笔订单已进行营销调整，不能重复发起！");
			}*/

			//查询支付订单信息
			OrderLogPay orderLogPay = orderLogPayService.getById(reqDto.getOrderId());

			//判断是否为合单还款
			OrderLogPay subOrder = new OrderLogPay();
			List<OrderLogPay> subList = orderLogPayService.querySubList(reqDto.getOrderId());
			if(subList.size()==0){
				return R.failed("未查询到还款子订单信息！");
			}
			if(subList.size()>1){
				return R.failed("合单还款不支持营销调整！");
			}
			subOrder = subList.get(0);


			/**
			 * 遍历订单调整列表，登记订单调整表，并计算实付金额
			 */
			List<OrderLogAdjust> orderLogAdjustList = new ArrayList<>();
			BigDecimal adjustAllAmtSum = new BigDecimal(0);//调整列表中调整支付总金额的总和

			log.info("开始处理支付订单调整");
			for (AdjustDto adjustDto : reqDto.getAdjustList()) {
				/*List<OrderLogAdjust> adjustList = orderLogAdjustService.getByAdjustMktId(adjustDto.getAdjustMktId());
				if (adjustList.size() != 0) {
					log.info("该调整流水已被使用，删除订单调整表里的数据");
					for(OrderLogAdjust orderLogAdjust : orderLogAdjustList){
						orderLogAdjustService.removeById(orderLogAdjust.getAdjustId());
					}
					return R.failed("该调整流水已被使用！");
				}*/
				//登记订单调整表
				String id = sequence.nextNo();
				OrderLogAdjust orderLogAdjust = new OrderLogAdjust();
				BeanUtils.copyProperties(adjustDto, orderLogAdjust);
				orderLogAdjust.setAdjustId(id);
				orderLogAdjust.setOrderId(reqDto.getOrderId());
				orderLogAdjustService.saveInfo(orderLogAdjust);
				orderLogAdjustList.add(orderLogAdjust);
				adjustAllAmtSum = adjustAllAmtSum.add(adjustDto.getAdjustAmt());
			/*	//更新还款订单金额
				orderLogPay.setOrderPayAjustAmt(orderLogPay.getOrderPayAjustAmt().add(adjustDto.getAdjustAmt()));
				orderLogPay.setPayAmt(orderLogPay.getPayAmt().subtract(adjustDto.getAdjustAmt()));*/

			}

			//判断营销后的实付金额
			if(orderLogPay.getPayAmt().compareTo(adjustAllAmtSum)<=0){
				log.info("计算营销后的实付金额过小，删除订单调整表里的数据");
				for(OrderLogAdjust orderLogAdjust : orderLogAdjustList){
					orderLogAdjustService.removeById(orderLogAdjust.getAdjustId());
				}
				return R.failed("计算营销后的实付金额太小！");
			}

			//更新支付订单表状态
			OrderLogPay orderLogPayUpdate = new OrderLogPay();
			orderLogPayUpdate.setOrderId(orderLogPay.getOrderId());
			orderLogPayUpdate.setPayAmt(orderLogPay.getPayAmt().subtract(adjustAllAmtSum));
			orderLogPayUpdate.setOrderSumAjustAmt(adjustAllAmtSum);
			orderLogPayUpdate.setOrderPayAjustAmt(adjustAllAmtSum);
			orderLogPayService.updateById(orderLogPayUpdate);

			//还款订单时，同时更新还款子订单信息
			OrderLogPay subOrderLogPayUpdate = new OrderLogPay();
			subOrderLogPayUpdate.setOrderId(subOrder.getOrderId());
			subOrderLogPayUpdate.setPayAmt(orderLogPay.getPayAmt().subtract(adjustAllAmtSum));
			subOrderLogPayUpdate.setOrderSumAjustAmt(adjustAllAmtSum);
			subOrderLogPayUpdate.setOrderPayAjustAmt(adjustAllAmtSum);
			orderLogPayService.updateById(subOrderLogPayUpdate);

			AdjustCreateRespDto adjustCreateRespDto = new AdjustCreateRespDto();
			adjustCreateRespDto.setOrderId(orderLogPay.getOrderId());
			adjustCreateRespDto.setOrderPayAmt(orderLogPay.getPayAmt().subtract(adjustAllAmtSum));
			return R.ok(adjustCreateRespDto);
		} catch (Exception e) {
			log.error("登记订单调整表失败！", e);
			return R.failed(RespCode.FAIL.value(), e.getMessage());
		}
	}
}
