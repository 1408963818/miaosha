package com.example.controller;


import com.example.domain.SeckillRequestDTO;
import com.example.domain.SeckillResultDTO;
import com.example.enums.SeckillResultCode;
import com.example.service.SeckillService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;

import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/seckill")
public class SeckillController {

    @Autowired
    private SeckillService seckillService;

    /**
     * 秒杀接口
     * POST /seckill
     * {
     *   "userId": 1,
     *   "goodsId": 1001
     * }
     */
    @PostMapping
    public SeckillResultDTO doSeckill(
            //告诉 Spring 将 HTTP 请求体（Body）中的数据读取出来，并自动转换成一个 Java 对象
            @RequestBody SeckillRequestDTO request) {

        // 缺失检验,因为spring允许“缺失数据”
        if (request == null
                || request.getUserId() == null
                || request.getGoodsId() == null) {

            return SeckillResultDTO.fail(
                    SeckillResultCode.SYSTEM_ERROR);
        }

        return seckillService.doSeckill(
                request.getUserId(),
                request.getGoodsId()
        );
    }
}
