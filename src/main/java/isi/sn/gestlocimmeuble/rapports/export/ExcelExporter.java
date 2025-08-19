package isi.sn.gestlocimmeuble.rapports.export;

import isi.sn.gestlocimmeuble.rapports.dto.ReportResult;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import java.io.*;
import java.util.List;
import java.util.Map;


public class ExcelExporter {
    public static byte[] toExcel(ReportResult r) throws IOException {
        try (Workbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = wb.createSheet("Rapport");
            int rowIdx = 0;
// Titre
            Row t = sheet.createRow(rowIdx++);
            t.createCell(0).setCellValue(r.getTitle());
            Row p = sheet.createRow(rowIdx++);
            p.createCell(0).setCellValue("Période: " + r.getPeriodLabel());
            rowIdx++;
// En-têtes
            Row h = sheet.createRow(rowIdx++);
            for (int i=0;i<r.getHeaders().size();i++) h.createCell(i).setCellValue(r.getHeaders().get(i));
// Lignes
            for (List<String> line : r.getRows()) {
                Row rr = sheet.createRow(rowIdx++);
                for (int i=0;i<line.size();i++) rr.createCell(i).setCellValue(line.get(i));
            }
// Totaux
            if (!r.getTotals().isEmpty()) {
                rowIdx++;
                Row th = sheet.createRow(rowIdx++);
                th.createCell(0).setCellValue("Totaux");
                for (Map.Entry<String,String> e : r.getTotals().entrySet()) {
                    Row tr = sheet.createRow(rowIdx++);
                    tr.createCell(0).setCellValue(e.getKey());
                    tr.createCell(1).setCellValue(e.getValue());
                }
            }
            for (int i=0;i<10;i++) sheet.autoSizeColumn(i);
            wb.write(out);
            return out.toByteArray();
        }
    }
}