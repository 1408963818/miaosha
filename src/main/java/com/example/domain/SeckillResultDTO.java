package com.example.domain;

import com.example.enums.SeckillResultCode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
//引入建造者模式, 可以用 SeckillResultDTO.builder().code(200).build() 这种链式写法创建对象
@AllArgsConstructor
@NoArgsConstructor
public class SeckillResultDTO {
    private Integer code;

    /**
     * 提示信息（给前端展示）
     */
    private String message;

    /**
     * 是否抢购成功（快速判断用）
     */
    private Boolean success;

    /**
     * 订单ID（成功后才有）
     */
    private Long orderId;

    /**
     * 扩展数据（排队位置、剩余库存等）
     */
    private Map<String, Object> data;

//    public static SeckillResultDTO success() {
//        return SeckillResultDTO.builder()
//                .code(SeckillResultCode.SUCCESS.getCode())
//                .message(SeckillResultCode.SUCCESS.getMessage())
//                .success(true)
//                .build();
//    }

    public static SeckillResultDTO success(Long orderId) {
        return SeckillResultDTO.builder()
                .code(SeckillResultCode.SUCCESS.getCode())
                .message(SeckillResultCode.SUCCESS.getMessage())
                .success(true)
                .orderId(orderId)
                .build();
    }

    public static SeckillResultDTO fail(SeckillResultCode code) {
        return SeckillResultDTO.builder()
                .code(code.getCode())
                .message(code.getMessage())
                .success(false)
                .build();
    }

//    public static SeckillResultDTO queue() {
//        return SeckillResultDTO.builder()
//                .code(SeckillResultCode.QUEUING.getCode())
//                .message(SeckillResultCode.QUEUING.getMsg())
//                .success(false)
//                .build();
//    }

}
