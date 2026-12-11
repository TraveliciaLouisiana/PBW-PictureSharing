
package com.example.picturesharing.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.picturesharing.dto.ReportPageResponse;
import com.example.picturesharing.model.Report;
import com.example.picturesharing.repository.ReportRepository;

@Service
public class ReportService {

    private final ReportRepository reportRepository;

    public ReportService(ReportRepository reportRepository) {
        this.reportRepository = reportRepository;
    }

    public ReportPageResponse getReports(String category, String search, String sortBy, String sortDirection, int page, int size) {
        if (page < 1) {
            page = 1;
        }

        if (size < 1) {
            size = 10;
        }

        int offset = (page - 1) * size;

        List<Report> reports = reportRepository.findAllReports(category, search, sortBy, sortDirection, size, offset);

        long totalItems = reportRepository.countReports(category, search); // menghitung total laporan 

        return new ReportPageResponse(reports, page, size, totalItems);
    }

    // menyelesaikan laporan tanpa menghapus gambar
    @Transactional
    public boolean dismissReport(int idLaporan, String adminUsername) {
        Integer idAdmin = reportRepository.findAdminIdByUsername(adminUsername);

        if (idAdmin == null) {
            throw new IllegalArgumentException("Admin is not found");
        }

        int updated = reportRepository.updateReportStatus(idLaporan);

        if (updated == 0) {
            return false;
        }

        reportRepository.insertReportLog(idAdmin, idLaporan,"don't delete");
        return true;
    }

    // menghapus gambar yang dilaporkan
    @Transactional
    public boolean deleteReportedImage(
            int idLaporan,
            String adminUsername) {

        Integer idAdmin =
            reportRepository.findAdminIdByUsername(adminUsername);

        if (idAdmin == null) {
            throw new IllegalArgumentException("Admin is not found");
        }

        Report report = reportRepository.findReportById(idLaporan);

        if (report == null) {
            return false;
        }

        reportRepository.insertReportLog(idAdmin, idLaporan, "delete"); 
        int deleted = reportRepository.deletePicture(report.getIdGambar());
        return deleted > 0;
    }
}
