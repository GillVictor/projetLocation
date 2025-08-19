package isi.sn.gestlocimmeuble.rapports.service;

import isi.sn.gestlocimmeuble.rapports.dto.*;
import isi.sn.gestlocimmeuble.rapports.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;


@Service
@Transactional(readOnly = true)
public class ReportService {
    private final ContratReportRepository contratRepo;
    private final PaiementReportRepository paiementRepo;


    public ReportService(ContratReportRepository contratRepo, PaiementReportRepository paiementRepo) {
        this.contratRepo = contratRepo;
        this.paiementRepo = paiementRepo;
    }


    private String periodLabel(LocalDate a, LocalDate b) {
        if (a == null && b == null) return "Toutes périodes";
        DateTimeFormatter f = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        if (a == null) return "Jusqu'au " + f.format(b);
        if (b == null) return "Depuis le " + f.format(a);
        return f.format(a) + " → " + f.format(b);
    }

    public ReportResult generate(ReportCriteria c) {
        if (c == null) throw new IllegalArgumentException("Criteria nul");
        if (c.getType() == null) throw new IllegalArgumentException("ReportType manquant");

        ReportResult r = new ReportResult();
        r.setPeriodLabel(periodLabel(c.getStartDate(), c.getEndDate()));

        switch (c.getType()) {            // <-- simple et passe partout
            case ACTIVE_CONTRACTS:
                buildActiveContracts(r, c);
                break;
            case REVENUE:
                buildRevenue(r, c);
                break;
            case UNPAID_RENTS:
                buildUnpaid(r, c);
                break;
            default:
                throw new IllegalArgumentException("Type de rapport inconnu: " + c.getType());
        }
        return r;
    }



    private void buildActiveContracts(ReportResult r, ReportCriteria c) {
        r.setTitle("Nombre de contrats en cours");
        r.getHeaders().addAll(List.of("Période", "Contrats en cours"));
        long n = contratRepo.countActiveContracts(c.getStartDate(), c.getEndDate(), c.getImmeubleId(), c.getProprietaireId());
        r.getRows().add(List.of(r.getPeriodLabel(), String.valueOf(n)));
        r.getTotals().put("Total", String.valueOf(n));
    }


    private void buildRevenue(ReportResult r, ReportCriteria c) {
        r.setTitle("Revenus générés (encaissés)");
        r.getHeaders().addAll(java.util.Arrays.asList("Année", "Mois", "Total encaissé"));

        java.math.BigDecimal sum = java.math.BigDecimal.ZERO;

        for (Object[] row : paiementRepo.revenueByMonth(
                c.getStartDate(), c.getEndDate(), c.getImmeubleId(), c.getProprietaireId())) {

            int y = ((Number) row[0]).intValue();
            int m = ((Number) row[1]).intValue();
            java.math.BigDecimal t = java.math.BigDecimal.valueOf(((Number) row[2]).doubleValue());

            sum = sum.add(t);
            r.getRows().add(java.util.Arrays.asList(
                    String.valueOf(y),
                    String.format("%02d", m),
                    t.toPlainString()
            ));
        }
        r.getTotals().put("Total encaissé", sum.toPlainString());
    }



    private void buildUnpaid(ReportResult r, ReportCriteria c) {
        r.setTitle("Loyers impayés par contrat");
        r.getHeaders().addAll(java.util.Arrays.asList("Contrat", "Locataire", "Total dû", "Total payé", "Reste", "Mois impayés"));

        java.math.BigDecimal du = java.math.BigDecimal.ZERO;
        java.math.BigDecimal paye = java.math.BigDecimal.ZERO;
        java.math.BigDecimal reste = java.math.BigDecimal.ZERO;
        long mois = 0;

        for (UnpaidRow u : paiementRepo.unpaidByContract(
                c.getStartDate(), c.getEndDate(), c.getImmeubleId(), c.getProprietaireId())) {

            java.math.BigDecimal uDu    = java.math.BigDecimal.valueOf(u.totalDu != null ? u.totalDu : 0d);
            java.math.BigDecimal uPaye  = java.math.BigDecimal.valueOf(u.totalPaye != null ? u.totalPaye : 0d);
            java.math.BigDecimal uReste = java.math.BigDecimal.valueOf(u.reste != null ? u.reste : 0d);

            r.getRows().add(java.util.Arrays.asList(
                    String.valueOf(u.contratId),
                    u.locataireNom,
                    uDu.toPlainString(),
                    uPaye.toPlainString(),
                    uReste.toPlainString(),
                    String.valueOf(u.moisImpayes != null ? u.moisImpayes : 0L)
            ));

            du = du.add(uDu);
            paye = paye.add(uPaye);
            reste = reste.add(uReste);
            mois += (u.moisImpayes != null ? u.moisImpayes : 0L);
        }

        r.getTotals().put("Dû", du.toPlainString());
        r.getTotals().put("Payé", paye.toPlainString());
        r.getTotals().put("Reste", reste.toPlainString());
        r.getTotals().put("Mois impayés", String.valueOf(mois));
    }

}