package com.sunyard.woopay.common.risk.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @description:风控配偶准入数据
 * @author: ali.lv
 * @create: 2021/12/6 3:01 下午
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SpouseAccessDataDto {

	@ApiModelProperty("申请人身份证号过去14天申请本产品次数")
	private String zrFourteendaysApp;

	@ApiModelProperty("申请人身份证号过去30天申请本产品次数")
	private String zrThirtydaysApp;

	@ApiModelProperty("申请人手机号码是否有同产品在途申请订单")
	private String zrMobphonenumberapp;

	@ApiModelProperty("申请人身份证号码有同产品在途申请订单")
	private String zrIdnumberapp;

	@ApiModelProperty("申请人手机号码是否有同产品在途还款订单")
	private String zrMobphonenumberrep;

	@ApiModelProperty("申请人身份证号码是否有同产品在途还款订单")
	private String zrIdnumberrep;

	@ApiModelProperty("申请人近14天内用户身份证号申请本产品被拒绝次数")
	private String zrIdfourteendaysref;

	@ApiModelProperty("申请人近30天内用户身份证号申请本产品被拒绝次数")
	private String zrIdthirtydaysref;

	@ApiModelProperty("申请人近90天内用户身份证号申请本产品被拒绝次数")
	private String zrIdninetydaysref;

	@ApiModelProperty("申请人近14天内用户手机号申请本产品被拒绝次数")
	private String zrMobpfourteendaysref;

	@ApiModelProperty("申请人近30天内用户手机号申请本产品被拒绝次数")
	private String zrMobpthirtydaysref;

	@ApiModelProperty("申请人近90天内用户手机号申请本产品被拒绝次数")
	private String zrMobpninetydaysref;
}
