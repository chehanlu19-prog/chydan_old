package com.sunyard.woopay.service.order.manager;

import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.common.data.resolver.ParamResolver;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.credit.dto.req.QuotaChangeReqDto;
import com.sunyard.woopay.data.entity.OrderLogAdjust;
import com.sunyard.woopay.data.entity.OrderLogGallery;
import com.sunyard.woopay.data.entity.OrderLogPay;
import com.sunyard.woopay.service.order.dto.req.*;
import com.sunyard.woopay.service.order.dto.resp.AdjustCreateRespDto;
import com.sunyard.woopay.service.order.dto.resp.GalleryCreateRespDto;
import com.sunyard.woopay.service.order.dto.resp.PayOrderCreateRespDto;
import com.sunyard.woopay.service.order.dto.resp.PayOrderQueryRespDto;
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
import java.util.Date;
import java.util.Map;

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

	@Autowired
	private IntoFeign intoFeign;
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
			Date payEnd = new Date(System.currentTimeMillis() + 1000L * Integer.parseInt(overTime) * 60);
			String payOrderOvertime = DateUtils.format(payEnd,DateUtils.STYLE_YYYYMMDDHHMMSS_24);
			log.info("payOrderOvertime:【{}】",payOrderOvertime);
			orderLogPay.setPayOrderOvertime(payOrderOvertime);//订单超时时间
			orderLogPay.setDevcInfo(reqDto.getDevcInfo());
			OrderInfoDto orderInfo = reqDto.getOrderInfo();
			orderLogPay.setRequestTime(LocalDateTime.now());//请求时间
			BeanUtils.copyProperties(orderInfo, orderLogPay);
			Map<String, String> scenesInfo = reqDto.getScenesInfo();
			orderLogPay.setStoreId(scenesInfo.get("storeId"));
			orderLogPay.setStoreName(scenesInfo.get("storeName"));
			orderLogPay.setOrderStatus("1");//1 已下单、2 支付中、3 已支付、 4 已取消
			orderLogPay.setOrderStatusDesc("已下单");
			orderLogPay.setCurrency("CNY");
			orderLogPay.setDevcInfo(reqDto.getDevcInfo());
			orderLogPayService.saveInfo(orderLogPay);
			PayOrderCreateRespDto respDto = new PayOrderCreateRespDto();
			respDto.setOrderId(id);
			return R.ok(respDto);
		} catch (Exception e) {
			log.error("支付订单创建，发送请求失败！！！", e);
			return R.failed(RespCode.FAIL.value(), e.getMessage());
		}
	}

	/**
	 * 查询订单信息
	 * 1.创建订单
	 * 2.返回创建结果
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
			return R.ok(respDto);
		} catch (Exception e) {
			log.error("支付订单创建，发送请求失败！！！", e);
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
			log.error("支付结果通知失败！", e);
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
			if(reqDto.getOrderType().equals("00")){
				OrderLogPay orderLogPay = new OrderLogPay();
				orderLogPay.setOrderId(reqDto.getOrderId());
				orderLogPay.setOrderStatus("2");//1 已下单、2 支付中、3 已支付、4 已取消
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
			log.error("支付结果通知失败！", e);
			return R.failed(RespCode.FAIL.value(), e.getMessage());
		}
	}

	/**
	 * 支付结果通知
	 * 1.入参校验
	 * 2.更新支付订单流水表和订单支付通道流水表的订单状态
	 * 3.调消息中心，通知商户或者woopay支付结果
	 * 4.如果支付成功，则调信贷中心，额度冻结
	 * 5.如果支付失败，则调信贷中心，额度接除冻结
	 * 6.支付成功则调账户中心分账接口
	 * 7.登记分账信息表，服务费分账，营销分账，退款备付金分账
	 * 8.调营销系统，核销营销活动
	 * 9.调信贷中心，发起放款
	 * @param reqDto
	 * @return
	 */
	public R payResultnNotify(PayResultnNotifyReqDto reqDto) {
		try {
			//入参校验  * 3.通过id查询支付订单流水信息
			reqDto.validateParam();
			OrderLogPay orderLogPay = new OrderLogPay();
			orderLogPay.setOrderId(reqDto.getOrderId());
			orderLogPay.setOrderStatus(reqDto.getOrderStatus());
			//更新订单状态为已支付
			orderLogPayService.updateById(orderLogPay);
			//通过id查询订单信息
			OrderLogPay ordPay = orderLogPayService.getById(orderLogPay.getOrderId());
			//调信贷中心扣除额度
			QuotaChangeReqDto changeReqDto = new QuotaChangeReqDto();
			changeReqDto.setChangeType(ParamResolver.getStr("DEDUCT"));
			changeReqDto.setChangeAmout(ordPay.getPayAmt());
			changeReqDto.setCustomerId(ordPay.getCustomerId());
			changeReqDto.setMerchantId(ordPay.getMerchantId());
			R result = intoFeign.quotaChange(changeReqDto);
			log.info("result:【{}】",result);
			if(result.isFail()){
				return result;
			}
			//todo 调消息中心，通知woopay收银台还款结果
			//服务费分账

			//调信贷中心 发起放款 todo 接口提供
			return R.ok();
		} catch (Exception e) {
			log.error("支付结果通知失败！", e);
			return R.failed(RespCode.FAIL.value(), e.getMessage());
		}
	}


}
