package com.ktjiaoyu.ktmall.servlet.api;

import com.alibaba.fastjson.JSON;
import com.ktjiaoyu.ktmall.entity.enums.Review;
import com.ktjiaoyu.ktmall.service.impl.ReviewService;
import com.ktjiaoyu.ktmall.service.impl.impl.ReviewServiceImpl;
import com.ktjiaoyu.ktmall.utils.Page;
import com.ktjiaoyu.ktmall.utils.R;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

@WebServlet("/api/review/*")
public class ReviewServlet extends HttpServlet {
    private ReviewService reviewService=new ReviewServiceImpl();
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setCharacterEncoding("utf-8");
        req.setCharacterEncoding("utf-8");
        resp.setContentType("application/json;charset=UTF-8");
        PrintWriter out = resp.getWriter();
        R result=null;
        //获取请求标识
        String opr = req.getParameter("opr");
        if ("list".equals(opr)){
            String productId = req.getParameter("productId");
            Integer pageNo = Integer.valueOf(req.getParameter("pageNo"));
            Integer pageSize = Integer.valueOf(req.getParameter("pageSize"));
            List<Review> reviewList = reviewService.getByProductId(productId, pageNo, pageSize, null);
            //创建分页对象，传递到页面中
            Page<Review> page=new Page<>();
            page.setTotal(reviewService.getCountByProductId(productId));
            page.setPageSize(pageSize);
            page.setPageNo(pageNo);
            page.setItems(reviewList);
            result=R.ok(page);
        }
        out.print(JSON.toJSONString(result));
        out.flush();
        out.close();
    }
}
