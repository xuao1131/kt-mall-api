/**
 * Copyright (c) 2024,  科泰集团教研团队
 * 版权所有，请勿侵权
 */
package com.ktjiaoyu.ktmall.utils;

import java.util.List;

/**
 * 分页工具类
 * @author 科泰集团教研团队
 * @createTime 2024-4-17 20:49:54
 * @lastModify 2024-4-17 20:49:54
 * @version 1.0.0
 */
public class Page<T> {

    private List<T> items ; // 分页数据

    private int pageNo = 1; // 当前页
    private int pageSize = 10; // 一页的大小
    private int total = 0;  // 总数据量
    private int totalPageCount = 0; // 总页数

    public List<T> getItems() {
        return items;
    }

    public void setItems(List<T> items) {
        this.items = items;
    }

    public int getPageNo() {
        return pageNo;
    }

    public void setPageNo(int pageNo) {
        this.pageNo = pageNo;
    }

    public int getPageSize() {
        return pageSize;
    }

    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        if(total > 0){
            totalPageCount = total % pageSize == 0
                    ? total / pageSize
                    : total / pageSize + 1;
        } else {
            totalPageCount = 0;
        }
        this.total = total;
    }

    public int getTotalPageCount() {
        return totalPageCount;
    }

    public void setTotalPageCount(int totalPageCount) {
        this.totalPageCount = totalPageCount;
    }
}
