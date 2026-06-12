import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

// Parent Class
public class Transaksi {
    protected String idAnggota;
    protected double jumlah;

    public Transaksi(String idAnggota, double jumlah) {
        this.idAnggota = idAnggota;
        this.jumlah = jumlah;
    }

    // Metode yang akan di-override (Polymorphism)
    public void eksekusi() throws SQLException {
        try (Connection conn = Koneksi.getConnection()) {
            // 1. Tambah Riwayat Transaksi
            String sqlTrans = "INSERT INTO transaksi (id_anggota, jenis_transaksi, jumlah) VALUES (?, 'Simpanan', ?)";
            PreparedStatement psTrans = conn.prepareStatement(sqlTrans);
            psTrans.setString(1, idAnggota);
            psTrans.setDouble(2, jumlah);
            psTrans.executeUpdate();

            // 2. Update Saldo Simpanan Anggota (Ditambah)
            String sqlAnggota = "UPDATE anggota SET saldo_simpanan = saldo_simpanan + ? WHERE id_anggota = ?";
            PreparedStatement psAnggota = conn.prepareStatement(sqlAnggota);
            psAnggota.setDouble(1, jumlah);
            psAnggota.setString(2, idAnggota);
            psAnggota.executeUpdate();
        }
    }
}

// Child Class 1: Pinjaman
class Pinjaman extends Transaksi {
    public Pinjaman(String idAnggota, double jumlah) {
        super(idAnggota, jumlah);
    }

    @Override // Overriding Method
    public void eksekusi() throws SQLException {
        try (Connection conn = Koneksi.getConnection()) {
            String sqlTrans = "INSERT INTO transaksi (id_anggota, jenis_transaksi, jumlah) VALUES (?, 'Pinjaman', ?)";
            PreparedStatement psTrans = conn.prepareStatement(sqlTrans);
            psTrans.setString(1, idAnggota);
            psTrans.setDouble(2, jumlah);
            psTrans.executeUpdate();

            // Update Total Pinjaman Anggota
            String sqlAnggota = "UPDATE anggota SET total_pinjaman = total_pinjaman + ? WHERE id_anggota = ?";
            PreparedStatement psAnggota = conn.prepareStatement(sqlAnggota);
            psAnggota.setDouble(1, jumlah);
            psAnggota.setString(2, idAnggota);
            psAnggota.executeUpdate();
        }
    }
}

// Child Class 2: Penarikan
class Penarikan extends Transaksi {
    public Penarikan(String idAnggota, double jumlah) {
        super(idAnggota, jumlah);
    }

    @Override // Overriding Method
    public void eksekusi() throws SQLException {
        try (Connection conn = Koneksi.getConnection()) {
            String sqlTrans = "INSERT INTO transaksi (id_anggota, jenis_transaksi, jumlah) VALUES (?, 'Penarikan', ?)";
            PreparedStatement psTrans = conn.prepareStatement(sqlTrans);
            psTrans.setString(1, idAnggota);
            psTrans.setDouble(2, jumlah);
            psTrans.executeUpdate();

            // Update Saldo Simpanan Anggota (Dikurangi)
            String sqlAnggota = "UPDATE anggota SET saldo_simpanan = saldo_simpanan - ? WHERE id_anggota = ?";
            PreparedStatement psAnggota = conn.prepareStatement(sqlAnggota);
            psAnggota.setDouble(1, jumlah);
            psAnggota.setString(2, idAnggota);
            psAnggota.executeUpdate();
        }
    }
}