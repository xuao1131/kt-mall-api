package com.ktjiaoyu.ktmall.servlet.api;

import com.alibaba.fastjson.JSON;
import com.ktjiaoyu.ktmall.entity.enums.Region;
import com.ktjiaoyu.ktmall.service.impl.RegionService;
import com.ktjiaoyu.ktmall.service.impl.impl.RegionServiceImpl;
import com.ktjiaoyu.ktmall.utils.R;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

@WebServlet("/api/region/*")
public class RegionServlet extends HttpServlet {
    private RegionService regionService=new RegionServiceImpl();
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
            String parentId = req.getParameter("parentId");
            List<Region> regionList = regionService.getByParentId(parentId);
            result=R.ok().data(regionList);
        } else if ("detail".equals(opr)) {
            String id = req.getParameter("id");
            Region region = regionService.getById(id);
            result=R.ok().data(region);
        }
        out.print(JSON.toJSONString(result));
        out.flush();
        out.close();
    }
}
