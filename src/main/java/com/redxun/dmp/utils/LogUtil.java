package com.redxun.dmp.utils;

public class LogUtil {

    public static String GetExceptionStackTrace(Exception e) {
        StringBuffer sb = new StringBuffer();
        sb.append(e.getClass().getName() + ": " + e.getMessage());
        sb.append("\n");
        StackTraceElement[] elements = e.getStackTrace();
        for (int i = 0; i < elements.length; i++) {
            StackTraceElement element = elements[i];
            sb.append("\t" + element.getClassName() + "." + element.getMethodName() + "(" + element.getFileName() + ":" + element.getLineNumber()
                    + ")");
            sb.append("\n");
        }
        Throwable cause = e.getCause();
        if (cause != null) {
            sb.append("Caused by: " + cause.getClass().getName() + ": " + cause.getMessage());
            sb.append("\n");
            StackTraceElement[] elements2 = cause.getStackTrace();
            for (int i = 0; i < elements2.length; i++) {
                StackTraceElement element = elements2[i];
                sb.append("\t" + element.getClassName() + "." + element.getMethodName() + "(" + element.getFileName() + ":" + element.getLineNumber()
                        + ")");
                sb.append("\n");
            }
        }
        return sb.toString();
    }
}
