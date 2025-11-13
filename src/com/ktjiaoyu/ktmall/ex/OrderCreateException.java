package com.ktjiaoyu.ktmall.ex;

public class OrderCreateException extends Exception{
    public OrderCreateException(){
    }
    public OrderCreateException(String message){
        super(message);
    }
    public OrderCreateException(Throwable cause){
        super(cause);
    }
}
