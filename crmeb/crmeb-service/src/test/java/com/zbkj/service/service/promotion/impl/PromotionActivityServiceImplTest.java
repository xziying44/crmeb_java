package com.zbkj.service.service.promotion.impl;

import com.github.pagehelper.PageInfo;
import com.zbkj.common.exception.CrmebException;
import com.zbkj.common.model.product.StoreProduct;
import com.zbkj.common.model.promotion.PromotionActivity;
import com.zbkj.common.model.promotion.PromotionActivityProduct;
import com.zbkj.common.model.user.User;
import com.zbkj.common.page.CommonPage;
import com.zbkj.common.request.PageParamRequest;
import com.zbkj.common.request.PromotionActivitySaveRequest;
import com.zbkj.common.response.PromotionActivityFrontResponse;
import com.zbkj.common.response.PromotionActivityProductResponse;
import com.zbkj.service.service.StoreProductService;
import com.zbkj.service.service.UserService;
import com.zbkj.service.service.promotion.PromotionActivityProductService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.when;

/**
 * PromotionActivityServiceImpl 单元测试
 */
@ExtendWith(MockitoExtension.class)
class PromotionActivityServiceImplTest {

    @Spy
    @InjectMocks
    private PromotionActivityServiceImpl promotionActivityService;

    @Mock
    private PromotionActivityProductService activityProductService;

    @Mock
    private StoreProductService storeProductService;

    @Mock
    private UserService userService;

    @Mock
    private TransactionTemplate transactionTemplate;

    @Test
    void saveActivity_结束时间早于开始时间时抛出异常() {
        PromotionActivitySaveRequest request = new PromotionActivitySaveRequest();
        request.setTitle("三月活动");
        request.setBannerImage("https://img.test/banner.png");
        request.setStartTime("2026-03-10 00:00:00");
        request.setEndTime("2026-03-09 00:00:00");
        request.setSort(1);
        request.setIsShow(true);
        request.setProductIds(Collections.singletonList(1));

        CrmebException exception = assertThrows(CrmebException.class, () -> promotionActivityService.saveActivity(request));
        assertEquals("结束时间不能早于开始时间", exception.getMessage());
    }

    @Test
    void getFrontList_活动ID为空时返回空分页() {
        CommonPage<PromotionActivityFrontResponse> result = promotionActivityService.getFrontList(Collections.emptyList(), null, new PageParamRequest());
        assertNotNull(result);
        assertTrue(result.getList().isEmpty());
        assertEquals(0L, result.getTotal());
    }

    @Test
    void getFrontProductList_未登录时返回登录后查看价格() {
        PromotionActivity activity = new PromotionActivity();
        activity.setId(1);
        activity.setTitle("测试活动");
        activity.setIsShow(true);
        activity.setStartTime(new Date(System.currentTimeMillis() - 3600_000));
        activity.setEndTime(new Date(System.currentTimeMillis() + 3600_000));
        doReturn(activity).when(promotionActivityService).getById(1);

        PromotionActivityProduct relation = new PromotionActivityProduct();
        relation.setId(11);
        relation.setActivityId(1);
        relation.setProductId(100);
        relation.setSort(0);

        StoreProduct product = new StoreProduct();
        product.setId(100);
        product.setStoreName("测试商品");
        product.setImage("https://img.test/goods.png");
        product.setPrice(new BigDecimal("99.90"));
        product.setStock(50);
        product.setIsShow(true);
        product.setIsDel(false);

        when(activityProductService.getByActivityId(1)).thenReturn(Collections.singletonList(relation));
        when(storeProductService.getListInIds(Collections.singletonList(100))).thenReturn(Collections.singletonList(product));
        when(userService.getInfo()).thenReturn(null);

        CommonPage<PromotionActivityProductResponse> result = promotionActivityService.getFrontProductList(1, new PageParamRequest());
        assertEquals(1, result.getList().size());
        assertEquals("登录后查看", result.getList().get(0).getPrice());
    }

    @Test
    void getFrontList_按传入顺序过滤已结束活动() {
        PromotionActivity ended = new PromotionActivity();
        ended.setId(1);
        ended.setTitle("已结束活动");
        ended.setIsShow(true);
        ended.setStartTime(new Date(System.currentTimeMillis() - 7200_000));
        ended.setEndTime(new Date(System.currentTimeMillis() - 3600_000));

        PromotionActivity active = new PromotionActivity();
        active.setId(2);
        active.setTitle("进行中活动");
        active.setIsShow(true);
        active.setStartTime(new Date(System.currentTimeMillis() - 3600_000));
        active.setEndTime(new Date(System.currentTimeMillis() + 7200_000));

        doReturn(Arrays.asList(active, ended)).when(promotionActivityService).listByIds(anyList());

        CommonPage<PromotionActivityFrontResponse> result = promotionActivityService.getFrontList(Arrays.asList(2, 1), 1, new PageParamRequest());
        assertEquals(1, result.getList().size());
        assertEquals(2, result.getList().get(0).getId());
    }
}
