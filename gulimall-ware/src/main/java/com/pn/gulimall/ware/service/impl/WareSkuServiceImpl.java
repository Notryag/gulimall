// Adapted from xdwangwei/gulimall (ff16b41), Apache-2.0. Packages and local CRUD wiring adjusted.
package com.pn.gulimall.ware.service.impl;

import com.alibaba.cloud.commons.lang.StringUtils;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.pn.gulimall.common.to.SkuInfoTO;
import com.pn.gulimall.common.to.SkuStockTO;
import com.pn.gulimall.common.utils.PageUtils;
import com.pn.gulimall.common.utils.Query;
import com.pn.gulimall.common.utils.R;
import com.pn.gulimall.ware.dao.WareSkuDao;
import com.pn.gulimall.ware.entity.WareSkuEntity;
import com.pn.gulimall.ware.feign.ProductFeignService;
import com.pn.gulimall.ware.service.WareSkuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;


@Service("wareSkuService")
public class WareSkuServiceImpl extends ServiceImpl<WareSkuDao, WareSkuEntity> implements WareSkuService {

    @Autowired
    private ProductFeignService productFeignService;

    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        QueryWrapper<WareSkuEntity> wareSkuEntityQueryWrapper = new QueryWrapper<>();

        String wareId = (String) params.get("wareId");
        if (isValidId(wareId)) {
            wareSkuEntityQueryWrapper.eq("ware_id", wareId);
        }

        String skuId = (String) params.get("skuId");
        if (isValidId(skuId)) {
            wareSkuEntityQueryWrapper.eq("sku_id", skuId);
        }

        IPage<WareSkuEntity> page = this.page(
                new Query<WareSkuEntity>().getPage(params),
                wareSkuEntityQueryWrapper
        );

        return new PageUtils(page);
    }

    @Override
    public boolean addStock(Long wareId, Long skuId, Integer skuNum) {
        WareSkuEntity entity = this.getOne(new QueryWrapper<WareSkuEntity>().eq("ware_id", wareId).eq("sku_id", skuId));

        WareSkuEntity wareSkuEntity = new WareSkuEntity();

        if (entity != null) {
            wareSkuEntity.setWareId(entity.getWareId());
            wareSkuEntity.setSkuId(skuId);
            wareSkuEntity.setStock(skuNum);
            wareSkuEntity.setStockLocked(0);
            try {
                R res = productFeignService.info(skuId);
                if (res.getCode() == 0) {
                    SkuInfoTO skuInfo = res.getData("skuInfo", SkuInfoTO.class);
                    wareSkuEntity.setSkuName(skuInfo.getSkuName());
                }
            } catch (Exception e) {
                log.error("调用远程服务gulimall-product查询skuinfo失败");
            }
            return this.save(wareSkuEntity);
        }
        wareSkuEntity.setId(entity.getId());
        wareSkuEntity.setStock(entity.getStock() + skuNum);
        return this.updateById(wareSkuEntity);
    }

    @Override
    public Long getSkuStock(Long skuId) {

        return baseMapper.getSkuStock(skuId);
    }

    @Override
    public List<SkuStockTO> getSkusStock(List<Long> skuIds) {

        List<SkuStockTO> list = skuIds.stream().map(skuId -> {
            SkuStockTO skuStockTO = new SkuStockTO();
            Long skuStock = baseMapper.getSkuStock(skuId);
            skuStockTO.setSkuId(skuId);
            skuStockTO.setStock(skuStock == null ? 0 : skuStock);
            return skuStockTO;
        }).toList();
        return list;
    }

    private boolean isValidId(String key) {
        return !StringUtils.isEmpty(key) && !"0".equalsIgnoreCase(key);
    }
}
