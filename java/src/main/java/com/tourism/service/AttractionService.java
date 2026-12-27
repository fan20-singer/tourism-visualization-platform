package com.tourism.service;

import com.tourism.entity.Attraction;
import com.tourism.repository.AttractionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class AttractionService {

    @Autowired
    private AttractionRepository repo;

    // 总览统计
    public Map<String, Object> getOverviewStats() {
        List<Object[]> list = repo.overviewStats();
        Object[] stats = list.isEmpty() ? new Object[]{0L, 0D, 0L, 0D, 0L} : list.get(0);
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("totalCount", stats[0]);
        map.put("avgPrice", stats[1]);
        map.put("totalSales", stats[2]);
        map.put("avgScore", stats[3]);
        map.put("totalProvinces", stats[4]);
        return map;
    }

    // 省份景点数量
    public List<Map<String, Object>> getProvinceCount() {
        return toList(repo.countByProvince());
    }

    // 省份均价
    public List<Map<String, Object>> getProvinceAvgPrice() {
        return toList(repo.avgPriceByProvince());
    }

    // 价格分布
    public List<Map<String, Object>> getPriceDistribution() {
        List<Object[]> raw = repo.priceDistribution();
        // 按固定顺序排列
        List<String> order = Arrays.asList("免费", "0-50", "50-100", "100-200", "200-500", "500+");
        Map<String, Long> rawMap = new LinkedHashMap<>();
        for (Object[] row : raw) {
            rawMap.put((String) row[0], (Long) row[1]);
        }
        List<Map<String, Object>> result = new ArrayList<>();
        for (String key : order) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("name", key);
            item.put("value", rawMap.getOrDefault(key, 0L));
            result.add(item);
        }
        return result;
    }

    // 星级分布
    public List<Map<String, Object>> getStarDistribution() {
        return toList(repo.starDistribution());
    }

    // TOP销量景点
    public List<Attraction> getTopSales(int limit) {
        return repo.findTopBySales(PageRequest.of(0, limit));
    }

    // 评分vs价格散点
    public List<Map<String, Object>> getScorePriceData(int limit) {
        List<Object[]> raw = repo.scorePriceData(PageRequest.of(0, limit));
        return raw.stream().map(row -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", row[0]);
            m.put("name", row[1]);
            m.put("city", row[2]);
            m.put("score", row[3]);
            m.put("price", row[4]);
            m.put("sales", row[5]);
            m.put("starLevel", row[6]);
            return m;
        }).collect(Collectors.toList());
    }

    // 地图数据
    public List<Map<String, Object>> getMapData() {
        List<Object[]> raw = repo.mapData();
        return raw.stream().map(row -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", row[0]);
            m.put("name", row[1]);
            m.put("city", row[2]);
            m.put("province", row[3]);
            m.put("longitude", row[4]);
            m.put("latitude", row[5]);
            m.put("sales", row[6]);
            return m;
        }).collect(Collectors.toList());
    }

    // 免费vs收费
    public List<Map<String, Object>> getFreeStats() {
        List<Object[]> raw = repo.freeStats();
        return raw.stream().map(row -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("name", ((Integer) row[0]) == 1 ? "免费" : "收费");
            m.put("value", row[1]);
            return m;
        }).collect(Collectors.toList());
    }

    // 分页列表 + 搜索
    public Page<Attraction> getList(String keyword, int page, int size) {
        return repo.search(keyword, PageRequest.of(page - 1, size));
    }

    // 单条
    public Optional<Attraction> getById(Long id) {
        return repo.findById(id);
    }

    // 新增
    public Attraction save(Attraction a) {
        if (a.getIsFree() == null) a.setIsFree(0);
        if (a.getScore() == null) a.setScore(0.0);
        if (a.getPrice() == null) a.setPrice(0.0);
        if (a.getSales() == null) a.setSales(0);
        return repo.save(a);
    }

    // 更新
    public Attraction update(Long id, Attraction update) {
        Attraction a = repo.findById(id).orElseThrow(() -> new RuntimeException("景点不存在"));
        if (update.getCity() != null) a.setCity(update.getCity());
        if (update.getName() != null) a.setName(update.getName());
        if (update.getStarLevel() != null) a.setStarLevel(update.getStarLevel());
        if (update.getScore() != null) a.setScore(update.getScore());
        if (update.getPrice() != null) a.setPrice(update.getPrice());
        if (update.getSales() != null) a.setSales(update.getSales());
        if (update.getProvince() != null) a.setProvince(update.getProvince());
        if (update.getProvinceCityDistrict() != null) a.setProvinceCityDistrict(update.getProvinceCityDistrict());
        if (update.getLongitude() != null) a.setLongitude(update.getLongitude());
        if (update.getLatitude() != null) a.setLatitude(update.getLatitude());
        if (update.getIntro() != null) a.setIntro(update.getIntro());
        if (update.getIsFree() != null) a.setIsFree(update.getIsFree());
        if (update.getAddress() != null) a.setAddress(update.getAddress());
        return repo.save(a);
    }

    // 删除
    public void delete(Long id) {
        repo.deleteById(id);
    }

    private List<Map<String, Object>> toList(List<Object[]> raw) {
        return raw.stream().map(row -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("name", row[0]);
            m.put("value", row[1]);
            return m;
        }).collect(Collectors.toList());
    }
}
