package com.zbkj.admin.controller;

import com.github.pagehelper.PageInfo;
import com.zbkj.common.request.PromotionActivityProductAddRequest;
import com.zbkj.common.request.PromotionActivitySaveRequest;
import com.zbkj.common.request.PromotionActivitySearchRequest;
import com.zbkj.common.response.PromotionActivityAdminResponse;
import com.zbkj.common.result.CommonResult;
import com.zbkj.service.service.promotion.PromotionActivityService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 促销活动管理 Controller
 */
@Slf4j
@RestController
@RequestMapping("api/admin/promotion/activity")
@Api(tags = "促销活动管理")
public class PromotionActivityController {

    @Autowired
    private PromotionActivityService promotionActivityService;

    @PreAuthorize("hasAuthority('admin:promotion:activity:list')")
    @ApiOperation(value = "促销活动列表")
    @GetMapping("/list")
    public CommonResult<PageInfo<PromotionActivityAdminResponse>> getList(@Validated PromotionActivitySearchRequest request) {
        return CommonResult.success(promotionActivityService.getAdminList(request));
    }

    @PreAuthorize("hasAuthority('admin:promotion:activity:info')")
    @ApiOperation(value = "促销活动详情")
    @GetMapping("/detail/{id}")
    public CommonResult<PromotionActivityAdminResponse> detail(@PathVariable Integer id) {
        return CommonResult.success(promotionActivityService.getAdminDetail(id));
    }

    @PreAuthorize("hasAuthority('admin:promotion:activity:save')")
    @ApiOperation(value = "新增促销活动")
    @PostMapping("/save")
    public CommonResult<Boolean> save(@RequestBody @Validated PromotionActivitySaveRequest request) {
        return CommonResult.success(promotionActivityService.saveActivity(request));
    }

    @PreAuthorize("hasAuthority('admin:promotion:activity:update')")
    @ApiOperation(value = "更新促销活动")
    @PostMapping("/update")
    public CommonResult<Boolean> update(@RequestBody @Validated PromotionActivitySaveRequest request) {
        return CommonResult.success(promotionActivityService.saveActivity(request));
    }

    @PreAuthorize("hasAuthority('admin:promotion:activity:delete')")
    @ApiOperation(value = "删除促销活动")
    @PostMapping("/delete/{id}")
    public CommonResult<Boolean> delete(@PathVariable Integer id) {
        return CommonResult.success(promotionActivityService.deleteActivity(id));
    }

    @PreAuthorize("hasAuthority('admin:promotion:activity:product')")
    @ApiOperation(value = "添加活动商品")
    @PostMapping("/product/add")
    public CommonResult<Boolean> addProduct(@RequestBody @Validated PromotionActivityProductAddRequest request) {
        return CommonResult.success(promotionActivityService.addProducts(request));
    }

    @PreAuthorize("hasAuthority('admin:promotion:activity:product')")
    @ApiOperation(value = "删除活动商品")
    @PostMapping("/product/delete/{id}")
    public CommonResult<Boolean> deleteProduct(@PathVariable Integer id) {
        return CommonResult.success(promotionActivityService.deleteProductRelation(id));
    }
}
