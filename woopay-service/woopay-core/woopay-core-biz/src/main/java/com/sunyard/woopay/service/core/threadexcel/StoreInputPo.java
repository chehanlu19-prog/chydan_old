package com.sunyard.woopay.service.core.threadexcel;

import cn.afterturn.easypoi.excel.annotation.Excel;
import cn.afterturn.easypoi.handler.inter.IExcelDataModel;
import cn.afterturn.easypoi.handler.inter.IExcelModel;
import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * @description:
 * @author: hwx
 * @create: 2022/1/18-01-18 14:01:07
 * @version: 1.0.0
 */

public class StoreInputPo implements IExcelDataModel, IExcelModel {


	/**
	 * 错误消息
	 */
	private String errorMsg;

	/**
	 * 部门编号
	 */
	@ApiModelProperty(value="部门编号")
	@Excel(name = "部门编号")
	@NotBlank(message = "[部门编号]不能为空")
	private String deptId;

	/**
	 * 门店编号
	 */
	@ApiModelProperty(value="门店编号")
	@Excel(name = "门店编号")
	@NotBlank(message = "[门店编号]不能为空")
	private String storeId;

	/**
	 * 门店名称
	 */
	@ApiModelProperty(value="门店名称")
	@Excel(name = "门店名称")
	@NotBlank(message = "[门店名称]不能为空")
	private String storeName;

	/**
	 * 门店地址
	 */
	@ApiModelProperty(value="门店地址")
	@Excel(name = "门店地址")
	private String storeAddr;

	/**
	 * 门店电话
	 */
	@ApiModelProperty(value="门店电话")
	@Excel(name = "门店电话")
	private String storePhone;

	/**
	 * 门店联系人
	 */
	@ApiModelProperty(value="门店联系人")
	@Excel(name = "门店联系人")
	@NotBlank(message = "[门店联系人]不能为空")
	private String contactPerson;

	/**
	 * 门店联系人手机号
	 */
	@ApiModelProperty(value="门店联系人手机号")
	@Excel(name = "门店联系人手机号")
	@NotBlank(message = "[门店联系人手机号]不能为空")
	@Pattern(regexp = "^[1]\\d{10}$",message = "门店联系手机号格式不正确")
	private String contactPersonPhone;


	//    private String id;
	/**
	 * id
	 */
	@ApiModelProperty(value="id")
	@ExcelIgnore
	private String id;

	/**
	 * 机构编号
	 */
	@ApiModelProperty(value="机构编号")
	@ExcelIgnore
	private String organId;


	/**
	 * 状态：00-正常 01-关闭
	 */
	@ApiModelProperty(value="状态：00-正常 01-关闭")
	@ExcelIgnore
	private String status;

	/**
	 * 删除标记：0 正常 1 删除
	 */
	@ApiModelProperty(value="删除标记：0 正常 1 删除")
	@ExcelIgnore
	private String deletedFlag;




	@Override
	public Integer getRowNum() {
		return null;
	}

	@Override
	public void setRowNum(Integer integer) {
	}


	@Override
	public boolean equals(Object o) {
		if (this == o) return true;
		if (o == null || getClass() != o.getClass()) return false;
		StoreInputPo that = (StoreInputPo) o;
		return (Objects.equals(storeId, that.storeId) && Objects.hash(storeId)== Objects.hash(that.storeId))||(
				Objects.equals(storeName, that.storeName)&& Objects.hash(storeName)== Objects.hash(that.storeName));
	}

	@Override
	public int hashCode() {
		return Objects.hash(storeId, storeName);
	}


	@Override
	public String getErrorMsg() {
		return errorMsg;
	}

	@Override
	public void setErrorMsg(String s) {
		this.errorMsg=s;
	}

	public String getDeptId() {
		return deptId;
	}

	public void setDeptId(String deptId) {
		this.deptId = deptId;
	}

	public String getStoreId() {
		return storeId;
	}

	public void setStoreId(String storeId) {
		this.storeId = storeId;
	}

	public String getStoreName() {
		return storeName;
	}

	public void setStoreName(String storeName) {
		this.storeName = storeName;
	}

	public String getStoreAddr() {
		return storeAddr;
	}

	public void setStoreAddr(String storeAddr) {
		this.storeAddr = storeAddr;
	}

	public String getStorePhone() {
		return storePhone;
	}

	public void setStorePhone(String storePhone) {
		this.storePhone = storePhone;
	}

	public String getContactPerson() {
		return contactPerson;
	}

	public void setContactPerson(String contactPerson) {
		this.contactPerson = contactPerson;
	}

	public String getContactPersonPhone() {
		return contactPersonPhone;
	}

	public void setContactPersonPhone(String contactPersonPhone) {
		this.contactPersonPhone = contactPersonPhone;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getOrganId() {
		return organId;
	}

	public void setOrganId(String organId) {
		this.organId = organId;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getDeletedFlag() {
		return deletedFlag;
	}

	public void setDeletedFlag(String deletedFlag) {
		this.deletedFlag = deletedFlag;
	}

}
