// Adapted from xdwangwei/gulimall (ff16b41), Apache-2.0. Packages and local CRUD wiring adjusted.
package com.pn.gulimall.ware.controller;

import com.pn.gulimall.common.exception.BizCodeEnum;
import com.pn.gulimall.common.utils.PageUtils;
import com.pn.gulimall.common.utils.R;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;

import com.pn.gulimall.ware.vo.PurchaseDoneVO;
import com.pn.gulimall.ware.vo.PurchaseMergeVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.pn.gulimall.ware.entity.PurchaseEntity;
import com.pn.gulimall.ware.service.PurchaseService;


/**
 * 采购信息
 *
 * @author wanwgei
 * @email i@weiwang.com
 * @date 2020-09-13 10:47:27
 */
@RestController
@RequestMapping("ware/purchase")
public class PurchaseController {
    @Autowired
    private PurchaseService purchaseService;

    /**
     * 列表
     */
    @GetMapping("/list")
    public R list(@RequestParam Map<String, Object> params){
        PageUtils page = purchaseService.queryPage(params);

        return R.ok().put("page", page);
    }
    @RequestMapping("/unreceive/list")
    // @RequiresPermissions("ware:purchase:list")
    public R unReceivedList(@RequestParam Map<String, Object> params){
        PageUtils page = purchaseService.queryPageUnreceived(params);

        return R.ok().put("page", page);
    }
//    purchase/merge
    @PostMapping("/merge")
    public R mergePurchase(@RequestBody PurchaseMergeVO purchaseMergeVO) {
        if (purchaseService.mergePurchase(purchaseMergeVO)) {
            return R.ok();
        }
        return R.error(BizCodeEnum.WARE_PURCHASE_MERGE_FAILED.getCode(),
                BizCodeEnum.WARE_PURCHASE_MERGE_FAILED.getMessage());
    }

    @PostMapping("/receive")
    public R receivePurchase(@RequestBody List<Long> purchaseIds) {
        purchaseService.receivePurchase(purchaseIds);
        return R.ok();
    }

    @PostMapping("/done")
    public R done(@RequestBody PurchaseDoneVO purchaseDoneVO) {
        purchaseService.purchaseDone(purchaseDoneVO);
        return R.ok();

    }
    /**
     * 信息
     */
    @GetMapping("/info/{id}")
    public R info(@PathVariable("id") Long id){
		PurchaseEntity purchase = purchaseService.getById(id);

        return R.ok().put("purchase", purchase);
    }

    /**
     * 保存
     */
    @PostMapping("/save")
    public R save(@RequestBody PurchaseEntity purchase){
        purchase.setUpdateTime(new Date());
        purchase.setCreateTime(new Date());
		purchaseService.save(purchase);

        return R.ok();
    }

    /**
     * 修改
     */
    @PostMapping("/update")
    public R update(@RequestBody PurchaseEntity purchase){
		purchaseService.updateById(purchase);

        return R.ok();
    }

    /**
     * 删除
     */
    @PostMapping("/delete")
    public R delete(@RequestBody Long[] ids){
		purchaseService.removeByIds(Arrays.asList(ids));

        return R.ok();
    }

}
