package com.redxun.dmp.utils.fresh;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author abao
 * @since 2023/7/24
 * Excel相关工具类
 */
public class ExcelDisposeUtil {

    /**
     * 解析Excel为list
     *
     * @param filePath
     * @return
     */
    public static List<Map<String, String>> parseExcelToList(String filePath) {
        List<Map<String, String>> excelData = new ArrayList<>();

        try (FileInputStream fis = new FileInputStream(filePath); Workbook workbook = new XSSFWorkbook(fis)) {

            // 仅处理第一个 Sheet
            Sheet sheet = workbook.getSheetAt(0);

            // 获取标题行
            Row titleRow = sheet.getRow(0);
            List<String> titles = new ArrayList<>();
            for (Cell cell : titleRow) {
                titles.add(cell.getStringCellValue());
            }

            // 遍历 Sheet 中的每一行
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                Map<String, String> rowData = new HashMap<>();

                // 遍历每一行中的每一个单元格，并将数据存储到 rowData 中
                for (int j = 0; j < titles.size(); j++) {
                    Cell cell = row.getCell(j);
                    rowData.put(titles.get(j), cell.getStringCellValue());
                }
                // 将 rowData 添加到 excelData 中
                excelData.add(rowData);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return excelData;
    }
}
