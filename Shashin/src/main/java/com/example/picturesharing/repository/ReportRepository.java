
package com.example.picturesharing.repository;

import java.util.ArrayList;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.example.picturesharing.model.Report;

@Repository
public class ReportRepository {

    private final JdbcTemplate jdbcTemplate;

    public ReportRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public int saveReport(Integer userId, Report report) {
        String sql = """
                INSERT INTO public.laporan
                    (id_gambar, id_pengguna, kategori_laporan, deskripsi_laporan, status)
                VALUES (?, ?, ?, ?, 'pending')
                """;
        return jdbcTemplate.update(sql, report.getIdGambar(), userId, report.getCategory(), report.getDescription());
    }

    public List<Report> findAllReports(
            String category,
            String search,
            String sortBy,
            String sortDirection,
            int limit,
            int offset) {

        String sql = """
            SELECT
                l.id_laporan,
                g.id_gambar,
                g.image_url,
                g.judul AS image_title,
                u.username AS reported_by,
                l.kategori_laporan,
                l.deskripsi_laporan,
                l.created_at
            FROM public.laporan l
            JOIN public.gambar g
                ON l.id_gambar = g.id_gambar
            JOIN public.pengguna p
                ON l.id_pengguna = p.id_user
            JOIN public.users u
                ON p.id_user = u.id_user
            WHERE l.status = 'pending'
            """;

        List<Object> parameters = new ArrayList<>();

        if (category != null && !category.isBlank()) { // filter kategori laporan
            sql += " AND l.kategori_laporan = ?";
            parameters.add(category);
        }

        if (search != null && !search.isBlank()) { // search berdasarkan username pelapor
            sql += " AND LOWER(u.username) LIKE LOWER(?)";
            parameters.add("%" + search.trim() + "%");
        }

        String sortColumn = "l.created_at";

        if ("category".equalsIgnoreCase(sortBy)) {
            sortColumn = "l.kategori_laporan";
        }

        String direction = "ASC".equalsIgnoreCase(sortDirection) ? "ASC" : "DESC";
        sql += " ORDER BY " + sortColumn + " " + direction;
        sql += " LIMIT ? OFFSET ?";
        parameters.add(limit);
        parameters.add(offset);

        return jdbcTemplate.query(
            sql,
            (rs, rowNum) -> {
                Report report = new Report();

                report.setIdLaporan(rs.getInt("id_laporan"));
                report.setIdGambar(rs.getInt("id_gambar"));
                report.setImageUrl(rs.getString("image_url"));
                report.setImageTitle(rs.getString("image_title"));
                report.setReportedBy(rs.getString("reported_by"));
                report.setCategory(rs.getString("kategori_laporan"));
                report.setDescription(rs.getString("deskripsi_laporan"));

                if (rs.getTimestamp("created_at") != null) {
                    report.setCreatedAt(
                        rs.getTimestamp("created_at").toString()
                    );
                }
                return report;
            },
            parameters.toArray()
        );
    }

    // menghitung total laporan 
    public long countReports(String category, String search) {
        String sql = """
            SELECT COUNT(*)
            FROM public.laporan l
            JOIN public.pengguna p
                ON l.id_pengguna = p.id_user
            JOIN public.users u
                ON p.id_user = u.id_user
            WHERE l.status = 'pending'
            """;

        List<Object> parameters = new ArrayList<>();

        if (category != null && !category.isBlank()) {
            sql += " AND l.kategori_laporan = ?";
            parameters.add(category);
        }

        if (search != null && !search.isBlank()) {
            sql += " AND LOWER(u.username) LIKE LOWER(?)";
            parameters.add("%" + search.trim() + "%");
        }

        Long total = jdbcTemplate.queryForObject(
            sql,
            Long.class,
            parameters.toArray()
        );

        return total == null ? 0 : total;
    }

    // mengambil informasi laporan berdasarkan ID laporan
    public Report findReportById(int idLaporan) {
        String sql = """
            SELECT
                l.id_laporan,
                g.id_gambar,
                g.image_url,
                g.judul AS image_title,
                u.username AS reported_by,
                l.kategori_laporan,
                l.deskripsi_laporan,
                l.created_at
            FROM public.laporan l
            JOIN public.gambar g
                ON l.id_gambar = g.id_gambar
            JOIN public.pengguna p
                ON l.id_pengguna = p.id_user
            JOIN public.users u
                ON p.id_user = u.id_user
            WHERE l.id_laporan = ?
            """;

        List<Report> results = jdbcTemplate.query(
            sql,
            (rs, rowNum) -> {
                Report report = new Report();

                report.setIdLaporan(rs.getInt("id_laporan"));
                report.setIdGambar(rs.getInt("id_gambar"));
                report.setImageUrl(rs.getString("image_url"));
                report.setImageTitle(rs.getString("image_title"));
                report.setReportedBy(rs.getString("reported_by"));
                report.setCategory(rs.getString("kategori_laporan"));
                report.setDescription(rs.getString("deskripsi_laporan"));

                if (rs.getTimestamp("created_at") != null) {
                    report.setCreatedAt(
                        rs.getTimestamp("created_at").toString()
                    );
                }

                return report;
            },
            idLaporan
        );

        return results.isEmpty() ? null : results.get(0);
    }

    // mengambil ID admin berdasarkan username yang sedang login
    public Integer findAdminIdByUsername(String username) {

        String sql = """
            SELECT a.id_user
            FROM public.admin a
            JOIN public.users u
                ON a.id_user = u.id_user
            WHERE u.username = ?
            """;

        List<Integer> results = jdbcTemplate.query(
            sql,
            (rs, rowNum) -> rs.getInt("id_user"),
            username
        );

        return results.isEmpty() ? null : results.get(0);
    }

    // mengubah status laporan menjadi selesai
    public int updateReportStatus(int idLaporan) {

        String sql = """
            UPDATE public.laporan
            SET status = 'selesai'
            WHERE id_laporan = ?
              AND status = 'pending'
            """;

        return jdbcTemplate.update(sql, idLaporan);
    }

    // menyimpan report log admin ke tabel log_laporan
    public void insertReportLog(
            int idAdmin,
            int idLaporan,
            String action) {

        String sql = """
            INSERT INTO public.log_laporan
                (id_admin, id_laporan, action)
            VALUES (?, ?, ?)
            """;

        jdbcTemplate.update(sql, idAdmin, idLaporan, action);
    }

    // menghapus gambar berdasarkan ID gambar
    public int deletePicture(int idGambar) {
        String sql = """
            DELETE FROM public.gambar
            WHERE id_gambar = ?
            """;
        return jdbcTemplate.update(sql, idGambar);
    }
}
