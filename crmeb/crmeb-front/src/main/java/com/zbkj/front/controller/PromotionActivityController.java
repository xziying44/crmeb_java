package com.zbkj.front.controller;

import cn.hutool.core.util.StrUtil;
import com.zbkj.common.page.CommonPage;
import com.zbkj.common.request.PageParamRequest;
import com.zbkj.common.response.PromotionActivityDetailResponse;
import com.zbkj.common.response.PromotionActivityFrontResponse;
import com.zbkj.common.response.PromotionActivityProductResponse;
import com.zbkj.common.result.CommonResult;
import com.zbkj.common.utils.CrmebUtil;
import com.zbkj.service.service.promotion.PromotionActivityService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;

/**
 * 移动端促销活动 Controller
 */
@Slf4j
@RestController
@RequestMapping("api/front/promotion/activity")
@Api(tags = "移动端促销活动")
public class PromotionActivityController {

    @Autowired
    private PromotionActivityService promotionActivityService;

    @ApiOperation(value = "促销活动列表")
    @GetMapping("/list")
    public CommonResult<CommonPage<PromotionActivityFrontResponse>> getList(@RequestParam(required = false) String ids,
                                                                            @RequestParam(required = false) Integer status,
                                                                            @Validated PageParamRequest pageParamRequest) {
        List<Integer> activityIds = StrUtil.isBlank(ids) ? Collections.emptyList() : CrmebUtil.stringToArray(ids);
        return CommonResult.success(promotionActivityService.getFrontList(activityIds, status, pageParamRequest));
    }

    @ApiOperation(value = "促销活动详情")
    @GetMapping("/detail/{id}")
    public CommonResult<PromotionActivityDetailResponse> detail(@PathVariable Integer id) {
        return CommonResult.success(promotionActivityService.getFrontDetail(id));
    }

    @ApiOperation(value = "促销活动商品列表")
    @GetMapping("/product/list/{activityId}")
    public CommonResult<CommonPage<PromotionActivityProductResponse>> productList(@PathVariable Integer activityId,
                                                                                  @Validated PageParamRequest pageParamRequest) {
        return CommonResult.success(promotionActivityService.getFrontProductList(activityId, pageParamRequest));
    }
}
