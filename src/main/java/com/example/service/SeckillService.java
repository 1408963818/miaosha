package com.example.service;

import com.example.domain.SeckillResultDTO;

public interface SeckillService {
    SeckillResultDTO doSeckill(Long userId, Long goodsId);
}
