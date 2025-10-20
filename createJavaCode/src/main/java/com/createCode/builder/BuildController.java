package com.createCode.builder;

import com.createCode.bean.Constants;
import com.createCode.bean.FieldInfo;
import com.createCode.bean.TableInfo;
import com.createCode.utils.StringUtils;
import org.apache.commons.lang3.text.StrBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.util.List;
import java.util.Map;

public class BuildController {

    private static final Logger logger = LoggerFactory.getLogger(BuildController.class);

    public static void execute(TableInfo tableInfo) {
        File folder = new File(Constants.PATH_CONTROLLER);
        if (!folder.exists()) {
            folder.mkdirs();
        }

        String className = tableInfo.getBeanName() + "Controller";
        File poFile = new File(folder, className + ".java");
        OutputStream out = null;
        OutputStreamWriter outW = null;
        BufferedWriter bw = null;

        try {

            bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(poFile), "utf8"));
            bw.write("package " + Constants.PACKAGE_CONTROLLER + ";");
            bw.newLine();
            bw.newLine();

            if (tableInfo.getHaveDate() || tableInfo.getHaveDateTime()) {
                bw.write("import java.util.Date;");
                bw.newLine();
                bw.write(Constants.BEAN_DATA_FORMAT_CLASS + ";");
                bw.newLine();
                bw.write(Constants.BEAN_DATA_UNFORMAT_CLASS + ";");
                bw.newLine();

                /**
                 * import com.createCode.enums.DateTimePatternEnum;
                 * import com.createCode.utils.DateUtil;
                 */
                bw.write("import " + Constants.PACKAGE_ENUMS + ".DateTimePatternEnum;");
                bw.newLine();
                bw.write("import " + Constants.PACKAGE_UTILS + ".DateUtil;");
                bw.newLine();
            }

            String serviceName = tableInfo.getBeanName() + "Service";

            String serviceBeanName = StringUtils.lowerCaseFirstLetter(serviceName);

            bw.write("import java.util.List;");
            bw.newLine();
            bw.newLine();

            bw.write("import " + Constants.PACKAGE_VO + ".ResponseVO;");
            bw.newLine();

            /*bw.write("import " + Constants.PACKAGE_QUERY + ".SimplePage;");
            bw.newLine();

            bw.write("import " + Constants.PACKAGE_ENUMS + ".PageSize;");
            bw.newLine();*/

            bw.write("import " + Constants.PACKAGE_PO + "." + tableInfo.getBeanName() + ";");
            bw.newLine();
            bw.write("import " + Constants.PACKAGE_QUERY + "." + tableInfo.getBeanParamName() + ";");
            bw.newLine();

            bw.write("import " + Constants.PACKAGE_SERVICE + "." + serviceName + ";");
            bw.newLine();

            bw.newLine();

           /* bw.write("import " + Constants.PACKAGE_VO + "." + "PaginationResultVO;");
            bw.newLine();*/

            bw.write("import org.springframework.web.bind.annotation.RequestBody;");
            bw.newLine();

            bw.write("import org.springframework.web.bind.annotation.RequestMapping;");
            bw.newLine();

            bw.write("import org.springframework.web.bind.annotation.RestController;");
            bw.newLine();

            bw.newLine();
            bw.write("import javax.annotation.Resource;\n");
            bw.newLine();

            BuildComment.createClassComment(bw, tableInfo.getComment() + "Controller");
            bw.write("@RestController");
            bw.newLine();
            bw.write("@RequestMapping(\"/" + StringUtils.lowerCaseFirstLetter(tableInfo.getBeanName()) + "\")");
            bw.newLine();
            bw.write("public class " + className + " extends ABaseController {");
            bw.newLine();
            bw.newLine();

            bw.write("\t@Resource");
            bw.newLine();
            bw.write("\tprivate " + serviceName + " " + serviceBeanName + ";");
            bw.newLine();
            bw.newLine();

            bw.write("\t@RequestMapping(\"/loadDataList\")");
            bw.newLine();
            bw.write("\tpublic ResponseVO loadDataList(" + tableInfo.getBeanParamName() + " " + StringUtils.lowerCaseFirstLetter(tableInfo.getBeanName()) + ") {");
            bw.newLine();
            bw.write("\t\treturn getSuccessResponseVO(" + serviceBeanName + ".findListByPage(" + StringUtils.lowerCaseFirstLetter(tableInfo.getBeanName()) + "));");
            bw.newLine();
            bw.write("\t}");
            bw.newLine();

            bw.newLine();
            BuildComment.createFieldComment(bw, "新增");
            bw.write("\t@RequestMapping(\"/add\")");
            bw.newLine();
            bw.write("\tpublic ResponseVO add(" + tableInfo.getBeanName() + " bean) {");
            bw.newLine();

            bw.write("\t\tthis." + serviceBeanName + ".add(bean);");

            bw.newLine();
            bw.write("\t\treturn getSuccessResponseVO(null);");

