package com.sunyard.woopay.service.core.manager;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.kuye.chydan.common.core.constant.R;
import com.kuye.chydan.service.channel.dto.notify.AuthTypeItem;
import com.kuye.chydan.service.channel.dto.notify.TradeAuthNotifyDto;
import com.kuye.chydan.service.channel.dto.request.UserTradePermQueryDto;
import com.kuye.chydan.service.channel.dto.response.UserTradePermQueryResDto;
import com.kuye.chydan.service.channel.feign.ChydanCpcnServiceFeign;
import com.kuye.chydan.service.order.dto.req.account.AcctInfoMainDto;
import com.sunyard.woopay.common.core.constant.enums.AcctApplyStatusEnum;
import com.sunyard.woopay.common.core.constant.enums.AcctOpenProcessEnum;
import com.sunyard.woopay.common.core.constant.enums.DeletedFlagEnum;
import com.sunyard.woopay.common.core.util.BeanUtils;
import com.sunyard.woopay.common.core.util.CollectionUtils;
import com.sunyard.woopay.common.core.util.Rresult;
import com.sunyard.woopay.common.core.util.StringUtils;
import com.sunyard.woopay.common.core.util.enums.ResultCode;
import com.sunyard.woopay.data.entity.AcctLogApply;
import com.sunyard.woopay.service.core.dto.req.TradeAuthDto;
import com.sunyard.woopay.service.core.service.AcctInfoMainService;
import com.sunyard.woopay.service.core.service.AcctLogApplyService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @version 1.0
 * @Description 权限开通类型
 * @Author: lvzhen
 * @Date: 2022/8/15 15:53
 */

@Slf4j
@Service
public class TradeAuthManager {

	@Autowired
	private AcctLogApplyService acctLogApplyService;

	@Autowired
	private AcctInfoMainService acctInfoMainService;

	@Autowired(required = false)
	private ChydanCpcnServiceFeign cpcnServiceFeign;

	/**
	 * 查询机构开通权限
	 *
	 * @param dto
	 * @return
	 */
	public Rresult<AuthTypeItem> getAuthType(TradeAuthDto dto) {
		log.info("开始查询机构【{}】开通权限。", dto.getOrganId());
		com.kuye.chydan.common.core.constant.R<AcctInfoMainDto> r = acctInfoMainService.findOne(dto.getOrganId(), dto.getType(), null, null);
		if (r.isFail()) {
			log.info("机构【{}】,类型：{} 查询账户信息表失败，", dto.getOrganId(), dto.getType());
			return Rresult.failed(ResultCode.FAIL.getCode(), "机构查询账户信息失败");
		}
		AcctInfoMainDto acctInfoMain = r.getData();
		if (acctInfoMain.getAuthTypeItem() == null) {
			return getCpcnAuthType(acctInfoMain);
		}

		List<AuthTypeItem> authInfoList = JSONUtil.toList(String.valueOf(acctInfoMain.getAuthTypeItem()), AuthTypeItem.class);
		AuthTypeItem authTypeItem = authInfoList.stream().filter(i -> "20".equals(i.getAuthType())).findFirst().orElse(null);
		if (authTypeItem != null && "1".equals(authTypeItem.getAuthFlag())) {
			return Rresult.ok(authTypeItem);
		} else {
			return getCpcnAuthType(acctInfoMain);
		}
	}

	public Rresult getCpcnAuthType(AcctInfoMainDto acctInfoMain) {
		log.info("用户id:[{}] 向中金查询开通权限接口");
		UserTradePermQueryDto dto = new UserTradePermQueryDto();
		dto.setUserID(acctInfoMain.getGalleryUserId());
		R<UserTradePermQueryResDto> result = cpcnServiceFeign.userTradePermQuery(dto);
		log.info("中金返回结果：{}", JSONUtil.toJsonStr(result));
		if (result.isSuccess()) {
			UserTradePermQueryResDto data = result.getData();
			if (data != null) {
				ArrayList<AuthTypeItem> authTypeItemList = data.getAuthTypeItemList();
				if (authTypeItemList != null) {
					List<AuthTypeItem> collect = authTypeItemList.stream().filter(i -> "1".equals(i.getAuthFlag())).collect(Collectors.toList());
					if (CollectionUtils.isNotEmpty(collect)) {
						// 如果有开通的类型，则更新数据
						TradeAuthNotifyDto notifyDto = new TradeAuthNotifyDto();
						notifyDto.setUserID(acctInfoMain.getGalleryUserId());
						ArrayList<AuthTypeItem> list = new ArrayList<>();
						for (AuthTypeItem item : data.getAuthTypeItemList()) {
							AuthTypeItem authTypeItem = BeanUtils.copyProperties(item, AuthTypeItem.class);
							list.add(authTypeItem);
						}
						notifyDto.setAuthInfoList(list);
						dealAuth(notifyDto, acctInfoMain);
					}
					// 获取20的类型
					AuthTypeItem authTypeItem = authTypeItemList.stream().filter(i -> "20".equals(i.getAuthType())).findFirst().orElse(null);
					return Rresult.ok(authTypeItem);
				}
			}
		}
		return Rresult.failed(ResultCode.FAIL.getCode(), result.getMsg());
	}

	public void dealAuth(TradeAuthNotifyDto notifyDto, AcctInfoMainDto acctInfoMain) {
		log.info("用户号：【{}】接收到开通权限信息，开始更新影像件结果和账户信息。");
		// 查询影像申请流水，并校验状态是否已更新
		QueryWrapper queryWrapper = new QueryWrapper();
		queryWrapper.eq("blng_src_id", acctInfoMain.getUserId());
		queryWrapper.eq("blng_src_tp", acctInfoMain.getUserType());
		queryWrapper.eq("gallery_id", acctInfoMain.getGalleryId());
		queryWrapper.in("apply_type", AcctOpenProcessEnum.IMAGE_COLLECT.getCode(),
				AcctOpenProcessEnum.RETRY_IMAGE_COLLECT.getCode());
		queryWrapper.eq("deleted_flag", DeletedFlagEnum.DEFAULT.getCode());
		List<AcctLogApply> acctLogApplyList = acctLogApplyService.list(queryWrapper);
		if (CollectionUtils.isNotEmpty(acctLogApplyList)) {
			for (AcctLogApply acctLogApply : acctLogApplyList) {
				if (acctLogApply == null
						|| StringUtils.equals(acctLogApply.getApplyStatus(), AcctApplyStatusEnum.SUCCESS.getCode())
						|| StringUtils.equals(acctLogApply.getApplyStatus(), AcctApplyStatusEnum.FAILED.getCode())) {
					continue;
				}
				// 如果收到交易权限开通情况通知，则更新影印件采集为成功。
				acctLogApply.setApplyStatus(AcctApplyStatusEnum.SUCCESS.getCode());
				acctLogApply.setUpdatedTime(LocalDateTime.now());
				acctLogApplyService.updateById(acctLogApply);
			}
		}
		if (CollectionUtils.isNotEmpty(notifyDto.getAuthInfoList())) {
			// 更新账户表状态
			log.info("更新用户【{}】的开通权限明细。", acctInfoMain.getGalleryUserId());
			acctInfoMain.setAuthTypeItem(notifyDto.getAuthInfoList());

			acctInfoMainService.updateAcct(acctInfoMain);
		}

	}
}
