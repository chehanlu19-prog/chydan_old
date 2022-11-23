package com.sunyard.woopay.common.risk.dto;

import com.sunyard.woopay.common.core.dto.ApiReqContentDto;
import com.sunyard.woopay.common.core.util.StringUtils;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @description:风控反欺诈数据
 * @author: ali.lv
 * @create: 2021/12/6 2:48 下午
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AntifraudDataDto implements ApiReqContentDto {

	@ApiModelProperty("IMEI设备识别码")
	private String imei;

	@ApiModelProperty("用户IP地址")
	private String ip;

	@ApiModelProperty("GPS经度")
	private String gpsLongitude;

	@ApiModelProperty("GPS纬度")
	private String gpsLatitude;

	/**
	 * 0-未知
	 * 1-iOS
	 * 2-Android
	 */
	@ApiModelProperty("设备操作系统")
	private String deviceType;

	@ApiModelProperty("设备型号")
	private String deviceName;

	/**
	 * 0-wifi
	 * 1-3g
	 * 2-4g
	 * 3-5g
	 * 9-其他
	 */
	@ApiModelProperty("网络类型")
	private String networkType;

	@ApiModelProperty("MAC值")
	private String wifiMac;

	@ApiModelProperty("SSID号")
	private String wifiSsid;

	@ApiModelProperty("WIFI名称")
	private String wifiName;

	@ApiModelProperty("登录时间 YYYY-MM-DD hh24:mm:ss")
	private String loginTime;

	@ApiModelProperty("当日密码错误次数")
	private String passwordErrorNum;

	@ApiModelProperty("当日验证码错误次数")
	private String msgErrorNum;

	@ApiModelProperty("当日验证码超时次数")
	private String msgTimeoutNum;

	@ApiModelProperty("当月因密码输入错误当日无法申请次数")
	private String passwordMonthErrorNum;

	@ApiModelProperty("当月因验证码输入错误当日无法申请次数")
	private String msgMonthErrorNum;

	@ApiModelProperty("当月因验证码超时当日无法申请次数")
	private String msgMonthTimeoutNum;

	@Override
	public void validateParam() {
		if(StringUtils.isEmpty(imei)){
			this.imei = null;
		}
		if(StringUtils.isEmpty(ip)){
			this.ip = null;
		}
		if(StringUtils.isEmpty(gpsLongitude)){
			this.gpsLongitude = null;
		}
		if(StringUtils.isEmpty(gpsLatitude)){
			this.gpsLatitude = null;
		}
		if(StringUtils.isEmpty(deviceType)){
			this.deviceType = null;
		}
		if(StringUtils.isEmpty(deviceName)){
			this.deviceName = null;
		}
		if(StringUtils.isEmpty(networkType)){
			this.networkType = null;
		}
		if(StringUtils.isEmpty(wifiMac)){
			this.wifiMac = null;
		}
		if(StringUtils.isEmpty(wifiSsid)){
			this.wifiSsid = null;
		}
		if(StringUtils.isEmpty(wifiName)){
			this.wifiName = null;
		}
		if(StringUtils.isEmpty(loginTime)){
			this.loginTime = null;
		}
		if(StringUtils.isEmpty(passwordErrorNum)){
			this.passwordErrorNum = null;
		}
		if(StringUtils.isEmpty(msgErrorNum)){
			this.msgErrorNum = null;
		}
		if(StringUtils.isEmpty(msgTimeoutNum)){
			this.msgTimeoutNum = null;
		}
		if(StringUtils.isEmpty(passwordMonthErrorNum)){
			this.passwordMonthErrorNum = null;
		}
		if(StringUtils.isEmpty(msgMonthErrorNum)){
			this.msgMonthErrorNum = null;
		}
		if(StringUtils.isEmpty(msgMonthTimeoutNum)){
			this.msgMonthTimeoutNum = null;
		}
	}

	/**
	 * 0：否
	 * 1：是
	 *//*
	@ApiModelProperty("是否人脸识别")
	private String isFaceRecognition;

	@ApiModelProperty("活体检测分数")
	private String liveDetectionScore;

	@ApiModelProperty("人脸比对分数")
	private String faceComparisonScore;

	@ApiModelProperty("活体检测失败次数")
	private String liveDetectionFailFimes;

	@ApiModelProperty("人脸比对失败次数")
	private String faceComparisonFailTimes;

	*//**
	 * 0：否
	 * 1：是
	 *//*
	@ApiModelProperty("活体检测是否视频攻击")
	private String isVideoAttack;

	*//**
	 * 0：否
	 * 1：是
	 *//*
	@ApiModelProperty("近24小时内是否修改登录密码")
	private String isChangeLoginPassword;

	*//**
	 * 0：否
	 * 1：是
	 *//*
	@ApiModelProperty("近24小时内是否修改交易密码")
	private String isChangeTransactionPassword;

	*//**
	 * 0：否
	 * 1：是
	 *//*
	@ApiModelProperty("近24小时内是否修改绑定手机号")
	private String isChangeMobileNumber;

	*//**
	 * 0：否
	 * 1：是
	 *//*
	@ApiModelProperty("近24小时是否换绑银行卡")
	private String isChangeBankCard;

	*//**
	 * 0：否
	 * 1：是
	 *//*
	@ApiModelProperty("近24小时是否换新设备登录")
	private String isChangeDeviceLogin;

	*//**
	 * 0：否
	 * 1：是
	 *//*
	@ApiModelProperty("近24小时是否跨省份登录")
	private String isCrossProvinceLogin;
*/

}
