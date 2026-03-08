package com.example.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum SeckillResultCode {
    SUCCESS(0, "秒杀成功"),
    SOLD_OUT(1, "库存不足"),
    REPEAT(2, "请勿重复下单"),
    GOODS_NOT_EXIST(3, "商品不存在"),
    SYSTEM_ERROR(4, "系统异常");

    private final Integer code;
    private final String message;
}

//每一行都是一个 SeckillResultCode 对象,每个实例均为全局唯一
//后面的字段表示每个对象都有code与message
//使用对象SeckillResultCode.SUCCESS