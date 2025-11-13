package com.ktjiaoyu.ktmall.servlet.api;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.ktjiaoyu.ktmall.entity.enums.Order;
import com.ktjiaoyu.ktmall.entity.enums.enums.OrderStatus;
import com.ktjiaoyu.ktmall.service.impl.OrderService;
import com.ktjiaoyu.ktmall.service.impl.impl.OrderServiceImpl;
import com.ktjiaoyu.ktmall.utils.AlipayUtil;
import com.ktjiaoyu.ktmall.utils.R;
import com.ktjiaoyu.ktmall.utils.RequestUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;

@WebServlet("/api/payment")
public class PaymentServlet extends HttpServlet {
    private OrderService orderService = new OrderServiceImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json;charset=utf-8");
        PrintWriter out = response.getWriter();
        R result = R.fail().msg("不支持的操作");
        out.println(JSON.toJSONString(result));
        out.flush();
        out.close();
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("utf-8");
        response.setContentType("application/json;charset=utf-8");
        PrintWriter out = response.getWriter();
        R result = null;
        String opr = request.getParameter("opr");
        if (opr == null){
            opr = "";
        }
        String body = RequestUtil.readBody(request);
        JSONObject params = JSON.parseObject(body);
        switch (opr){
            case "create":
                result = doCreatePayment(params);
                break;
            default:
                result = R.fail().msg("未知操作");
        }
        out.println(JSON.toJSONString(result));
        out.flush();
        out.close();
    }
    private R doCreatePayment(JSONObject params){
        try {
            String orderId = params.getString("orderId");
            String paymentMethod = params.getString("paymentMethod");
            if (orderId == null || orderId.trim().isEmpty()){
                return R.fail().msg("订单号不能为空");
            }
            if (!"alipay".equals(paymentMethod)){
                return R.fail().msg("暂不支持该支付方式");
            }
            //获取订单信息
            Order order = orderService.getOrderDetail(orderId);
            if (order == null){
                return R.fail().msg("订单不存在");
            }
            if (order.getStatus() != OrderStatus.WAIT_PAY){
                return R.fail().msg("订单状态不正确");
            }
            //生成支付宝页面url
            String payUrl= AlipayUtil.generatePayUrl(
                    order.getOrderNumber(),
                    order.getActualAmount().toString(),
                    "科泰购订单-" + order.getOrderNumber()
            );
            if(payUrl != null){
                JSONObject date=new JSONObject();
                date.put("payUrl",payUrl);
                return R.ok().data(date);
            }else {
                return R.fail().msg("创建支付订单失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return  R.fail().msg("创建订单时发生错误");
        }
    }
}
