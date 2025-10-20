package com.createCode.bean;

import com.createCode.utils.PropertiesUtils;

public class Constants {

    public static String AUTHOR_COMMENT;

    public static Boolean IGNORE_TABLE_PREFIX;

    public static String SUFFIX_BEAN_PARAM;

    public static String SUFFIX_BEAN_QUERY_FUZZY;

    public static String SUFFIX_BEAN_QUERY_TIME_START;

    public static String SUFFIX_BEAN_QUERY_TIME_END;

    public static String SUFFIX_MAPPERS;

    //    需要忽略的属性
    public static String IGNORE_BEAN_TOJSON_FIELD;

    public static String IGNORE_BEAN_TOJSON_EXPRESSION;

    public static String IGNORE_BEAN_CLASS;

    //    日期格式的序列化
    public static String BEAN_DATA_FORMAT_EXPRESSION;

    public static String BEAN_DATA_FORMAT_CLASS;

    //    日期格式的反序列化
    public static String BEAN_DATA_UNFORMAT_EXPRESSION;

    public static String BEAN_DATA_UNFORMAT_CLASS;

    private static String PATH_JAVA = "java";

    private static String PATH_RESORCES = "resources";

    public static String PRIVATE = "private ";

    public static String PATH_BASE;

    public static String PACKAGE_BASE;

    public static String PATH_PO;

    public static String PACKAGE_PO;

    public static String PATH_UTILS;

    public static String PACKAGE_UTILS;

    public static String PACKAGE_ENUMS;

    public static String PATH_ENUMS;

    public static String PACKAGE_QUERY;

    public static String PATH_QUERY;

    public static String PACKAGE_MAPPERS;

    public static String PATH_MAPPERS;

    public static String PATH_MAPPERS_XML;

    public static String PACKAGE_SERVICE;

    public static String PATH_SERVICE;

    public static String PACKAGE_SERVICE_IMPL;

    public static String PATH_SERVICE_IMPL;

    public static String PACKAGE_VO;

    public static String PATH_VO;

    public static String PACKAGE_EXCEPTION;

    public static String PATH_EXCEPTION;

    public static String PACKAGE_CONTROLLER;

    public static String PATH_CONTROLLER;

    static {

        AUTHOR_COMMENT = PropertiesUtils.getString("author.comment");

        IGNORE_BEAN_TOJSON_FIELD = PropertiesUtils.getString("ignore.bean.toJson.filed");

        IGNORE_BEAN_TOJSON_EXPRESSION = PropertiesUtils.getString("ignore.bean.toJson.expression");

        IGNORE_BEAN_CLASS = PropertiesUtils.getString("ignore.bean.toJson.class");

        BEAN_DATA_FORMAT_EXPRESSION = PropertiesUtils.getString("bean.data.format.expression");

        BEAN_DATA_FORMAT_CLASS = PropertiesUtils.getString("bean.data.format.class");

        BEAN_DATA_UNFORMAT_EXPRESSION = PropertiesUtils.getString("bean.data.unFormat.expression");

        BEAN_DATA_UNFORMAT_CLASS = PropertiesUtils.getString("bean.data.unFormat.class");

        IGNORE_TABLE_PREFIX = Boolean.valueOf(PropertiesUtils.getString("ignore.table.prefix"));

        SUFFIX_BEAN_PARAM = PropertiesUtils.getString("suffix.bean.param");

        PACKAGE_BASE = PropertiesUtils.getString("package.base");

        //PO
        PACKAGE_PO = PACKAGE_BASE + "." + PropertiesUtils.getString("package.po");

        PACKAGE_QUERY = PACKAGE_BASE + "." + PropertiesUtils.getString("package.query");

        PACKAGE_VO = PACKAGE_BASE + "." + PropertiesUtils.getString("package.vo");

        PACKAGE_UTILS = PACKAGE_BASE + "." + PropertiesUtils.getString("package.utils");

        PACKAGE_ENUMS = PACKAGE_BASE + "." + PropertiesUtils.getString("package.enums");

        PACKAGE_EXCEPTION = PACKAGE_BASE + "." + PropertiesUtils.getString("package.exception");

        PACKAGE_MAPPERS = PACKAGE_BASE + "." + PropertiesUtils.getString("package.mappers");

        PACKAGE_SERVICE = PACKAGE_BASE + "." + PropertiesUtils.getString("package.service");

        PACKAGE_SERVICE_IMPL = PACKAGE_BASE + "." + PropertiesUtils.getString("package.service.impl");

        PACKAGE_CONTROLLER = PACKAGE_BASE + "." + PropertiesUtils.getString("package.controller");

        PATH_BASE = PropertiesUtils.getString("path.base");

//        PATH_BASE = PATH_BASE + PATH_JAVA + "/" + PACKAGE_BASE.replace(".", "/");

        PATH_BASE = PATH_BASE + PATH_JAVA;

        PATH_PO = PATH_BASE + "/" + PACKAGE_PO.replace(".", "/");

        PATH_QUERY = PATH_BASE + "/" + PACKAGE_QUERY.replace(".", "/");

        PATH_VO = PATH_BASE + "/" + PACKAGE_VO.replace(".", "/");

        PATH_UTILS = PATH_BASE + "/" + PACKAGE_UTILS.replace(".", "/");

        PATH_EXCEPTION = PATH_BASE + "/" + PACKAGE_EXCEPTION.replace(".", "/");

        PATH_ENUMS = PATH_BASE + "/" + PACKAGE_ENUMS.replace(".", "/");

        PATH_MAPPERS = PATH_BASE + "/" + PACKAGE_MAPPERS.replace(".", "/");

        SUFFIX_BEAN_QUERY_FUZZY = PropertiesUtils.getString("suffix.bean.query.fuzzy");

        SUFFIX_BEAN_QUERY_TIME_START = PropertiesUtils.getString("suffix.bean.query.time.start");

        SUFFIX_BEAN_QUERY_TIME_END = PropertiesUtils.getString("suffix.bean.query.time.end");

        SUFFIX_MAPPERS = PropertiesUtils.getString("suffix.mappers");

        PATH_MAPPERS_XML = PropertiesUtils.getString("path.base") + PATH_RESORCES + "/" + PACKAGE_MAPPERS.replace(".", "/");

        PATH_SERVICE = PATH_BASE + "/" + PACKAGE_SERVICE.replace(".", "/");

        PATH_SERVICE_IMPL = PATH_BASE + "/" + PACKAGE_SERVICE_IMPL.replace(".", "/");

        PATH_CONTROLLER = PATH_BASE + "/" + PACKAGE_CONTROLLER.replace(".", "/");

    }

    /**
     * 包含的SQL类型
     */
    public final static String[] SQL_DATE_TIME_TYPES = new String[]{"datetime", "timestamp"};

    public final static String[] SQL_DATE_TYPES = new String[]{"date"};

    public static final String[] SQL_DECIMAL_TYPE = new String[]{"decimal", "double", "float"};

    public static final String[] SQL_STRING_TYPE = new String[]{"char", "varchar", "text", "mediumtext", "longtext"};

    //Integer
    public static final String[] SQL_INTEGER_TYPE = new String[]{"int", "tinyint"};

    //Long
    public static final String[] SQL_LONG_TYPE = new String[]{"bigint"};

    public static void main(String[] args) {
        System.out.println(PACKAGE_UTILS);
        System.out.println(PATH_MAPPERS_XML);
    }
}
