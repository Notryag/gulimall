// Adapted from xdwangwei/gulimall (ff16b41), Apache-2.0. Packages and local CRUD wiring adjusted.
package com.pn.gulimall.ware.service.impl;

import com.alibaba.nacos.common.utils.CollectionUtils;
import com.alibaba.nacos.common.utils.StringUtils;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.pn.gulimall.common.constant.WareConstant;
import com.pn.gulimall.common.utils.PageUtils;
import com.pn.gulimall.common.utils.Query;
import com.pn.gulimall.ware.dao.PurchaseDao;
import com.pn.gulimall.ware.entity.PurchaseDetailEntity;
import com.pn.gulimall.ware.entity.PurchaseEntity;
import com.pn.gulimall.ware.service.PurchaseDetailService;
import com.pn.gulimall.ware.service.PurchaseService;
import com.pn.gulimall.ware.service.WareSkuService;
import com.pn.gulimall.ware.vo.PurchaseDetailDoneVO;
import com.pn.gulimall.ware.vo.PurchaseDoneVO;
import com.pn.gulimall.ware.vo.PurchaseMergeVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


@Service("purchaseService")
public class PurchaseServiceImpl extends ServiceImpl<PurchaseDao, PurchaseEntity> implements PurchaseService {

    @Autowired
    private PurchaseDetailService purchaseDetailService;
    @Autowired
    private WareSkuService wareSkuService;

    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        IPage<PurchaseEntity> page = this.page(
                new Query<PurchaseEntity>().getPage(params),
                new QueryWrapper<PurchaseEntity>()
        );

