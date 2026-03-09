package com.zbkj.common.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * 促销活动添加商品请求对象
 */
@Data
@ApiModel(value = "PromotionActivityProductAddRequest", description = "促销活动添加商品请求对象")
public class PromotionActivityProductAddRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "活动ID不能为空")
    @ApiModelProperty(value = "活动ID", required = true)
    private Integer activityId;

    @NotEmpty(message = "商品不能为空")
    @ApiModelProperty(value = "商品ID列表", required = true)
    private List<Integer> productIds;
}
