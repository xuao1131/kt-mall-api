package com.ktjiaoyu.ktmall.entity.enums.enums;

public enum OrderStatus {
    WAIT_PAY("待支付"),
    WAIT_SHIP("待发货"),
    WAIT_RECEIVE("待收货"),
    COMPLETED("已完成"),
    CANCELLED("已取消"),
    CLOSED("已关闭");
    private final String description;
    OrderStatus(String description){
        this.description=description;
    }
    public String getDescription(){
        return description;
    }
    public String getValue(){
        return this.name();
    }
    public static OrderStatus fromValue(String value){
        if (value==null){
            return null;
        }
        try{
            return OrderStatus.valueOf(value);
        }catch (IllegalArgumentException e){
            return null;
        }
    }
}
