-- KEYS[1] = 库存 key
-- KEYS[2] = 用户下单标记 key

--Lua是轻量级脚本语言（Scripting Language）,也不是python
--因为 Lua 脚本可以在 Redis 内部原子执行，将库存判断和扣减操作合并为一个不可分割的操作，
--避免高并发下的超卖问题，同时减少网络交互次数，提高性能

-- 获取库存
-- 1. 取出库存值。KEYS[1] 是 Java 传过来的 "seckill:stock:goodsId"
-- tonumber 是为了把 Redis 返回的字符串转成数字，方便后面做比对
local stock = tonumber(redis.call('get', KEYS[1]))

-- 库存不存在
if not stock then
    return -3
end

-- 库存不足
if stock <= 0 then
    return -1
end

-- 是否重复下单
if redis.call('exists', KEYS[2]) == 1 then
    return -2
end

-- 扣减库存
redis.call('decr', KEYS[1])

-- 标记用户已下单
redis.call('set', KEYS[2],  '1')

return 1
