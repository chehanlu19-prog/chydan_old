package com.sunyard.woopay.service.order.manager;

import cn.hutool.json.JSONUtil;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.data.entity.OrderLogAdjust;
import com.sunyard.woopay.data.entity.OrderLogGallery;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.data.entity.RepayPlan;
import com.sunyard.woopay.service.order.dto.req.*;
import com.sunyard.woopay.service.order.dto.resp.*;
import com.sunyard.woopay.service.order.service.OrderLogAdjustService;
import com.sunyard.woopay.service.order.service.OrderLogGalleryService;
import com.sunyard.woopay.service.order.service.OrderLogPayService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * @Description:订单支付相关服务
 * @Auther: li.xiang
 * @create: 2021/11/28
 */
@Slf4j
@Service
@AllArgsConstructor
public class PayOrderManager {

	private final OrderLogPayService orderLogPayService;
	private final OrderLogAdjustService orderLogAdjustService;
	private final OrderLogGalleryService orderLogGalleryService;

	@Autowired
	@Qualifier("snowflakeSequence")
	private Sequence sequence;
	/**
	 * 支付订单创建
	 * 1.创建订单
	 * 2.返回创建结果
	 * @param reqDto
	 * @return
	 */
	public R payOrderCreate(PayOrderCreateReqDto reqDto) {
		try {
			//参数校验
			reqDto.validateParam();
			reqDto.getOrderInfo().validateParam();

			OrderLogPay orderLogPay = new OrderLogPay();
			BeanUtils.copyProperties(reqDto, orderLogPay);
			// 生成主键
			String id = sequence.nextNo();
			orderLogPay.setOrderId(id);
			//超时时间
			String overTime = StringUtils.isEmpty(reqDto.getOverTime()) ? "30" : reqDto.getOverTime();
			orderLogPay.setPayOrderOvertime(overTime);//订单超时时间
			orderLogPay.setDevcInfo(reqDto.getDevcInfo());
			OrderInfoDto orderInfo = reqDto.getOrderInfo();
			orderLogPay.setRequestTime(LocalDateTime.now());//请求时间
			BeanUtils.copyProperties(orderInfo, orderLogPay);
			BeanUtils.copyProperties(reqDto.getScenesInfo(), orderLogPay);
			orderLogPay.setOrderStatus("1");//1 已下单、2 支付中、3 已支付、 4 支付失败 5 已取消
			orderLogPay.setOrderStatusDesc("已下单");
			orderLogPay.setCurrency("CNY");
			orderLogPay.setDevcInfo(reqDto.getDevcInfo());
			orderLogPay.setLoanStatus("1");//1 待放款 2 放款中 3 已放款 4 已记账
			orderLogPay.setRepayStatus("1");//1 待还款 2 还款中 3 已还款 4 已逾期
			orderLogPayService.saveInfo(orderLogPay);
			PayOrderCreateRespDto respDto = new PayOrderCreateRespDto();
			respDto.setOrderId(id);
			return R.ok(respDto);
		} catch (Exception e) {
			log.error("支付订单创建，发送请求失败！！！", e);
			return R.failed(RespCode.FAIL.value(), e.getMessage());
		}
	}

	public R payOrderUpdate(PayOrderUpdateReqDto req){
		req.validateParam();
		OrderLogPay orderLogPay = new OrderLogPay();
		BeanUtils.copyProperties(req,orderLogPay);
		orderLogPay.setUpdatedTime(LocalDateTime.now());
		return R.ok(orderLogPayService.updateById(orderLogPay));
	}
	/**
	 * 查询订单信息
	 * @param reqDto
	 * @return
	 */
	public R payOrderQuery(PayOrderQueryReqDto reqDto) {
		try {
			if(StringUtils.isEmpty(reqDto.getOrderId())&&StringUtils.isEmpty(reqDto.getOutOrderId())){
				return  R.failed("订单号和外部订单号不能同时为空！");
			}
			PayOrderQueryRespDto respDto = new PayOrderQueryRespDto();
			OrderLogPay orderLogPay =orderLogPayService.queryByOrderId(reqDto.getOrderId(),reqDto.getOutOrderId());
			if(orderLogPay==null){
				return  R.failed("未查询到订单信息！");
			}
			BeanUtils.copyProperties(orderLogPay,respDto);
			respDto.setMerchantRemark(JSONUtil.toJsonStr(orderLogPay.getMerchantRemark()));
			respDto.setGoodInfoList(JSONUtil.toJsonStr(orderLogPay.getGoodInfoList()));
			respDto.setDevcInfo(JSONUtil.toJsonStr(orderLogPay.getDevcInfo()));
			respDto.setCreatedTime(orderLogPay.getCreatedTime().format(DateTimeFormatter.ofPattern ("yyyyMMddHHmmss")));
			log.info("查询订单信息出参respDto:{}",respDto);
			return R.ok(respDto);
		} catch (Exception e) {
			log.error("查询订单信息，发送请求失败！！！", e);
			return R.failed(RespCode.FAIL.value(), e.getMessage());
		}
	}

