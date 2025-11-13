package com.ktjiaoyu.ktmall.servlet.api;

import com.alibaba.fastjson.JSON;
import com.ktjiaoyu.ktmall.entity.enums.Product;
import com.ktjiaoyu.ktmall.service.impl.ProductService;
import com.ktjiaoyu.ktmall.service.impl.impl.ProductServiceImpl;
import com.ktjiaoyu.ktmall.utils.Page;
import com.ktjiaoyu.ktmall.utils.R;
import com.ktjiaoyu.ktmall.utils.RequestUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet(name = "ProductServlet", urlPatterns = "/api/product/*")
public class ProductServlet extends HttpServlet {
    private final ProductService productService = new ProductServiceImpl();
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setCharacterEncoding("utf-8");
        response.setContentType("application/json;charset=utf-8");
        String path = request.getPathInfo();
        PrintWriter out = response.getWriter();
        //获取标识
        String opr = request.getParameter("opr");
        R result;
        if ("/list".equals(path)){
            String title = request.getParameter("title");
            String categoryId = request.getParameter("category");
            int page = RequestUtil.parseInt(request, "page", 1);
            int pageSize = RequestUtil.parseInt(request, "pageSize", 10);
            List<Product> list =productService.findList(title,categoryId,page,pageSize,null,null);
            int total = productService.count(title,categoryId);
            Map<String ,Object> data = new HashMap<>();
            data.put("list",list);
            data.put("total",total);
            result = R.ok(data);
        } else if ("list".equals(opr)) {
            String a = request.getParameter("categoryId");
            String categoryId = null;
            if (a!=null){
                categoryId = request.getParameter("categoryId");
            }
            Integer pageNo=Integer.valueOf(request.getParameter("page"));
            Integer pageSize =Integer.valueOf(request.getParameter("pageSize"));
            String sortBy = request.getParameter("sortBy");
            String b = request.getParameter("sortOrder");
            String sortOrder=null;
            if (b!=null){
                sortOrder = request.getParameter("sortOrder");
            }
            List<Product> list = productService.findList(null, categoryId, pageNo, pageSize,sortBy,sortOrder);
            //创建分页对象
            Page<Product> page = new Page<>();
            page.setTotal(productService.count(null,categoryId));
            page.setPageSize(pageSize);
            page.setPageNo(pageNo);
            page.setItems(list);
            result = R.ok(page);
        }else if ("detail".equals(opr)){
            //接受商品Id查询
            String id = request.getParameter("id");
            Product product = productService.findById(id);
            result = R.ok(product);
        } else if ("hot".equals(opr)) {
            //接受限制返回的函数
            int pageSize = Integer.valueOf(request.getParameter("limit"));
            List<Product> products = productService.findOrderBySalesDesc(pageSize);
            result = R.ok(products);
        } else if ("new".equals(opr)) {
            int pageSize = Integer.valueOf(request.getParameter("limit"));
            List<Product> products = productService.findOrderByCreateTimeDesc(pageSize);
            result = R.ok(products);
        } else if ("search".equals(opr)) {
            String keyword = request.getParameter("keyword");
            Integer pageNo =Integer.valueOf(request.getParameter("page"));
            Integer pageSize =Integer.valueOf(request.getParameter("pageSize"));
            String sortBy = request.getParameter("sortBy");
            String sortOrder = request.getParameter("sortOrder");
            String cid = request.getParameter("cId");
            String categoryId = null;
            if (cid!=null&&!cid.equals("")){
                categoryId=request.getParameter("cId");
            }
            List<Product> list = productService.findList(keyword, categoryId,pageNo,pageSize,sortBy,sortOrder);
            Page<Product> page = new Page<>();
            page.setTotal(productService.count(null,categoryId));
            page.setPageSize(pageSize);
            page.setPageNo(pageNo);
            page.setItems(list);
            result = R.ok(page);
        } else if (path.matches("/\\d+")){
            String id = path.substring(1);
            Product product= productService.findById(id);
            result = product != null ? R.ok(product) : R.fail("商品不存在");
        }
        else {
            result = R.fail("无效的请求路径");
        }
        out.print(JSON.toJSONString(result));
        out.flush();
        out.close();
    }
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("utf-8");
        response.setCharacterEncoding("utf-8");
        response.setContentType("application/json;charset=UTF-8");
        BufferedReader reader = request.getReader();

        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line);
        }

        Product product = JSON.parseObject(sb.toString(), Product.class);
        boolean success = productService.saveOrUpdate(product);
        R result = success ? R.ok() : R.fail("保存失败");

        PrintWriter out = response.getWriter();
        out.print(JSON.toJSONString(result));
        out.flush();
        out.close();
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setCharacterEncoding("utf-8");
        response.setContentType("application/json;charset=UTF-8");
        String path= request.getPathInfo();
        PrintWriter out = response.getWriter();
        if (path != null && path.matches("/\\d+")){
            String id = path.substring(1);
            boolean success= productService.removeById(id);
            R result = success ? R.ok() : R.fail("删除失败");
            out.print(JSON.toJSONString(result));
        }else {
            out.print(JSON.toJSONString(R.fail("无效的请求路径")));
        }
        out.flush();
        out.close();
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("utf-8");
        response.setCharacterEncoding("utf-8");
        response.setContentType("application/json;charset=UTF-8");
        String path= request.getPathInfo();
        PrintWriter out = response.getWriter();
        if (path != null && path.matches("/\\d+/status")){

            String id = path.split("/")[1];
            BufferedReader reader = request.getReader();
            StringBuilder sb= new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null){
                sb.append(line);
            }
            Map<String, Object> map = JSON.parseObject(sb.toString(),Map.class);
            Integer status = (Integer) map.get("status");
            boolean success = productService.updateStatus(id, status);
            R result = success ? R.ok() : R.fail("删除失败");
            out.print(JSON.toJSONString(result));
        }else {
            
            out.print(JSON.toJSONString(R.fail("无效的请求路径")));
        }
        out.flush();
        out.close();
    }
}
