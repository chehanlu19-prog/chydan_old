package com.sunyard.woopay.common.risk.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @description: 风控通用数据
 * @author: ali.lv
 * @create: 2021/12/6 2:18 下午
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CommonDateDto {

	@ApiModelProperty("证件类型")
	private String idType;//0-身份证

	@ApiModelProperty("证件号码")
	private String idNo;

	@ApiModelProperty("客户姓名")
	private String customerName;

	@ApiModelProperty("手机号码")
	private String mobile;

	@ApiModelProperty(value="省份")
	private String province;

	@ApiModelProperty(value="城市")
	private String city;

	@ApiModelProperty("人脸图片")
	private String faceInfo;
	/*@ApiModelProperty("银行卡号")
	private String cardNo;

	*//**
	 * 0-未知
	 * 1-男
	 * 2-女
	 *//*
	@ApiModelProperty("性别")
	private String sex;

	//YYYY-MM-DD
	@ApiModelProperty("出生日期")
	private String birthday;

	@ApiModelProperty("民族")
	private String ethnic;

	//YYYY-MM-DD
	@ApiModelProperty("身份证有效期起始日")
	private String idStartDate;

	//YYYY-MM-DD
	@ApiModelProperty("身份证有效期终止日")
	private String idEndDate;

	@ApiModelProperty("证件地址")
	private String idAddress;

	@ApiModelProperty("毕业学校")
	private String school;

	*//**
	 * 10-研究生
	 * 20-本科
	 * 30-专科
	 * 40-中专
	 * 50-技校
	 * 60-高中
	 * 70-初中
	 * 80-小学
	 * 90-文盲或半文盲
	 * 99-未知
	 *//*
	@ApiModelProperty("学历")
	private String certificate;

	*//**
	 * 0：其他
	 * 1：名誉博士
	 * 2：博士
	 * 3：硕士
	 * 4：学士
	 * 9：未知
	 *//*
	@ApiModelProperty("学位")
	private String educational;

	*//**
	 * A-农、林、牧、渔业
	 * B-采掘业
	 * C-制造业
	 * D-电力、燃气及水的生产和供应业
	 * E-建筑业
	 * F-交通运输、仓储和邮政业
	 * G-信息传输、计算机服务和软件业
	 * H-批发和零售业
	 * I-住宿和餐饮业
	 * J-金融业
	 * K-房地产业
	 * L-租赁和商务服务业
	 * M-科学研究、技术服务业和地质勘察业
	 * N-水利、环境和公共设施管理业
	 * O-居民服务和其他服务业
	 * P-教育
	 * Q-卫生、社会保障和社会福利业
	 * R-文化、体育和娱乐业
	 * S-公共管理和社会组织
	 * T-国际组织
	 * Z-未知
	 *//*
	@ApiModelProperty("行业")
	private String majorIn;

	@ApiModelProperty("居住地址")
	private String homeAddress;

	@ApiModelProperty("通讯地址")
	private String linkAddress;

	*//**
	 * 1：高级领导
	 * 2：中级领导
	 * 3：一般员工
	 * 4：其他
	 * 9：未知
	 *//*
	@ApiModelProperty("职务")
	private String post;

	@ApiModelProperty("公司名称")
	private String company;

	@ApiModelProperty("单位电话")
	private String unitTel;

	@ApiModelProperty("单位地址")
	private String unitAddr;

	@ApiModelProperty("单位地址区域编号")
	private String unitArea;

	@ApiModelProperty("工作时长（月）")
	private String workLength;

	@ApiModelProperty("居住时长（月）")
	private String liveLength;

	@ApiModelProperty("月收入（元）")
	private String monthIncome;

	@ApiModelProperty("家庭他行金融资产（元）")
	private String familyAssets;

	@ApiModelProperty("家庭不动产（元）")
	private String familyImmovables;

	*//**
	 * 101-普通自然人
	 * 104-个体经营户
	 * 105-小微企业主
	 * 106-农户
	 *//*
	@ApiModelProperty("客户类型")
	private String customerType;

	*//**
	 * 01：健康
	 * 02：一般
	 * 03：有病
	 * 04：有缺陷
	 * 05：残废
	 * 06：较差
	 * 07：差
	 * X：未知
	 * Z：其他
	 *//*
	@ApiModelProperty("健康状况")
	private String health;

	*//**
	 * 01：中国共产党党员
	 * 02：中国共产党预备党员
	 * 03：中国共产主义青年团团员
	 * 04：中国国民党革命委员会会员
	 * 05：中国民主同盟盟员
	 * 06：中国民主建国会会员
	 * 07：中国民主促进会会员
	 * 08：中国农工民主党党员
	 * 09：中国致公党党员
	 * 10：九三学社社员
	 * 11：台湾民主自治同盟盟员
	 * 12：无党派民主人士
	 * 13：群众
	 *//*
	@ApiModelProperty("政治面貌")
	private String political;

	*//**
	 * 0-国家机关、党群组织、企业、事业单位负责人
	 * 1-专业技术人员
	 * 3-办事人员和有关人员
	 * 4-商业、服务业人员
	 * 5-农、林、牧、渔、水利业生产人员
	 * 6-生产、运输设备操作人员及有关人员
	 * X-军人
	 * Y-不便分类的其他从业人员
	 * Z-未知
	 *//*
	@ApiModelProperty("职业")
	private String career;

	*//**
	 * 0：无
	 * 1：高级
	 * 2：中级
	 * 3：初级
	 * 9：未知
	 *//*
	@ApiModelProperty("职称")
	private String jobTitle;

	*//**
	 * 01-国有企业
	 * 02-股份制企业
	 * 03-外商独资、合资/合作
	 * 04-私营企业
	 * 99-其他
	 *//*
	@ApiModelProperty("单位类型")
	private String unitClass;

	*//**
	 * 01-常住地和工作地都为本地
	 * 02-常住地本地，工作地异地
	 * 03-常住地异地，工作地本地
	 * 04-常住地和工作地都为异地
	 *//*
	@ApiModelProperty("工作地性质")
	private String workplaceProp;

	*//**
	 * 10-未婚
	 * 20-已婚
	 * 30-丧偶
	 * 40-离婚
	 * 90-未知
	 *//*
	@ApiModelProperty("婚姻状况")
	private String bemarried;

	//有配偶必传
	@ApiModelProperty("配偶姓名")
	private String spouseName;

	//有配偶必传
	@ApiModelProperty("配偶证件号码")
	private String spouseIdNo;

	//有配偶必传
	@ApiModelProperty("配偶电话号码")
	private String spouseMobile;

	//YYYY-MM-DD
	@ApiModelProperty("配偶身份证有效期起始日")
	private String spouseIdStartDate;

	//YYYY-MM-DD
	@ApiModelProperty("配偶身份证有效期终止日")
	private String spouseIdEndDate;

	@ApiModelProperty("配偶月收入（元）")
	private String spouseMonthIncome;

	@ApiModelProperty("配偶本单位工作时长（月）")
	private String spouseWorkLength;

	@ApiModelProperty("联系人1姓名")
	private String link1Name;

	@ApiModelProperty("联系人1证件号码")
	private String link1IdNo;

	@ApiModelProperty("联系人1电话号码")
	private String link1Mobile;

	//YYYY-MM-DD
	@ApiModelProperty("联系人1身份证有效期起始日")
	private String link1IdStartDate;

	//YYYY-MM-DD
	@ApiModelProperty("联系人1身份证有效期终止日")
	private String link1IdEndDate;

	*//**
	 * 1-配偶
	 * 2-父母
	 * 3-子女
	 * 4-其他血缘关系
	 * 5-其他姻亲关系
	 * 6-同事
	 * 7-合伙人
	 * 8-其他关系
	 * 9-兄弟姐妹
	 * 10-同学
	 * 11-朋友
	 *//*
	@ApiModelProperty("联系人1关系")
	private String link1Relation;

	@ApiModelProperty("联系人2姓名")
	private String link2Name;

	@ApiModelProperty("联系人2证件号码")
	private String link2IdNo;

	@ApiModelProperty("联系人2电话号码")
	private String link2Mobile;

	//YYYY-MM-DD
	@ApiModelProperty("联系人2身份证有效期起始日")
	private String link2IdStartDate;

	//YYYY-MM-DD
	@ApiModelProperty("联系人2身份证有效期终止日")
	private String link2IdEndDate;

	*//**
	 * 1-配偶
	 * 2-父母
	 * 3-子女
	 * 4-其他血缘关系
	 * 5-其他姻亲关系
	 * 6-同事
	 * 7-合伙人
	 * 8-其他关系
	 * 9-兄弟姐妹
	 * 10-同学
	 * 11-朋友
	 *//*
	@ApiModelProperty("联系人2关系")
	private String link2Relation;*/
}
