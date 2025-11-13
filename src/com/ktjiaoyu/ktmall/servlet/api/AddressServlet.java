package com.ktjiaoyu.ktmall.servlet.api;

import com.alibaba.fastjson.JSON;
import com.ktjiaoyu.ktmall.entity.enums.Address;
import com.ktjiaoyu.ktmall.service.impl.AddressService;
import com.ktjiaoyu.ktmall.service.impl.impl.AddressServiceImpl;
import com.ktjiaoyu.ktmall.utils.R;
import com.ktjiaoyu.ktmall.utils.RedisUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

@WebServlet("/api/address/*")
public class AddressServlet extends HttpServlet {
    AddressService addressService = new AddressServiceImpl();
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("utf-8");
        response.setCharacterEncoding("utf-8");
        response.setContentType("application/json;charset=UTF-8");
        String path = request.getPathInfo();
        PrintWriter out = response.getWriter();
        //获取标识
        String opr = request.getParameter("opr");
        R result = null;
        //获取请求头携带的token
        String userId = RedisUtil.getUserIdFromToken(request);
        if ("list".equals(opr)){
            List<Address> addressList = addressService.findByUserId(userId);
            result = R.ok().data(addressList);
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

        String path = request.getPathInfo();
        PrintWriter out = response.getWriter();
        //获取标识
        String opr = request.getParameter("opr");
        R result = null;
        //获取请求头携带的token
        String userId = RedisUtil.getUserIdFromToken(request);
        if ("add".equals(opr)){
            Address address = JSON.parseObject(sb.toString(), Address.class);
            System.out.println(address);
            address.setUserId(userId);
            int rows = addressService.insert(address);
            result = rows>0 ? R.ok() : R.fail("保存失败");
        } else if ("delete".equals(opr)) {
            String id = request.getParameter("id");
            int row = addressService.delete(id);
            result = row>0 ? R.ok() : R.fail("删除失败");
        } else if ("update".equals(opr)) {
            Address address =JSON.parseObject(sb.toString(),Address.class);
            address.setUserId(userId);
            int row = addressService.update(address);
            result = row>0 ? R.ok() : R.fail("更新失败");        }
        out.print(JSON.toJSONString(result));
        out.flush();
        out.close();
    }
}
