import java.sql.*;
import java.util.Locale;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class AnggotaController {

    // Memuat data dari database ke dalam tabel
    public static void loadData(DefaultTableModel tableModel, JFrame frame) {
        tableModel.setRowCount(0);
        try (Connection conn = Koneksi.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM anggota")) {
            
            while (rs.next()) {
                String saldoFormat = String.format(Locale.US, "%,.2f", rs.getDouble("saldo_simpanan"));
                String pinjamanFormat = String.format(Locale.US, "%,.2f", rs.getDouble("total_pinjaman"));

                tableModel.addRow(new Object[]{
                        rs.getString("id_anggota"),
                        rs.getString("nama"),
                        rs.getString("alamat"),
                        saldoFormat,
                        pinjamanFormat
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(frame, "Gagal memuat data: " + e.getMessage());
        }
    }

    // Menambah data anggota ke database
    public static boolean tambahData(String id, String nama, String alamat, double saldo, double pinjaman, JFrame frame) {
        String sql = "INSERT INTO anggota (id_anggota, nama, alamat, saldo_simpanan, total_pinjaman) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.setString(2, nama);
            ps.setString(3, alamat);
            ps.setDouble(4, saldo);
            ps.setDouble(5, pinjaman);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(frame, "Gagal menambah anggota. Pastikan ID unik!\nError: " + e.getMessage());
            return false;
        }
    }

    // Memperbarui data anggota di database
    public static boolean editData(String id, String nama, String alamat, double saldo, double pinjaman, JFrame frame) {
        String sql = "UPDATE anggota SET nama = ?, alamat = ?, saldo_simpanan = ?, total_pinjaman = ? WHERE id_anggota = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nama);
            ps.setString(2, alamat);
            ps.setDouble(3, saldo);
            ps.setDouble(4, pinjaman);
            ps.setString(5, id); 
            
            int rowsUpdated = ps.executeUpdate();
            return rowsUpdated > 0;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(frame, "Gagal memperbarui data: " + e.getMessage());
            return false;
        }
    }
}