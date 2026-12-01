// Adapted from xdwangwei/gulimall (ff16b41), Apache-2.0. Packages and local CRUD wiring adjusted.
package com.pn.gulimall.ware.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.pn.gulimall.common.utils.PageUtils;
import com.pn.gulimall.ware.entity.PurchaseEntity;
import com.pn.gulimall.ware.vo.PurchaseDoneVO;
import com.pn.gulimall.ware.vo.PurchaseMergeVO;

import java.util.List;
import java.util.Map;

/**
 * 采购信息
 *
 * @author wanwgei
 * @email i@weiwang.com
 * @date 2020-09-13 10:47:27
 */
public interface PurchaseService extends IService<PurchaseEntity> {

    PageUtils queryPage(Map<String, Object> params);

    PageUtils queryPageUnreceived(Map<String, Object> params);

    boolean mergePurchase(PurchaseMergeVO purchaseMergeVO);

    boolean receivePurchase(List<Long> purchaseIds);

    boolean purchaseDone(PurchaseDoneVO purchaseDoneVO);
}
