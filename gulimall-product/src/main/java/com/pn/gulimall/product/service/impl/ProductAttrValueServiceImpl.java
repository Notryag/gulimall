// Adapted from xdwangwei/gulimall (ff16b41), Apache-2.0. Packages and local CRUD wiring adjusted.
package com.pn.gulimall.product.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.pn.gulimall.common.utils.PageUtils;
import com.pn.gulimall.common.utils.Query;
import com.pn.gulimall.product.dao.ProductAttrValueDao;
import com.pn.gulimall.product.entity.ProductAttrValueEntity;
import com.pn.gulimall.product.entity.SpuInfoEntity;
import com.pn.gulimall.product.service.ProductAttrValueService;
import com.pn.gulimall.product.service.SpuInfoService;
import com.pn.gulimall.product.vo.ItemAttrGroupWithAttrVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


@Service("productAttrValueService")
public class ProductAttrValueServiceImpl extends ServiceImpl<ProductAttrValueDao, ProductAttrValueEntity> implements ProductAttrValueService {

    @Autowired
    private SpuInfoService spuInfoService;

    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        IPage<ProductAttrValueEntity> page = this.page(
                new Query<ProductAttrValueEntity>().getPage(params),
                new QueryWrapper<ProductAttrValueEntity>()
        );

        return new PageUtils(page);
    }

    @Override
    public void saveProductAttr(List<ProductAttrValueEntity> attrValueEntities) {
        this.saveBatch(attrValueEntities);
    }

    @Override
    public List<ProductAttrValueEntity> baseAttrListForSpu(Long spuId) {

        List<ProductAttrValueEntity> spuId1 = this.baseMapper.selectList(new QueryWrapper<ProductAttrValueEntity>().eq("spu_id", spuId));
        return spuId1;
    }

    @Transactional
    @Override
    public void updateSpuAttr(Long spuId, List<ProductAttrValueEntity> productAttrValueEntities) {
        this.baseMapper.delete(new QueryWrapper<ProductAttrValueEntity>().eq("spu_id", spuId));

        List<ProductAttrValueEntity> attrValueEntities = productAttrValueEntities.stream().map(entity -> {
            entity.setSpuId(spuId);
            return entity;
        }).collect(Collectors.toList());

        this.saveBatch(attrValueEntities);

    }

    @Override
    public List<ItemAttrGroupWithAttrVO> getAttrsWithAttrGroupBySpuId(Long spuId) {
        SpuInfoEntity spuInfoEntity = spuInfoService.getById(spuId);
        return baseMapper.getAttrsWithAttrGroup(spuId, spuInfoEntity.getCatalogId());
    }


}
