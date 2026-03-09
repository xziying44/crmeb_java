package com.zbkj.common.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 移动端促销活动详情响应对象
 */
@Data
@ApiModel(value = "PromotionActivityDetailResponse", description = "移动端促销活动详情响应对象")
public class PromotionActivityDetailResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "活动ID")
    private Integer id;

    @ApiModelProperty(value = "活动标题")
    private String title;

    @ApiModelProperty(value = "活动横幅图")
    private String bannerImage;

    @ApiModelProperty(value = "开始时间")
    private Date startTime;

    @ApiModelProperty(value = "结束时间")
    private Date endTime;

    @ApiModelProperty(value = "活动状态：0-未开始 1-进行中 2-已结束")
    private Integer status;

    @ApiModelProperty(value = "活动描述")
    private String description;
}
