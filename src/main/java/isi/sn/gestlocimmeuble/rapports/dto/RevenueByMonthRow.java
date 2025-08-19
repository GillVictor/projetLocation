package isi.sn.gestlocimmeuble.rapports.dto;

import java.math.BigDecimal;

public class RevenueByMonthRow {
    public int annee; public int mois; public BigDecimal total;
    public RevenueByMonthRow(int annee, int mois, BigDecimal total) { this.annee = annee; this.mois = mois; this.total = total; }
}
