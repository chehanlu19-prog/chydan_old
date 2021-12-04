package com.sunyard.woopay.exchange.manager;

import com.alibaba.fastjson.JSON;
import com.sunyard.woopay.common.core.dto.ApiReqDto;
import com.sunyard.woopay.common.core.dto.ApiRespDto;
import com.sunyard.woopay.common.core.dto.ResponseDto;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.ConvertUtils;
import com.sunyard.woopay.common.core.util.DateUtils;
import com.sunyard.woopay.common.core.util.R;
import com.sunyard.woopay.common.security.token.dto.TokenCreateResult;
import com.sunyard.woopay.common.security.token.dto.TokenInfo;
import com.sunyard.woopay.common.security.token.dto.TokenUserInfo;
import com.sunyard.woopay.common.security.token.service.TokenService;
import com.sunyard.woopay.credit.api.feign.IntoFeign;
import com.sunyard.woopay.credit.dto.req.CreditQuotaQueryReqDto;
import com.sunyard.woopay.credit.dto.resp.CreditQuotaQueryRespDto;
import com.sunyard.woopay.exchange.dto.PrecreatePayOrderDataDto;
import com.sunyard.woopay.exchange.dto.PrecreatePayOrderReqDto;
import com.sunyard.woopay.exchange.dto.PrecreatePayOrderRespDto;
import com.sunyard.woopay.exchange.redis.service.Impl.RedisServiceImpl;
import com.sunyard.woopay.service.order.dto.req.OrderInfoDto;
import com.sunyard.woopay.service.order.dto.req.PayOrderCreateReqDto;
import com.sunyard.woopay.service.order.dto.req.PayOrderQueryReqDto;
import com.sunyard.woopay.service.order.dto.resp.PayOrderQueryInfoRespDto;
import com.sunyard.woopay.service.order.feign.WoopayOrderFeign;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
/**
 * @Description:
 * @Auther: li.xiang
 * @create: 2021/12/3
 */
@Slf4j
@Service
@AllArgsConstructor
public class PrePayOrderManager {

	@Autowired
	private TokenService tokenService;

	@Autowired
	private RedisServiceImpl redisService;

	@Autowired(required = false)
	private IntoFeign intoFeign;

	@Autowired(required = false)
	private WoopayOrderFeign woopayOrderFeign;

	/**
	 * 支付订单预创建
	 * @param reqDto
	 * @param reqContentDto
	 * @return
	 */
	public ApiRespDto preOrderCreate(ApiReqDto reqDto ,PrecreatePayOrderReqDto reqContentDto) {
		//参数校验
		reqContentDto.validateParam();

		log.info("判断外部订单是否重复!");
		R result = getOrderInfo(reqContentDto);
		if(result.isSuccess()){
			return ApiRespDto.fail("","外部订单号已存在！请勿重复下单！");
		}
		log.info("查询商户进件和授信信息!");
		R crResult = getUserCreditInfo(reqContentDto.getOrderInfo().getMerchantId(),"M");
		if (crResult.isFail()){
			return ApiRespDto.fail(crResult.getCode()+"",crResult.getMsg());
		}
		CreditQuotaQueryRespDto userCreditDto = (CreditQuotaQueryRespDto)crResult.getData();
		log.info("查询商户进件和授信信息结果：{}", userCreditDto);


		PayOrderCreateReqDto payOrderCreateReqDto = createPayOrder(reqContentDto,userCreditDto);
		log.info("创建订单支付流水入参：{}",payOrderCreateReqDto);
		R createResult = woopayOrderFeign.payOrderCreate(payOrderCreateReqDto);
		if(createResult.isFail()){
			return ApiRespDto.fail(createResult.getCode()+"",createResult.getMsg());
		}
		log.info("创建订单支付流水出参：{}",createResult.getData());
		//查询订单信息
		PayOrderQueryReqDto payOrderQueryReqDto = new PayOrderQueryReqDto();
		payOrderQueryReqDto.setOutOrderId(payOrderCreateReqDto.getOutOrderId());
		R orderQueryResault = woopayOrderFeign.payOrderQueryInfo(payOrderQueryReqDto);
		if(orderQueryResault.isFail()){
			return ApiRespDto.fail(orderQueryResault.getCode()+"",orderQueryResault.getMsg());
		}
		PayOrderQueryInfoRespDto respDto  = ConvertUtils.convertData(orderQueryResault.getData(),PayOrderQueryInfoRespDto.class);
		log.info("订单查询结果：{}",respDto);
		//生成token
		TokenUserInfo tokenUserInfo =createTokenUserInfo(reqDto, reqContentDto, respDto);
		TokenCreateResult tokenResult = tokenService.sign(tokenUserInfo);
		if (!tokenResult.isResult()) {
			log.error("token生成异常！");
			return ApiRespDto.fail("40001015","token生成异常");
		}

		log.error("组装存放tokenInfo信息，以便存放到redis中！");
		TokenInfo tokenInfo = new TokenInfo();
		BeanUtils.copyProperties(tokenUserInfo,tokenInfo);
		tokenInfo.setToken(tokenResult.getToken());
		//将token存放到redis中
		String tokenKey = reqDto.getSourceId() + "|" + reqContentDto.getOutOrderId();
		redisService.set(tokenKey, tokenInfo, tokenInfo.getActiveTime());
		//创建data信息
		String data = createPrecreateOrderData(respDto,tokenResult.getToken(),userCreditDto);
		//TODO 收银台地址，woopay的APPID，取值方式未定，需后续修改
		String cashierUrl = "https://iaopyts12o.feishu.cn/docs/";
		String appId = "wecat-woopayId";
		String url = cashierUrl + "?data=" + data;
		//返回成功信息
		PrecreatePayOrderRespDto precreatePayOrderRespDto = new PrecreatePayOrderRespDto();
		precreatePayOrderRespDto.setResult("S");
		precreatePayOrderRespDto.setResultMsg("通过");
		precreatePayOrderRespDto.setAppId(appId);
		precreatePayOrderRespDto.setUrl(url);
		return ApiRespDto.success(ResponseDto.successResp(precreatePayOrderRespDto));
	}

