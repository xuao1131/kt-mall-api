package com.ktjiaoyu.ktmall.servlet.api;

import com.alibaba.fastjson.JSON;
import com.ktjiaoyu.ktmall.entity.enums.Category;
import com.ktjiaoyu.ktmall.service.impl.CategoryService;
import com.ktjiaoyu.ktmall.service.impl.impl.CategoryServiceImpl;
import com.ktjiaoyu.ktmall.utils.R;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

@WebServlet(name="CategoryServlet",urlPatterns = "/api/category/*")
public class CategoryServlet extends HttpServlet {
    protected final CategoryService categoryService=new CategoryServiceImpl();
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setCharacterEncoding("utf-8");
        response.setContentType("application/json;charset=utf-8");
        String path=request.getPathInfo();
        R result;
        String opr = request.getParameter("opr");

        if ("/tree".equals(path)){
            List<Category> tree=categoryService.findTree();
            result=R.ok(tree);
        }else if ("sub".equals(opr)){
            String parentId = request.getParameter("parentId");
            List<Category> categories = categoryService.findCategoryByParentId(parentId);
            result=R.ok(categories);
        }
        else {
            List<Category> list=categoryService.findAll();
            result=R.ok(list);
        }
        PrintWriter out = response.getWriter();
        out.print(JSON.toJSONString(result));
        out.flush();
        out.close();

    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("utf-8");
        response.setCharacterEncoding("utf-8");
        response.setContentType("application/json;charset=utf-8");
        BufferedReader reader=request.getReader();
        StringBuilder sb=new StringBuilder();
        String line;
        while ((line =reader.readLine())!=null){
            sb.append(line);
        }
        Category category=JSON.parseObject(sb.toString(),Category.class);
        boolean success=categoryService.saveOrUpdate(category);
        R result=success ? R.ok():R.fail();
        PrintWriter out = response.getWriter();
        out.print(JSON.toJSONString(result));
        out.flush();
        out.close();
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setCharacterEncoding("utf-8");
        response.setContentType("application/json;charset=utf-8");
        String pathInfo=request.getPathInfo();
        Long id=null;
        if (pathInfo !=null&&pathInfo.length()>1){
            id=Long.valueOf(pathInfo.substring(1));
        }
        boolean success=id !=null&&categoryService.removeById(id);
        R result = success ? R.ok() : R.fail();
        PrintWriter out = response.getWriter();
        out.print(JSON.toJSONString(result));
        out.flush();
        out.close();
    }
}
