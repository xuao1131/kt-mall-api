package com.ktjiaoyu.ktmall.servlet.api;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.ktjiaoyu.ktmall.entity.enums.Cart;
import com.ktjiaoyu.ktmall.service.impl.CartService;
import com.ktjiaoyu.ktmall.service.impl.impl.CartServiceImpl;
import com.ktjiaoyu.ktmall.utils.R;
import com.ktjiaoyu.ktmall.utils.RedisUtil;
import com.ktjiaoyu.ktmall.utils.RequestUtil;
import com.ktjiaoyu.ktmall.vo.CartVO;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@WebServlet(name = "CartServlet", urlPatterns = "/api/cart")
public class CartServlet extends HttpServlet {
    private CartService cartService = new CartServiceImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json;charset=utf-8");
        PrintWriter out = response.getWriter();
        R result = null;
        String opr = request.getParameter("opr");
        if (opr == null) {
            opr = "";
        }
        String userId = RedisUtil.getUserIdFromToken(request);
        switch (opr) {
            case "list":
                result = doGetCartList(userId);
                break;
            case "items":
                String idsStr = request.getParameter("ids");
                if (idsStr != null && !idsStr.isEmpty()) {
                    List<String> ids = Arrays.stream(idsStr.split(",")).collect(Collectors.toList());
                    result = R.ok().data(cartService.getItemById(ids));
                } else {
                    result = R.fail().msg("参数ids不能为空");
                }
                break;
            default:
                result = R.fail().msg("未知操作");
        }
        out.print(JSON.toJSONString(result));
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
        if (opr == null) opr = "";
        String userId = RedisUtil.getUserIdFromToken(request);

        String body = null;
        try {
            body = RequestUtil.readBody(request);
        } catch (Exception e) {
            body = readRequestBody(request);
        }

        JSONObject params = null;
        if (body != null && !body.isEmpty()) {
            params = JSON.parseObject(body);
        } else {
            params = new JSONObject();
        }

        switch (opr) {
            case "add":
                result = doAddToCart(userId, params);
                break;
            case "remove":  // 新增删除操作
                result = doRemoveItem(request);
                break;
            case "batchRemove":  // 新增批量删除操作
                result = doBatchRemoveItems(userId, params);
                break;
            case "updateSelection":  // 更新商品选中状态
                result = doUpdateSelection(userId, params);
                break;
            case "update":           //购物车商品数量更改
                result = doUpdateItem(userId, params);
                break;
            default:
                result = R.fail().msg("未知操作");
        }
        out.print(JSON.toJSONString(result));
        out.flush();
        out.close();
    }

    // 备用方法：如果RequestUtil不存在
    private String readRequestBody(HttpServletRequest request) {
        try {
            StringBuilder sb = new StringBuilder();
            BufferedReader reader = request.getReader();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            return sb.toString();
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    private R doGetCartList(String userId) {
        List<CartVO> cartList = cartService.getCartList(userId);
        return R.ok().data(cartList);
    }

    private R doAddToCart(String userId, JSONObject params) {
        String productId = params.getString("productId");
        Integer quantity = params.getInteger("quantity");
        if (productId == null || quantity == null || quantity <= 0) {
            return R.fail().msg("参数错误");
        }
        String cartId = cartService.addToCart(userId, productId, quantity);
        return cartId != null ? R.ok().data(cartId).msg("添加成功")
                : R.fail().msg("添加失败");
    }

    // 新增删除方法
    private R doRemoveItem(HttpServletRequest request) {
        String id = request.getParameter("id");
        if (id == null || id.isEmpty()) {
            return R.fail().msg("参数错误");
        }
        boolean success = cartService.removeItem(id);
        return success ? R.ok().msg("删除成功") : R.fail().msg("删除失败");
    }

    // 新增批量删除方法
    private R doBatchRemoveItems(String userId, JSONObject params) {
        List<String> cartId = params.getJSONArray("ids").toJavaList(String.class);
        if (cartId == null || cartId.isEmpty()) {
            return R.fail().msg("参数错误");
        }
        if (cartId.isEmpty()) {
            return R.fail().msg("请选择要删除的商品");
        }

        boolean success = cartService.removeItems(cartId, userId);
        return success ? R.ok().msg("批量删除成功") : R.fail().msg("批量删除失败");
    }

    // 更新商品选中状态
    private R doUpdateSelection(String userId, JSONObject params) {
        // 修复：使用前端实际发送的参数名 "ids"
        List<String> cartIds = null;
        if (params.containsKey("ids")) {
            cartIds = params.getJSONArray("ids").toJavaList(String.class);
        }

        // 修复：处理布尔值 selected
        Integer selected = null;
        Object selectedObj = params.get("selected");
        if (selectedObj != null) {
            if (selectedObj instanceof Boolean) {
                selected = (Boolean) selectedObj ? 1 : 0;
            } else if (selectedObj instanceof Integer) {
                selected = (Integer) selectedObj;
            }
        }

        // 参数验证
        if (cartIds == null || cartIds.isEmpty()) {
            return R.fail().msg("请选择要更新的商品");
        }

        if (selected == null) {
            return R.fail().msg("selected参数不能为空");
        }

        // 验证selected值只能是0或1
        if (selected != 0 && selected != 1) {
            return R.fail().msg("selected参数值必须为0或1");
        }

        try {
            boolean success = cartService.batchUpdateSelected(cartIds, userId, selected);
            return success ? R.ok().msg("更新成功") : R.fail().msg("更新失败");
        } catch (Exception e) {
            e.printStackTrace();
            return R.fail().msg("服务器内部错误");
        }
    }

    //更新购物车信息
    private R doUpdateItem(String userId, JSONObject params) {
        String id=params.getString("id");
        Integer quantity = params.getInteger("quantity");
        if (quantity == null || quantity <= 0) {
            return R.fail().msg("参数错误");
        }
        Cart cart = new Cart();
        cart.setUserId(userId);
        cart.setId(id);
        cart.setQuantity(quantity);
        int row = cartService.update(cart);
        return row > 0 ? R.ok().data(row).msg("修改成功")
                : R.fail().msg("修改失败");
    }
}