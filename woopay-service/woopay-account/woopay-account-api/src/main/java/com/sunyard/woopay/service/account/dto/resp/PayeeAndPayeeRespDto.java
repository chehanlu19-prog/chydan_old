package com.sunyard.woopay.service.account.dto.resp;

import com.sunyard.woopay.service.account.dto.req.PayeeAndPayerReqDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author taoye
 * @version 1.0
 * @desc 平台转账，收付款双方信息
 * @date 2022/5/24 15:32
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "平台转账，收付款双方信息DTO")
public class PayeeAndPayeeRespDto {

	@ApiModelProperty(value = "id")
	private String id;

	@ApiModelProperty(value = "name")
	private String name;

	@ApiModelProperty(value = "no")
	private String no;

	@ApiModelProperty(value = "type")
	private String type;

	public static PayeeAndPayeeRespDto build(String organId, String galleryId,String no,String type){
		PayeeAndPayeeRespDto respDto = new PayeeAndPayeeRespDto();
		respDto.setId(organId);
		respDto.setName(galleryId);
		respDto.setNo(no);
		respDto.setType(type);
		return  respDto;
	}
}
