// Adapted from xdwangwei/gulimall (ff16b41), Apache-2.0. Packages and local CRUD wiring adjusted.
package com.pn.gulimall.product.service.impl;

import com.alibaba.cloud.commons.lang.StringUtils;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.pn.gulimall.common.to.SkuReductionTo;
import com.pn.gulimall.common.to.SpuBoundTo;
import com.pn.gulimall.common.utils.PageUtils;
import com.pn.gulimall.common.utils.Query;
import com.pn.gulimall.common.utils.R;
import com.pn.gulimall.product.CouponFeignService;
import com.pn.gulimall.product.dao.SpuInfoDao;
import com.pn.gulimall.product.dao.SpuInfoDescDao;
import com.pn.gulimall.product.entity.*;
import com.pn.gulimall.product.service.*;
import com.pn.gulimall.product.vo.*;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


@Service("spuInfoService")
public class SpuInfoServiceImpl extends ServiceImpl<SpuInfoDao, SpuInfoEntity> implements SpuInfoService {

    @Autowired
    private SpuInfoDescDao spuInfoDescDao;
    @Autowired
    private SpuImagesService spuImagesService;
    @Autowired
    private AttrService attrService;
    @Autowired
    private ProductAttrValueService productAttrValueService;
    @Autowired
    private SkuInfoService skuInfoService;
    @Autowired
    private SkuImagesService skuImagesService;
    @Autowired
    private SkuSaleAttrValueService skuSaleAttrValueService;
    @Autowired
    private CouponFeignService couponFeignService;

    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        IPage<SpuInfoEntity> page = this.page(new Query<SpuInfoEntity>().getPage(params), new QueryWrapper<SpuInfoEntity>());