        return new PageUtils(page);
    }

    @Override
    public PageUtils queryPageUnreceived(Map<String, Object> params) {

        IPage<PurchaseEntity> page = this.page(
                new Query<PurchaseEntity>().getPage(params),
                new QueryWrapper<PurchaseEntity>().eq("status", WareConstant.PurchaseStatus.CREATED.getValue())
                        .or().eq("status", WareConstant.PurchaseStatus.ASSIGNED.getValue())
        );

        return new PageUtils(page);
    }

    @Override
    public boolean mergePurchase(PurchaseMergeVO purchaseMergeVO) {
        List<Long> purchaseDetailIds = purchaseMergeVO.getItems();
        if (CollectionUtils.isEmpty(purchaseDetailIds)) {
            return true;
        }
        boolean isNewPurchase = false;


        Long purchaseId = purchaseMergeVO.getPurchaseId();
        if (purchaseId == null) {
//            新建一个采购单
            PurchaseEntity purchaseEntity = new PurchaseEntity();
            purchaseEntity.setPriority(1);
            purchaseEntity.setCreateTime(new Date());
            purchaseEntity.setCreateTime(new Date());
            purchaseEntity.setStatus(WareConstant.PurchaseStatus.CREATED.getValue());
            this.save(purchaseEntity);
            purchaseId = purchaseEntity.getId();
            isNewPurchase = true;
        } else {
            PurchaseEntity purchaseEntity = this.getById(purchaseId);
            if (purchaseEntity.getStatus() != WareConstant.PurchaseStatus.CREATED.getValue()
                    && purchaseEntity.getStatus() != WareConstant.PurchaseStatus.ASSIGNED.getValue()) {
                return false;
            }
        }

        Long finalPurchaseId = purchaseId;
        boolean finalIsNewPurchase = isNewPurchase;
        List<PurchaseDetailEntity> entities = purchaseDetailIds.stream().map(id -> {
            PurchaseDetailEntity purchaseDetailEntity = new PurchaseDetailEntity();
            purchaseDetailEntity.setId(id);
            purchaseDetailEntity.setPurchaseId(finalPurchaseId);
            purchaseDetailEntity.setStatus(finalIsNewPurchase ? WareConstant.PurchaseDetailStatus.WAITING.getValue() : WareConstant.PurchaseDetailStatus.ASSIGNED.getValue());
            return purchaseDetailEntity;
        }).collect(Collectors.toList());

        purchaseDetailService.updateBatchById(entities);

        PurchaseEntity purchaseEntity = new PurchaseEntity();
        purchaseEntity.setId(finalPurchaseId);
        purchaseEntity.setUpdateTime(new Date());

        this.updateById(purchaseEntity);
        return true;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean receivePurchase(List<Long> purchaseIds) {
        List<PurchaseEntity> purchaseEntities = this.list(new QueryWrapper<PurchaseEntity>().in("id", purchaseIds));
        List<PurchaseEntity> collect = purchaseEntities.stream().filter(purchaseEntity ->
                        purchaseEntity.getStatus() == WareConstant.PurchaseStatus.CREATED.getValue()
                                || purchaseEntity.getStatus() == WareConstant.PurchaseStatus.ASSIGNED.getValue())
                .map(purchase -> {
                    PurchaseEntity purchaseEntity = new PurchaseEntity();
                    purchaseEntity.setId(purchase.getId());
                    purchaseEntity.setStatus(WareConstant.PurchaseStatus.RECEIVED.getValue());
                    purchaseEntity.setUpdateTime(new Date());
                    return purchaseEntity;
                }).collect(Collectors.toList());

        this.updateBatchById(collect);

        List<Long> purchaseIdList = collect.stream().map(item -> item.getId()).collect(Collectors.toList());
        List<PurchaseDetailEntity> purchaseDetailEntities = purchaseDetailService.list(new QueryWrapper<PurchaseDetailEntity>().in("purchase_id", purchaseIdList));
        List<PurchaseDetailEntity> detailEntities = purchaseDetailEntities.stream().map(detail -> {
            PurchaseDetailEntity purchaseDetailEntity = new PurchaseDetailEntity();
            purchaseDetailEntity.setId(detail.getId());
            purchaseDetailEntity.setStatus(WareConstant.PurchaseDetailStatus.DOING.getValue());
            return purchaseDetailEntity;
        }).collect(Collectors.toList());

        purchaseDetailService.updateBatchById(detailEntities);
        return true;
    }

    @Override
    public boolean purchaseDone(PurchaseDoneVO purchaseDoneVO) {
        Long purchaseId = purchaseDoneVO.getId();

        List<PurchaseDetailDoneVO> purchaseDetailDoneVOS = purchaseDoneVO.getItems();

        PurchaseEntity purchaseEntity = new PurchaseEntity();
        purchaseEntity.setId(purchaseId);
        purchaseEntity.setUpdateTime(new Date());
        purchaseEntity.setStatus(WareConstant.PurchaseStatus.FINISHED.getValue());

        if (CollectionUtils.isEmpty(purchaseDetailDoneVOS)) {
            return this.updateById(purchaseEntity);
        }
//        便利菜头想, 得到要修改的采购单对象集合
        List<PurchaseDetailEntity> detailEntities = purchaseDetailDoneVOS.stream().map(purchaseDetailDoneVO -> {
            PurchaseDetailEntity detailEntity = new PurchaseDetailEntity();
            detailEntity.setId(purchaseDetailDoneVO.getItemId());
            if (!StringUtils.isEmpty(purchaseDetailDoneVO.getReason())) {
                detailEntity.setFailReason(purchaseDetailDoneVO.getReason());
            }
            if (purchaseDetailDoneVO.getStatus() == WareConstant.PurchaseDetailStatus.FAILED.getValue()) {
                purchaseEntity.setStatus(WareConstant.PurchaseStatus.WRONG.getValue());
                detailEntity.setStatus(WareConstant.PurchaseDetailStatus.FAILED.getValue());
            } else {
                detailEntity.setStatus(WareConstant.PurchaseDetailStatus.FINISHED.getValue());
                PurchaseDetailEntity entity = purchaseDetailService.getById(detailEntity.getId());
                wareSkuService.addStock(entity.getWareId(), entity.getSkuId(), entity.getSkuNum());
            }
            return detailEntity;
        }).collect(Collectors.toList());

        this.updateById(purchaseEntity);


        return purchaseDetailService.updateBatchById(detailEntities);
    }

}
