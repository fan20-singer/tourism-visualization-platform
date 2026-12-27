package com.tourism.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "attractions")
public class Attraction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 100)
    private String city;

    @Column(length = 255)
    private String name;

    @Column(name = "star_level", length = 20)
    private String starLevel;

    @Column(columnDefinition = "DECIMAL(3,1) DEFAULT 0")
    private Double score;

    @Column(columnDefinition = "DECIMAL(10,2) DEFAULT 0")
    private Double price;

    @Column(columnDefinition = "INT DEFAULT 0")
    private Integer sales;

    @Column(name = "province_city_district", length = 255)
    private String provinceCityDistrict;

    @Column(length = 100)
    private String province;

    @Column(columnDefinition = "DECIMAL(10,6) DEFAULT 0")
    private Double longitude;

    @Column(columnDefinition = "DECIMAL(10,6) DEFAULT 0")
    private Double latitude;

    @Column(columnDefinition = "TEXT")
    private String intro;

    @Column(name = "is_free", columnDefinition = "TINYINT(1) DEFAULT 0")
    private Integer isFree;

    @Column(columnDefinition = "TEXT")
    private String address;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getStarLevel() {
        return starLevel;
    }

    public void setStarLevel(String starLevel) {
        this.starLevel = starLevel;
    }

    public Double getScore() {
        return score;
    }

    public void setScore(Double score) {
        this.score = score;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public Integer getSales() {
        return sales;
    }

    public void setSales(Integer sales) {
        this.sales = sales;
    }

    public String getProvinceCityDistrict() {
        return provinceCityDistrict;
    }

    public void setProvinceCityDistrict(String provinceCityDistrict) {
        this.provinceCityDistrict = provinceCityDistrict;
    }

    public String getProvince() {
        return province;
    }

    public void setProvince(String province) {
        this.province = province;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public String getIntro() {
        return intro;
    }

    public void setIntro(String intro) {
        this.intro = intro;
    }

    public Integer getIsFree() {
        return isFree;
    }

    public void setIsFree(Integer isFree) {
        this.isFree = isFree;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }
}
