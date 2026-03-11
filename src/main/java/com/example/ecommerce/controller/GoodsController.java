package com.example.ecommerce.controller;

import com.example.ecommerce.entity.Goods;
import com.example.ecommerce.service.GoodsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 商品控制器
 */
@RestController
@RequestMapping("/api/goods")
public class GoodsController {

    @Autowired
    private GoodsService goodsService;

    /**
     * 获取商品详情
     * @param id 商品ID
     * @return 商品信息
     */
    @GetMapping("/{id}")
    public Goods getGoodsById(@PathVariable("id") Long id) {
        return goodsService.getGoodsById(id);
    }
}
