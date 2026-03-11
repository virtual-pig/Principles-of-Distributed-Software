package com.example.ecommerce.service.impl;

import com.example.ecommerce.entity.Goods;
import com.example.ecommerce.mapper.GoodsMapper;
import com.example.ecommerce.service.GoodsService;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.concurrent.TimeUnit;

/**
 * 商品服务实现类
 */
@Service
public class GoodsServiceImpl implements GoodsService {

    @Autowired
    private GoodsMapper goodsMapper;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Autowired
    private RedissonClient redissonClient;

    @Autowired
    private ObjectMapper objectMapper;

    private static final String GOODS_CACHE_KEY_PREFIX = "goods:";
    private static final String LOCK_KEY_PREFIX = "lock:goods:";

    /**
     * 根据ID获取商品信息，包含缓存逻辑
     * @param id 商品ID
     * @return 商品信息
     */
    @Override
    public Goods getGoodsById(Long id) {
        String cacheKey = GOODS_CACHE_KEY_PREFIX + id;

        // 1. 尝试从缓存获取
        String goodsJson = redisTemplate.opsForValue().get(cacheKey);
        if (goodsJson != null) {
            // 缓存命中
            if (goodsJson.isEmpty()) {
                // 缓存穿透保护：返回空对象
                return null;
            }
            try {
                return objectMapper.readValue(goodsJson, Goods.class);
            } catch (Exception e) {
                // 处理反序列化异常
                return null;
            }
        }

        // 2. 缓存未命中，使用分布式锁防止缓存击穿
        RLock lock = redissonClient.getLock(LOCK_KEY_PREFIX + id);
        try {
            // 尝试获取锁，等待10秒，锁自动释放时间为30秒
            if (lock.tryLock(10, 30, TimeUnit.SECONDS)) {
                try {
                    // 再次检查缓存，防止在等待锁的过程中，其他线程已经回写了缓存
                    goodsJson = redisTemplate.opsForValue().get(cacheKey);
                    if (goodsJson != null) {
                        if (goodsJson.isEmpty()) {
                            return null;
                        }
                        return objectMapper.readValue(goodsJson, Goods.class);
                    }

                    // 3. 查询数据库
                    Goods goods = goodsMapper.findById(id);

                    // 4. 回写缓存
                    if (goods != null) {
                        // 解决缓存雪崩：为过期时间添加随机值
                        long expireTime = TimeUnit.MINUTES.toSeconds(10) + (long) (Math.random() * TimeUnit.MINUTES.toSeconds(10));
                        redisTemplate.opsForValue().set(cacheKey, objectMapper.writeValueAsString(goods), expireTime, TimeUnit.SECONDS);
                    } else {
                        // 解决缓存穿透：缓存空值，过期时间设置短一些
                        redisTemplate.opsForValue().set(cacheKey, "", 5, TimeUnit.MINUTES);
                    }
                    return goods;
                } finally {
                    lock.unlock();
                }
            }
        } catch (Exception e) {
            // 处理异常
        }

        // 获取锁失败，直接查询数据库（或可以设计为稍后重试）
        return goodsMapper.findById(id);
    }
}
