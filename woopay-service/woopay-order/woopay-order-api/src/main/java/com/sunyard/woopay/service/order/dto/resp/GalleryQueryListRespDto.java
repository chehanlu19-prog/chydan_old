package com.sunyard.woopay.service.order.dto.resp;

import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.util.List;

/**
 * @Description:查询订单信息DTO
 * @Auther: li.xiang
 * @create: 2021/11/29
 */
@Data
@ApiModel
public class GalleryQueryListRespDto {

	List<GalleryQueryRespDto> galleryQueryList;

}
