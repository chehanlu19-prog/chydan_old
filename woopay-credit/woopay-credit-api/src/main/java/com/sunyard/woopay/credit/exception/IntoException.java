package com.sunyard.woopay.credit.exception;

import com.sunyard.woopay.common.core.exception.BizException;
import com.sunyard.woopay.common.core.util.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @Description 进件服务异常
 * @Author : hongfu
 * @Date : 2021/3/22 9:30
 * @Version : 1.0
 */
public class IntoException extends BizException {

	private static final long serialVersionUID = 1L;
	private static final Logger log = LoggerFactory.getLogger(IntoException.class);

	public static void isEmpty(String name,String value){
		if(StringUtils.isEmpty(value)){
			throw  new IntoException("A10010019", "参数"+name+"不能为空");
		}
	}

	public static void isEmpty(String explain,String name,String value){
		if(StringUtils.isEmpty(value)){
			throw  new IntoException("A10010019", "参数"+explain+"-"+name+"不能为空");
		}
	}

	public static void noLegal(String name,String value){
		throw  new IntoException("A10010020", "参数"+name+"数据格式不正确");
	}

	public static void noLegal(String explain,String name,String value){
		throw  new IntoException("A10010020", "参数"+explain+"-"+name+"数据格式不正确");

	}

	public static final IntoException BIZ_SYS_ID_NO_DATA = new IntoException("A10010001", "业务系统编号不能为空");
	public static final IntoException BIZ_USER_ID_NO_DATA = new IntoException("A10010002", "用户号不能为空");
	public static final IntoException REF_USR_NAME_NO_DATA = new IntoException("A10010003", "用户名不能为空");
	public static final IntoException USR_TYPE_NO_DATA = new IntoException("A10010004", "用户类型不能为空");
	public static final IntoException FILE_NAME_NO_DATA = new IntoException("A10010005", "文件名不能为空");
	public static final IntoException CREATED_USER_ID_NO_DATA = new IntoException("A10010006", "创建者编号不能为空");
	public static final IntoException FILE_STRING_NO_DATA = new IntoException("A10010007", "上传文件不能为空");

	public static final IntoException REQ_APPLY_ID_NO_DATA = new IntoException("A10010008", "请求进件编号不能为空");
	public static final IntoException COPY_NO_DATA = new IntoException("A10010009", "证件人像面照片不能为空");
	public static final IntoException NATIONAL_NO_DATA = new IntoException("A10010010", "证件国徽面照片不能为空");
	public static final IntoException NAME_NO_DATA = new IntoException("A10010011", "证件姓名不能为空");
	public static final IntoException NUMBER_NO_DATA = new IntoException("A10010012", "证件号码不能为空");
	public static final IntoException VALID_TIME_NO_DATA = new IntoException("A10010013", "证件有效期不能为空");
	public static final IntoException SETTLE_ACCT_TYPE_NO_DATA = new IntoException("A10010014", "绑定账户信息中的账户类型不能为空");
	public static final IntoException SETTLE_ACCT_BANK_CODE_NO_DATA = new IntoException("A10010015", "绑定账户信息中的开户银行编码不能为空");
	public static final IntoException SETTLE_ACCT_NAME_NO_DATA = new IntoException("A10010016", "绑定账户信息中的开户行名称不能为空");
	public static final IntoException SETTLE_ACCT_BANK_ADDRESS_CODE_NO_DATA = new IntoException("A10010017", "绑定账户信息中的开户银行省市编码不能为空");
	public static final IntoException SETTLE_ACCT_BANK_BRANCH_CODE_NO_DATA = new IntoException("A10010018", "绑定账户信息中的开户联行号不能为空");
	public static final IntoException SETTLE_ACCT_BANK_ACCT_NO_NO_DATA= new IntoException("A10010019", "绑定账户信息中的银行账号不能为空");
	public static final IntoException MOBILE_NUMBER_NO_DATA = new IntoException("A10010020", "手机号不能为空");
	public static final IntoException SMS_CODE_NO_DATA = new IntoException("A10010021", "短信验证码不能为空");
	public static final IntoException PASSWORD_NO_DATA = new IntoException("A10010022", "授权密码不能为空");
	public static final IntoException NEW_PASSWORD_NO_DATA = new IntoException("A10010023", "新密码不能为空");
	public static final IntoException ORIGINAL_PASSWORD_NO_DATA = new IntoException("A10010024", "原始密码不能为空");
	public static final IntoException DEFAULT_FLAG_NO_DATA = new IntoException("A10010025", "默认标志不能为空");
	public static final IntoException ACCOUNT_ROUTE_ID_NO_DATA = new IntoException("A10010026", "账户路由编号不能为空");

	public static final IntoException APPLY_ID_NO_DATA = new IntoException("A10010027", "进件编号或请求进件编号不能为空");
	public static final IntoException APPLY_ID_NO_EXIST = new IntoException("A10010028", "进件编号或请求进件编号不存在");


	public static final IntoException APPLY_ID_EXIST = new IntoException("A10010029", "请求进件申请编号已存在");
	public static final IntoException BIZ_USR_ID_EXIST = new IntoException("A10010030", "当前用户不存在");
	public static final IntoException IDCARD_COPY_NO_DATA = new IntoException("A10010031", "请上传身份证人像面照片");
	public static final IntoException IDCARD_NATIONAL_NO_DATA = new IntoException("A10010032", "请上传身份证国徽面照片");
	public static final IntoException BUSINESS_LICENSE_NO_DATA = new IntoException("A10010033", "请上传营业执照扫描件照片");
	public static final IntoException ORGANIZATION_CERT_NO_DATA = new IntoException("A10010034", "请上传组织机构代码证照片");
	public static final IntoException TAX_REGISTRATION_CERT_NO_DATA = new IntoException("A10010035", "请上传税务登记证照片");
	public static final IntoException LEGALPERSON_COPY_IDCARD_NO_DATA = new IntoException("A10010036", "请上传法人证件人像面照片");
	public static final IntoException LEGALPERSON_NATIONAL_IDCARD_NO_DATA = new IntoException("A10010037", "请上传法人证件国徽面照片");
	public static final IntoException CONTACT_COPY_IDCARD_NO_DATA = new IntoException("A10010038", "请上传联系人证件人像面照片");
	public static final IntoException CONTACT_NATIONAL_IDCARD_NO_DATA = new IntoException("A10010039", "请上传联系人证件国徽面照片");

	public static final IntoException BIZ_USER_ID_NO_LEGAL = new IntoException("A10010040", "参数用户号格式不正确");

	//woopay新增
	public static final IntoException REPAYMENT_IN_PROGRESS_NO_EXIST = new IntoException("A10010041", "没有还款中的还款计划");
	public static final IntoException REPAYMENT_NO_EXIST = new IntoException("A10010042", "还款计划不存在");
	public static final IntoException IOUINFO_NO_EXIST = new IntoException("A10010043", "借据信息不存在");

	public IntoException(String code, String msgFormat, Object... args) {
		super(code, msgFormat, args);
	}

	public IntoException() {
		super();
	}

	public IntoException(String message) {
		super(message);
	}

	public IntoException(String message, Throwable cause) {
		super(message, cause);
	}

	public IntoException(Throwable cause) {
		super(cause);
	}

	@Override
	public IntoException print() {
		log.info("==>BizException, code:" + this.code + ", msg:" + this.msg);
		return this;
	}
}
