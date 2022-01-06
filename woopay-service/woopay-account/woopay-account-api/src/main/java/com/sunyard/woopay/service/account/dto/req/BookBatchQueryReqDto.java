package com.sunyard.woopay.service.account.dto.req;

import com.sunyard.woopay.common.core.annotation.NotNull;
import com.sunyard.woopay.common.core.dto.Validate;
import com.sunyard.woopay.common.core.util.ParamValidateUtils;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 电子账簿批量查询
 * @author daoq.c
 * @date 2021-12-01 14:41:04
 */
@Data
@ApiModel(value = "电子账簿批量查询请求DTO")
public class BookBatchQueryReqDto implements Serializable,Validate {

    @NotNull
    @ApiModelProperty(value="电子账簿批量查询参数")
    private List<ElecBookReqDto> elecBookReqDtos;

    @Data
    public static class ElecBookReqDto{

        @ApiModelProperty(value="所属源编号")
        private String blngSrcId;

        @ApiModelProperty(value="所属源类型")
        private String blngSrcTp;

        @ApiModelProperty(value="通道编号")
        private String galleryId;

        @ApiModelProperty(value="电子账簿类型")
        private String bookType;

        public ElecBookReqDto() {}

		public ElecBookReqDto(String blngSrcTp, String blngSrcId, String galleryId, String bookType) {
			this.blngSrcTp = blngSrcTp;
			this.blngSrcId = blngSrcId;
			this.galleryId = galleryId;
			this.bookType = bookType;
		}
	}

    @Override
    public void validateParam() {
        ParamValidateUtils.validate(this);
    }
}