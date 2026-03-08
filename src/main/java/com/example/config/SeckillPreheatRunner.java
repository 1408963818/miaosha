package com.example.config;


import com.example.domain.SeckillGoods;
import com.example.mapper.OrderMapper;
import com.example.mapper.SeckillGoodsMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.List;


@Component
public class SeckillPreheatRunner implements CommandLineRunner {
//CommandLineRunner 是 Spring Boot 框架提供的一个原生接口
//    表示: 项目启动后立刻想做点什么

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Autowired
    private SeckillGoodsMapper seckillGoodsMapper;

    // 读取配置文件中的 ID 列表
    @Value("${seckill.preheat.goods-ids}")
    private List<Long> targetGoodsIds;

    @Override
    public void run(String... args) throws Exception {
        System.out.println("开始执行指定商品预热，目标 ID: " + targetGoodsIds);

        if (targetGoodsIds == null || targetGoodsIds.isEmpty()) {
            System.out.println("未指定任何秒杀商品 ID，跳过预热。");
            return;
        }

        // 1. 使用 MyBatis-Plus 的 selectBatchIds 直接根据 ID 列表查询
        // 注意：这里的 SeckillGoods 需要对应我们之前设计的 t_seckill_goods 表
        List<SeckillGoods> list = seckillGoodsMapper.selectByIds(targetGoodsIds);

        if (list == null || list.isEmpty()) {
            System.out.println("数据库中未找到指定的秒杀商品信息！");
            return;
        }

        for (SeckillGoods goods : list) {
            // 2. 将库存存入 Redis
            // 注意：goods.getGoodsId() 对应你表里的 goods_id 字段
            String key = "seckill:stock:" + goods.getGoodsId();

            // setIfAbsent (NX): 只有 Redis 里没有这个 key 时才设置
            Boolean success = redisTemplate.opsForValue().setIfAbsent(key, String.valueOf(goods.getStockCount()));

            if (Boolean.TRUE.equals(success)) {
                System.out.println("成功预热商品 [ID:" + goods.getGoodsId() + "]，同步库存: " + goods.getStockCount());
            } else {
                System.out.println("商品 [ID:" + goods.getGoodsId() + "] 在 Redis 中已存在，跳过覆盖以防止超卖。");
            }
        }
        System.out.println("秒杀商品预热任务结束。");
    }
}