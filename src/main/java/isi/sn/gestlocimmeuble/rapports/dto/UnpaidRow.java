package isi.sn.gestlocimmeuble.rapports.dto;

public class UnpaidRow {
    public Long contratId;
    public String locataireNom;
    public Double totalDu;     // somme des montants dus
    public Double totalPaye;   // somme encaissée
    public Double reste;       // dû - payé
    public Long moisImpayes;   // nb d'échéances non payées

    public UnpaidRow(Long contratId, String locataireNom,
                     Double totalDu, Double totalPaye, Double reste, Long moisImpayes) {
        this.contratId = contratId;
        this.locataireNom = locataireNom;
        this.totalDu = totalDu;
        this.totalPaye = totalPaye;
        this.reste = reste;
        this.moisImpayes = moisImpayes;
    }
}