	public R getOrderInfo(PrecreatePayOrderReqDto reqContentDto) {
		//验证主单请求订单号是否存在
		log.info("请求订单服务查询主订单信息：【外部订单号：{}】", reqContentDto.getOutOrderId());
		PayOrderQueryReqDto payOrderQueryReqDto = new PayOrderQueryReqDto();
		payOrderQueryReqDto.setOutOrderId(reqContentDto.getOutOrderId());
		return woopayOrderFeign.payOrderQuery(payOrderQueryReqDto);
	}

	/**
	 * 组装data信息以及BASE64转码
	 */
	private String createPrecreateOrderData(PayOrderQueryInfoRespDto orderLogPay,String token,CreditQuotaQueryRespDto userRespDto) {
		PrecreatePayOrderDataDto preDataDto = new PrecreatePayOrderDataDto();
		preDataDto.setOrderId(orderLogPay.getOrderId());//平台订单号
		preDataDto.setOutOrderId(orderLogPay.getOutOrderId());//外部订单号
		preDataDto.setMerchantId(orderLogPay.getMerchantId());//商户编号
		preDataDto.setMerchantName(orderLogPay.getMerchantName());//商户名称
		preDataDto.setDefaultQuota(userRespDto.getDefaultQuota());//授信额度
		preDataDto.setUsableQuota(userRespDto.getUsableQuota());//可用额度
		preDataDto.setCanStage(userRespDto.getCanStage());//是否可分期
		preDataDto.setMsg(userRespDto.getMsg());//描述
		preDataDto.setToken(token);//token
		//组装data
		String dataTxt = JSON.toJSONString(preDataDto);
		//BASE64转码
		return Base64.getEncoder().encodeToString(dataTxt.getBytes(StandardCharsets.UTF_8));
	}
	/**
	 * token的User信息生成
	 */
	private TokenUserInfo createTokenUserInfo(ApiReqDto reqDto, PrecreatePayOrderReqDto reqContentDto, PayOrderQueryInfoRespDto orderDto) {
		TokenUserInfo tokenUserInfo = new TokenUserInfo();
		tokenUserInfo.setBizSysId(reqDto.getSourceId());
		tokenUserInfo.setUserId(reqContentDto.getCustomerId());
		tokenUserInfo.setDeviceIp(reqContentDto.getDevcInfo().toString());
		tokenUserInfo.setCreateTime(DateUtils.format(new Date(), DateUtils.STYLE_YYYYMMDDHHMMSS_24));
		tokenUserInfo.setActiveTime(Integer.parseInt(orderDto.getPayOrderOvertime()));
		tokenUserInfo.setOrdLogId(reqContentDto.getOutOrderId());
		tokenUserInfo.setAppType(reqContentDto.getBizScenes());
		tokenUserInfo.setTerminalType(reqContentDto.getBizChannel());
		return tokenUserInfo;
	}

