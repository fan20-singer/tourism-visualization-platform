package com.tourism.repository;

import com.tourism.entity.Attraction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AttractionRepository extends JpaRepository<Attraction, Long> {

    // 搜索：按名称或城市模糊查询 + 分页
    @Query("SELECT a FROM Attraction a WHERE " +
           "(:keyword IS NULL OR a.name LIKE %:keyword% OR a.city LIKE %:keyword% OR a.province LIKE %:keyword%)")
    Page<Attraction> search(String keyword, Pageable pageable);

    // 省份景点数量统计
    @Query("SELECT a.province as name, COUNT(a) as value FROM Attraction a " +
           "WHERE a.province IS NOT NULL AND a.province != '' AND LENGTH(a.province) < 20 " +
           "GROUP BY a.province ORDER BY value DESC")
    List<Object[]> countByProvince();

    // 省份均价
    @Query("SELECT a.province as name, ROUND(AVG(a.price), 1) as value FROM Attraction a " +
           "WHERE a.province IS NOT NULL AND a.province != '' AND LENGTH(a.province) < 20 " +
           "GROUP BY a.province ORDER BY value DESC")
    List<Object[]> avgPriceByProvince();

    // 价格区间分布
    @Query("SELECT CASE " +
           "WHEN a.price = 0 THEN '免费' " +
           "WHEN a.price < 50 THEN '0-50' " +
           "WHEN a.price < 100 THEN '50-100' " +
           "WHEN a.price < 200 THEN '100-200' " +
           "WHEN a.price < 500 THEN '200-500' " +
           "ELSE '500+' END as name, COUNT(a) as value " +
           "FROM Attraction a GROUP BY name ORDER BY MIN(a.price)")
    List<Object[]> priceDistribution();

    // 星级分布
    @Query("SELECT a.starLevel as name, COUNT(a) as value FROM Attraction a " +
           "GROUP BY a.starLevel ORDER BY value DESC")
    List<Object[]> starDistribution();

    // TOP销量
    List<Attraction> findTop10ByOrderBySalesDesc();

    // 评分vs价格散点数据
    @Query("SELECT a.id, a.name, a.city, a.score, a.price, a.sales, a.starLevel " +
           "FROM Attraction a WHERE a.score > 0 AND a.price > 0 AND a.price < 1000 " +
           "ORDER BY a.sales DESC")
    List<Object[]> scorePriceData(Pageable pageable);

    // 地图数据（有坐标的景点）
    @Query("SELECT a.id, a.name, a.city, a.province, a.longitude, a.latitude, a.sales " +
           "FROM Attraction a WHERE a.latitude > 0 AND a.longitude > 0")
    List<Object[]> mapData();

    // 免费vs收费统计
    @Query("SELECT a.isFree as name, COUNT(a) as value FROM Attraction a GROUP BY a.isFree")
    List<Object[]> freeStats();

    // 总览统计
    @Query("SELECT COUNT(a), AVG(a.price), SUM(a.sales), AVG(a.score), COUNT(DISTINCT a.province) FROM Attraction a")
    List<Object[]> overviewStats();

    // 根据销量排名获取TOP N（用于前端动态调整top数量）
    @Query("SELECT a FROM Attraction a ORDER BY a.sales DESC")
    List<Attraction> findTopBySales(Pageable pageable);
}
