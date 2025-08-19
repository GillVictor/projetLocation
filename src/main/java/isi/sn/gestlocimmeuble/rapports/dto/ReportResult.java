package isi.sn.gestlocimmeuble.rapports.dto;

import java.util.*;

public class ReportResult {
    private String title;
    private String periodLabel;
    private List<String> headers = new ArrayList<>();
    private List<List<String>> rows = new ArrayList<>();
    private Map<String,String> totals = new LinkedHashMap<>();


    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getPeriodLabel() { return periodLabel; }
    public void setPeriodLabel(String periodLabel) { this.periodLabel = periodLabel; }
    public List<String> getHeaders() { return headers; }
    public List<List<String>> getRows() { return rows; }
    public Map<String, String> getTotals() { return totals; }
}
