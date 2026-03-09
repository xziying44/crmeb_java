package com.zbkj.common.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 管理端促销活动响应对象
 */
@Data
@ApiModel(value = "PromotionActivityAdminResponse", description = "管理端促销活动响应对象")
public class PromotionActivityAdminResponse implements Serializable {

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

    @ApiModelProperty(value = "活动状态名称")
    private String statusName;

    @ApiModelProperty(value = "排序")
    private Integer sort;

    @ApiModelProperty(value = "是否显示")
    private Boolean isShow;

    @ApiModelProperty(value = "活动描述")
    private String description;

    @ApiModelProperty(value = "商品数量")
    private Integer productCount;

    @ApiModelProperty(value = "商品列表")
    private List<ProductItem> products;

    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    @Data
    public static class ProductItem implements Serializable {
        private static final long serialVersionUID = 1L;

        @ApiModelProperty(value = "关联ID")
        private Integer relationId;

        @ApiModelProperty(value = "商品ID")
        private Integer productId;

        @ApiModelProperty(value = "商品名称")
        private String storeName;

        @ApiModelProperty(value = "商品图片")
        private String image;

        @ApiModelProperty(value = "排序")
        private Integer sort;
    }
}