	/**
	 * 查询订单信息
	 * @param reqDto
	 * @return
	 */
	public R payOrderQueryInfo(PayOrderQueryReqDto reqDto) {
		try {
			if(StringUtils.isEmpty(reqDto.getOrderId())&&StringUtils.isEmpty(reqDto.getOutOrderId())){
				return  R.failed("订单号和外部订单号不能同时为空！");
			}
			OrderLogPay orderLogPay =orderLogPayService.queryByOrderId(reqDto.getOrderId(),reqDto.getOutOrderId());
			PayOrderQueryInfoRespDto respDto = new PayOrderQueryInfoRespDto();
			BeanUtils.copyProperties(orderLogPay,respDto);
			respDto.setCreatedTime(orderLogPay.getCreatedTime().format(DateTimeFormatter.ofPattern ("yyyyMMddHHmmss")));
			respDto.setUpdatedTime(orderLogPay.getUpdatedTime().format(DateTimeFormatter.ofPattern ("yyyyMMddHHmmss")));
			respDto.setRequestTime(orderLogPay.getRequestTime().format(DateTimeFormatter.ofPattern ("yyyyMMddHHmmss")));
			respDto.setMerchantRemark(JSONUtil.toJsonStr(orderLogPay.getMerchantRemark()));
			respDto.setGoodInfoList(JSONUtil.toJsonStr(orderLogPay.getGoodInfoList()));
			respDto.setDevcInfo(JSONUtil.toJsonStr(orderLogPay.getDevcInfo()));
			respDto.setRemark(JSONUtil.toJsonStr(orderLogPay.getRemark()));
			respDto.setReserve4(JSONUtil.toJsonStr(orderLogPay.getReserve4()));
			log.info("查询订单信息出参respDto:{}",respDto);
			if(orderLogPay==null){
				return  R.failed("未查询到订单信息！");
			}
			return R.ok(respDto);
		} catch (Exception e) {
			log.error("查询订单信息，发送请求失败！！！", e);
			return R.failed(RespCode.FAIL.value(), e.getMessage());
		}
	}

	/**
	 *登记订单调整表
	 * 1.计算订单实付金额
	 * 2.登记订单调整表
	 * 3.更新支付订单信息表
	 * @param reqDto
	 * @return
	 */
	public R adjustCreate(AdjustCreateReqDto reqDto) {
		try {
			//参数校验
			reqDto.validateParam();
			for(AdjustDto adjustDto : reqDto.getAdjustList()){
				adjustDto.validateParam();
			}
			//查询支付订单信息，获取支付总金额
			OrderLogPay orderLogPay = orderLogPayService.getById(reqDto.getOrderId());
			BigDecimal orderPayAmt = orderLogPay.getOrderPayAmt();
			/**
			 * 遍历订单调整列表，登记订单调整表，并计算实付金额
			 */
			for(AdjustDto adjustDto: reqDto.getAdjustList()){

				//根据订单号、调整源编号判断是否重复插入
				OrderLogAdjust adjust =orderLogAdjustService.getByOrderId(reqDto.getOrderId(),adjustDto.getAdjustSource(),adjustDto.getAdjustMktId());
				if(adjust!=null){
					return R.failed("重复的调整源编号！");
				}
				// 生成主键
				String id = sequence.nextNo();
				//登记订单调整表
				OrderLogAdjust orderLogAdjust = new OrderLogAdjust();
				BeanUtils.copyProperties(adjustDto,orderLogAdjust);
				orderLogAdjust.setAdjustId(id);
				orderLogAdjust.setOrderId(reqDto.getOrderId());
				orderLogAdjustService.saveInfo(orderLogAdjust);
				//应付金额 = 总金额 - 调整金额
				if(adjustDto.getAdjustDrctn().equals("0")){
					orderPayAmt = orderPayAmt.subtract(adjustDto.getAdjustAmt());
				//应付金额 = 总金额 + 调整金额
				}else if(adjustDto.getAdjustDrctn().equals("1")){
					orderPayAmt = orderPayAmt.add(adjustDto.getAdjustAmt());
				}
			}
			orderLogPay.setOrderPayAmt(orderPayAmt);
			//更新支付订单表状态
			orderLogPayService.updateById(orderLogPay);
			AdjustCreateRespDto adjustCreateRespDto = new AdjustCreateRespDto();
			adjustCreateRespDto.setOrderId(orderLogPay.getOrderId());
			adjustCreateRespDto.setOrderPayAmt(orderLogPay.getOrderPayAmt());
			return R.ok(adjustCreateRespDto);
		} catch (Exception e) {
			log.error("登记订单调整表失败！", e);
			return R.failed(RespCode.FAIL.value(), e.getMessage());
		}
	}

