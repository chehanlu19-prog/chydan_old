package com.sunyard.woopay.api.request.into;

import com.sunyard.woopay.api.WoopayRequestContent;
import com.sunyard.woopay.api.response.into.ApplicationsQueryResponse;
import lombok.Data;

/**
 * @Description 进件结果查询
 * @Author : diao.w
 * @Date : 2021/1/19 14:20
 * @Version : 1.0
 */
@Data
public class ApplicationsQueryRequest implements WoopayRequestContent<ApplicationsQueryResponse> {

    /**
     * 进件申请编号
     */
	private String applyId;

	/**
	 * 请求进件申请编号
	 */
	private String reqApplyId;

    @Override
    public String getTxnCode() {
        return "AI0005";
    }

    @Override
    public String getUrl() {
        return "/into/applicationsQuery";
    }

    @Override
    public Class<ApplicationsQueryResponse> getResponseClass() {
        return ApplicationsQueryResponse.class;
    }

    @Override
    public void validateParam() {

    }

}
