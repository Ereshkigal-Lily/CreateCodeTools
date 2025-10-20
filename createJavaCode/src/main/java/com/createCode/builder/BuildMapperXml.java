package com.createCode.builder;

import com.createCode.bean.Constants;
import com.createCode.bean.FieldInfo;
import com.createCode.bean.TableInfo;
import com.createCode.utils.StringUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.text.StrBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BuildMapperXml {

    private static final Logger logger = LoggerFactory.getLogger(BuildMapper.class);

    private static final String BASE_COLUMN_LIST = "base_column_list";

    private static final String BASE_QUERY_CONDITION = "base_query_condition";

    private static final String BASE_QUERY_CONDITION_EXTEND = "base_query_condition_extend";

    private static final String QUERY_CONDITION = "query_condition";


    public static void execute(TableInfo tableInfo) {


        File folder = new File(Constants.PATH_MAPPERS_XML);
        String poClass = Constants.PACKAGE_PO + "." + tableInfo.getBeanName();

        if (!folder.exists()) {
            folder.mkdirs();
        }

        String className = tableInfo.getBeanName() + Constants.SUFFIX_MAPPERS;

        File poFile = new File(folder, className + ".xml");
        OutputStream out = null;
        OutputStreamWriter outW = null;
        BufferedWriter bw = null;

        try {
            String newLine = System.lineSeparator();
            StringBuilder insertFieldBuilder = new StringBuilder();
            StringBuilder insertPropertyBuilder = new StringBuilder();
            for (FieldInfo fieldInfo : tableInfo.getFieldList()) {
                if (fieldInfo.getAutoIncrement()) {
                    continue;
                }
                insertFieldBuilder.append(fieldInfo.getFieldName()).append(",");
                insertPropertyBuilder.append(newLine).append("\t\t\t#{item.").append(fieldInfo.getPropertyName()).append("}").append(",");
            }
            bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(poFile), "utf8"));
            bw.write("<?xml version=\"1.0\" encoding=\"UTF-8\"?>");
            bw.newLine();
            bw.write("<!DOCTYPE mapper PUBLIC \"-//mybatis.org//DTD Mapper 3.0//EN\" ");
            bw.newLine();
            bw.write("    \t\"http://mybatis.org/dtd/mybatis-3-mapper.dtd\">");
            bw.newLine();
            bw.write("<mapper namespace=\"" + Constants.PACKAGE_MAPPERS + "." + className + "\">");
            bw.newLine();
            bw.newLine();

            /*bw.write("\t<!--实体映射-->");
            String poClass = Constants.PACKAGE_PO + "." + tableInfo.getBeanName();
            bw.newLine();
            bw.write("\t<resultMap id=\"base_result_map\" type=\"" + poClass + "\">");
            bw.newLine();
            bw.newLine();*/

            tableInfo.getKeyIndexMap().entrySet();

            FieldInfo idField = null;

            //实体映射
            resultMap(tableInfo, bw, idField, poClass);
            bw.newLine();

            //通用查询列
            bw.newLine();
            searchResultSet(bw, tableInfo);

            //基础查询条件
            bw.newLine();
            bw.newLine();
            searchBaseCondition(bw, tableInfo);
            bw.newLine();

            //拓展查询条件
            bw.newLine();
            expandSearchCondition(bw, tableInfo);
            bw.newLine();

            //通用查询条件
            bw.newLine();
            generalSearchCondition(bw, tableInfo);
            bw.newLine();

            //查询列表
            bw.newLine();
            generalSearchList(bw, tableInfo);
            bw.newLine();

            //查询数量
            bw.newLine();
            selectCountMethod(bw, tableInfo);
            bw.newLine();

            //单挑插入
            bw.newLine();
            insertOneData(bw, tableInfo);
            bw.newLine();

            //插入或者更新
            bw.newLine();
            insertOrUpdate(bw, tableInfo);
            bw.newLine();

            //批量插入
            bw.newLine();
            batchInsert(bw, tableInfo, poClass, insertFieldBuilder, insertPropertyBuilder);
            bw.newLine();

            //批量插入或更新
            bw.newLine();
            batchInsertOrUpdate(bw, tableInfo, poClass, insertFieldBuilder, insertPropertyBuilder);
            bw.newLine();

            //根据主键更新或删除
            accordingToPrimaryKeyToUpdateOrDelete(bw, tableInfo, newLine, poClass);
            bw.newLine();

            bw.write("</mapper>");

            bw.flush();

        } catch (Exception e) {
            logger.error("创建Mapper--Xml失败", e);
        } finally {
            if (bw != null) {
                try {
                    bw.close();
                } catch (IOException exception) {
                    exception.printStackTrace();
                }
            }
            if (outW != null) {
                try {
                    outW.close();
                } catch (IOException exception) {
                    exception.printStackTrace();
                }
            }
            if (out != null) {
                try {
                    out.close();
                } catch (IOException exception) {
                    exception.printStackTrace();
                }
            }
        }
    }

    //实体映射
    private static void resultMap(TableInfo tableInfo, BufferedWriter bw, FieldInfo idField, String poClass) throws IOException {

        bw.write("\t<!--实体映射-->");
        bw.newLine();
        bw.write("\t<resultMap id=\"base_result_map\" type=\"" + poClass + "\">");
        bw.newLine();
        bw.newLine();

        Map<String, List<FieldInfo>> keyIndexMap = tableInfo.getKeyIndexMap();
        for (Map.Entry<String, List<FieldInfo>> entry : keyIndexMap.entrySet()) {
            if ("PRIMARY".equals(entry.getKey())) {
                List<FieldInfo> fieldInfoList = entry.getValue();
                if (fieldInfoList.size() == 1) {
                    idField = fieldInfoList.get(0);
                    break;
                }
            }
        }

        for (FieldInfo fieldInfo : tableInfo.getFieldList()) {
            bw.write("\t\t<!-- " + fieldInfo.getComment() + " -->");
            bw.newLine();
            String key = "";
            if (idField != null && fieldInfo.getPropertyName().equals(idField.getPropertyName())) {
//                    bw.write("\t\t<id column=\"id\" property=\"id\"/>");
                key = "id";
            } else {
//                    bw.write("\t\t<result column=\"id\" property=\"id\"/>");
                key = "result";
            }
            bw.write("\t\t<" + key + " column=\"" + fieldInfo.getFieldName() + "\" property=\"" + fieldInfo.getPropertyName() + "\"/>");
            bw.newLine();
        }

        bw.newLine();
        bw.write("\t</resultMap>");

    }

    //通用查询结果列
    private static void searchResultSet(BufferedWriter bw, TableInfo tableInfo) throws IOException {

        /*bw.write("\t<sql id=\"" + BASE_COLUMN_LIST + "\">");
        bw.newLine();
        StringBuilder columnBuilder = new StringBuilder();
        for (FieldInfo fieldInfo : tableInfo.getFieldList()) {
            columnBuilder.append(fieldInfo.getFieldName()).append(",");
        }
        String columnBuilderStr = columnBuilder.substring(0, columnBuilder.lastIndexOf(","));
        bw.write("\t\t" + columnBuilderStr);
        bw.newLine();
        bw.write("\t</sql>");*/

        // 1. 初始化StringBuilder并预估容量（假设每个字段平均占用20字符）
        List<FieldInfo> fieldList = tableInfo.getFieldList();
        int estimatedLength = 100 + fieldList.size() * 20; // 基础标签长度+字段部分
        StringBuilder sb = new StringBuilder(estimatedLength);
        String newLine = System.lineSeparator(); // 系统兼容换行符

        // 2. 构建起始标签
        sb.append("\t<!-- 通用查询结果列 -->")
                .append(newLine)
                .append("\t<sql id=\"")
                .append(BASE_COLUMN_LIST)
                .append("\">")
                .append(newLine)
                .append(newLine);

        // 3. 链式调用拼接字段列表
        for (int i = 0; i < fieldList.size(); i++) {
            FieldInfo field = fieldList.get(i);
            sb.append("\t\t")
                    .append(field.getFieldName())
                    .append(i < fieldList.size() - 1 ? "," : "") // 非最后字段加逗号
                    .append(newLine); // 每个字段后换行
        }
        sb.append(newLine); // 字段列表后的额外换行

        // 4. 闭合标签
        sb.append("\t</sql>");

        // 5. 一次性写入BufferedWriter
        bw.write(sb.toString());

    }

    private static void searchBaseCondition(BufferedWriter bw, TableInfo tableInfo) throws IOException {

        /*bw.write("\t<!-- 基础查询条件 -->");
        bw.newLine();
        bw.write("\t<sql id=\"" + BASE_QUERY_CONDITION + "\">");

        bw.newLine();
        bw.write("\t</sql>");*/

        List<FieldInfo> fieldList = tableInfo.getFieldList();
        int estimatedLength = 100 + fieldList.size() * 30; // 基础标签长度+字段部分
        StringBuilder sb = new StringBuilder(estimatedLength);
        String newLine = System.lineSeparator(); // 系统兼容换行符

        // 2. 构建起始标签
        sb.append("\t<!-- 基础查询条件 -->")
                .append(newLine)
                .append("\t<sql id=\"")
                .append(BASE_QUERY_CONDITION)
                .append("\">")
                .append(newLine);

        for (FieldInfo fieldInfo : tableInfo.getFieldList()) {

            String stringQuery = "";
            if (ArrayUtils.contains(Constants.SQL_STRING_TYPE, fieldInfo.getSqlType())) {
                stringQuery = " and query." + fieldInfo.getPropertyName() + "!=''";
            }
            sb.append(newLine)
                    .append("\t\t<if test=\"query.")
                    .append(fieldInfo.getPropertyName()).append(" != null").append(stringQuery).append("\">")
                    .append(newLine).append("\t\t\tand id = #{query.").append(fieldInfo.getPropertyName()).append("}")
                    .append(newLine)
                    .append("\t\t</if>");
        }
        sb.append(newLine);
        sb.append(newLine);
        sb.append("\t</sql>");
        bw.write(sb.toString());
    }

    private static void expandSearchCondition(BufferedWriter bw, TableInfo tableInfo) throws IOException {
        List<FieldInfo> fieldList = tableInfo.getFieldList();
        int estimatedLength = 100 + fieldList.size() * 30; // 基础标签长度+字段部分
        StringBuilder sb = new StringBuilder(estimatedLength);
        String newLine = System.lineSeparator(); // 系统兼容换行符

        // 2. 构建起始标签
        sb.append("\t<!-- 拓展查询条件 -->")
                .append(newLine)
                .append("\t<sql id=\"")
                .append(BASE_QUERY_CONDITION_EXTEND)
                .append("\">")
                .append(newLine);

        for (FieldInfo fieldInfo : tableInfo.getFieldExtendList()) {

            String andWhere = "";
            if (ArrayUtils.contains(Constants.SQL_STRING_TYPE, fieldInfo.getSqlType())) {
                andWhere = "and " + fieldInfo.getFieldName() + " like concat('%', #{query." + fieldInfo.getPropertyName() + "}, '%')";
            } else if (ArrayUtils.contains(Constants.SQL_DATE_TIME_TYPES, fieldInfo.getSqlType()) || ArrayUtils.contains(Constants.SQL_DATE_TYPES, fieldInfo.getSqlType())) {
                if (fieldInfo.getPropertyName().endsWith(Constants.SUFFIX_BEAN_QUERY_TIME_START)) {
                    andWhere = "<![CDATA[ and " + fieldInfo.getFieldName() + " >= str_to_date(#{query." + fieldInfo.getPropertyName() + "}, '%Y-%m-%d') ]]>";
                } else if (fieldInfo.getPropertyName().endsWith(Constants.SUFFIX_BEAN_QUERY_TIME_END)) {
                    andWhere = "<![CDATA[ and " + fieldInfo.getFieldName() + " < date_sub(str_to_date(#{query." + fieldInfo.getPropertyName() + "}, '%Y-%m-%d')," + "interval -1 day) ]]>";
                }
//                andWhere = "<![CDATA[ and " + fieldInfo.getFieldName() + ">=str_to_date(#{" + fieldInfo.getPropertyName() + "}, '%Y-%m-%d') ]]>";
            }
            sb.append(newLine)
                    .append("\t\t<if test=\"query.")
                    .append(fieldInfo.getPropertyName()).append(" != null and query.").append(fieldInfo.getPropertyName()).append(" !=''\">")
                    .append(newLine).append("\t\t\t").append(andWhere)
                    .append(newLine)
                    .append("\t\t</if>");
        }
        sb.append(newLine);
        sb.append(newLine);
        sb.append("\t</sql>");
        bw.write(sb.toString());
    }

    private static void generalSearchCondition(BufferedWriter bw, TableInfo tableInfo) throws IOException {
        List<FieldInfo> fieldList = tableInfo.getFieldList();
        int estimatedLength = 100 + fieldList.size() * 20; // 基础标签长度+字段部分
        StringBuilder sb = new StringBuilder(estimatedLength);
        String newLine = System.lineSeparator(); // 系统兼容换行符

        // 2. 构建起始标签
        sb.append("\t<!-- 通用查询条件 -->")
                .append(newLine)
                .append("\t<sql id=\"")
                .append(QUERY_CONDITION)
                .append("\">")
                .append(newLine)
                .append(newLine)
                .append("\t\t<where>")
                .append(newLine)
                .append("\t\t\t<include refid=\"").append(BASE_QUERY_CONDITION).append("\"/>")
                .append(newLine)
                .append("\t\t\t<include refid=\"").append(BASE_QUERY_CONDITION_EXTEND).append("\"/>")
                .append(newLine)
                .append("\t\t</where>")
                .append(newLine);

        sb.append(newLine);
        sb.append("\t</sql>");
        bw.write(sb.toString());
    }

    private static void generalSearchList(BufferedWriter bw, TableInfo tableInfo) throws IOException {
        List<FieldInfo> fieldList = tableInfo.getFieldList();
        int estimatedLength = 100 + fieldList.size() * 20; // 基础标签长度+字段部分
        StringBuilder sb = new StringBuilder(estimatedLength);
        String newLine = System.lineSeparator(); // 系统兼容换行符

        // 2. 构建起始标签
        sb.append("\t<!-- 查询列表 -->")
                .append(newLine)
                .append("\t<select id=\"selectList\" resultMap=\"base_result_map\">")
                .append(newLine)
                .append(newLine)
                .append("\t\tSELECT")
                .append(newLine)
                .append("\t\t<include refid=\"").append(BASE_COLUMN_LIST).append("\"/>").append(newLine).append("\t\tFROM ").append(newLine).append("\t\t").append(tableInfo.getTableName()).append(newLine).append("\t\t<include refid=\"").append(QUERY_CONDITION).append("\"/>")
                .append(newLine)
                .append("\t\t<if test=\"query.orderBy!=null\">order by ${query.orderBy}</if>")
                .append(newLine)
                .append("\t\t<if test=\"query.simplePage!=null\">limit #{query.simplePage.start},#{query.simplePage.end}</if>");

        sb.append(newLine);
        sb.append(newLine);
        sb.append("\t</select>");
        bw.write(sb.toString());
    }

    private static void selectCountMethod(BufferedWriter bw, TableInfo tableInfo) throws IOException {
        List<FieldInfo> fieldList = tableInfo.getFieldList();
        int estimatedLength = 100 + fieldList.size() * 20; // 基础标签长度+字段部分
        StringBuilder sb = new StringBuilder(estimatedLength);
        String newLine = System.lineSeparator(); // 系统兼容换行符

        // 2. 构建起始标签
        sb.append("\t<!-- 查询数量 -->")
                .append(newLine)
                .append("\t<select id=\"selectCount\" resultType=\"java.lang.Integer\">")
                .append(newLine)
                .append(newLine)
                .append("\t\tSELECT")
                .append(newLine)
                .append("\t\tcount(1)")
                .append(newLine)
                .append("\t\tFROM ")
                .append(newLine)
                .append("\t\t")
                .append(tableInfo.getTableName())
                .append(newLine)
                .append("\t\t<include refid=\"")
                .append(QUERY_CONDITION)
                .append("\"/>");

        sb.append(newLine);
        sb.append(newLine);
        sb.append("\t</select>");
        bw.write(sb.toString());
    }

    private static void insertOneData(BufferedWriter bw, TableInfo tableInfo) throws IOException {
        List<FieldInfo> fieldList = tableInfo.getFieldList();
        int estimatedLength = 100 + fieldList.size() * 20; // 基础标签长度+字段部分
        StringBuilder sb = new StringBuilder(estimatedLength);
        String newLine = System.lineSeparator(); // 系统兼容换行符

        // 2. 构建起始标签
        sb.append("\t<!-- 插入（匹配有值的字段） -->")
                .append(newLine)
                .append("\t<insert id=\"insert\" parameterType=\"").append(Constants.PACKAGE_PO).append(".").append(tableInfo.getBeanName()).append("\">")
                .append(newLine)
                .append(newLine);

        FieldInfo autoIncrementField = null;
        boolean flag = false;
        for (FieldInfo fieldInfo : tableInfo.getFieldList()) {
            if (fieldInfo.getAutoIncrement() != null && fieldInfo.getAutoIncrement()) {
                autoIncrementField = fieldInfo;
                flag = true;
                break;
            }
        }

        if (autoIncrementField != null) {
            sb.append("\t\t<selectKey keyProperty=\"bean.").append(autoIncrementField.getFieldName())
                    .append("\" resultType=\"")
                    .append(autoIncrementField.getJavaType())
                    .append("\" order=\"AFTER\">")
                    .append(newLine)
                    .append("\t\t\tSELECT LAST_INSERT_ID()")
                    .append(newLine)
                    .append("\t\t</selectKey>");
        }

        /*sb.append("\t\tSELECT")
                .append(newLine)
                .append("\t\tcount(1)")
                .append(newLine)
                .append("\t\tFROM ")
                .append(newLine)
                .append("\t\t")
                .append(tableInfo.getTableName())
                .append(newLine)
                .append("\t\t<include refid=\"")
                .append(QUERY_CONDITION)
                .append("\"/>");*/
        if (flag) {
            sb.append(newLine);
        }

        sb.append("\t\tINSERT INTO ")
                .append(tableInfo.getTableName())
                .append(newLine)
                .append("\t\t<trim prefix=\"(\" suffix=\")\" suffixOverrides=\",\">");

        for (FieldInfo fieldInfo : tableInfo.getFieldList()) {
            sb.append(newLine)
                    .append("\t\t\t<if test=\"bean.")
                    .append(fieldInfo.getPropertyName()).append(" != null\">")
                    .append(newLine)
                    .append("\t\t\t\t").append(fieldInfo.getFieldName()).append(",")
                    .append(newLine)
                    .append("\t\t\t</if>");
        }

        sb.append(newLine)
                .append("\t\t</trim>")
                .append(newLine)
//                .append("\t\t<trim prefix=\"values (\" suffix=\")\" suffixOverrides=\",\">")
                .append("\t\t<trim prefix=\"values (\" suffix=\")\" suffixOverrides=\",\">")
                .append(newLine);

        for (FieldInfo fieldInfo : tableInfo.getFieldList()) {
            sb.append(newLine)
                    .append("\t\t\t<if test=\"bean.")
                    .append(fieldInfo.getPropertyName()).append(" != null\">")
                    .append(newLine)
                    .append("\t\t\t\t#{bean.").append(fieldInfo.getPropertyName()).append("},")
                    .append(newLine)
                    .append("\t\t\t</if>");
        }


        sb.append(newLine)
                .append("\t\t</trim>");

        sb.append(newLine);
        sb.append(newLine);
        sb.append("\t</insert>");
        bw.write(sb.toString());
    }

    private static void insertOrUpdate(BufferedWriter bw, TableInfo tableInfo) throws IOException {
        List<FieldInfo> fieldList = tableInfo.getFieldList();
        int estimatedLength = 100 + fieldList.size() * 20; // 基础标签长度+字段部分
        StringBuilder sb = new StringBuilder(estimatedLength);
        String newLine = System.lineSeparator(); // 系统兼容换行符

        // 2. 构建起始标签
        sb.append("\t<!-- 插入或更新（匹配有值的字段） -->")
                .append(newLine)
                .append("\t<insert id=\"insertOrUpdate\" parameterType=\"").append(Constants.PACKAGE_PO).append(".").append(tableInfo.getBeanName()).append("\">")
                .append(newLine)
                .append(newLine)
                .append("\t\tINSERT INTO ")
                .append(tableInfo.getTableName())
                .append(newLine)
                .append("\t\t<trim prefix=\"(\" suffix=\")\" suffixOverrides=\",\">");

        for (FieldInfo fieldInfo : tableInfo.getFieldList()) {
            sb.append(newLine)
                    .append("\t\t\t<if test=\"bean.")
                    .append(fieldInfo.getPropertyName()).append(" != null\">")
                    .append(newLine)
                    .append("\t\t\t\t").append(fieldInfo.getFieldName()).append(",")
                    .append(newLine)
                    .append("\t\t\t</if>");
        }

        sb.append(newLine)
                .append("\t\t</trim>")
                .append(newLine)
//                .append("\t\t<trim prefix=\"values (\" suffix=\")\" suffixOverrides=\",\">")
                .append("\t\t<trim prefix=\"values (\" suffix=\")\" suffixOverrides=\",\">")
                .append(newLine);

        for (FieldInfo fieldInfo : tableInfo.getFieldList()) {
            sb.append(newLine)
                    .append("\t\t\t<if test=\"bean.")
                    .append(fieldInfo.getPropertyName()).append(" != null\">")
                    .append(newLine)
                    .append("\t\t\t\t#{bean.").append(fieldInfo.getPropertyName()).append("},")
                    .append(newLine)
                    .append("\t\t\t</if>");
        }

        sb.append(newLine)
                .append("\t\t</trim>")
                .append(newLine)
                .append("\t\ton DUPLICATE key update")
                .append(newLine);

        Map<String, List<FieldInfo>> keyIndexMap = tableInfo.getKeyIndexMap();
        Map<String, String> keyTempMap = new HashMap<>();
        for (Map.Entry<String, List<FieldInfo>> entry : keyIndexMap.entrySet()) {
            List<FieldInfo> fieldInfoList = entry.getValue();
            for (FieldInfo item : fieldInfoList) {
                keyTempMap.put(item.getFieldName(), item.getFieldName());
            }
        }

        sb.append("\t\t<trim prefix=\"\" suffix=\"\" suffixOverrides=\",\">")
                .append(newLine);

        for (FieldInfo fieldInfo : tableInfo.getFieldList()) {
            if (keyTempMap.get(fieldInfo.getFieldName()) != null) {
                continue;
            }
            sb.append(newLine)
                    .append("\t\t\t<if test=\"bean.")
                    .append(fieldInfo.getPropertyName())
                    .append("!=null\">")
                    .append(newLine)
                    .append("\t\t\t\t")
                    .append(fieldInfo.getFieldName())
                    .append(" = VALUES(")
                    .append(fieldInfo.getFieldName())
                    .append("),")
                    .append(newLine)
                    .append("\t\t\t</if>");
        }

        sb.append(newLine);
        sb.append(newLine);
        sb.append("\t\t</trim>");
        sb.append(newLine);
        sb.append("\t</insert>");
        bw.write(sb.toString());
    }

    private static void batchInsert(BufferedWriter bw, TableInfo tableInfo, String poClass, StringBuilder insertFieldBuilder, StringBuilder insertPropertyBuilder) throws IOException {

        List<FieldInfo> fieldList = tableInfo.getFieldList();
        int estimatedLength = 100 + fieldList.size() * 20; // 基础标签长度+字段部分
        StringBuilder sb = new StringBuilder(estimatedLength);
        String newLine = System.lineSeparator(); // 系统兼容换行符

        // 2. 构建起始标签
        sb.append("\t<!-- 添加（批量插入） -->")
                .append(newLine)
                .append("\t<insert id=\"insertBatch\" parameterType=\"").append(poClass).append("\">")
                .append(newLine)
                .append(newLine);


//        String insertFieldBuilderStr = insertFieldBuilder.substring(0, insertFieldBuilder.lastIndexOf(","));

        String[] fields = insertFieldBuilder.toString().split(",");
        StringBuilder formattedFieldsBuilder = new StringBuilder();
        for (int i = 0; i < fields.length; i++) {
            formattedFieldsBuilder.append("\t\t").append(newLine)
                    .append("\t\t").append(fields[i])
                    .append(i < fields.length - 1 ? "," : "");
        }
        sb.append("\t\tINSERT INTO ")
                .append(tableInfo.getTableName())
                .append(newLine)
                .append("\t\t(")
                .append(formattedFieldsBuilder).append(newLine)
                .append("\t\t)")
                .append(newLine).append("\t\tvalues")
                .append(newLine)
                .append("\t\t<foreach collection=\"list\" item=\"item\" separator=\",\">");

        /*for (FieldInfo fieldInfo : tableInfo.getFieldList()) {
            if (fieldInfo.getAutoIncrement()) {
                continue;
            }
        }*/

        String insertPropertyBuilderStr = insertPropertyBuilder.substring(0, insertPropertyBuilder.lastIndexOf(","));

        sb.append("\t\t\t")
                .append(newLine)
                .append("\t\t\t(")
                .append(insertPropertyBuilderStr)
                .append(newLine)
                .append("\t\t\t)")
                .append(newLine)
                .append("\t\t</foreach>")
                .append(newLine);

        sb.append(newLine);
        sb.append("\t</insert>");
        bw.write(sb.toString());
    }

    private static void batchInsertOrUpdate(BufferedWriter bw, TableInfo tableInfo, String poClass, StringBuilder insertFieldBuilder, StringBuilder insertPropertyBuilder) throws IOException {

        List<FieldInfo> fieldList = tableInfo.getFieldList();
        int estimatedLength = 100 + fieldList.size() * 20; // 基础标签长度+字段部分
        StringBuilder sb = new StringBuilder(estimatedLength);
        String newLine = System.lineSeparator(); // 系统兼容换行符

        // 2. 构建起始标签
        sb.append("\t<!-- 添加（批量插入或更新） -->")
                .append(newLine)
                .append("\t<insert id=\"insertOrUpdateBatch\" parameterType=\"").append(poClass).append("\">")
                .append(newLine)
                .append(newLine);

        /*StringBuilder insertFieldBuilder = new StringBuilder();
        StringBuilder insertPropertyBuilder = new StringBuilder();*/

        /*for (FieldInfo fieldInfo : tableInfo.getFieldList()) {
            if (fieldInfo.getAutoIncrement()) {
                continue;
            }
            insertFieldBuilder.append(fieldInfo.getFieldName()).append(",");
            insertPropertyBuilder.append(newLine).append("\t\t\t#{item.").append(fieldInfo.getPropertyName()).append("}").append(",");
        }*/

//        String insertFieldBuilderStr = insertFieldBuilder.substring(0, insertFieldBuilder.lastIndexOf(","));

        String[] fields = insertFieldBuilder.toString().split(",");
        StringBuilder formattedFieldBuilder = new StringBuilder();
        for (int i = 0; i < fields.length; i++) {
            formattedFieldBuilder.append(newLine).append("\t\t")
                    .append(fields[i])
                    .append(i < fields.length - 1 ? "," : "");
        }
        sb.append("\t\tINSERT INTO ")
                .append(tableInfo.getTableName())
                .append(newLine)
                .append("\t\t(")
                .append(formattedFieldBuilder)
                .append(newLine).append("\t\t)")
                .append(newLine).append("\t\tvalues")
                .append(newLine)
                .append("\t\t<foreach collection=\"list\" item=\"item\" separator=\",\">");

        String insertPropertyBuilderStr = insertPropertyBuilder.substring(0, insertPropertyBuilder.lastIndexOf(","));

        sb.append("\t\t\t")
                .append(newLine)
                .append("\t\t\t(")
                .append(insertPropertyBuilderStr)
                .append(newLine)
                .append("\t\t\t)")
                .append(newLine)
                .append("\t\t</foreach>")
                .append(newLine);

        sb.append("\t\ton DUPLICATE key update").append(newLine);

        StringBuilder insertBatchUpdateBuilder = new StringBuilder();
        for (FieldInfo fieldInfo : tableInfo.getFieldList()) {
            insertBatchUpdateBuilder.append("\t\t").append(fieldInfo.getFieldName()).append(" = VALUES(").append(fieldInfo.getFieldName()).append("),").append(newLine);
        }
        String insertBatchUpdateBuilderStr = insertBatchUpdateBuilder.substring(0, insertBatchUpdateBuilder.lastIndexOf(","));

        sb.append(insertBatchUpdateBuilderStr);
        sb.append(newLine).append(newLine);
        sb.append("\t</insert>");
        bw.write(sb.toString());
    }

    private static void accordingToPrimaryKeyToUpdateOrDelete(BufferedWriter bw, TableInfo tableInfo, String newLine, String poClass) throws IOException {

        Map<String, List<FieldInfo>> keyIndexMap = tableInfo.getKeyIndexMap();
        for (Map.Entry<String, List<FieldInfo>> entry : keyIndexMap.entrySet()) {
            List<FieldInfo> keyFieldIndexList = entry.getValue();

            int index = 0;
            StrBuilder methodName = new StrBuilder();

            StringBuilder paramsNames = new StringBuilder();
            for (FieldInfo fieldInfo : keyFieldIndexList) {
                index++;
                methodName.append(StringUtils.upperCaseFirstLetter(fieldInfo.getPropertyName()));
                paramsNames.append(fieldInfo.getFieldName()).append("=#{").append(fieldInfo.getPropertyName()).append("}");
                if (index < keyFieldIndexList.size()) {
                    methodName.append("And");
                    paramsNames.append(newLine).append("\t\t").append("and ");
                }
            }
            //select based on primary key
            bw.newLine();
            bw.write("\t<!-- 根据" + methodName + "查询 -->");
            bw.newLine();
            bw.write("\t<select id=\"selectBy" + methodName + "\" resultMap=\"base_result_map\">");
            bw.newLine();

            bw.newLine();
            bw.write("\t\tselect");
            bw.newLine();
            bw.write("\t\t<include refid=\"" + BASE_COLUMN_LIST + "\"/>");
            bw.newLine();
            bw.write("\t\tfrom " + tableInfo.getTableName() + " where " + paramsNames);
            bw.newLine();
            bw.newLine();
            bw.write("\t</select>");
            bw.newLine();

            //update based on primary key
            bw.newLine();
            bw.write("\t<!-- 根据" + methodName + "更新 -->");
            bw.newLine();
            bw.write("\t<update id=\"updateBy" + methodName + "\" parameterType=\"" + poClass + "\">");
            bw.newLine();
            bw.newLine();
            bw.write("\t\tupdate " + tableInfo.getTableName());
            bw.newLine();
            bw.write("\t\t<set>");
            bw.newLine();
            bw.newLine();
            for (FieldInfo fieldInfo : tableInfo.getFieldList()) {
                bw.write("\t\t\t<if test=\"bean." + fieldInfo.getPropertyName() + " != null\">");
                bw.newLine();
                bw.write("\t\t\t\t" + fieldInfo.getFieldName() + " = #{bean." + fieldInfo.getPropertyName() + "},");
                bw.newLine();
                bw.write("\t\t\t</if>");
                bw.newLine();
            }
            bw.newLine();
            bw.write("\t\t</set>");
            bw.newLine();
            bw.write("\t\twhere " + paramsNames);
            bw.newLine();
            bw.newLine();
            bw.write("\t</update>");

            //delete based on primary key
            bw.newLine();
            bw.newLine();
            bw.write("\t<!-- 根据" + methodName + "删除 -->");
            bw.newLine();
            bw.write("\t<delete id=\"deleteBy" + methodName + "\">");
            bw.newLine();
            bw.newLine();
            bw.write("\t\tdelete");
            bw.newLine();
            bw.write("\t\tfrom " + tableInfo.getTableName());
            bw.newLine();
            bw.write("\t\twhere " + paramsNames);
            bw.newLine();
            bw.newLine();
            bw.write("\t</delete>");
            bw.newLine();
        }

    }

}
