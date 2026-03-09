package com.zbkj.service.service.promotion.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageInfo;
import com.zbkj.common.constants.PromotionActivityConstants;
import com.zbkj.common.exception.CrmebException;
import com.zbkj.common.model.product.StoreProduct;
import com.zbkj.common.model.promotion.PromotionActivity;
import com.zbkj.common.model.promotion.PromotionActivityProduct;
import com.zbkj.common.model.user.User;
import com.zbkj.common.page.CommonPage;
import com.zbkj.common.request.PageParamRequest;
import com.zbkj.common.request.PromotionActivityProductAddRequest;
import com.zbkj.common.request.PromotionActivitySaveRequest;
import com.zbkj.common.request.PromotionActivitySearchRequest;
import com.zbkj.common.response.PromotionActivityAdminResponse;
import com.zbkj.common.response.PromotionActivityDetailResponse;
import com.zbkj.common.response.PromotionActivityFrontResponse;
import com.zbkj.common.response.PromotionActivityProductResponse;
import com.zbkj.common.utils.CrmebDateUtil;
import com.zbkj.service.dao.promotion.PromotionActivityDao;
import com.zbkj.service.service.StoreProductService;
import com.zbkj.service.service.UserService;
import com.zbkj.service.service.promotion.PromotionActivityProductService;
import com.zbkj.service.service.promotion.PromotionActivityService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 促销活动 Service 实现类
 */
