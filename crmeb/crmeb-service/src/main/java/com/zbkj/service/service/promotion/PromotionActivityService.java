package com.zbkj.service.service.promotion;

import com.baomidou.mybatisplus.extension.service.IService;
import com.github.pagehelper.PageInfo;
import com.zbkj.common.model.promotion.PromotionActivity;
import com.zbkj.common.page.CommonPage;
import com.zbkj.common.request.PageParamRequest;
import com.zbkj.common.request.PromotionActivityProductAddRequest;
import com.zbkj.common.request.PromotionActivitySaveRequest;
import com.zbkj.common.request.PromotionActivitySearchRequest;
import com.zbkj.common.response.PromotionActivityAdminResponse;
import com.zbkj.common.response.PromotionActivityDetailResponse;
import com.zbkj.common.response.PromotionActivityFrontResponse;
import com.zbkj.common.response.PromotionActivityProductResponse;

import java.util.List;

/**
 * 促销活动 Service
 */
public interface PromotionActivityService extends IService<PromotionActivity> {

    /**
     * 管理端分页列表
     */
    PageInfo<PromotionActivityAdminResponse> getAdminList(PromotionActivitySearchRequest request);

    /**
     * 管理端详情
     */
    PromotionActivityAdminResponse getAdminDetail(Integer id);

    /**
     * 保存活动
     */
    Boolean saveActivity(PromotionActivitySaveRequest request);

    /**
     * 删除活动
     */
    Boolean deleteActivity(Integer id);

    /**
     * 添加活动商品
     */
    Boolean addProducts(PromotionActivityProductAddRequest request);

    /**
     * 删除活动商品关联
     */
    Boolean deleteProductRelation(Integer id);

    /**
     * 前台活动列表
     */
    CommonPage<PromotionActivityFrontResponse> getFrontList(List<Integer> activityIds, Integer status, PageParamRequest pageParamRequest);

    /**
     * 前台活动详情
     */
    PromotionActivityDetailResponse getFrontDetail(Integer id);

    /**
     * 前台活动商品列表
     */
    CommonPage<PromotionActivityProductResponse> getFrontProductList(Integer activityId, PageParamRequest pageParamRequest);
}
