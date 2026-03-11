package com.example.ecommerce.mapper;

import com.example.ecommerce.entity.Goods;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

/**
 * 商品数据访问接口
 */
@Mapper
public interface GoodsMapper {

    /**
     * 根据ID查询商品
     * @param id 商品ID
     * @return 商品信息
     */
    @Select("SELECT * FROM goods WHERE id = #{id}")
    Goods findById(Long id);
}
