package com.zbkj.service.service.promotion.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zbkj.common.model.promotion.PromotionActivityProduct;
import com.zbkj.service.dao.promotion.PromotionActivityProductDao;
import com.zbkj.service.service.promotion.PromotionActivityProductService;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 促销活动商品关联 Service 实现类
 */
@Service
public class PromotionActivityProductServiceImpl extends ServiceImpl<PromotionActivityProductDao, PromotionActivityProduct>
        implements PromotionActivityProductService {

    @Override
    public List<PromotionActivityProduct> getByActivityId(Integer activityId) {
        LambdaQueryWrapper<PromotionActivityProduct> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(PromotionActivityProduct::getActivityId, activityId);
        wrapper.orderByAsc(PromotionActivityProduct::getSort, PromotionActivityProduct::getId);
        return list(wrapper);
    }

    @Override
    public List<Integer> getProductIdsByActivityId(Integer activityId) {
        return getByActivityId(activityId).stream().map(PromotionActivityProduct::getProductId).collect(Collectors.toList());
    }

    @Override
    public Boolean replaceProducts(Integer activityId, List<Integer> productIds) {
        deleteByActivityId(activityId);
        if (CollUtil.isEmpty(productIds)) {
            return Boolean.TRUE;
        }
        List<PromotionActivityProduct> relations = productIds.stream().distinct().map(id -> {
            PromotionActivityProduct relation = new PromotionActivityProduct();
            relation.setActivityId(activityId);
            relation.setProductId(id);
            relation.setSort(productIds.indexOf(id));
            relation.setCreateTime(DateUtil.date());
            return relation;
        }).collect(Collectors.toList());
        return saveBatch(relations);
    }

    @Override
    public Boolean deleteByActivityId(Integer activityId) {
        LambdaQueryWrapper<PromotionActivityProduct> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(PromotionActivityProduct::getActivityId, activityId);
        return remove(wrapper);
    }

    @Override
    public Boolean deleteByRelationId(Integer id) {
        return removeById(id);
    }

    @Override
    public Map<Integer, Integer> countByActivityIds(List<Integer> activityIds) {
        if (CollUtil.isEmpty(activityIds)) {
            return Collections.emptyMap();
        }
        Map<Integer, Integer> result = new HashMap<>();
        List<PromotionActivityProduct> list = list(Wrappers.<PromotionActivityProduct>lambdaQuery()
                .in(PromotionActivityProduct::getActivityId, activityIds));
        list.forEach(item -> result.put(item.getActivityId(), result.getOrDefault(item.getActivityId(), 0) + 1));
        return result;
    }
}
