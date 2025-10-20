package com.createCode.builder;

import com.createCode.bean.Constants;
import com.createCode.utils.DateUtils;

import java.io.BufferedWriter;
import java.io.IOException;
import java.util.Date;


public class BuildComment {

    /**
     * Building class Comment
     *
     * @param bw
     * @param classComment
     * @throws IOException
     */
    public static void createClassComment(BufferedWriter bw, String classComment) throws IOException {

        bw.write("/**");
        bw.newLine();
        bw.write(" * @Description:" + classComment);
//        bw.write(" *");
        bw.newLine();
        bw.write(" * @author:" + Constants.AUTHOR_COMMENT);
        bw.newLine();
//        bw.write("*@Date:" + new SimpleDateFormat().format(new Date()));
        bw.write(" * @date:" + DateUtils.format(new Date(), DateUtils.X_YYYY_MM_DD));
        bw.newLine();
        bw.write(" */");
        bw.newLine();
    }

    /**
     * Building Field Comment
     *
     * @param bw
     * @param fieldComment
     * @throws IOException
     */
    public static void createFieldComment(BufferedWriter bw, String fieldComment) throws IOException {

        bw.write("\t/**");
        bw.newLine();
        bw.write("\t * " + (fieldComment == null ? "" : fieldComment));
        bw.newLine();
        bw.write("\t */");
        bw.newLine();
    }

    public static void createMethodComment() {

    }


}
