package com.ozm.tmall.util;

import com.ozm.tmall.entity.pojo.Product;
import com.ozm.tmall.entity.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
public class RecommendationService {

    @Autowired
    private ProductService productService;

    @Autowired
    private StringRedisTemplate redisTemplate;

    // 获取用户推荐商品
    public List<Product> getRecommendations(int userId, int page, int size) {
        List<Product> recommendations = new ArrayList<>();

        // 1. 获取用户最近浏览的商品
        List<Product> recentViewedProducts = getRecentViewedProducts(userId);

        // 2. 获取用户喜欢的商品（这里简化为最近浏览的商品）
        List<Product> likedProducts = getLikedProducts(userId);

        // 3. 基于最近浏览和喜欢的商品推荐相似商品
        if (!recentViewedProducts.isEmpty() || !likedProducts.isEmpty()) {
            // 这里简化为推荐销量高的商品
            recommendations = productService.getTopSellingProducts(page, size);
        } else {
            // 如果用户没有浏览或喜欢记录，推荐热门商品
            recommendations = productService.getHotProducts(page, size);
        }

        return recommendations;
    }

    // 获取用户最近浏览的商品
    private List<Product> getRecentViewedProducts(int userId) {
        List<Product> recentViewedProducts = new ArrayList<>();
        String key = "user:recentView:" + userId;
        Set<String> productIds = redisTemplate.opsForZSet().reverseRange(key, 0, 9); // 获取最近10个浏览的商品

        if (productIds != null) {
            for (String productId : productIds) {
                Product product = productService.get(Integer.parseInt(productId));
                if (product != null) {
                    recentViewedProducts.add(product);
                }
            }
        }

        return recentViewedProducts;
    }

    // 获取用户喜欢的商品（这里简化为最近浏览的商品）
    private List<Product> getLikedProducts(int userId) {
        // 实际项目中可以根据用户的收藏、购买记录等判断用户喜欢的商品
        return getRecentViewedProducts(userId);
    }
}
