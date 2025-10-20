package com.createCode.utils;

/**
 * 转换首字母大写
 */
public class StringUtils {

    /**
     * convert First uppercase
     * @param filed
     * @return
     */
    public static String upperCaseFirstLetter(String filed) {
        if (org.apache.commons.lang3.StringUtils.isEmpty(filed)) {
            return filed;
        }
        return filed.substring(0, 1).toUpperCase() + filed.substring(1);
    }

    /**
     * convert First lowercase
     * @param filed
     * @return
     */
    public static String lowerCaseFirstLetter(String filed) {
        if (org.apache.commons.lang3.StringUtils.isEmpty(filed)) {
            return filed;
        }
        return filed.substring(0, 1).toLowerCase() + filed.substring(1);
    }

    public static void main(String[] args) {
        System.out.println(lowerCaseFirstLetter("Company"));
        System.out.println(upperCaseFirstLetter("company"));
    }

}
