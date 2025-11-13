/**
 * Copyright (c) 2024,  科泰集团教研团队
 * 版权所有，请勿侵权
 */
package com.ktjiaoyu.ktmall.utils;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.Part;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 * 请求相关工具类
 * @author 科泰集团教研团队
 * @createTime 2024-4-17 20:49:54
 * @lastModify 2024-4-17 20:49:54
 * @version 1.0.0
 */
public class RequestUtil {

    // 图片扩展名白名单列表
    public final static String[] ALLOW_IMG_EXT =
            new String[]{ ".jpg", ".jpeg", ".png", ".gif", ".bmp"};

    /**
     * 转换长整数参数
     * @param request
     * @param name
     * @param defaultVal
     * @return
     */
    public static Long parseLong(HttpServletRequest request, String name, Long defaultVal){
        String value = request.getParameter(name);
        if(value != null && !value.trim().isEmpty()){
            try {
                // 如果值非空，尝试转为长整型
                return Long.parseLong(value.trim());
            }catch (Exception e){}
        }
        // 如果转换失败返回默认值
        return defaultVal;
    }

    /**
     * 转换整数参数
     * @param request
     * @param name
     * @param defaultVal
     * @return
     */
    public static Integer parseInt(HttpServletRequest request, String name, Integer defaultVal){
        String value = request.getParameter(name);
        if(value != null && !value.trim().isEmpty()){
            try {
                // 如果值非空，尝试转为整型
                return Integer.parseInt(value.trim());
            }catch (Exception e){}
        }
        // 如果转换失败返回默认值
        return defaultVal;
    }

    /**
     * 按指定格式转换日期参数
     * @param request
     * @param name
     * @param defaultVal
     * @param dateFormat
     * @return
     */
    public static Date parseDate(HttpServletRequest request, String name, Date defaultVal,
                                 String dateFormat){
        String value = request.getParameter(name);
        SimpleDateFormat sdf = new SimpleDateFormat(dateFormat);
        if(value != null){
            try {
                return sdf.parse(value);
            }catch (Exception e){}
        }
        return defaultVal;
    }

    /**
     * 从request请求中读取指定的文件保存到指定的路径
     * @param request
     * @param name
     * @param uploadPath
     * @param allowExtensions
     * @return
     * @throws IOException
     * @throws ServletException
     */
    public static String uploadFileTo(HttpServletRequest request, String name,
                                      String uploadPath, String...allowExtensions)
            throws IOException, ServletException {
        Part filePart = request.getPart(name);
        if(filePart != null && filePart.getSize() > 0){
            List<String> allowExtensionList = Arrays.asList(allowExtensions);
            // 获取提交文件的原始名称
            String oldFileName = filePart.getSubmittedFileName();
            // 保存扩展名
            String extension = oldFileName.substring(oldFileName.lastIndexOf("."));
            // 判断时扩展名转换为小写
            if(allowExtensionList.size() > 0){
                if(extension == null || !allowExtensionList.contains(extension.toLowerCase())){
                    // 如果不包含此扩展名，说明非正常文件
                    throw new IllegalArgumentException("上传文件["+name+"]仅支持" + allowExtensionList + "类型。");
                }
            }
            // 获取保存路径的真实文件夹位置
            String rootPath = request.getServletContext().getRealPath(uploadPath);
            // 判断文件夹是否存在
            File rootFile = new File(rootPath);
            // 注意，如果父目录不存在，则报异常
            if(!rootFile.exists()){
                // 一定要用mkdirs创建，避免多级目录报错
                rootFile.mkdirs();
            }
            // 原始名称容易出现重复，我们可以通过UUID生成随机文件名
            String newFileName = UUID.randomUUID().toString() +
                    oldFileName.substring(oldFileName.lastIndexOf("."));
            // 拼接文件保存的位置
            String savePath = rootPath + File.separator + newFileName;
            // 将文件写入本地磁盘（项目发布路径）
            filePart.write(savePath);
            // 返回相对路径
            return uploadPath + "/" + newFileName;
        }else{
            // 没有上传文件，返回null
            return null;
        }
    }


    /**
     * 读取POST请求体内容为字符串
     */
    public static String readBody(HttpServletRequest request) {
        StringBuilder sb = new StringBuilder();
        try {
            String encoding = request.getCharacterEncoding() != null ? request.getCharacterEncoding() : "UTF-8";
            // 使用输入流读取post请求body内容
            InputStream is = request.getInputStream();
            byte[] buffer = new byte[1024];
            int len;
            while ((len = is.read(buffer)) != -1) {
                sb.append(new String(buffer, 0,  len, encoding));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return sb.toString();
    }

}
