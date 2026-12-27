package com.tourism.controller;

import com.tourism.config.JwtUtil;
import com.tourism.entity.Attraction;
import com.tourism.service.AttractionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/attractions")
public class AttractionController {

    @Autowired
    private AttractionService service;

    @Autowired
    private JwtUtil jwtUtil;

    private void checkAuth(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new RuntimeException("未登录或登录已过期，请先登录");
        }
        String token = authHeader.substring(7);
        if (!jwtUtil.validateToken(token)) {
            throw new RuntimeException("未登录或登录已过期，请先登录");
        }
    }

    @ExceptionHandler(RuntimeException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public Map<String, Object> handleRuntime(RuntimeException ex) {
        return Map.of("success", false, "message", ex.getMessage());
    }

    // 总览统计
    @GetMapping("/stats")
    public Map<String, Object> stats() {
        return service.getOverviewStats();
    }

    // 省份景点数量排行
    @GetMapping("/provinces")
    public Object provinces() {
        return service.getProvinceCount();
    }

    // 各省均价
    @GetMapping("/province-avg-price")
    public Object provinceAvgPrice() {
        return service.getProvinceAvgPrice();
    }

    // 价格区间分布
    @GetMapping("/price-distribution")
    public Object priceDistribution() {
        return service.getPriceDistribution();
    }

    // 星级分布
    @GetMapping("/star-distribution")
    public Object starDistribution() {
        return service.getStarDistribution();
    }

    // TOP销量景点
    @GetMapping("/top-sales")
    public Object topSales(@RequestParam(defaultValue = "10") int limit) {
        return service.getTopSales(limit);
    }

    // 评分vs价格散点数据
    @GetMapping("/score-price")
    public Object scorePrice(@RequestParam(defaultValue = "200") int limit) {
        return service.getScorePriceData(limit);
    }

    // 地图数据（所有有坐标的景点）
    @GetMapping("/map")
    public Object mapData() {
        return service.getMapData();
    }

    // 免费vs收费
    @GetMapping("/free-stats")
    public Object freeStats() {
        return service.getFreeStats();
    }

    // 分页列表 + 搜索
    @GetMapping("/list")
    public Object list(@RequestParam(required = false) String keyword,
                       @RequestParam(defaultValue = "1") int page,
                       @RequestParam(defaultValue = "20") int size) {
        Page<Attraction> result = service.getList(keyword, page, size);
        return Map.of(
            "content", result.getContent(),
            "totalElements", result.getTotalElements(),
            "totalPages", result.getTotalPages(),
            "currentPage", page
        );
    }

    // 单条查询
    @GetMapping("/{id}")
    public Object getById(@PathVariable Long id) {
        return service.getById(id).orElseThrow(() -> new RuntimeException("景点不存在"));
    }

    // 新增（需登录）
    @PostMapping
    public Object create(@RequestHeader(value = "Authorization", required = false) String authHeader, @RequestBody Attraction a) {
        checkAuth(authHeader);
        return service.save(a);
    }

    // 更新（需登录）
    @PutMapping("/{id}")
    public Object update(@RequestHeader(value = "Authorization", required = false) String authHeader, @PathVariable Long id, @RequestBody Attraction a) {
        checkAuth(authHeader);
        return service.update(id, a);
    }

    // 删除（需登录）
    @DeleteMapping("/{id}")
    public Object delete(@RequestHeader(value = "Authorization", required = false) String authHeader, @PathVariable Long id) {
        checkAuth(authHeader);
        service.delete(id);
        return Map.of("success", true);
    }
}
