// Adapted from xdwangwei/gulimall (ff16b41), Apache-2.0. Packages and local CRUD wiring adjusted.
package com.pn.gulimall.product.dao;

import com.pn.gulimall.product.entity.AttrGroupEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 属性分组
 *
 * @author wanwgei
 * @email i@weiwang.com
 * @date 2020-09-13 10:48:47
 */
@Mapper
public interface AttrGroupDao extends BaseMapper<AttrGroupEntity> {

}
