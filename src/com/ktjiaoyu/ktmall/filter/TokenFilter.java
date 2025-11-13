package com.ktjiaoyu.ktmall.filter;

import com.alibaba.fastjson.JSON;
import com.ktjiaoyu.ktmall.utils.R;
import com.ktjiaoyu.ktmall.utils.RedisUtil;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class TokenFilter implements Filter {
    private static final Set<String> PUBLIC_URIS = new HashSet<>(Arrays.asList(
       "/api/product",
       "/api/category",
       "/api/payment/notify"
    ));
    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
    }

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {
        HttpServletRequest request=(HttpServletRequest) servletRequest;
        HttpServletResponse response=(HttpServletResponse) servletResponse;
        response.setContentType("application/json;charset=UTF-8");
        String requestURI = request.getRequestURI();
        //检查请求是否在白名单中
        for (String publicUri:PUBLIC_URIS){
            if (requestURI.startsWith(request.getContextPath()+publicUri)){
                filterChain.doFilter(request,response);
                return;
            }
        }
        String opr=request.getParameter("opr");
        //特殊处理UserServlet,只有登录和注册操作不需要token
        if (requestURI.startsWith(request.getContextPath()+"/api/user")){

            if ("login".equals(opr)||"register".equals(opr)){
                filterChain.doFilter(request,response);
                return;
            }
        }
        //其他所有请求都需要验证Token
        String userId = RedisUtil.getUserIdFromToken(request);
        if (userId==null){
            PrintWriter out = response.getWriter();
            System.out.println(requestURI+"?opr="+opr+",请求鉴权失败！");
            R result= R.fail().code(401).msg("未登录，请先登录");
            out.print(JSON.toJSONString(result));
            out.flush();
            out.close();
            return;
        }
        //用户存在，只要验证通过就续期，避免到时间就直接过期（与session机制类似）
        RedisUtil.refreshToken(request,1800);
        filterChain.doFilter(request,response);
    }

    @Override
    public void destroy() {
    }
}
