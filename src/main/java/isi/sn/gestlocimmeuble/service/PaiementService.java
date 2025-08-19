package isi.sn.gestlocimmeuble.service;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import isi.sn.gestlocimmeuble.entity.Paiement;
import isi.sn.gestlocimmeuble.repository.PaiementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.io.ByteArrayOutputStream;

@Service
@RequiredArgsConstructor
public class PaiementService {
    private final PaiementRepository repo;

    @Transactional
    public void marquerPaye(Long paiementId) {
        var p = repo.findById(paiementId).orElseThrow();

        if (p.getDatePaiement() == null) {
            p.setDatePaiement(LocalDate.now()); // LocalDate ✔
        }
        if (p.getStatut() != Paiement.Statut.PAYE) {
            p.setStatut(Paiement.Statut.PAYE);
        }
        repo.save(p);
    }

    public byte[] genererRecu(Long paiementId) {
        var p = repo.findById(paiementId).orElseThrow();
        var c = p.getContrat();
        var u = c.getUnite();
        var i = u.getImmeuble();
        var l = c.getLocataire();

        try (var baos = new ByteArrayOutputStream()) {
            var doc = new Document(PageSize.A4);
            PdfWriter.getInstance(doc, baos);
            doc.open();

            var h = new Paragraph("Reçu de paiement",
                    FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16));
            h.setAlignment(Element.ALIGN_CENTER);
            doc.add(h);
            doc.add(new Paragraph(" "));

            var table = new PdfPTable(2);
            table.setWidthPercentage(100);

            var df = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            var mf = DateTimeFormatter.ofPattern("MM/yyyy");

            String statutLabel = (p.getDatePaiement() != null)
                    ? "PAYE"
                    : (LocalDate.now().isAfter(p.getDateEcheance()) ? "EN_RETARD" : "À payer");

            table.addCell("Locataire");
            table.addCell(l.getNom() + " (" + l.getEmail() + ")");

            table.addCell("Immeuble / Unité");
            table.addCell(i.getNom() + " — " + u.getNumero());

            table.addCell("Mois");
            table.addCell(p.getDateEcheance().format(mf));

            table.addCell("Montant");
            table.addCell(String.format("%.0f FCFA", p.getMontant()));

            table.addCell("Statut");
            table.addCell(statutLabel);

            table.addCell("Date de paiement");
            table.addCell(p.getDatePaiement() != null ? p.getDatePaiement().format(df) : "-");

            doc.add(table);
            doc.close();
            return baos.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Erreur génération PDF", e);
        }
    }
}
