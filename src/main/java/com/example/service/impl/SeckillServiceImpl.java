package com.example.service.impl;

import com.example.domain.Order;
import com.example.domain.SeckillResultDTO;
import com.example.enums.SeckillResultCode;
import com.example.mapper.OrderMapper;
import com.example.service.SeckillService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Service
public class SeckillServiceImpl implements SeckillService {

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private OrderMapper orderMapper;

    // ====== Lua 脚本加载 ======
    private static final DefaultRedisScript<Long> SECKILL_SCRIPT;
//这是 Spring Data Redis 提供的一个类，专门用来封装 Lua 脚本。泛型 <Long> 指定了脚本执行后的返回值类型

    //静态执行码,它在类被加载到 JVM 时执行,且只执行一次
    //读取文件（ClassPathResource）是一个耗时的 I/O 操作。我们不希望每次有人调用秒杀接口时都去硬盘读一遍 Lua 脚本，
    //所以放在 static 块里，程序一启动就读进内存缓存起来
    static {
        SECKILL_SCRIPT = new DefaultRedisScript<>();
        SECKILL_SCRIPT.setLocation(
                new ClassPathResource("lua/Seckill.lua"));
        //会去项目的 resources 目录下寻找路径为 lua/seckill.lua 的文件
        SECKILL_SCRIPT.setResultType(Long.class);
    }

    //Java 的语法规定： 在声明变量的等号右边，只能写一个“表达式”
    // 如果你需要通过多行逻辑、调用多个方法来“组装”一个对象，就必须动用 静态代码块

    @Override
    @Transactional(rollbackFor = Exception.class)
    //注解:事务  作用:如果 orderMapper.insert(order) 发生异常(比如数据库宕机或唯一索引冲突)，Spring 会自动回滚数据库操作
    public SeckillResultDTO doSeckill(Long userId, Long goodsId) {

        // 1️ 生成 Redis key
        String stockKey = "seckill:stock:" + goodsId;
        String userKey = "seckill:user:" + goodsId + ":" + userId;  //幂等性判断:防止一个用户多刷

        // 2️  执行 Lua 原子操作(关键)
        Long result = redisTemplate.execute(
                SECKILL_SCRIPT,
                Arrays.asList(stockKey, userKey)
        );
//        这是 Redis 服务器与 Lua 解释器之间的一种通信协议约定 (Redis为脚本制作的通信规范)
//        当调用 redisTemplate.execute 时，底层其实是发送了一个 Redis 命令：
//        EVAL "脚本内容" 参数个数 KEY1 KEY2 ... ARGV1 ARGV2 ...
//        Redis 接收到这个命令后，会自动做两件事：把紧跟在“参数个数”后面的参数塞进一个名叫 KEYS 的全局表（Table）。
//        把剩下的参数塞进一个名叫 ARGV 的全局表
//        public <T> T execute(RedisScript<T> script, List<K> keys, Object... args)


//        if (result == null) {
//            return SeckillResultDTO.fail(SeckillResultCode.SYSTEM_ERROR);
//        }

        // 3️ 根据 Lua 返回值判断
        if (result == -1) {
            return SeckillResultDTO.fail(SeckillResultCode.SOLD_OUT);
        }

        if (result == -2) {
            return SeckillResultDTO.fail(SeckillResultCode.REPEAT);
        }

        if (result == -3) {
            return SeckillResultDTO.fail(SeckillResultCode.GOODS_NOT_EXIST);
        }

        // 4️  Redis 扣库存成功 → 写数据库订单
        if(result == 1) {
            try {

                Order order = new Order();
                order.setUserId(userId);
                order.setGoodsId(goodsId);
                order.setCreateTime(LocalDateTime.now());

                orderMapper.insert(order);

                return SeckillResultDTO.success(order.getId());

            } catch (Exception e) {

                // ⚠️ 数据库异常回滚 Redis
                redisTemplate.opsForValue().increment(stockKey);// 把扣掉的库存加回去
                redisTemplate.delete(userKey);  // 把占位的用户标记删掉

                return SeckillResultDTO.fail(SeckillResultCode.SYSTEM_ERROR);
            }
        }


        return SeckillResultDTO.fail(SeckillResultCode.SYSTEM_ERROR);
    }
}

