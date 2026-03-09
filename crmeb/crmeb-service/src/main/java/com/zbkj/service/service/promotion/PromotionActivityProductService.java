package com.zbkj.service.service.promotion;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zbkj.common.model.promotion.PromotionActivityProduct;

import java.util.List;
import java.util.Map;

/**
 * 促销活动商品关联 Service
 */
public interface PromotionActivityProductService extends IService<PromotionActivityProduct> {

    /**
     * 根据活动ID获取关联商品
     */
    List<PromotionActivityProduct> getByActivityId(Integer activityId);

    /**
     * 根据活动ID获取商品ID列表
     */
    List<Integer> getProductIdsByActivityId(Integer activityId);

    /**
     * 按活动重建商品关联
     */
    Boolean replaceProducts(Integer activityId, List<Integer> productIds);

    /**
     * 删除活动下所有商品
     */
    Boolean deleteByActivityId(Integer activityId);

    /**
     * 删除单个关联
     */
    Boolean deleteByRelationId(Integer id);

    /**
     * 统计活动商品数
     */
    Map<Integer, Integer> countByActivityIds(List<Integer> activityIds);
}
