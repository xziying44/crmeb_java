package com.zbkj.common.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 促销活动搜索请求对象
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "PromotionActivitySearchRequest", description = "促销活动搜索请求对象")
public class PromotionActivitySearchRequest extends PageParamRequest {

    @ApiModelProperty(value = "活动标题")
    private String title;

    @ApiModelProperty(value = "活动状态：0-未开始 1-进行中 2-已结束")
    private Integer status;

    @ApiModelProperty(value = "是否显示")
    private Boolean isShow;
}
