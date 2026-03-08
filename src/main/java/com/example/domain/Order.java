package com.example.domain;


import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Date;

@Data
@TableName("t_order")
public class Order {
    Long id;
    Long goodsId;
    Long userId;
    LocalDateTime createTime;
}
