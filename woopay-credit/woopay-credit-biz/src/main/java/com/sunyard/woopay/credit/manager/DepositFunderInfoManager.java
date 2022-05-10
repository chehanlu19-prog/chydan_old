package com.sunyard.woopay.credit.manager;

import com.alibaba.excel.EasyExcel;
import com.alibaba.fastjson.JSON;
import com.sunyard.woopay.credit.dto.req.AccessTokenReqDto;
import com.sunyard.woopay.credit.dto.req.DepositPageReqDto;
import com.sunyard.woopay.credit.dto.req.UrlLinkReqDto;
import com.sunyard.woopay.credit.dto.resp.DepositDownLoadRespDto;
import com.sunyard.woopay.credit.dto.resp.DepostTotalRespDto;
import com.sunyard.woopay.credit.entity.CrDepositFunderInfo;
import com.sunyard.woopay.credit.mapper.CrDepositFunderFlowMapper;
import com.sunyard.woopay.credit.service.CrDepositFunderInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author taoye
 * @version 1.0
 * @desc 保证金资方
 * @date 2022/5/9 14:41
 */
@Service
@Slf4j
public class DepositFunderInfoManager {

	@Autowired
	private CrDepositFunderInfoService crDepositFunderInfoService;

	@Autowired
	private CrDepositFunderFlowMapper depositFunderFlowMapper;
	//读取配置文件
	@Autowired
	private Environment env;

	@Autowired
	private WechatManager wechatManager;

	public DepostTotalRespDto queryTotalDeposit() {
		DepostTotalRespDto depostTotalRespDto = new DepostTotalRespDto();

		List<CrDepositFunderInfo> infos = crDepositFunderInfoService.queryAll();
		BigDecimal totalAmount = new BigDecimal(0);
		BigDecimal usableAmount = new BigDecimal(0);
		BigDecimal frozenAmount = new BigDecimal(0);
		LocalDateTime updateTime = LocalDateTime.now();
		for (CrDepositFunderInfo info : infos) {
			totalAmount = totalAmount.add(info.getTotalAmt());
			usableAmount = usableAmount.add(info.getUsableAmt());
			frozenAmount = frozenAmount.add(info.getFrozenAmt());
		}
		for (int i = 0; i < infos.size(); i++) {
			CrDepositFunderInfo crDepositFunderInfo = infos.get(i);
			totalAmount = totalAmount.add(crDepositFunderInfo.getTotalAmt());
			usableAmount = usableAmount.add(crDepositFunderInfo.getUsableAmt());
			frozenAmount = frozenAmount.add(crDepositFunderInfo.getFrozenAmt());
			//获取最新的更新时间
			if (i == 0) {
				//默认给第一个
				updateTime = crDepositFunderInfo.getUpdatedTime();
			} else if (updateTime.isBefore(crDepositFunderInfo.getUpdatedTime())) {
				//后面的就要判断大小
				updateTime = crDepositFunderInfo.getUpdatedTime();
			}
		}
		depostTotalRespDto.setTotalAmt(totalAmount);
		depostTotalRespDto.setUsableAmt(usableAmount);
		depostTotalRespDto.setFrozenAmt(frozenAmount);
		depostTotalRespDto.setUpdatedTime(updateTime);
		log.info("保证金看板汇总查询结果,{}", depostTotalRespDto);
		return depostTotalRespDto;
	}


	public void depositDownload(DepositPageReqDto dto, HttpServletResponse response) {
		// 这里注意 有同学反应使用swagger 会导致各种问题，请直接用浏览器或者用postman
		try {
			response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
			response.setCharacterEncoding("utf-8");
			// 这里URLEncoder.encode可以防止中文乱码 当然和easyexcel没有关系

			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
			LocalDateTime now = LocalDateTime.now();
			String nowStr = formatter.format(now);
			String tempfileName = "保证金流水" + nowStr;
			String fileName = URLEncoder.encode(tempfileName, "UTF-8").replaceAll("\\+", "%20");
			response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");

			/*if (StringUtils.isNotEmpty(dto.getFunderName())) {
				String funderName = dto.getFunderName();
				dto.setFunderName('%' + funderName + '%');
			}*/
			List<DepositDownLoadRespDto> depositDownLoadRespDtos = depositFunderFlowMapper.queryList(dto);

			log.info("保证金流水下载查询结果,{}", depositDownLoadRespDtos);

			EasyExcel.write(response.getOutputStream(), DepositDownLoadRespDto.class).autoCloseStream(Boolean.FALSE).sheet("保证金流水")
					.doWrite(depositDownLoadRespDtos);
		} catch (Exception e) {
			// 重置response
			response.reset();
			response.setContentType("application/json");
			response.setCharacterEncoding("utf-8");
			Map<String, String> map = new HashMap<>();
			map.put("code", "failure");
			map.put("msg", "下载文件失败" + e.getMessage());
			map.put("data", "");
			try {
				response.getWriter().println(JSON.toJSONString(map));
			} catch (IOException ioException) {
				log.error("发生异常,{}", ioException.getMessage());
			}
		}

	}

	/**
	 * 请求微信小程序，获取跳转链接,用于用户首次购买成功发送短信通知
	 * 这个代码不知道放哪，所以就放着这里
	 */

	public String getUrlLink() {
		//定义返回结果
		String urlLink = null;
		AccessTokenReqDto tokenReqDto = new AccessTokenReqDto();
		String grant_type = "client_credential";
		String appid = env.getProperty("sendMsg.appId");
		String secret = env.getProperty("sendMsg.appSecret");
		String accessTokenUrl = env.getProperty("sendMsg.accessTokenUrl");
		tokenReqDto.setAccessTokenUrl(accessTokenUrl);
		tokenReqDto.setAppid(appid);
		tokenReqDto.setSecret(secret);
		tokenReqDto.setGrant_type(grant_type);


		log.info("获取accessToken,请求参数:{}", tokenReqDto);
		String accessToken = wechatManager.getAccessToken(tokenReqDto);
		log.info("获取accessToken,返回结果:{}", accessToken);
		if (accessToken != null) {
			UrlLinkReqDto urlLinkReqDto = new UrlLinkReqDto();
			urlLinkReqDto.setAccess_token(accessToken);
			urlLinkReqDto.setPath("/pages/home/index");
			urlLinkReqDto.setEnv_version(env.getProperty("sendMsg.envVersion"));
			urlLinkReqDto.setExpire_type(1);
			urlLinkReqDto.setExpire_time(30);
			//获取链接地址
			log.info("获取urlLink,请求参数:{}", urlLinkReqDto);
			urlLink = wechatManager.getUrlLink(urlLinkReqDto);
			log.info("获取urlLink,返回类型:{}", urlLinkReqDto);
		}
		return urlLink;

	}

}
