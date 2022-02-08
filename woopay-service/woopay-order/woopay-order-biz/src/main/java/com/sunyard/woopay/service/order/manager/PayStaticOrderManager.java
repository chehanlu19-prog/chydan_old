package com.sunyard.woopay.service.order.manager;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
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
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * @Description:静态码订单支付相关服务
 * @Auther: hwx
 * @create: 2022-01-17
 */
@Slf4j
@Service
@AllArgsConstructor
public class PayStaticOrderManager {

    private final OrderLogPayService orderLogPayService;
    private final OrderLogAdjustService orderLogAdjustService;
    private final OrderLogGalleryService orderLogGalleryService;

    @Autowired
    @Qualifier("snowflakeSequence")
    private Sequence sequence;

    /**
     * 静态码支付订单创建
     * 1.创建订单
     * 2.返回创建结果
     *
     * @param reqDto
     * @return
     */
    public R payStaticOrderCreate(PayStaticOrderCreateReqDto reqDto) {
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
            //String overTime = StringUtils.isEmpty(reqDto.getOverTime()) ? "30" : reqDto.getOverTime();
			String overTimeNum = StringUtils.isEmpty(reqDto.getOverTime()) ? "30" : reqDto.getOverTime();
			String overTime = LocalDateTime.now().plus(Long.parseLong(overTimeNum), ChronoUnit.MINUTES).format(DateTimeFormatter.ofPattern ("yyyyMMddHHmmss"));
			orderLogPay.setReserve3(overTimeNum);//订单超时时间
			orderLogPay.setPayOrderOvertime(overTime);//订单超时时间-具体日期
            orderLogPay.setRequestTime(LocalDateTime.now());//请求时间
            orderLogPay.setDevcInfo(reqDto.getDevcInfo());
            StaticOrderInfoDto orderInfo = reqDto.getOrderInfo();
            BeanUtils.copyProperties(orderInfo, orderLogPay);
			if(reqDto.getScenesInfo()!=null){
            BeanUtils.copyProperties(reqDto.getScenesInfo(), orderLogPay);
			}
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

    public R payOrderUpdate(PayOrderUpdateReqDto req) {
        req.validateParam();
        OrderLogPay orderLogPay = new OrderLogPay();
        BeanUtils.copyProperties(req, orderLogPay);
        orderLogPay.setUpdatedTime(LocalDateTime.now());
        return R.ok(orderLogPayService.updateById(orderLogPay));
    }


    /**
     * 查询订单信息
     *
     * @param reqDto
     * @return
     */
    public R payStaticOrderQueryInfo(PayStaticOrderQueryReqDto reqDto) {
        try {
            if (StringUtils.isEmpty(reqDto.getOrderId()) && StringUtils.isEmpty(reqDto.getOutOrderId())) {
                return R.failed("订单号和外部订单号不能同时为空！");
            }
			if (StringUtils.isEmpty(reqDto.getSourceId())) {
				return R.failed("发起方源编号不能为空！");
			}
            OrderLogPay orderLogPay = orderLogPayService.queryByOrderIdSourceId(reqDto.getOrderId(), reqDto.getOutOrderId(),reqDto.getSourceId());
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
            List<OrderLogPay> list = orderLogPayService.list(queryWrapper);
            List<PayOrderQueryInfoRespDto> respDtos = new ArrayList<>();
            for (OrderLogPay orderLogPay : list) {
                respDtos.add(orderRespDto(orderLogPay));
            }
            return R.ok(respDtos);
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
    public R adjustCreate(AdjustCreateReqDto reqDto) {
        try {
            //参数校验
            reqDto.validateParam();
            for (AdjustDto adjustDto : reqDto.getAdjustList()) {
                adjustDto.validateParam();
            }
            //查询支付订单信息，获取支付总金额
            OrderLogPay orderLogPay = orderLogPayService.getById(reqDto.getOrderId());
            BigDecimal payAmt = orderLogPay.getOrderPayAmt();
            /**
             * 遍历订单调整列表，登记订单调整表，并计算实付金额
             */
            for (AdjustDto adjustDto : reqDto.getAdjustList()) {

                //根据订单号、调整源编号判断是否重复插入
                OrderLogAdjust adjust = orderLogAdjustService.getByOrderId(reqDto.getOrderId(), adjustDto.getAdjustSource(), adjustDto.getAdjustMktId());
                if (adjust != null) {
                    return R.failed("重复的调整源编号！");
                }
                // 生成主键
                String id = sequence.nextNo();
                //登记订单调整表
                OrderLogAdjust orderLogAdjust = new OrderLogAdjust();
                BeanUtils.copyProperties(adjustDto, orderLogAdjust);
                orderLogAdjust.setAdjustId(id);
                orderLogAdjust.setOrderId(reqDto.getOrderId());
                orderLogAdjustService.saveInfo(orderLogAdjust);
                //应付金额 = 总金额 - 调整金额
                if (adjustDto.getAdjustDrctn().equals("0")) {
                    payAmt = payAmt.subtract(adjustDto.getAdjustAmt());
                    //应付金额 = 总金额 + 调整金额
                } else if (adjustDto.getAdjustDrctn().equals("1")) {
                    payAmt = payAmt.add(adjustDto.getAdjustAmt());
                }
            }
            //计算订单实付金额
            orderLogPay.setPayAmt(payAmt);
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
            List<OrderLogPay> orderList = orderLogPayService.pageQuery(reqDto.getCustomerId(), reqDto.getMerchantId(), orderStatus, reqDto.getPageNo(), reqDto.getPageSize());
            if (orderList.isEmpty()) {
                return R.failed("未查询到订单信息！");
            }
            List list = new ArrayList();
            for (OrderLogPay orderLogPay : orderList) {
                list.add(orderLogPay.getOrderId());
            }
            //查询还款计划列表
            List<RepayPlan> repayList = orderLogPayService.queryRepayInfo(list);
            //组返回参数
            List<OrderRepayInfoDto> orderRepayList = new ArrayList<>();
            //遍历订单信息
            for (OrderLogPay orderLogPay : orderList) {
                OrderRepayInfoDto oderRepayDto = new OrderRepayInfoDto();
                BeanUtils.copyProperties(orderLogPay, oderRepayDto);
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
	 * 静态码支付查询订单信息
	 *
	 * @param reqDto
	 * @return
	 */
	public R payStaticOrderQuery(PayStaticOrderQueryReqDto reqDto) {
		try {
			if (StringUtils.isEmpty(reqDto.getOrderId()) && StringUtils.isEmpty(reqDto.getOutOrderId())) {
				return R.failed("订单号和外部订单号不能同时为空！");
			}
			if (StringUtils.isEmpty(reqDto.getSourceId())) {
				return R.failed("发起方源编号不能为空！");
			}
			PayOrderQueryRespDto respDto = new PayOrderQueryRespDto();
			OrderLogPay orderLogPay = orderLogPayService.queryByOrderIdSourceId(reqDto.getOrderId(), reqDto.getOutOrderId(),reqDto.getSourceId());
			if (orderLogPay == null) {
				return R.failed("未查询到订单信息！");
			}
			BeanUtils.copyProperties(orderLogPay, respDto);
			respDto.setMerchantRemark(JSONUtil.toJsonStr(orderLogPay.getMerchantRemark()));
			respDto.setGoodInfoList(JSONUtil.toJsonStr(orderLogPay.getGoodInfoList()));
			respDto.setDevcInfo(JSONUtil.toJsonStr(orderLogPay.getDevcInfo()));
			respDto.setCreatedTime(orderLogPay.getCreatedTime().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")));
			log.info("查询订单信息出参respDto:{}", respDto);
			return R.ok(respDto);
		} catch (Exception e) {
			log.error("查询订单信息，发送请求失败！！！", e);
			return R.failed(RespCode.FAIL.value(), e.getMessage());
		}
	}
}