	/**
	 *登记订单支付通道流水表
	 * 1.登记订单支付通道流水表
	 * 2.返回结果
	 * @param reqDto
	 * @return
	 */
	public R galleryCreate(GalleryCreateReqDto reqDto) {
		try {
			reqDto.validateParam();
			//登记订单支付通道流水表
			OrderLogGallery orderLogGallery = new OrderLogGallery();
			BeanUtils.copyProperties(reqDto,orderLogGallery);
			// 生成主键
			orderLogGallery.setGalleryOrderId(sequence.nextNo());
			 orderLogGalleryService.saveInfo(orderLogGallery);
			 //更新支付订单表状态为支付中
			//00-支付、01-退款、02-充值、03-提现、04分账、05放款
			if(reqDto.getOrderType().equals("00")){
				OrderLogPay orderLogPay = new OrderLogPay();
				orderLogPay.setOrderId(reqDto.getOrderId());
				orderLogPay.setOrderStatus("2");//1 待支付 2 支付中 3 待还款 4 支付失败 5 已取消 6 已完成 7 已逾期
				orderLogPayService.updateById(orderLogPay);
			}else if (reqDto.getOrderType().equals("01")){
				//todo 更新退款订单为支付中
			}else if (reqDto.getOrderType().equals("03")){
				//todo 更新提现订单为支付中
			}
			//返回结果
			GalleryCreateRespDto respDto = new GalleryCreateRespDto();
			respDto.setGalleryOrderId(orderLogGallery.getGalleryOrderId());
			respDto.setOrderId(orderLogGallery.getOrderId());
			return R.ok(respDto);
		} catch (Exception e) {
			log.error("登记订单支付通道流水表失败！", e);
			return R.failed(RespCode.FAIL.value(), e.getMessage());
		}
	}

	/**
	 * 用户订单列表查询
	 * @param reqDto
	 * @return
	 */
	public R custOrderListQuery(QueryReqDto reqDto){
		try {
			reqDto.validateParam();
			//分页查询订单信息
			String orderStatus = reqDto.getQueryType().equals("0") ? "" : reqDto.getQueryType();
			List<OrderLogPay> orderInfo  = orderLogPayService.pageQuery(reqDto.getCustomerId(),reqDto.getMerchantId(),orderStatus,reqDto.getPageNo(),reqDto.getPageSize());
			List<OrderRepayInfoDto> orderInfoList = new ArrayList<>();
			//遍历列表
			for(OrderLogPay orderLogPay: orderInfo){
				OrderRepayInfoDto oderRepayDto = new OrderRepayInfoDto();
				BeanUtils.copyProperties(orderLogPay,oderRepayDto);
				//支付类型为分期支付时需查询还款计划
				if(orderLogPay.getBizType().equals("01")){
					List<RepayPlan> repayList= orderLogPayService.queryRepayInfo(orderLogPay.getOrderId());
					if(repayList.size()>0){
						oderRepayDto.setRepayPlanList(repayList);
					}
				}
				orderInfoList.add(oderRepayDto);
			}
			//返回参数
			QueryRespDto respDto = new QueryRespDto();
			respDto.setOrderInfoList(orderInfoList);
			log.info("分页查询订单信息:{}",orderInfoList);
			return R.ok(respDto);
		} catch (Exception e) {
			log.error("用户订单列表查询失败！", e);
			return R.failed(RespCode.FAIL.value(), e.getMessage());
		}

	}
}
