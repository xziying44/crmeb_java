package com.zbkj.common.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * 促销活动保存请求对象
 */
@Data
@ApiModel(value = "PromotionActivitySaveRequest", description = "促销活动保存请求对象")
public class PromotionActivitySaveRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "活动ID")
    private Integer id;

    @NotBlank(message = "活动标题不能为空")
    @ApiModelProperty(value = "活动标题", required = true)
    private String title;

    @ApiModelProperty(value = "活动横幅图")
    private String bannerImage;

    @NotBlank(message = "开始时间不能为空")
    @ApiModelProperty(value = "开始时间", required = true)
    private String startTime;

    @NotBlank(message = "结束时间不能为空")
    @ApiModelProperty(value = "结束时间", required = true)
    private String endTime;

    @NotNull(message = "排序不能为空")
    @ApiModelProperty(value = "排序", required = true)
    private Integer sort;

    @NotNull(message = "请选择是否显示")
    @ApiModelProperty(value = "是否显示", required = true)
    private Boolean isShow;

    @ApiModelProperty(value = "活动描述")
    private String description;

    @NotEmpty(message = "请至少选择一个商品")
    @ApiModelProperty(value = "商品ID列表", required = true)
    private List<Integer> productIds;
}