	/**
	 * 支付单流水reqdto
	 * @param reqContentDto
	 * @return
	 */
	private PayOrderCreateReqDto createPayOrder(PrecreatePayOrderReqDto reqContentDto,CreditQuotaQueryRespDto custCrDto) {
		PayOrderCreateReqDto payOrderCreateReqDto = new PayOrderCreateReqDto();
		BeanUtils.copyProperties(reqContentDto,payOrderCreateReqDto);
		payOrderCreateReqDto.setDevcInfo((Map) reqContentDto.getDevcInfo());//ip及其他设备信息
		payOrderCreateReqDto.setCustomerName("王远");//todo 后期需查询并给正确的值
		//订单信息
		OrderInfoDto orderInfoDto = new OrderInfoDto();
		BeanUtils.copyProperties(reqContentDto.getOrderInfo(),orderInfoDto);
		orderInfoDto.setOrderSumAmt(reqContentDto.getOrderInfo().getSumAmt());//订单总金额
		orderInfoDto.setMerchantName("李宁");//todo 后期需查询并给正确的值
		//场景信息
		Map<String,Object> map = new HashMap<>();
		map.put("storeId",reqContentDto.getScenesInfo().getStoreId());
		map.put("storeName",reqContentDto.getScenesInfo().getStoreName());
		payOrderCreateReqDto.setScenesInfo(map);

		BigDecimal sumAmt = reqContentDto.getOrderInfo().getSumAmt();
		//支付类型判断(判断全额还是分期，以及生成分期规则编号和订单应付金额)
		if(reqContentDto.getOrderInfo().getDisableStg() == "1"){
			//禁用分期商品，直接置为全额支付
			payOrderCreateReqDto.setBizType("00");//支付类型
			orderInfoDto.setOrderPayAmt(sumAmt);//订单应付金额
		}else {
			//TODO 去计费中心计算该分期规则下，订单的应付金额
			BigDecimal orderPayAmt = sumAmt.divide(new BigDecimal(0.25));

			//判断借款金额和可用额度的大小
			BigDecimal usableQuota = new BigDecimal(custCrDto.getUsableQuota());
			if(sumAmt.subtract(orderPayAmt).compareTo(usableQuota) <=0){
				//商户可用额度不足，置为全额支付
				payOrderCreateReqDto.setBizType("00");//支付类型
				orderInfoDto.setOrderPayAmt(sumAmt);//订单应付金额
			}else {
				//商户可用额度充足，置为分期支付
				payOrderCreateReqDto.setBizType("01");//支付类型
				//payOrderCreateReqDto.setRuleId("");//分期规则编号
				// TODO: 2021/11/30
				orderInfoDto.setOrderPayAmt(orderPayAmt);//订单应付金额
			}
		}
		payOrderCreateReqDto.setOrderInfo(orderInfoDto);
		payOrderCreateReqDto.setMerchantRemark(reqContentDto.getMerchantRemark());
		log.info("请求订单服务创建支付订单信息：{}", JSON.toJSON(payOrderCreateReqDto));
		return payOrderCreateReqDto;
	}



	/**
	 * 调信贷中心查询用户授信信息
	 * @param userId
	 */
	private R getUserCreditInfo(String userId, String userType) {
		CreditQuotaQueryReqDto creditQuotaQueryReqDto = new CreditQuotaQueryReqDto();
		creditQuotaQueryReqDto.setQueryType(userType);
		creditQuotaQueryReqDto.setUserId(userId);
		ResponseDto responseDto = intoFeign.userCreditQuotaQuery(creditQuotaQueryReqDto);
		log.info("调信贷中心查询用户授信结果：{}", responseDto);
		if(responseDto.isFail()){
			return R.failed(responseDto.getCode(),responseDto.getMsg());
		}
		CreditQuotaQueryRespDto respDto = ConvertUtils.convertData(responseDto.getBizContent(),CreditQuotaQueryRespDto.class);
		return R.ok(respDto);

	}



}

