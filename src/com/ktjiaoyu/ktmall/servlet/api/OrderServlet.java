package com.ktjiaoyu.ktmall.servlet.api;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.ktjiaoyu.ktmall.entity.enums.Order;
import com.ktjiaoyu.ktmall.entity.enums.OrderItem;
import com.ktjiaoyu.ktmall.ex.OrderCreateException;
import com.ktjiaoyu.ktmall.service.impl.OrderService;
import com.ktjiaoyu.ktmall.service.impl.impl.OrderServiceImpl;
import com.ktjiaoyu.ktmall.utils.R;
import com.ktjiaoyu.ktmall.utils.RedisUtil;
import com.ktjiaoyu.ktmall.utils.RequestUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@WebServlet(name="orderServlet",urlPatterns="/api/order")
public class OrderServlet extends HttpServlet {
    private final OrderService orderService = new OrderServiceImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json;charset=utf-8");
        PrintWriter out = resp.getWriter();
        R result = null;
        String opr = req.getParameter("opr");
        if(opr == null) opr = "";
        String userId = RedisUtil.getUserIdFromToken(req);

        switch (opr) {
            case "detail": //支付页面需要订单详情信息
                result = doGetOrderDetail(req,userId);
                break;
            case "list":
                result = doGetOrderList(req, userId);
                break;
            case "stats":
                result = doGetOrderStats(userId);
                break;

            default:
                result = R.fail().msg("未知操作！");
        }
        out.print(JSON.toJSONString(result));
        out.flush();
        out.close();
    }
    private R doGetOrderList(HttpServletRequest req, String userId) {
        // 验证登录状态
        if (userId == null || userId.trim().isEmpty()) {
            return R.fail().msg("用户未登录！");
        }

        try {
            // 获取请求参数
            String status = req.getParameter("status");
            String keyword = req.getParameter("keyword");
            String timeRange = req.getParameter("timeRange");
            int page = getIntParameter(req, "page", 1);
            int pageSize = getIntParameter(req, "pageSize", 10);

            // 查询订单列表
            List<Order> orders = orderService.findOrdersByUserId(userId, status, keyword, timeRange, page, pageSize);
            int total = orderService.getOrderCountByUserId(userId, status, keyword, timeRange);

            // 构建返回数据
            JSONObject data = new JSONObject();
            data.put("items", orders != null ? orders : new ArrayList<>());
            data.put("total", total);
            data.put("page", page);
            data.put("pageSize", pageSize);

            return R.ok().data(data).msg("订单列表查询成功");
        } catch (Exception e) {
            e.printStackTrace();
            return R.fail().msg("获取订单列表失败：" + e.getMessage());
        }
    }

    private R doGetOrderStats(String userId) {
        if (userId == null || userId.trim().isEmpty()) {
            return R.fail().msg("用户未登录！");
        }

        try {
            Map<String, Integer> stats = orderService.getOrderStats(userId);
            return R.ok().data(stats).msg("订单统计查询成功");
        } catch (Exception e) {
            e.printStackTrace();
            return R.fail().msg("获取订单统计失败：" + e.getMessage());
        }
    }

    private R doGetOrderDetail(HttpServletRequest req,String userId){
        String orderNumber = req.getParameter("orderNumber");
        if(orderNumber == null || orderNumber.trim().isEmpty()){
            return R.fail().msg("订单号不能为空！");
        }
        Order order = orderService.getOrderDetail(orderNumber);
        if(order != null){
            // 验证订单是否属于当前用户
            if (!order.getUserId().equals(userId)) {
                return R.fail().msg("无权查看此订单！");
            }
            return R.ok().data(order);
        }else {
            return R.fail().msg("订单不存在！");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("utf-8");
        resp.setContentType("application/json;charset=utf-8");
        PrintWriter out = resp.getWriter();
        R result = null;
        String opr = req.getParameter("opr");
        if(opr == null) opr = "";
        String userId = RedisUtil.getUserIdFromToken(req);
        String body = RequestUtil.readBody(req);
        JSONObject params = null;
        if(body != null && !body.isEmpty()){
            params = JSON.parseObject(body);
        }else {
            params = new JSONObject();
        }
        switch (opr) {
            case "create":
                result = doCreateOrder(userId,params);
                break;
            case "cancel":
                result = doCancelOrder(userId,req);
                break;
            case "confirm": // 确认收货
                result = doConfirmReceive(userId, req);
                break;
            case "delete": // 删除订单
                result = doDeleteOrder(userId, req);
                break;
            default:
                result = R.fail().msg("未知操作！");
        }
        out.print(JSON.toJSONString(result));
        out.flush();
        out.close();
    }

    private R doDeleteOrder(String userId, HttpServletRequest req) {
        String orderNumber = req.getParameter("orderNumber");
        if(orderNumber == null || orderNumber.trim().isEmpty()){
            return R.fail().msg("订单号不能为空！");
        }
        try{
            orderService.deleteOrder(orderNumber);
            return R.ok().msg("订单删除成功！");
        }catch (Exception e){
            e.printStackTrace();
            return R.fail().msg("订单删除失败："+e.getMessage());
        }
    }

    private R doConfirmReceive(String userId, HttpServletRequest req) {
        String orderNumber = req.getParameter("orderNumber");
        if(orderNumber == null || orderNumber.trim().isEmpty()){
            return R.fail().msg("订单号不能为空！");
        }
        try{
            orderService.confirmReceiveOrder(orderNumber, userId);
            return R.ok().msg("确认收货成功！");
        }catch (Exception e){
            e.printStackTrace();
            return R.fail().msg("确认收货失败："+e.getMessage());
        }
    }

    private R doCancelOrder(String userId, HttpServletRequest req) {
        String orderNumber = req.getParameter("orderNumber");
        if(orderNumber == null || orderNumber.trim().isEmpty()){
            return R.fail().msg("订单号不能为空！");
        }
        try{
            orderService.cancelOrder(orderNumber, userId);
            return R.ok().msg("订单取消成功！");
        }catch (Exception e){
            e.printStackTrace();
            return R.fail().msg("订单取消失败："+e.getMessage());
        }
    }


    private R doCreateOrder(String userId,JSONObject params){
        try{
            if (userId == null || userId.trim().isEmpty()){
                return R.fail().msg("用户未登录！");
            }
            String addressId = params.getString("addressId");
            if(addressId == null){
                return R.fail().msg("收货地址不能为空！");
            }
            String remark = params.getString("remark");
            List<OrderItem> items = new ArrayList<>();
            if(!params.containsKey("items")||
                    params.getJSONArray("items").isEmpty()){
                return R.fail().msg("订单商品不能为空！");
            }
            JSONArray itemsArray = params.getJSONArray("items");
            for (int i = 0; i < itemsArray.size(); i++) {
                JSONObject itemJson = itemsArray.getJSONObject(i);
                String productId = itemJson.getString("productId");
                Integer quantity = itemJson.getInteger("quantity");
                String cartId = itemJson.getString("cartId");
                if(productId == null || quantity == null || quantity <= 0){
                    return R.fail().msg("商品信息不完整或数量无效！");
                }
                //构建购物商品信息
                OrderItem item = new OrderItem();
                item.setProductId(productId);
                item.setCartId(cartId);
                item.setQuantity(quantity);
                items.add(item);
            }
            //设置订单信息
            Order order = new Order();
            order.setUserId(userId);
            order.setAddressId(addressId);
            order.setRemark(remark);
            //调用创建订单业务方法，只要没有异常，则表示成功
            orderService.createOrder(order,items,remark);
            JSONObject data = new JSONObject();
            data.put("orderNumber", order.getOrderNumber());
            return R.ok().data(data).msg("创建订单成功！");
        }catch (OrderCreateException e){
            e.printStackTrace();
            //如果是订单异常，则返回订单错误信息
            return R.fail().msg(e.getMessage());
        }catch (Exception e){
            e.printStackTrace();
            //其他为未知异常
            return R.fail().msg("创建订单出现未知异常："+e.getMessage());
        }
    }

    // 辅助方法：获取整数参数
    private int getIntParameter(HttpServletRequest req, String paramName, int defaultValue) {
        String value = req.getParameter(paramName);
        if (value != null && !value.trim().isEmpty()) {
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException e) {
                // 忽略格式错误，使用默认值
            }
        }
        return defaultValue;
    }
}
