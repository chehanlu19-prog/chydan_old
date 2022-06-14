package com.sunyard.woopay.service.order.manager;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.codingapi.tx.annotation.TxTransaction;
import com.sunyard.woopay.common.core.constant.enums.BizTypeEnum;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.RespCode;
import com.sunyard.woopay.common.sequence.sequence.Sequence;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.credit.dto.req.CaclStageRuleReqDto;
import com.sunyard.woopay.credit.dto.resp.CaclStageRuleRespDto;
import com.sunyard.woopay.credit.dto.resp.PaymentPlanRespDto;
import com.sunyard.woopay.credit.dto.resp.RepayPlanListRespDto;
import com.sunyard.woopay.data.entity.*;
import com.sunyard.woopay.service.order.dto.req.*;
import com.sunyard.woopay.service.order.dto.req.order.OrderLinkCustomerReqDto;
import com.sunyard.woopay.service.order.dto.resp.*;
import com.sunyard.woopay.service.order.exception.OrderException;
import com.sunyard.woopay.service.order.service.OrderLogAdjustService;
import com.sunyard.woopay.service.order.service.OrderLogGalleryService;
import com.sunyard.woopay.service.order.service.OrderLogPayService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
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

	private IntoFeign intoFeign;

    /**
     * 支付订单创建
     * 1.创建订单
     * 2.返回创建结果
     *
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
            String overTimeNum = StringUtils.isEmpty(reqDto.getOverTime()) ? "30" : reqDto.getOverTime();
            String overTime = LocalDateTime.now().plus(Long.parseLong(overTimeNum), ChronoUnit.MINUTES).format(DateTimeFormatter.ofPattern ("yyyyMMddHHmmss"));
			orderLogPay.setReserve3(overTimeNum);//超时时间
            orderLogPay.setPayOrderOvertime(overTime);//订单超时时间-具体日期
            orderLogPay.setRequestTime(LocalDateTime.now());//请求时间
            orderLogPay.setDevcInfo(reqDto.getDevcInfo());
            OrderInfoDto orderInfo = reqDto.getOrderInfo();
            BeanUtils.copyProperties(orderInfo, orderLogPay);
			if(reqDto.getScenesInfo()!=null){
            BeanUtils.copyProperties(reqDto.getScenesInfo(), orderLogPay);
			}
            orderLogPay.setOrderStatusDesc("已下单");
            orderLogPay.setCurrency("CNY");
            orderLogPay.setDevcInfo(reqDto.getDevcInfo());
            //TODO 线上订单新增商品数量
            orderLogPay.setQuantity(String.valueOf(reqDto.getGoodInfoList().size()));
            orderLogPayService.saveInfo(orderLogPay);
            PayOrderCreateRespDto respDto = new PayOrderCreateRespDto();
            respDto.setOrderId(id);
            return R.ok(respDto);
        } catch (Exception e) {
            log.error("支付订单创建，发送请求失败！！！", e);
            return R.failed(RespCode.FAIL.value(), e.getMessage());
        }
    }

	@TxTransaction
	@Transactional(rollbackFor = {Exception.class} )
    public R payOrderUpdate(PayOrderUpdateReqDto req) {
        req.validateParam();
        OrderLogPay orderLogPay = new OrderLogPay();
        BeanUtils.copyProperties(req, orderLogPay);
        orderLogPay.setUpdatedTime(LocalDateTime.now());
        return R.ok(orderLogPayService.updateById(orderLogPay));
    }

	/**
	 * 恢复原还款订单流水表
	 * @param req
	 * @return
	 */
	@TxTransaction
	@Transactional(rollbackFor = {Exception.class} )
	public R updateRepayOrder(PayOrderUpdateReqDto req) {
		req.validateParam();
		log.info("恢复源还款订单流水");
		List<OrderLogPay> finallyOrderList = new ArrayList<>();
		OrderLogPay logPay = orderLogPayService.getById(req.getOrderId());
		if(null == logPay){
			throw new OrderException("未查询到订单信息");
		}
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("prnt_order_id",logPay.getPrntOrderId());
		List<OrderLogPay> logRepayList = orderLogPayService.list(queryWrapper);
		for(OrderLogPay orderRepay:logRepayList){
			OrderLogPay orderLogPay = new OrderLogPay();
			orderLogPay.setOrderId(orderRepay.getOrderId());
			orderLogPay.setOrderPayAmt(orderRepay.getOrderSumAmt());
			orderLogPay.setPayAmt(orderRepay.getOrderSumAmt());
			orderLogPay.setUpdatedTime(LocalDateTime.now());
			finallyOrderList.add(orderLogPay);
		}
		return R.ok(orderLogPayService.updateBatchById(finallyOrderList));
	}

	/**
	 * 更新订单调整流水表
	 * @param req
	 * @return
	 */
	@TxTransaction
	@Transactional(rollbackFor = {Exception.class} )
	public R updateAdjust(AdjustUpdateReqDto req) {
		log.info("更新订单调整流水表");
		req.validateParam();
		OrderLogAdjust orderLogAdjust = new OrderLogAdjust();
		BeanUtils.copyProperties(req, orderLogAdjust);
		orderLogAdjust.setUpdatedTime(LocalDateTime.now());
		return R.ok(orderLogAdjustService.adjustUpdate(orderLogAdjust));
	}

	/**
	 * 更新订单调整流水表
	 * @param req
	 * @return
	 */
	public R queryAdjust(AdjustUpdateReqDto req) {
		req.validateParam();
		OrderLogAdjust orderLogAdjust = new OrderLogAdjust();
		BeanUtils.copyProperties(req, orderLogAdjust);
		return R.ok(orderLogAdjustService.queryAdjust(orderLogAdjust));
	}

    /**
     * 查询订单信息
     *
     * @param reqDto
     * @return
     */
    public R payOrderQuery(PayOrderQueryReqDto reqDto) {
        try {
            if (StringUtils.isEmpty(reqDto.getOrderId()) && StringUtils.isEmpty(reqDto.getOutOrderId())) {
                return R.failed("订单号和外部订单号不能同时为空！");
            }
            PayOrderQueryRespDto respDto = new PayOrderQueryRespDto();
            OrderLogPay orderLogPay = orderLogPayService.queryByOrderId(reqDto.getOrderId(), reqDto.getOutOrderId());
            if (orderLogPay == null) {
                return R.failed("未查询到订单信息！");
            }
            BeanUtils.copyProperties(orderLogPay, respDto);
            respDto.setMerchantRemark(JSONUtil.toJsonStr(orderLogPay.getMerchantRemark()));
            respDto.setGoodInfoList(JSONUtil.toJsonStr(orderLogPay.getGoodInfoList()));
            respDto.setDevcInfo(JSONUtil.toJsonStr(orderLogPay.getDevcInfo()));
			respDto.setRepayStatus(orderLogPay.getRepayStatus());
            respDto.setCreatedTime(orderLogPay.getCreatedTime().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")));
            log.info("查询订单信息出参respDto:{}", respDto);
            return R.ok(respDto);
        } catch (Exception e) {
            log.error("查询订单信息，发送请求失败！！！", e);
            return R.failed(RespCode.FAIL.value(), e.getMessage());
        }
    }

    /**
     * 查询订单信息
     *
     * @param reqDto
     * @return
     */
    public R payOrderQueryInfo(PayOrderQueryReqDto reqDto) {
        try {
            if (StringUtils.isEmpty(reqDto.getOrderId()) && StringUtils.isEmpty(reqDto.getOutOrderId())) {
                return R.failed("订单号和外部订单号不能同时为空！");
            }
            OrderLogPay orderLogPay = orderLogPayService.queryByOrderId(reqDto.getOrderId(), reqDto.getOutOrderId());
            if (orderLogPay == null) {
                return R.failed("未查询到订单信息！");
            }
            PayOrderQueryInfoRespDto respDto = orderRespDto(orderLogPay);
            log.info("查询订单信息出参respDto:{}", respDto);
            return R.ok(respDto);
        } catch (Exception e) {
            log.error("查询订单信息，发送请求失败！！！", e);
            return R.failed(RespCode.FAIL.value(), e.getMessage());
        }
    }

    public PayOrderQueryInfoRespDto orderRespDto(OrderLogPay orderLogPay) {
        PayOrderQueryInfoRespDto respDto = new PayOrderQueryInfoRespDto();
        BeanUtils.copyProperties(orderLogPay, respDto);
        respDto.setCreatedTime(orderLogPay.getCreatedTime().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")));
        respDto.setUpdatedTime(orderLogPay.getUpdatedTime().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")));
        respDto.setRequestTime(orderLogPay.getRequestTime().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")));
        respDto.setMerchantRemark(JSONUtil.toJsonStr(orderLogPay.getMerchantRemark()));
        respDto.setGoodInfoList(JSONUtil.toJsonStr(orderLogPay.getGoodInfoList()));
        respDto.setDevcInfo(JSONUtil.toJsonStr(orderLogPay.getDevcInfo()));
        respDto.setRemark(JSONUtil.toJsonStr(orderLogPay.getRemark()));
        respDto.setReserve4(JSONUtil.toJsonStr(orderLogPay.getReserve4()));
        respDto.setStageInfo(JSONUtil.toJsonStr(orderLogPay.getStageInfo()));
        return respDto;
    }

    /**
     * 查询订单列表
     *
     * @return
     */
    public R payOrderQueryBatch(PayOrdQryBatchReqDto reqDto) {
        try {
            QueryWrapper queryWrapper = new QueryWrapper();
            if (StringUtils.isNotEmpty(reqDto.getOrderId())) {
                queryWrapper.eq("order_id", reqDto.getOrderId());
            }
            if (StringUtils.isNotEmpty(reqDto.getOutOrderId())) {
                queryWrapper.eq("out_order_id", reqDto.getOutOrderId());
            }
            if (StringUtils.isNotEmpty(reqDto.getPrntOrderId())) {
                queryWrapper.eq("prnt_order_id", reqDto.getPrntOrderId());
            }
			PayOrderQueryInfoListRespDto listRespDto = new PayOrderQueryInfoListRespDto();
            List<OrderLogPay> list = orderLogPayService.list(queryWrapper);
            List<PayOrderQueryInfoRespDto> respDtos = new ArrayList<>();
            for (OrderLogPay orderLogPay : list) {
				PayOrderQueryInfoRespDto queryInfoRespDto = orderRespDto(orderLogPay);
				respDtos.add(queryInfoRespDto);
            }
			listRespDto.setPayOrderQueryInfoRespDtoList(respDtos);
            return R.ok(listRespDto);
        } catch (Exception e) {
            log.error("查询订单列表，发送请求失败！！！", e);
            return R.failed(RespCode.FAIL.value(), e.getMessage());
        }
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
    public R payAdjustCreate(AdjustCreateReqDto reqDto) {
        try {
            //参数校验
			log.info("订单中心开始进行支付订单营销调整:{}"+reqDto);
            reqDto.validateParam();
            for (AdjustDto adjustDto : reqDto.getAdjustList()) {
                adjustDto.validateParam();
            }

			//根据订单号，查询该笔订单是否已被调整过
//			List<OrderLogAdjust> list = orderLogAdjustService.queryByOrderId(reqDto.getOrderId());
//			if (list.size() != 0) {
//				return R.failed("该笔订单已进行营销调整，不能重复发起！");
//			}

            //查询支付订单信息
            OrderLogPay orderLogPay = orderLogPayService.getById(reqDto.getOrderId());

            /**
             * 遍历订单调整列表，登记订单调整表，并计算实付金额
             */
			List<OrderLogAdjust> orderLogAdjustList = new ArrayList<>();
			BigDecimal adjustAllAmtSum = new BigDecimal(0);//调整列表中调整支付总金额的总和

			log.info("开始处理支付订单调整");
			for (AdjustDto adjustDto : reqDto.getAdjustList()) {
//				List<OrderLogAdjust> adjustList = orderLogAdjustService.getByAdjustMktId(adjustDto.getAdjustMktId());
//				if (adjustList.size() != 0) {
//					log.info("该调整流水已被使用，删除订单调整表里的数据");
//					for(OrderLogAdjust orderLogAdjust : orderLogAdjustList){
//						orderLogAdjustService.removeById(orderLogAdjust.getAdjustId());
//					}
//					return R.failed("该调整流水已被使用！");
//				}
				//登记订单调整表
				String id = sequence.nextNo();
				OrderLogAdjust orderLogAdjust = new OrderLogAdjust();
				BeanUtils.copyProperties(adjustDto, orderLogAdjust);
				orderLogAdjust.setAdjustId(id);
				orderLogAdjust.setOrderId(reqDto.getOrderId());
				orderLogAdjustService.saveInfo(orderLogAdjust);
				orderLogAdjustList.add(orderLogAdjust);

				//更新支付订单金额
				adjustAllAmtSum = adjustAllAmtSum.add(adjustDto.getAdjustAmt());
				orderLogPay.setOrderSumAjustAmt(orderLogPay.getOrderSumAjustAmt().add(adjustDto.getAdjustAmt()));
			}
			//当订单为全额时，计算源分期信息
			BigDecimal oriPayAmt = BigDecimal.ZERO;
			if(BizTypeEnum.ALL.getCode().equals(orderLogPay.getBizType())){
				R<CaclStageRuleRespDto> oriCaclStageRuleRespDtoR = intoFeign.caclStageRule(CaclStageRuleReqDto.build("M", orderLogPay.getMerchantId(), orderLogPay.getOrderSumAmt().toString()));
				if(oriCaclStageRuleRespDtoR.isFail() || StringUtils.equals(oriCaclStageRuleRespDtoR.getData().getIsStage(), "1")){
					log.info("当订单为全额时，计算源分期信息,生成新的分期信息失败");
					return R.failed("当前状态不可分期！");
				}
				oriPayAmt = new BigDecimal(oriCaclStageRuleRespDtoR.getData().getRepayList().get(0).getPlanRepayAmt());
			}

			//支付订单调整时，更新分期支付订单的分期信息和应付金额
			R<CaclStageRuleRespDto> caclStageRuleRespDtoR = intoFeign.caclStageRule(CaclStageRuleReqDto.build("M", orderLogPay.getMerchantId(), orderLogPay.getOrderSumAmt().subtract(adjustAllAmtSum).toString()));
			if(caclStageRuleRespDtoR.isFail() || StringUtils.equals(caclStageRuleRespDtoR.getData().getIsStage(), "1")){
				log.info("生成新的分期信息失败，删除订单调整表里的数据");
				for(OrderLogAdjust orderLogAdjust : orderLogAdjustList){
					orderLogAdjustService.removeById(orderLogAdjust.getAdjustId());
				}
				return R.failed("当前状态不可分期！");
			}
			BigDecimal payAmt = new BigDecimal(caclStageRuleRespDtoR.getData().getRepayList().get(0).getPlanRepayAmt());
			//当前订单调整金额=原应付金额-营销后的应付金额
			if(BizTypeEnum.ALL.getCode().equals(orderLogPay.getBizType())){
				orderLogPay.setOrderPayAjustAmt(oriPayAmt.subtract(payAmt));
			}else{
				orderLogPay.setOrderPayAjustAmt(orderLogPay.getPayAmt().subtract(payAmt));
			}
			orderLogPay.setPayAmt(payAmt);
			orderLogPay.setStageInfo(JSONUtil.toJsonStr(caclStageRuleRespDtoR.getData().getRepayList()));

			//判断营销后的实付金额
			if(orderLogPay.getPayAmt().compareTo(BigDecimal.ZERO)<=0){
				log.info("计算营销后的实付金额过小，删除订单调整表里的数据");
				for(OrderLogAdjust orderLogAdjust : orderLogAdjustList){
					orderLogAdjustService.removeById(orderLogAdjust.getAdjustId());
				}
				return R.failed("计算营销后的实付金额太小！");
			}

            //更新支付订单表状态
			OrderLogPay orderLogPayUpdate = new OrderLogPay();
			orderLogPayUpdate.setOrderId(orderLogPay.getOrderId());
			orderLogPayUpdate.setOrderSumAjustAmt(orderLogPay.getOrderSumAjustAmt());
			//订单应付金额为订单总金额-营销
			orderLogPayUpdate.setOrderPayAmt(orderLogPay.getOrderSumAmt().subtract(orderLogPay.getOrderSumAjustAmt()));
			orderLogPayUpdate.setPayAmt(orderLogPay.getPayAmt());
			orderLogPayUpdate.setOrderPayAjustAmt(orderLogPay.getOrderPayAjustAmt());
			orderLogPayUpdate.setStageInfo(orderLogPay.getStageInfo());
            orderLogPayService.updateById(orderLogPayUpdate);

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
     * 登记订单支付通道流水表
     * 1.登记订单支付通道流水表
     * 2.返回结果
     *
     * @param reqDto
     * @return
     */
	public R galleryCreate(GalleryCreateReqDto reqDto) {
        try {
            reqDto.validateParam();
            //登记订单支付通道流水表
            OrderLogGallery orderLogGallery = new OrderLogGallery();
            BeanUtils.copyProperties(reqDto, orderLogGallery);
			orderLogGallery.setRemark(reqDto.getRemark());
            // 生成主键
            orderLogGallery.setGalleryOrderId(sequence.nextNo());
            orderLogGalleryService.saveInfo(orderLogGallery);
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

    public R galleryLogUpdate(GalleryLogUpdateReqDto reqDto) {
        OrderLogGallery orderLogGallery = new OrderLogGallery();
        BeanUtils.copyProperties(reqDto, orderLogGallery);
        orderLogGallery.setUpdatedTime(LocalDateTime.now());
        if (!orderLogGalleryService.updateById(orderLogGallery)) {
            R.failed("更新通道流水表信息失败！");
        }
        return R.ok();
    }

	public R galleryLogQuery(GalleryLogQueryReqDto reqDto){
		QueryWrapper queryManager = new QueryWrapper();
		if(StringUtils.isNotEmpty(reqDto.getGalleryOrderId())){
			queryManager.eq("gallery_order_id",reqDto.getGalleryOrderId());
		}
		if(StringUtils.isNotEmpty(reqDto.getOrderId())){
			queryManager.eq("order_id",reqDto.getOrderId());
		}
		if(StringUtils.isNotEmpty(reqDto.getOrderType())){
			queryManager.eq("order_type",reqDto.getOrderType());
		}
		List<OrderLogGallery> list =orderLogGalleryService.list(queryManager);
		if(list.isEmpty()){
			log.info("查询结果为空");
			return R.failed("查询结果为空");
		}
		GalleryQueryListRespDto listRespDto = new GalleryQueryListRespDto();
		List<GalleryQueryRespDto> resultList = new ArrayList<>();
		for(OrderLogGallery orderLogGallery : list){
			GalleryQueryRespDto respDto = new GalleryQueryRespDto();
			BeanUtils.copyProperties(orderLogGallery,respDto);
			resultList.add(respDto);
		}
		listRespDto.setGalleryQueryList(resultList);
		return R.ok(listRespDto);
	}
    /**
     * 用户订单列表查询
     *
     * @param reqDto
     * @return
     */
    public R custOrderListQuery(QueryReqDto reqDto) {
        try {
            reqDto.validateParam();
			//分页查询订单信息
			String orderStatus = reqDto.getQueryType().equals("0") ? "" : reqDto.getQueryType();
			List<OrderLogPay> orderList = new ArrayList<>();
			List list = new ArrayList();
            if ("5".equals(reqDto.getQueryType())){
				R result = intoFeign.repayPlanQueryWithin14Days();
				if (result.isFail()){
					return R.failed("未查询到订单信息！");
				}
				PaymentPlanRespDto paymentPlanRespDto = ConvertUtils.convertData(result.getData(),PaymentPlanRespDto.class);
				List<RepayPlanListRespDto> repayPlanList = paymentPlanRespDto.getRepayPlanList();
				for (RepayPlanListRespDto repayPlanListRespDto :repayPlanList) {
					if (reqDto.getCustomerId().equals(repayPlanListRespDto.getCustomerId())) {
						list.add(repayPlanListRespDto.getPayOrderId());
					}
				}
			}else {
				orderList = orderLogPayService.pageQuery(reqDto.getCustomerId(), reqDto.getMerchantId(), orderStatus, reqDto.getPageNo(), reqDto.getPageSize());
				if (orderList.isEmpty()) {
					return R.failed("未查询到订单信息！");
				}
				for (OrderLogPay orderLogPay : orderList) {
					list.add(orderLogPay.getOrderId());
				}
			}
            //查询还款计划列表
			List<RepayPlan> repayList = orderLogPayService.queryRepayInfo(list);
            //组返回参数
            List<OrderRepayInfoDto> orderRepayList = new ArrayList<>();
            //遍历订单信息
            for (OrderLogPay orderLogPay : orderList) {
                OrderRepayInfoDto oderRepayDto = new OrderRepayInfoDto();
                BeanUtils.copyProperties(orderLogPay, oderRepayDto);
                oderRepayDto.setQuantity(String.valueOf(orderList.size()));
                oderRepayDto.setPaySumAmt(orderLogPay.getOrderSumAmt());
                if (!repayList.isEmpty()) {
                    List repayPlanList = new ArrayList();
                    //遍历还款计划
                    for (RepayPlan repayPlan : repayList) {
                        //把该笔订单下的还款计划列表加到该订单下
                        if (orderLogPay.getOrderId().equals(repayPlan.getPayOrderId())) {
							RepayPlanDto dao = new RepayPlanDto();
							BeanUtils.copyProperties(repayPlan,dao);
							if(repayPlan.getActualRepayDate() != null){
								dao.setActualRepayDate(repayPlan.getActualRepayDate().format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
							}
							dao.setPlanRepayDate(repayPlan.getPlanRepayDate().format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
							dao.setBorrowDate(repayPlan.getBorrowDate().format(DateTimeFormatter.ofPattern ("yyyyMMdd")));
							repayPlanList.add(dao);
                        }
                    }
                    oderRepayDto.setRepayPlanList(repayPlanList);
                }
                orderRepayList.add(oderRepayDto);
            }
            //返回参数
            QueryRespDto respDto = new QueryRespDto();
            respDto.setOrderInfoList(orderRepayList);
            log.info("分页查询订单信息:{}", respDto);
            return R.ok(respDto);
        } catch (Exception e) {
            log.error("用户订单列表查询失败！", e);
            return R.failed(RespCode.FAIL.value(), e.getMessage());
        }

	}

	/**
	 * 设置用户信息
	 *
	 * @param req
	 * @return
	 */
	public R setCusotmer(OrderLinkCustomerReqDto req) {
		// 更新订单用户
		log.info("订单：{}设置用户id:{}", req.getOutOrderId(), req.getCustomerId());
		LambdaUpdateWrapper<OrderLogPay> wrapper = Wrappers.lambdaUpdate(OrderLogPay.class)
				.set(OrderLogPay::getCustomerId, req.getCustomerId())
				.eq(OrderLogPay::getOutOrderId, req.getOutOrderId());
		orderLogPayService.update(wrapper);
		return R.ok();
	}
}
