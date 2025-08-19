package isi.sn.gestlocimmeuble.rapports.dto;

import java.time.LocalDate;

public class ReportCriteria {
    private LocalDate startDate;
    private LocalDate endDate;
    private Long proprietaireId;
    private Long immeubleId;
    private ReportType type;


    // Getters/Setters/Builders
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public Long getProprietaireId() { return proprietaireId; }
    public void setProprietaireId(Long proprietaireId) { this.proprietaireId = proprietaireId; }
    public Long getImmeubleId() { return immeubleId; }
    public void setImmeubleId(Long immeubleId) { this.immeubleId = immeubleId; }
    public ReportType getType() { return type; }
    public void setType(ReportType type) { this.type = type; }
}

