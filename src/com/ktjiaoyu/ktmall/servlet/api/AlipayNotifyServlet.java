package com.ktjiaoyu.ktmall.servlet.api;

import com.alipay.api.AlipayApiException;
import com.alipay.api.internal.util.AlipaySignature;
import com.ktjiaoyu.ktmall.entity.enums.Order;
import com.ktjiaoyu.ktmall.entity.enums.enums.OrderStatus;
import com.ktjiaoyu.ktmall.service.impl.OrderService;
import com.ktjiaoyu.ktmall.service.impl.impl.OrderServiceImpl;
import com.ktjiaoyu.ktmall.utils.AlipayUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.*;

@WebServlet("/api/payment/notify")
public class AlipayNotifyServlet extends HttpServlet {
    private OrderService orderService=new OrderServiceImpl();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("utf-8");
        response.setCharacterEncoding("utf-8");
        response.setContentType("application/json/charset=utf-8");
        PrintWriter out = response.getWriter();
        try {
            Map<String,String> params =new HashMap<String,String>();
            Map<String,String[]> requestParams = request.getParameterMap();
            for (Iterator<String> iter=requestParams.keySet().iterator();iter.hasNext();){
                String name = iter.next();
                String[] values = requestParams.get(name);
                String valueStr = "";
                for (int i=0;i< values.length;i++){
                    valueStr=(i== values.length-1)?valueStr+values[i]:valueStr+values[i]+",";
                }
                System.out.println(name+"="+valueStr);
                params.put(name,valueStr);
            }
            String outTradeNo = params.get("out_trade_no");
            String tradeNo = params.get("trade_no");
            String tradeStatus = params.get("trade_status");
            String totalAmount = params.get("total_amount");

            Properties props = AlipayUtil.getProps();
            boolean signVerified = AlipaySignature.rsaCheckV1(params,
                    props.getProperty("alipay.alipay_public_key"),
                    props.getProperty("alipay.charset"),
                    props.getProperty("alipay.sign_type"));

            if (!signVerified){
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print("fail");
                return;
            }

            Order order = orderService.getOrderDetail(outTradeNo);
            if (order == null){
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print("fail");
                return;
            }
            if (!order.getActualAmount().toString().equals(totalAmount)) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print("fail");
                return;
            }

            if ("TRADE_SUCCESS".equals(tradeStatus) || "TRADE_FINISHED".equals(tradeStatus)){
                order.setStatus(OrderStatus.WAIT_SHIP);
                order.setPayTime(new Date());
                order.setPaymentMethod("alipay");
                order.setTradeNo(tradeNo);
                boolean updated = orderService.updateOrder(order);
                if (updated){
                    out.print("success");
                }else {
                    out.print("fail");
                }
            }else {
                out.print("fail");
            }
        }catch (AlipayApiException e){
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print("fail");
        }finally {
            out.flush();
            out.close();
        }
    }
}

