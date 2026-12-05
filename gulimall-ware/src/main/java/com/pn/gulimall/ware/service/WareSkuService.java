// Adapted from xdwangwei/gulimall (ff16b41), Apache-2.0. Packages and local CRUD wiring adjusted.
package com.pn.gulimall.ware.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.pn.gulimall.common.to.SkuStockTO;
import com.pn.gulimall.common.utils.PageUtils;
import com.pn.gulimall.ware.entity.WareSkuEntity;

import java.util.List;
import java.util.Map;

/**
 * 商品库存
 *
 * @author wanwgei
 * @email i@weiwang.com
 * @date 2020-09-13 10:47:27
 */
public interface WareSkuService extends IService<WareSkuEntity> {

    PageUtils queryPage(Map<String, Object> params);

    boolean addStock(Long wareId, Long skuId, Integer skuNum);

    Long getSkuStock(Long skuId);

    List<SkuStockTO> getSkusStock(List<Long> skuIds);
}
