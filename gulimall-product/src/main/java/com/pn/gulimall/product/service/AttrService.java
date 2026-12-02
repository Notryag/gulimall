// Adapted from xdwangwei/gulimall (ff16b41), Apache-2.0. Packages and local CRUD wiring adjusted.
package com.pn.gulimall.product.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.pn.gulimall.common.utils.PageUtils;
import com.pn.gulimall.product.entity.AttrEntity;
import com.pn.gulimall.product.entity.ProductAttrValueEntity;
import com.pn.gulimall.product.vo.AttrDTO;
import com.pn.gulimall.product.vo.AttrGroupRelationVo;
import com.pn.gulimall.product.vo.AttrGroupWithAttrVo;
import com.pn.gulimall.product.vo.AttrVo;

import java.util.List;
import java.util.Map;

/**
 * 商品属性
 *
 * @author wanwgei
 * @email i@weiwang.com
 * @date 2020-09-13 10:48:46
 */
public interface AttrService extends IService<AttrEntity> {

    PageUtils queryPage(Map<String, Object> params);

    void saveAttr(AttrDTO attr);

    PageUtils queryBaseAttrPage(Map<String, Object> param, Long catelogId, String attrType);

    AttrVo getAttrInfo(Long attrId);

    void updateAttr(AttrVo attr);

    List<AttrEntity> getRelationAttr(Long attrgroupId);

    void deleteRelation(AttrGroupRelationVo[] vos);

    PageUtils getNoRelationAttr(Map<String, Object> params, Long attrgroupId);

}
