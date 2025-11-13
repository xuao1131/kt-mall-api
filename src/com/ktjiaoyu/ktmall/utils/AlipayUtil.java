package com.ktjiaoyu.ktmall.utils;

import com.alipay.api.AlipayClient;
import com.alipay.api.DefaultAlipayClient;
import com.alipay.api.request.AlipayTradePagePayRequest;
import com.alipay.api.response.AlipayTradePagePayResponse;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class AlipayUtil {
    private static final Properties props = new Properties();
    private static AlipayClient alipayClient;
    static {
        try{
            InputStream is =AlipayUtil.class.getClassLoader().getResourceAsStream("alipay.properties");
            props.load(is);
            alipayClient = new DefaultAlipayClient(
                    props.getProperty("alipay.gateway"),
                    props.getProperty("alipay.app_id"),
                    props.getProperty("alipay.merchant_private_key"),
                    props.getProperty("alipay.format"),
                    props.getProperty("alipay.charset"),
                    props.getProperty("alipay.alipay_public_key"),
                    props.getProperty("alipay.sign_type")
            );
        }catch (IOException e){
            e.printStackTrace();
        }
    }
    public static Properties getProps(){
        return props;
    }
    public static String generatePayUrl(String orderNumber,String totalAmount,String subject){
        try{
            AlipayTradePagePayRequest request = new AlipayTradePagePayRequest();
            request.setNotifyUrl(props.getProperty("alipay.notify_url"));
            request.setReturnUrl(props.getProperty("alipay.return_url"));
            String bizContent = String.format(
                    "{" +
                            "\"out_trade_no\":\"%s\"," +
                            "\"product_code\":\"FAST_INSTANT_TRADE_PAY\"," +
                            "\"total_amount\":\"%s\"," +
                            "\"subject\":\"%s\"" +
                            "}",
                    orderNumber,totalAmount,subject
            );
            request.setBizContent(bizContent);
            AlipayTradePagePayResponse response = alipayClient.pageExecute(request);
            if (response.isSuccess()){
                return response.getBody();
            }
        }catch (Exception e){
            e.printStackTrace();
        }
        return null;
    }
}
