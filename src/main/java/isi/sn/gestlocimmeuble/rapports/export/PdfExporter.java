package isi.sn.gestlocimmeuble.rapports.export;

import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import isi.sn.gestlocimmeuble.rapports.dto.ReportResult;
import org.apache.tomcat.util.http.fileupload.ByteArrayOutputStream;
import com.lowagie.text.*;
import java.awt.Color;
import com.lowagie.text.pdf.*;
import java.util.List;
import java.util.Map;

public class PdfExporter {
    public static byte[] toPdf(ReportResult r) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document doc = new Document(PageSize.A4.rotate(), 36,36,36,36);
        PdfWriter.getInstance(doc, out);
        doc.open();


        Font title = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
        Font small = FontFactory.getFont(FontFactory.HELVETICA, 10);


        Paragraph pt = new Paragraph(r.getTitle(), title);
        pt.setAlignment(Element.ALIGN_LEFT);
        doc.add(pt);
        doc.add(new Paragraph("Période: " + r.getPeriodLabel(), small));
        doc.add(new Paragraph("Généré le: " + java.time.LocalDateTime.now().toString(), small));
        doc.add(new Paragraph(" "));


        PdfPTable table = new PdfPTable(r.getHeaders().size());
        table.setWidthPercentage(100f);
        for (String h : r.getHeaders()) {
            PdfPCell cell = new PdfPCell(new Phrase(h));
            cell.setBackgroundColor(new Color(230, 230, 230));
            table.addCell(cell);
        }
        for (List<String> row : r.getRows()) for (String v : row) table.addCell(new Phrase(v, small));
        doc.add(table);


        if (!r.getTotals().isEmpty()) {
            doc.add(new Paragraph(" "));
            PdfPTable t = new PdfPTable(2);
            t.setWidthPercentage(50f);
            t.addCell(new Phrase("Totaux", small));
            t.addCell("");
            for (Map.Entry<String,String> e : r.getTotals().entrySet()) {
                t.addCell(new Phrase(e.getKey(), small));
                t.addCell(new Phrase(e.getValue(), small));
            }
            doc.add(t);
        }


        doc.close();
        return out.toByteArray();
    }
}
