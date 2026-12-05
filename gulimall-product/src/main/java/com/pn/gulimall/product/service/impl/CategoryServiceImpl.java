// Adapted from xdwangwei/gulimall (ff16b41), Apache-2.0. Packages and local CRUD wiring adjusted.
package com.pn.gulimall.product.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.pn.gulimall.common.utils.PageUtils;
import com.pn.gulimall.common.utils.Query;
import com.pn.gulimall.product.dao.CategoryDao;
import com.pn.gulimall.product.entity.CategoryEntity;
import com.pn.gulimall.product.service.CategoryBrandRelationService;
import com.pn.gulimall.product.service.CategoryService;
import com.pn.gulimall.product.vo.Catelog2VO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


@Service("categoryService")
public class CategoryServiceImpl extends ServiceImpl<CategoryDao, CategoryEntity> implements CategoryService {


    @Autowired
    private CategoryBrandRelationService categoryBrandRelationService;

    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        IPage<CategoryEntity> page = this.page(
                new Query<CategoryEntity>().getPage(params),
                new QueryWrapper<CategoryEntity>()
        );

        return new PageUtils(page);
    }

    @Override
    public List<CategoryEntity> listWithTree() {

        List<CategoryEntity> categoryEntities = baseMapper.selectList(null);

        List<CategoryEntity> levelMenus = categoryEntities.stream().filter(categoryEntity -> categoryEntity.getCatLevel() == 1)
                .map(categoryEntity -> {
                    categoryEntity.setChildren(getChildrens(categoryEntity, categoryEntities));
                    return categoryEntity;
                })
                .sorted((menu, menu2) -> {
                    return (menu.getSort() == null ? 0 : menu.getSort()) - (menu2.getSort() == null ? 0 : menu2.getSort());
                })
                .collect(Collectors.toList());

        return levelMenus;
    }

    @Override
    public void removeMenuByIds(List<Long> list) {
//        todo 检查当前的菜单是否被别的地方引用
        baseMapper.deleteBatchIds(list);
    }

    /**
     * 找到cateLlogId的完整路径
     * @param catelogId
     * @return
     */
    @Override
    public Long[] findCatelogPath(Long catelogId) {
        List<Long> list = new ArrayList<>();
        List<Long> parentPath =  findParentPaths(catelogId, list);
        Collections.reverse(parentPath);
        return parentPath.toArray(new Long[parentPath.size()]);
    }

    /**
     * 级联更新所有关联数据
     * @param category
     */
    @Transactional
    @Override
    public void updateCascade(CategoryEntity category) {
        this.updateById(category);
        categoryBrandRelationService.updateCategory(category.getCatId(), category.getName());
    }

    @Override
    public List<CategoryEntity> getLevel1Categories() {
        return this.list(new QueryWrapper<CategoryEntity>().eq("parent_cid", 0));
    }

    @Override
    public Map<String, List<Catelog2VO>> getCatelogJson() {
        Comparator<CategoryEntity> sortOrder = Comparator
                .comparingInt((CategoryEntity category) -> category.getSort() == null ? 0 : category.getSort())
                .thenComparing(CategoryEntity::getCatId);
        Map<Long, List<CategoryEntity>> childrenByParentId = baseMapper.selectList(null).stream()
                .filter(category -> category.getParentCid() != null)
                .sorted(sortOrder)
                .collect(Collectors.groupingBy(CategoryEntity::getParentCid));

        Map<String, List<Catelog2VO>> catalog = new LinkedHashMap<>();
        for (CategoryEntity level1 : childrenByParentId.getOrDefault(0L, List.of())) {
            String level1Id = level1.getCatId().toString();
            List<Catelog2VO> level2List = new ArrayList<>();
            for (CategoryEntity level2 : childrenByParentId.getOrDefault(level1.getCatId(), List.of())) {
                String level2Id = level2.getCatId().toString();
                List<Catelog2VO.Catelog3VO> level3List =
                        childrenByParentId.getOrDefault(level2.getCatId(), List.of()).stream()
                                .map(level3 -> new Catelog2VO.Catelog3VO(
                                        level2Id, level3.getCatId().toString(), level3.getName()))
                                .toList();
                level2List.add(new Catelog2VO(level1Id, level3List, level2Id, level2.getName()));
            }
            catalog.put(level1Id, level2List);
        }
        return catalog;
    }

    private List<Long> findParentPaths(Long catelogId, List<Long> list) {
        list.add(catelogId);
        CategoryEntity category = this.getById(catelogId);
        if (category.getParentCid() != 0) {
            findParentPaths(category.getParentCid(), list);
        }
        return list;
    }


    private List<CategoryEntity> getChildrens(CategoryEntity root, List<CategoryEntity> all) {
        List<CategoryEntity> collect = all.stream().filter(categoryEntity -> {
            return categoryEntity.getParentCid() == root.getCatId();
        }).map(categoryEntity -> {
            categoryEntity.setChildren(getChildrens(categoryEntity, all));
            return categoryEntity;
        }).sorted((menu, menu2) -> {
            return (menu.getSort() == null ? 0 : menu.getSort()) - (menu2.getSort() == null ? 0 : menu2.getSort());
        }).collect(Collectors.toList());
        return collect;
    }

}
