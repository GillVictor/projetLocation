package isi.sn.gestlocimmeuble.rapports.web;

import isi.sn.gestlocimmeuble.rapports.dto.*;
import isi.sn.gestlocimmeuble.rapports.export.*;
import isi.sn.gestlocimmeuble.rapports.service.ReportService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;

@Controller
@RequestMapping("/rapports")
@PreAuthorize("hasRole('ADMIN')") // seul le gestionnaire
public class ReportController {
    private final ReportService service;
    public ReportController(ReportService service) { this.service = service; }


    @GetMapping
    public String pageRapports(Model model) {
        model.addAttribute("types", ReportType.values());
        model.addAttribute("criteria", new ReportCriteria());
        return "rapports/index";
    }


    @GetMapping("/export/excel")
    public ResponseEntity<byte[]> exportExcel(@RequestParam ReportType type,
                                              @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
                                              @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end,
                                              @RequestParam(required = false) Long proprietaireId,
                                              @RequestParam(required = false) Long immeubleId) throws Exception {
        ReportCriteria c = new ReportCriteria();
        c.setType(type); c.setStartDate(start); c.setEndDate(end);
        c.setProprietaireId(proprietaireId); c.setImmeubleId(immeubleId);
        byte[] bytes = ExcelExporter.toExcel(service.generate(c));
        String filename = "rapport-"+type.name().toLowerCase()+".xlsx";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename="+filename)
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(bytes);
    }


    @GetMapping("/export/pdf")
    public ResponseEntity<byte[]> exportPdf(@RequestParam ReportType type,
                                            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
                                            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end,
                                            @RequestParam(required = false) Long proprietaireId,
                                            @RequestParam(required = false) Long immeubleId) throws Exception {
        ReportCriteria c = new ReportCriteria();
        c.setType(type); c.setStartDate(start); c.setEndDate(end);
        c.setProprietaireId(proprietaireId); c.setImmeubleId(immeubleId);
        byte[] bytes = PdfExporter.toPdf(service.generate(c));
        String filename = "rapport-"+type.name().toLowerCase()+".pdf";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename="+filename)
                .contentType(MediaType.APPLICATION_PDF)
                .body(bytes);
    }
}