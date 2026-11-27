package com.hmdp.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.hmdp.dto.Result;
import com.hmdp.entity.ShopType;
import com.hmdp.mapper.ShopTypeMapper;
import com.hmdp.service.IShopTypeService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hmdp.utils.RedisConstants;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author 虎哥
 * @since 2021-12-22
 */
@Service
public class ShopTypeServiceImpl extends ServiceImpl<ShopTypeMapper, ShopType> implements IShopTypeService {

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public Result queryAll() {
        //1.从redis中查找缓存
        String jsonStr = stringRedisTemplate.opsForValue().get(RedisConstants.CACHE_SHOP_TYPE_KEY);
        //2.判断是否存在
        if (StrUtil.isNotBlank(jsonStr)){
            //3.如果存在,直接返回
            List<ShopType> shopTypes = JSONUtil.toList(jsonStr, ShopType.class);
            return Result.ok(shopTypes);
        }
        //4.如果没查到,则去数据库里查
        List<ShopType> list = lambdaQuery()
                .orderByAsc(ShopType::getSort)
                .list();
        //5.数据库也没查到,返回错误
        if (list.isEmpty()){
            return Result.fail("店铺类型信息不存在");
        }
        //6.把从数据库里查到的数据存到redis
        stringRedisTemplate.opsForValue().set(RedisConstants.CACHE_SHOP_TYPE_KEY,JSONUtil.toJsonStr(list));
        //7.返回
        return Result.ok(list);
    }
}
