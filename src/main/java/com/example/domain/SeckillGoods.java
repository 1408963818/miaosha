package com.example.domain;



import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("t_seckill_goods") // 对应咱们设计的秒杀商品表
public class SeckillGoods {

    @TableId
    private Long id;            // 秒杀活动ID

    private Long goodsId;       // 关联的商品ID

    private BigDecimal seckillPrice; // 秒杀价格

    private Integer stockCount; // 秒杀剩余库存（预热就是读这个字段）

    private LocalDateTime startDate; // 开始时间

    private LocalDateTime endDate;   // 结束时间
}

