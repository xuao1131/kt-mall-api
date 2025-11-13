package com.ktjiaoyu.ktmall.servlet.api;

import com.alibaba.fastjson.JSON;
import com.ktjiaoyu.ktmall.entity.enums.Favorite;
import com.ktjiaoyu.ktmall.service.impl.FavoriteService;
import com.ktjiaoyu.ktmall.service.impl.impl.FavoriteServiceImpl;
import com.ktjiaoyu.ktmall.utils.Page;
import com.ktjiaoyu.ktmall.utils.R;
import com.ktjiaoyu.ktmall.utils.RedisUtil;
import com.ktjiaoyu.ktmall.utils.RequestUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

@WebServlet("/api/user/favorite/*")
public class FavoriteServlet extends HttpServlet {
    private final FavoriteService favoriteService = new FavoriteServiceImpl();
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("utf-8");
        resp.setCharacterEncoding("utf-8");
        resp.setContentType("application/json;charset=utf-8");
        PrintWriter out = resp.getWriter();
        String opr = req.getParameter("opr");
        String userId = RedisUtil.getUserIdFromToken(req);
        R result = null;
        if ("list".equals(opr)) {
            int pageNo = RequestUtil.parseInt(req, "page", 1);
            int pageSize = RequestUtil.parseInt(req, "pageSize", 10);
            String sortType = req.getParameter("sortType");
            String sortOrder = req.getParameter("sortOrder");
            List<Favorite> list = favoriteService.getByUserId(userId, pageNo, pageSize, sortType, sortOrder);
            int total = favoriteService.getCountByUserId(userId);
            Page<Favorite> page = new Page<>();
            page.setTotal(total);
            page.setPageSize(pageSize);
            page.setPageNo(pageNo);
            page.setItems(list);
            result = R.ok(page);
        }else if("check".equals(opr)){
            String productId = req.getParameter("productId");
            Favorite favorite = favoriteService.getFavoriteById(userId, productId);
            result = R.ok(favorite != null);
        }else if ("total".equals(opr)) {
            int total = favoriteService.getCountByUserId(userId);
            result=R.ok(total);
        }
        out.println(JSON.toJSONString(result));
        out.flush();
        out.close();
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("utf-8");
        resp.setCharacterEncoding("utf-8");
        resp.setContentType("text/json;charset=utf-8");
        BufferedReader reader = req.getReader();
        StringBuilder sb = new StringBuilder();
        String line = null;
        while ((line = reader.readLine()) != null) {
            sb.append(line);
        }
        String path = req.getPathInfo();
        PrintWriter out = resp.getWriter();
        String opr = req.getParameter("opr");
        String userId = RedisUtil.getUserIdFromToken(req);
        R result = null;
        if("add".equals(opr)){
            Favorite favorite = JSON.parseObject(sb.toString(), Favorite.class);
            favorite.setUserId(userId);
            int i = favoriteService.addFavorite(favorite);
            result = i > 0 ? R.ok() : R.fail("收藏失败");
        }else if("remove".equals(opr)) {
            Favorite favorite = JSON.parseObject(sb.toString(), Favorite.class);
            favorite.setUserId(userId);
            int i = favoriteService.deleteFavoriteById(userId, favorite.getProductId());
            result = i > 0 ? R.ok() : R.fail("取消收藏失败");
        }
        out.println(JSON.toJSONString(result));
        out.flush();
        out.close();
    }
}
