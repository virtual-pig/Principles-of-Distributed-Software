package com.example.ecommerce.service;

import com.example.ecommerce.entity.Goods;

/**
 * 商品服务接口
 */
public interface GoodsService {

    /**
     * 根据ID获取商品信息
     * @param id 商品ID
     * @return 商品信息
     */
    Goods getGoodsById(Long id);
}