            bw.newLine();
            bw.write("\t}");
            bw.newLine();
            bw.newLine();

            BuildComment.createFieldComment(bw, "批量新增");
            bw.write("\t@RequestMapping(\"/addBatch\")");
            bw.newLine();
            bw.write("\tpublic ResponseVO addBatch(@RequestBody List<" + tableInfo.getBeanName() + "> listBean) {");
            bw.newLine();
            bw.write("\t\tthis." + serviceBeanName + ".addBatch(listBean);");

            bw.newLine();
            bw.write("\t\treturn getSuccessResponseVO(null);");

            bw.newLine();
            bw.write("\t}");

            bw.newLine();
            bw.newLine();

            BuildComment.createFieldComment(bw, "批量新增或修改");
            bw.write("\t@RequestMapping(\"/addOrUpdateBatch\")");
            bw.newLine();
            bw.write("\tpublic ResponseVO addOrUpdateBatch(@RequestBody List<" + tableInfo.getBeanName() + "> listBean) {");
            bw.newLine();
            bw.write("\t\tthis." + serviceBeanName + ".addOrUpdateBatch(listBean);");
            bw.newLine();

            bw.write("\t\treturn getSuccessResponseVO(null);");
            bw.newLine();

            bw.write("\t}");
            bw.newLine();
            bw.newLine();

            for (Map.Entry<String, List<FieldInfo>> entry : tableInfo.getKeyIndexMap().entrySet()) {
                List<FieldInfo> keyFieldIndexList = entry.getValue();

                int index = 0;
                StrBuilder methodName = new StrBuilder();

                StrBuilder methodParams = new StrBuilder();

                StringBuilder paramsBuilder = new StringBuilder();
                boolean flag = true;
                for (FieldInfo fieldInfo : keyFieldIndexList) {
                    index++;
                    methodName.append(StringUtils.upperCaseFirstLetter(fieldInfo.getPropertyName()));
                    if (index < keyFieldIndexList.size()) {
                        methodName.append("And");
                    }

                    methodParams.append(fieldInfo.getJavaType()).append(" ").append(fieldInfo.getPropertyName());

                    paramsBuilder.append(fieldInfo.getPropertyName());

                    if (index < keyFieldIndexList.size()) {
                        methodParams.append(", ");
                        paramsBuilder.append(", ");
                        if (flag) {
                            bw.newLine();
                        }
                    }
                    flag = false;
                }

                //query parameter
                BuildComment.createFieldComment(bw, "根据" + methodName + "查询");
                bw.write("\t@RequestMapping(\"/get" + tableInfo.getBeanName() + "By" + methodName + "\")");
                bw.newLine();
                bw.write("\tpublic ResponseVO get" + tableInfo.getBeanName() + "By" + methodName + "(" + methodParams + ") {");
                bw.newLine();

                bw.write("\t\treturn getSuccessResponseVO(this." + serviceBeanName + ".get" + tableInfo.getBeanName() + "By" + methodName + "(" + paramsBuilder + "));");

                bw.newLine();
                bw.write("\t}");
                bw.newLine();
                bw.newLine();

                //update parameter
                BuildComment.createFieldComment(bw, "根据" + methodName + "更新");
                bw.write("\t@RequestMapping(\"/update" + tableInfo.getBeanName() + "By" + methodName + "\")");
                bw.newLine();
                bw.write("\tpublic ResponseVO update" + tableInfo.getBeanName() + "By" + methodName + "(" + tableInfo.getBeanName() + " " + StringUtils.lowerCaseFirstLetter(tableInfo.getBeanName()) + ", " + methodParams + "Update" + ") {");
                bw.newLine();

                bw.write("\t\tthis." + serviceBeanName + ".update" + tableInfo.getBeanName() + "By" + methodName + "(" + StringUtils.lowerCaseFirstLetter(tableInfo.getBeanName()) + ", " + paramsBuilder + "Update);");

                bw.newLine();
                bw.write("\t\treturn getSuccessResponseVO(null);");

                bw.newLine();
                bw.write("\t}");
                bw.newLine();
                bw.newLine();

                //delete parameter
                BuildComment.createFieldComment(bw, "根据" + methodName + "删除");
                bw.write("\t@RequestMapping(\"/delete" + tableInfo.getBeanName() + "By" + methodName + "\")");
                bw.newLine();
                bw.write("\tpublic ResponseVO delete" + tableInfo.getBeanName() + "By" + methodName + "(" + methodParams + ") {");
                bw.newLine();

                bw.write("\t\tthis." + serviceBeanName + ".delete" + tableInfo.getBeanName() + "By" + methodName + "(" + paramsBuilder + ");");

                bw.newLine();
                bw.write("\t\treturn getSuccessResponseVO(null);");

                bw.newLine();
                bw.write("\t}");
                bw.newLine();
            }

            bw.write("}");
            bw.flush();

        } catch (Exception e) {
            logger.error("创建service impl失败", e);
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
}


