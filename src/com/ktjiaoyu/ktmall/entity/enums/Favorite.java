package com.ktjiaoyu.ktmall.entity.enums;

import java.util.Date;

public class Favorite {
    private String id;
    private String userId;
    private String productId;
    private Date createTime;
    private String productImage;
    private Double productPrice;
    private String productTitle;

    public Favorite(String id, String userId, String productId, Date createTime, String productImage, Double productPrice, String productTitle) {
        this.id = id;
        this.userId = userId;
        this.productId = productId;
        this.createTime = createTime;
        this.productImage = productImage;
        this.productPrice = productPrice;
        this.productTitle = productTitle;
    }

    public String getProductImage() {
        return productImage;
    }

    public void setProductImage(String productImage) {
        this.productImage = productImage;
    }

    public Double getProductPrice() {
        return productPrice;
    }

    public void setProductPrice(Double productPrice) {
        this.productPrice = productPrice;
    }

    public String getProductTitle() {
        return productTitle;
    }

    public void setProductTitle(String productTitle) {
        this.productTitle = productTitle;
    }

    public Favorite() {
    }

    public Favorite(String id, String userId, String productId, Date createTime) {
        this.id = id;
        this.userId = userId;
        this.productId = productId;
        this.createTime = createTime;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }
}