        return new PageUtils(page);
    }

    @Transactional
    @Override
    public void saveSpuInfo(SpuSaveVo spuInfo) {
//        保存基本信息 pms_spu_info
        SpuInfoEntity spuInfoEntity = new SpuInfoEntity();
        BeanUtils.copyProperties(spuInfo, spuInfoEntity);
        spuInfoEntity.setUpdateTime(new Date());
        spuInfoEntity.setCreateTime(new Date());
        this.save(spuInfoEntity);
//        2. 保存spu的图片信息 pms_spu_info_desc
        List<String> decript = orEmpty(spuInfo.getDecript());
        SpuInfoDescEntity spuInfoDescEntity = SpuInfoDescEntity.builder().spuId(spuInfoEntity.getId()).decript(String.join(",", decript)).build();
        spuInfoDescDao.insert(spuInfoDescEntity);
//        3. spu的图片集合信息 pms_spu_images
        List<String> images = spuInfo.getImages();
        spuImagesService.saveImages(spuInfoEntity.getId(), images);
//        4. spu的规格参数信息 pms_product_attr_value
        List<BaseAttrs> baseAttrs = orEmpty(spuInfo.getBaseAttrs());
        List<ProductAttrValueEntity> attrValueEntities = baseAttrs.stream().map(attr -> {
            AttrEntity attrEntity = attrService.getById(attr.getAttrId());
            return ProductAttrValueEntity.builder().attrId(attr.getAttrId()).attrValue(attr.getAttrValues()).quickShow(attr.getShowDesc()).attrName(attrEntity.getAttrName()).spuId(spuInfoEntity.getId()).build();

        }).collect(Collectors.toList());
        productAttrValueService.saveProductAttr(attrValueEntities);


        List<SkuReductionTo> reductions = new ArrayList<>();


//        6. spu系的所有sku信息
        List<Skus> skus = spuInfo.getSkus();
        if (skus != null && skus.size() > 0) {


            skus.forEach(sku -> {
                String defaultImg = "";
                List<Images> skuImages = orEmpty(sku.getImages());
                for (Images image : skuImages) {
                    if (image.getDefaultImg() == 1) {
                        defaultImg = image.getImgUrl();
                    }
                }
//        6.1 sku的基本信息 pms_sku_info


                SkuInfoEntity skuInfoEntity = new SkuInfoEntity();
                BeanUtils.copyProperties(sku, skuInfoEntity);
                skuInfoEntity.setBrandId(spuInfoEntity.getBrandId());
                skuInfoEntity.setCatalogId(spuInfoEntity.getCatalogId());
                skuInfoEntity.setSaleCount(0L);
                skuInfoEntity.setSpuId(spuInfoEntity.getId());
                skuInfoEntity.setSkuDefaultImg(defaultImg);
                skuInfoService.save(skuInfoEntity);
                //        6.2 sku的图片信息 pms_ksu_images

                Long skuId = skuInfoEntity.getSkuId();
                List<SkuImagesEntity> imagesEntities = skuImages.stream().map(img -> {
                    return SkuImagesEntity.builder().skuId(skuId).imgUrl(img.getImgUrl()).defaultImg(img.getDefaultImg()).build();
                }).filter(entity -> !StringUtils.isEmpty(entity.getImgUrl())).collect(Collectors.toList());
                skuImagesService.saveBatch(imagesEntities);
//        6.3 sku的销售属性信息  pms_sku_sale_attr_value
                List<Attr> attr = orEmpty(sku.getAttr());
                List<SkuSaleAttrValueEntity> skuSaleAttrValueEntities = attr.stream().map(a -> {
                    SkuSaleAttrValueEntity skuSaleAttrValueEntity = new SkuSaleAttrValueEntity();
                    BeanUtils.copyProperties(a, skuSaleAttrValueEntity);
                    skuSaleAttrValueEntity.setSkuId(skuId);
                    return skuSaleAttrValueEntity;
                }).collect(Collectors.toList());
                skuSaleAttrValueService.saveBatch(skuSaleAttrValueEntities);

                // 6.4 sku打折策略 sms_sku_ladder

                SkuReductionTo skuReductionTo = new SkuReductionTo();
                BeanUtils.copyProperties(sku, skuReductionTo, "memberPrice");
                skuReductionTo.setSkuId(skuId);
                var memberPrices = orEmpty(sku.getMemberPrice()).stream()
                        .filter(member -> isPositive(member.getPrice()))
                        .map(member -> {
                            var price = new com.pn.gulimall.common.to.MemberPrice();
                            BeanUtils.copyProperties(member, price);
                            return price;
                        }).toList();
                skuReductionTo.setMemberPrice(memberPrices);
                if (skuReductionTo.getFullCount() > 0 || isPositive(skuReductionTo.getFullPrice())
                        || !memberPrices.isEmpty()) {
                    reductions.add(skuReductionTo);
                }

            });
        }

        // 商品数据写入后，再保存优惠服务的数据。
        Bounds bounds = spuInfo.getBounds();
        if (bounds != null) {
            SpuBoundTo spuBoundTo = new SpuBoundTo();
            BeanUtils.copyProperties(bounds, spuBoundTo);
            spuBoundTo.setSpuId(spuInfoEntity.getId());
            requireCouponSuccess(couponFeignService.saveSpuBounds(spuBoundTo), "保存 SPU 积分失败");
        }
        for (SkuReductionTo reduction : reductions) {
            requireCouponSuccess(couponFeignService.saveSkuReduction(reduction), "保存 SKU 优惠失败");
        }


    }

    @Override
    public PageUtils queryPageCondition(Map<String, Object> params) {
        QueryWrapper<SpuInfoEntity> queryWrapper = new QueryWrapper<>();

        String key = (String) params.get("key");
        if (StringUtils.isNotEmpty(key)) {
            queryWrapper.and(wrapper -> {
                wrapper.eq("sku_id", key).or().like("sku_name", key);
            });
        }

        String catelogId = (String) params.get("catelogId");
        if (isValidId(catelogId)) {
            queryWrapper.eq("catalog_id", catelogId);
        }

        String brandId = (String) params.get("brandId");
        if (isValidId(brandId)) {
            queryWrapper.eq("brand_id", brandId);
        }

        String status = (String) params.get("status");
        if (isValidId(status)) {
            queryWrapper.eq("publish_status", status);
        }



        IPage<SpuInfoEntity> page = this.page(new Query<SpuInfoEntity>().getPage(params), queryWrapper);

        return new PageUtils(page);
    }

    private static <T> List<T> orEmpty(List<T> values) {
        return values == null ? List.of() : values;
    }

    private static boolean isPositive(BigDecimal value) {
        return value != null && value.signum() > 0;
    }

    private static void requireCouponSuccess(R response, String message) {
        if (response == null || !Integer.valueOf(0).equals(response.getCode())) {
            throw new IllegalStateException(message);
        }
    }
    private boolean isValidId(String key) {
        return !StringUtils.isEmpty(key) && !"0".equalsIgnoreCase(key);
    }
}
