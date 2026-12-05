// Adapted from xdwangwei/gulimall (ff16b41), Apache-2.0. Packages and local CRUD wiring adjusted.
package com.pn.gulimall.product.service.impl;

import com.alibaba.cloud.commons.lang.StringUtils;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.pn.gulimall.common.exception.BizCodeEnum;
import com.pn.gulimall.common.exception.BizException;
import com.pn.gulimall.common.utils.PageUtils;
import com.pn.gulimall.common.utils.Query;
import com.pn.gulimall.common.utils.R;
import com.pn.gulimall.product.dao.SkuInfoDao;
import com.pn.gulimall.product.entity.SkuImagesEntity;
import com.pn.gulimall.product.entity.SkuInfoEntity;
import com.pn.gulimall.product.entity.SpuInfoDescEntity;
import com.pn.gulimall.product.feign.WareFeignService;
import com.pn.gulimall.product.service.*;
import com.pn.gulimall.product.vo.ItemAttrGroupWithAttrVO;
import com.pn.gulimall.product.vo.ItemDetailVO;
import com.pn.gulimall.product.vo.ItemSaleAttrVO;
import feign.FeignException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;


@Service("skuInfoService")
public class SkuInfoServiceImpl extends ServiceImpl<SkuInfoDao, SkuInfoEntity> implements SkuInfoService {

    @Autowired
    ThreadPoolExecutor executor;
    @Autowired
    private WareFeignService wareFeignService;

    @Autowired
    private SkuImagesService skuImagesService;

    @Autowired
    private SkuSaleAttrValueService skuSaleAttrService;

    @Autowired
    private SpuInfoDescService spuInfoDescService;
    @Autowired
    private ProductAttrValueService productAttrValueService;

    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        IPage<SkuInfoEntity> page = this.page(
                new Query<SkuInfoEntity>().getPage(params),
                new QueryWrapper<SkuInfoEntity>()
        );

        return new PageUtils(page);
    }

    @Override
    public void saveSkuInfo(SkuInfoEntity skuInfoEntity) {
        this.save(skuInfoEntity);
    }

    @Override
    public PageUtils queryPageCondition(Map<String, Object> params) {
        QueryWrapper<SkuInfoEntity> queryWrapper = new QueryWrapper<>();

        String key = (String) params.get("key");
        if (StringUtils.isNotBlank(key)) {
            queryWrapper.and(wrapper -> {
                wrapper.eq("sku_id", key).or().like("sku_name", key);
            });
        }
        String catelogId = (String) params.get("catelogId");
        if (isValidId(catelogId)) {
            queryWrapper.eq("catelog_id", catelogId);
        }
        String brandId = (String) params.get("brandId");
        if (isValidId(brandId)) {
            queryWrapper.eq("brand_id", brandId);
        }

        BigDecimal min = new BigDecimal((String) params.get("min"));
        if (min.compareTo(BigDecimal.ZERO) >= 0) {
            queryWrapper.ge("price", min);
        }
        BigDecimal max = new BigDecimal((String) params.get("max"));
        if (max.compareTo(BigDecimal.ZERO) > 0) {
            queryWrapper.le("price", max);
        }


        IPage<SkuInfoEntity> page = this.page(
                new Query<SkuInfoEntity>().getPage(params),
                queryWrapper
        );

        return new PageUtils(page);
    }

    @Override
    public ItemDetailVO detail(String skuId) {
        Long id;
        try {
            id = Long.valueOf(skuId);
        } catch (NumberFormatException e) {
            throw new BizException(BizCodeEnum.PRODUCT_PARAM_INVAILD, "商品 ID 格式错误");
        }
        return detail(id);
    }

    @Override
    public ItemDetailVO detail(Long skuId) {
        CompletableFuture<SkuInfoEntity> skuInfoFuture = CompletableFuture.supplyAsync(() -> {
            SkuInfoEntity skuInfo = this.getById(skuId);
            if (skuInfo == null) {
                throw new BizException(BizCodeEnum.PRODUCT_SKU_NOT_FOUND);
            }
            return skuInfo;
        }, executor);

        CompletableFuture<Boolean> skuStockFuture =
                CompletableFuture.supplyAsync(() -> hasStock(skuId), executor);
        CompletableFuture<List<SkuImagesEntity>> skuImageFuture =
                CompletableFuture.supplyAsync(() -> skuImagesService.listBySkuId(skuId), executor);

        CompletableFuture<List<ItemSaleAttrVO>> skuSaleAttrFuture = skuInfoFuture.thenApplyAsync(
                skuInfo -> skuSaleAttrService.allAttrValueWIthSkuBySpuId(skuInfo.getSpuId()), executor);

        CompletableFuture<SpuInfoDescEntity> spuDescFuture = skuInfoFuture.thenApplyAsync(
                skuInfo -> spuInfoDescService.getBySpuId(skuInfo.getSpuId()), executor);

        CompletableFuture<List<ItemAttrGroupWithAttrVO>> spuAttrGroupFuture = skuInfoFuture.thenApplyAsync(
                skuInfo -> productAttrValueService.getAttrsWithAttrGroupBySpuId(skuInfo.getSpuId()), executor);

        SkuInfoEntity skuInfo;
        try {
            skuInfo = skuInfoFuture.get();
            CompletableFuture.allOf(
                    skuStockFuture, skuImageFuture, skuSaleAttrFuture, spuDescFuture, spuAttrGroupFuture
            ).get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new BizException(BizCodeEnum.THREAD_POOL_TASK_FAILED, "商品详情查询被中断");
        } catch (ExecutionException e) {
            Throwable cause = e.getCause();
            if (cause instanceof BizException bizException) {
                throw bizException;
            }
            if (cause instanceof RejectedExecutionException rejectedExecutionException) {
                throw rejectedExecutionException;
            }
            log.error("获取商品详情失败，skuId=" + skuId, cause);
            if (cause instanceof FeignException) {
                throw new BizException(BizCodeEnum.CALL_FEIGN_SERVICE_FAILED, "查询商品库存失败");
            }
            throw new BizException(BizCodeEnum.THREAD_POOL_TASK_FAILED, "获取商品详情失败");
        }

        ItemDetailVO itemDetailVO = new ItemDetailVO();
        itemDetailVO.setSkuInfo(skuInfo);
        itemDetailVO.setHasStock(skuStockFuture.join());
        itemDetailVO.setSkuImages(skuImageFuture.join());
        itemDetailVO.setSaleAttrs(skuSaleAttrFuture.join());
        itemDetailVO.setSpuDesc(spuDescFuture.join());
        itemDetailVO.setSpuAttrGroups(spuAttrGroupFuture.join());
        return itemDetailVO;
    }

    private boolean hasStock(Long skuId) {
        R response = wareFeignService.getSkuStock(skuId);
        if (response == null || !Integer.valueOf(0).equals(response.getCode())) {
            throw new BizException(BizCodeEnum.CALL_FEIGN_SERVICE_FAILED, "查询商品库存失败");
        }
        Long stock = response.getData(Long.class);
        return stock != null && stock > 0;
    }

    private boolean isValidId(String key) {
        return !StringUtils.isEmpty(key) && !"0".equalsIgnoreCase(key);
    }
}