@Service
public class PromotionActivityServiceImpl extends ServiceImpl<PromotionActivityDao, PromotionActivity>
        implements PromotionActivityService {

    @Autowired
    private PromotionActivityProductService activityProductService;

    @Autowired
    private StoreProductService storeProductService;

    @Autowired
    private UserService userService;

    @Autowired
    private TransactionTemplate transactionTemplate;

    @Override
    public PageInfo<PromotionActivityAdminResponse> getAdminList(PromotionActivitySearchRequest request) {
        LambdaQueryWrapper<PromotionActivity> wrapper = Wrappers.lambdaQuery();
        if (StrUtil.isNotBlank(request.getTitle())) {
            wrapper.like(PromotionActivity::getTitle, request.getTitle());
        }
        if (ObjectUtil.isNotNull(request.getIsShow())) {
            wrapper.eq(PromotionActivity::getIsShow, request.getIsShow());
        }
        wrapper.orderByDesc(PromotionActivity::getSort, PromotionActivity::getId);
        List<PromotionActivity> list = list(wrapper);
        if (ObjectUtil.isNotNull(request.getStatus())) {
            list = list.stream().filter(item -> buildStatus(item) == request.getStatus()).collect(Collectors.toList());
        }
        Map<Integer, Integer> countMap = activityProductService.countByActivityIds(list.stream().map(PromotionActivity::getId).collect(Collectors.toList()));
        List<PromotionActivityAdminResponse> responseList = list.stream().map(item -> convertToAdminResponse(item, countMap.getOrDefault(item.getId(), 0), null)).collect(Collectors.toList());
        return buildPageInfo(responseList, request.getPage(), request.getLimit());
    }

    @Override
    public PromotionActivityAdminResponse getAdminDetail(Integer id) {
        PromotionActivity activity = requireActivity(id);
        List<PromotionActivityProduct> relations = activityProductService.getByActivityId(id);
        List<PromotionActivityAdminResponse.ProductItem> products = buildAdminProducts(relations);
        return convertToAdminResponse(activity, relations.size(), products);
    }

    @Override
    public Boolean saveActivity(PromotionActivitySaveRequest request) {
        Date startTime = parseDate(request.getStartTime(), "开始时间格式错误");
        Date endTime = parseDate(request.getEndTime(), "结束时间格式错误");
        if (endTime.before(startTime)) {
            throw new CrmebException("结束时间不能早于开始时间");
        }
        return transactionTemplate.execute(status -> {
            PromotionActivity activity;
            if (ObjectUtil.isNotNull(request.getId())) {
                activity = requireActivity(request.getId());
            } else {
                activity = new PromotionActivity();
                activity.setCreateTime(DateUtil.date());
            }
            activity.setTitle(request.getTitle());
            activity.setBannerImage(request.getBannerImage());
            activity.setStartTime(startTime);
            activity.setEndTime(endTime);
            activity.setSort(request.getSort());
            activity.setIsShow(request.getIsShow());
            activity.setDescription(request.getDescription());
            activity.setUpdateTime(DateUtil.date());
            if (ObjectUtil.isNotNull(activity.getId())) {
                updateById(activity);
            } else {
                save(activity);
            }
            activityProductService.replaceProducts(activity.getId(), request.getProductIds());
            return Boolean.TRUE;
        });
    }

    @Override
    public Boolean deleteActivity(Integer id) {
        requireActivity(id);
        return transactionTemplate.execute(status -> {
            activityProductService.deleteByActivityId(id);
            removeById(id);
            return Boolean.TRUE;
        });
    }

    @Override
    public Boolean addProducts(PromotionActivityProductAddRequest request) {
        requireActivity(request.getActivityId());
        List<Integer> oldIds = activityProductService.getProductIdsByActivityId(request.getActivityId());
        List<Integer> merged = new ArrayList<>(oldIds);
        request.getProductIds().stream().filter(id -> !merged.contains(id)).forEach(merged::add);
        return activityProductService.replaceProducts(request.getActivityId(), merged);
    }

    @Override
    public Boolean deleteProductRelation(Integer id) {
        return activityProductService.deleteByRelationId(id);
    }

    @Override
    public CommonPage<PromotionActivityFrontResponse> getFrontList(List<Integer> activityIds, Integer status, PageParamRequest pageParamRequest) {
        if (CollUtil.isEmpty(activityIds)) {
            return CommonPage.restPage(new PageInfo<>(Collections.emptyList()));
        }
        List<PromotionActivity> list = listByIds(activityIds);
        Map<Integer, PromotionActivity> activityMap = list.stream().collect(Collectors.toMap(PromotionActivity::getId, Function.identity(), (a, b) -> a));
        List<PromotionActivity> ordered = activityIds.stream().map(activityMap::get).filter(ObjectUtil::isNotNull).collect(Collectors.toList());
        List<PromotionActivityFrontResponse> responseList = ordered.stream()
                .filter(item -> Boolean.TRUE.equals(item.getIsShow()))
                .filter(item -> status == null || buildStatus(item) == status)
                .map(this::convertToFrontResponse)
                .collect(Collectors.toList());
        return CommonPage.restPage(buildPageInfo(responseList, pageParamRequest.getPage(), pageParamRequest.getLimit()));
    }

    @Override
    public PromotionActivityDetailResponse getFrontDetail(Integer id) {
        PromotionActivity activity = requireActivity(id);
        if (!Boolean.TRUE.equals(activity.getIsShow())) {
            throw new CrmebException("活动不存在或已下架");
        }
        PromotionActivityDetailResponse response = new PromotionActivityDetailResponse();
        BeanUtils.copyProperties(activity, response);
        response.setStatus(buildStatus(activity));
        return response;
    }

    @Override
    public CommonPage<PromotionActivityProductResponse> getFrontProductList(Integer activityId, PageParamRequest pageParamRequest) {
        PromotionActivity activity = requireActivity(activityId);
        if (!Boolean.TRUE.equals(activity.getIsShow())) {
            throw new CrmebException("活动不存在或已下架");
        }
        List<PromotionActivityProduct> relations = activityProductService.getByActivityId(activityId);
        if (CollUtil.isEmpty(relations)) {
            return CommonPage.restPage(new PageInfo<>(Collections.emptyList()));
        }
        List<Integer> productIds = relations.stream().map(PromotionActivityProduct::getProductId).collect(Collectors.toList());
        List<StoreProduct> products = storeProductService.getListInIds(productIds);
        Map<Integer, StoreProduct> productMap = products.stream()
                .filter(item -> !Boolean.TRUE.equals(item.getIsDel()))
                .filter(item -> Boolean.TRUE.equals(item.getIsShow()))
                .collect(Collectors.toMap(StoreProduct::getId, Function.identity(), (a, b) -> a));
        User user = userService.getInfo();
        boolean loggedIn = ObjectUtil.isNotNull(user);
        List<PromotionActivityProductResponse> list = relations.stream()
                .sorted(Comparator.comparing(PromotionActivityProduct::getSort, Comparator.nullsLast(Integer::compareTo))
                        .thenComparing(PromotionActivityProduct::getId))
                .map(relation -> convertToProductResponse(relation, productMap.get(relation.getProductId()), loggedIn))
                .filter(ObjectUtil::isNotNull)
                .collect(Collectors.toList());
        return CommonPage.restPage(buildPageInfo(list, pageParamRequest.getPage(), pageParamRequest.getLimit()));
    }

    private PromotionActivity requireActivity(Integer id) {
        PromotionActivity activity = getById(id);
        if (ObjectUtil.isNull(activity)) {
            throw new CrmebException("活动不存在");
        }
        return activity;
    }

    private Date parseDate(String value, String errorMessage) {
        try {
            return CrmebDateUtil.strToDate(value, "yyyy-MM-dd HH:mm:ss");
        } catch (Exception e) {
            throw new CrmebException(errorMessage);
        }
    }

    private int buildStatus(PromotionActivity activity) {
        Date now = new Date();
        if (activity.getStartTime() != null && now.before(activity.getStartTime())) {
            return PromotionActivityConstants.STATUS_NOT_STARTED;
        }
        if (activity.getEndTime() != null && now.after(activity.getEndTime())) {
            return PromotionActivityConstants.STATUS_ENDED;
        }
        return PromotionActivityConstants.STATUS_IN_PROGRESS;
    }

    private String buildStatusName(int status) {
        if (status == PromotionActivityConstants.STATUS_NOT_STARTED) {
            return "未开始";
        }
        if (status == PromotionActivityConstants.STATUS_ENDED) {
            return "已结束";
        }
        return "进行中";
    }

    private PromotionActivityAdminResponse convertToAdminResponse(PromotionActivity activity, Integer productCount,
                                                                  List<PromotionActivityAdminResponse.ProductItem> products) {
        PromotionActivityAdminResponse response = new PromotionActivityAdminResponse();
        BeanUtils.copyProperties(activity, response);
        int status = buildStatus(activity);
        response.setStatus(status);
        response.setStatusName(buildStatusName(status));
        response.setProductCount(productCount);
        response.setProducts(products);
        return response;
    }

    private PromotionActivityFrontResponse convertToFrontResponse(PromotionActivity activity) {
        PromotionActivityFrontResponse response = new PromotionActivityFrontResponse();
        BeanUtils.copyProperties(activity, response);
        response.setStatus(buildStatus(activity));
        return response;
    }

    private List<PromotionActivityAdminResponse.ProductItem> buildAdminProducts(List<PromotionActivityProduct> relations) {
        if (CollUtil.isEmpty(relations)) {
            return Collections.emptyList();
        }
        List<Integer> productIds = relations.stream().map(PromotionActivityProduct::getProductId).collect(Collectors.toList());
        Map<Integer, StoreProduct> productMap = storeProductService.getListInIds(productIds).stream()
                .collect(Collectors.toMap(StoreProduct::getId, Function.identity(), (a, b) -> a));
        return relations.stream().map(relation -> {
            StoreProduct product = productMap.get(relation.getProductId());
            PromotionActivityAdminResponse.ProductItem item = new PromotionActivityAdminResponse.ProductItem();
            item.setRelationId(relation.getId());
            item.setProductId(relation.getProductId());
            item.setSort(relation.getSort());
            if (product != null) {
                item.setStoreName(product.getStoreName());
                item.setImage(product.getImage());
            }
            return item;
        }).collect(Collectors.toList());
    }

    private PromotionActivityProductResponse convertToProductResponse(PromotionActivityProduct relation, StoreProduct product,
                                                                      boolean loggedIn) {
        if (product == null) {
            return null;
        }
        PromotionActivityProductResponse response = new PromotionActivityProductResponse();
        response.setId(relation.getId());
        response.setProductId(product.getId());
        response.setName(product.getStoreName());
        response.setImage(product.getImage());
        response.setStock(product.getStock());
        response.setPrice(loggedIn ? formatPrice(product.getPrice()) : "登录后查看");
        return response;
    }

    private String formatPrice(BigDecimal price) {
        if (price == null) {
            return "0";
        }
        return price.stripTrailingZeros().toPlainString();
    }

    private <T> PageInfo<T> buildPageInfo(List<T> source, int page, int limit) {
        int safePage = page <= 0 ? 1 : page;
        int safeLimit = limit <= 0 ? 10 : limit;
        int fromIndex = Math.min((safePage - 1) * safeLimit, source.size());
        int toIndex = Math.min(fromIndex + safeLimit, source.size());
        PageInfo<T> pageInfo = new PageInfo<>(source.subList(fromIndex, toIndex));
        pageInfo.setPageNum(safePage);
        pageInfo.setPageSize(safeLimit);
        pageInfo.setTotal(source.size());
        pageInfo.setPages(source.isEmpty() ? 0 : (source.size() + safeLimit - 1) / safeLimit);
        pageInfo.setList(source.subList(fromIndex, toIndex));
        return pageInfo;
    }
}
