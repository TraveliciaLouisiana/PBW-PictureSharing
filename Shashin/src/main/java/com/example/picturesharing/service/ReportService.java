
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

    public ReportPageResponse getReports(String category, String search, String sortBy, String sortDirection, int page,
            int size) {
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
    public boolean dismissReport(int idLaporan) {
        int updated = reportRepository.updateReportStatus(idLaporan);
        return updated > 0;
    }

    // menghapus gambar yang dilaporkan
    @Transactional
    public boolean deleteReportedImage(int idLaporan) {
        Report report = reportRepository.findReportById(idLaporan);
        if (report == null) {
            return false;
        }
        int deleted = reportRepository.deletePicture(report.getIdGambar());
        return deleted > 0;
    }
}
