package com.ktjiaoyu.ktmall.entity.enums;

import java.util.Date;

public class Review {
    private String id;
    private String orderId;
    private String productId;
    private String userId;
    private String content;
    private Integer rating;
    private String images;
    private Date createTime;
    private Integer isDeleted;

    public Review() {
    }

    public Review(String id, String orderId, String productId, String userId, String content, Integer rating, String images, Date createTime, Integer isDeleted) {
        this.id = id;
        this.orderId = orderId;
        this.productId = productId;
        this.userId = userId;
        this.content = content;
        this.rating = rating;
        this.images = images;
        this.createTime = createTime;
        this.isDeleted = isDeleted;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public String getImages() {
        return images;
    }

    public void setImages(String images) {
        this.images = images;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Integer getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(Integer isDeleted) {
        this.isDeleted = isDeleted;
    }
}
