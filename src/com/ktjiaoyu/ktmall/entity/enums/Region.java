package com.ktjiaoyu.ktmall.entity.enums;

public class Region {
    private String id;
    private String createBy;
    private String createTime;
    private String deleteFlag;
    private String updateBy;
    private String updateTime;
    private String adCode;
    private String center;
    private String cityCode;
    private String level;
    private String name;
    private String orderName;
    private String parentId;
    private String path;

    public Region() {
    }

    public Region(String id, String createBy, String createTime, String deleteFlag, String updateBy, String updateTime, String adCode, String center, String cityCode, String level, String name, String orderName, String parentId, String path) {
        this.id = id;
        this.createBy = createBy;
        this.createTime = createTime;
        this.deleteFlag = deleteFlag;
        this.updateBy = updateBy;
        this.updateTime = updateTime;
        this.adCode = adCode;
        this.center = center;
        this.cityCode = cityCode;
        this.level = level;
        this.name = name;
        this.orderName = orderName;
        this.parentId = parentId;
        this.path = path;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCreateBy() {
        return createBy;
    }

    public void setCreateBy(String createBy) {
        this.createBy = createBy;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    public String getDeleteFlag() {
        return deleteFlag;
    }

    public void setDeleteFlag(String deleteFlag) {
        this.deleteFlag = deleteFlag;
    }

    public String getUpdateBy() {
        return updateBy;
    }

    public void setUpdateBy(String updateBy) {
        this.updateBy = updateBy;
    }

    public String getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(String updateTime) {
        this.updateTime = updateTime;
    }

    public String getAdCode() {
        return adCode;
    }

    public void setAdCode(String adCode) {
        this.adCode = adCode;
    }

    public String getCenter() {
        return center;
    }

    public void setCenter(String center) {
        this.center = center;
    }

    public String getCityCode() {
        return cityCode;
    }

    public void setCityCode(String cityCode) {
        this.cityCode = cityCode;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getOrderName() {
        return orderName;
    }

    public void setOrderName(String orderName) {
        this.orderName = orderName;
    }

    public String getParentId() {
        return parentId;
    }

    public void setParentId(String parentId) {
        this.parentId = parentId;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }
}
