package isi.sn.gestlocimmeuble.service;

import isi.sn.gestlocimmeuble.entity.Paiement;
import lombok.RequiredArgsConstructor;
import org.apache.tomcat.util.http.fileupload.ByteArrayOutputStream;
import org.springframework.stereotype.Service;
import com.lowagie.text.Document;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;


import java.io.IOException;

@Service
@RequiredArgsConstructor
public class PdfService {

    public byte[] genererRecuPaiement(Paiement paiement) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document();
        PdfWriter.getInstance(document, out);

        document.open();
        document.add(new Paragraph("Reçu de Paiement"));
        document.add(new Paragraph("Contrat : " + paiement.getContrat().getId()));
        document.add(new Paragraph("Locataire : " + paiement.getContrat().getLocataire().getNom()));
        document.add(new Paragraph("Montant : " + paiement.getMontant() + " €"));
        document.add(new Paragraph("Date Paiement : " + paiement.getDatePaiement()));
        document.close();

        return out.toByteArray();
    }
}

