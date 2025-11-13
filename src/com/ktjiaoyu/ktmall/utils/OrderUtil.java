package com.ktjiaoyu.ktmall.utils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

public class OrderUtil {
    private static final int MAX_SEQUENCE=999999;
    private static final String DATE_FORMAT = "yyyyMMddHHmmssSSS";
    private static AtomicInteger sequence = new AtomicInteger(0);
    private static String lastTimestamp="";
    public static synchronized String generate(){
        String timesTamp = new SimpleDateFormat(DATE_FORMAT).format(new Date());
        if (!timesTamp.equals(lastTimestamp)){
            sequence.set(0);
            lastTimestamp = timesTamp;
        }
        int currentSequence = sequence.incrementAndGet();
        if (currentSequence>MAX_SEQUENCE){
            try{
                Thread.sleep(1);
                return generate();
            }catch (InterruptedException e){
                Thread.currentThread().interrupt();
            }
        }
        String sequenceStr = String.format("%06d",currentSequence);
        String randomStr = String.format("%04d",new Random().nextInt(9999));
        String orderNumber = timesTamp + sequenceStr + randomStr;
        return orderNumber;
    }

    public static void main(String[] args) {
        for (int i = 0 ;i<10;i++){
            System.out.println("generate orderNumber = "+generate());
        }
    }
}
