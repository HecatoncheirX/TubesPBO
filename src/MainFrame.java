import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class MainFrame extends JFrame {
    private JTextField txtId, txtNama, txtAlamat, txtSaldo, txtPinjaman, txtJumlah;
    private JComboBox<String> cbJenisTrans;
    private JTable tableAnggota;
    private DefaultTableModel tableModel;
    private JButton btnSimpanAnggota, btnEditAnggota, btnProsesTrans, btnBatal;

    public MainFrame() {
        setTitle("Aplikasi Koperasi Simpan & Pinjam");
        setSize(950, 650); 
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        btnSimpanAnggota = new JButton("Daftar Baru") {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(new Color(46, 139, 87)); 
                g.fillRect(0, 0, getWidth(), getHeight());
                super.paintComponent(g);
            }
        };
        btnSimpanAnggota.setForeground(Color.WHITE);
        btnSimpanAnggota.setContentAreaFilled(false);
        btnEditAnggota = new JButton("Edit Data");
        btnBatal = new JButton("Batal / Clear");
        btnProsesTrans = new JButton("Proses Transaksi");

        Font fontBesar = new Font("SansSerif", Font.PLAIN, 14);
        txtId = new JTextField();
        txtNama = new JTextField();
        txtAlamat = new JTextField();
        txtSaldo = new JTextField("0"); 
        txtPinjaman = new JTextField("0"); 
        txtJumlah = new JTextField();
        txtJumlah.setFont(fontBesar); 
        
        cbJenisTrans = new JComboBox<>(new String[]{"Simpanan", "Penarikan", "Pinjaman"});
        cbJenisTrans.setFont(fontBesar); 
        btnProsesTrans.setFont(new Font("SansSerif", Font.BOLD, 13));

        JPanel panelKiri = new JPanel(new BorderLayout(0, 10)); 
        panelKiri.setBorder(BorderFactory.createTitledBorder("Form Operasional"));
        panelKiri.setPreferredSize(new Dimension(320, 600));

        JPanel panelAnggota = new JPanel(new GridLayout(11, 1, 3, 3));
        panelAnggota.add(new JLabel(" ID Anggota (e.g KOP003):")); panelAnggota.add(txtId);
        panelAnggota.add(new JLabel(" Nama Anggota:")); panelAnggota.add(txtNama);
        panelAnggota.add(new JLabel(" Alamat:")); panelAnggota.add(txtAlamat);
        panelAnggota.add(new JLabel(" Saldo Simpanan (Rp):")); panelAnggota.add(txtSaldo);
        panelAnggota.add(new JLabel(" Total Pinjaman (Rp):")); panelAnggota.add(txtPinjaman);
        
        JPanel panelTombolAnggota = new JPanel(new GridLayout(1, 3, 5, 0));
        panelTombolAnggota.add(btnSimpanAnggota); panelTombolAnggota.add(btnEditAnggota); panelTombolAnggota.add(btnBatal);
        panelAnggota.add(panelTombolAnggota);
        
        JPanel panelTrans = new JPanel(new GridLayout(4, 1, 5, 5)); 
        panelTrans.setBorder(BorderFactory.createTitledBorder("Transaksi Keuangan"));
        
        JPanel barisJenis = new JPanel(new BorderLayout(5, 0));
        barisJenis.add(new JLabel("Jenis Transaksi: "), BorderLayout.WEST); barisJenis.add(cbJenisTrans, BorderLayout.CENTER);
        
        JPanel barisJumlah = new JPanel(new BorderLayout(5, 0));
        barisJumlah.add(new JLabel("Jumlah (Rp):     "), BorderLayout.WEST); barisJumlah.add(txtJumlah, BorderLayout.CENTER);

        panelTrans.add(barisJenis); panelTrans.add(barisJumlah); panelTrans.add(btnProsesTrans);
        panelKiri.add(panelAnggota, BorderLayout.NORTH); panelKiri.add(panelTrans, BorderLayout.SOUTH);
        add(panelKiri, BorderLayout.WEST);

        tableModel = new DefaultTableModel(new String[]{"ID Anggota", "Nama", "Alamat", "Saldo Simpanan", "Total Pinjaman"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        tableAnggota = new JTable(tableModel);
        tableAnggota.setRowHeight(25); 
        JScrollPane scrollPane = new JScrollPane(tableAnggota);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Data Anggota Koperasi (Klik baris untuk Edit)"));
        add(scrollPane, BorderLayout.CENTER);

        tableAnggota.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tableAnggota.getSelectedRow();
                if (row != -1) {
                    txtId.setText(tableModel.getValueAt(row, 0).toString());
                    txtNama.setText(tableModel.getValueAt(row, 1).toString());
                    txtAlamat.setText(tableModel.getValueAt(row, 2).toString());
                    txtSaldo.setText(tableModel.getValueAt(row, 3).toString().replace(",", ""));
                    txtPinjaman.setText(tableModel.getValueAt(row, 4).toString().replace(",", ""));
                    txtId.setEditable(false);
                    txtId.setBackground(Color.LIGHT_GRAY);
                }
            }
        });

        btnSimpanAnggota.addActionListener(e -> tambahAnggota());
        btnEditAnggota.addActionListener(e -> editAnggota());
        btnBatal.addActionListener(e -> clearFields());
        btnProsesTrans.addActionListener(e -> prosesTransaksi());

        loadDataAnggota();
    }

    private void loadDataAnggota() {
        AnggotaController.loadData(tableModel, this);
    }

    private void tambahAnggota() {
        if (txtId.getText().isEmpty() || txtNama.getText().isEmpty() || txtAlamat.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "ID, Nama, dan Alamat wajib diisi!");
            return;
        }
        try {
            double saldo = txtSaldo.getText().isEmpty() ? 0 : Double.parseDouble(txtSaldo.getText());
            double pinjaman = txtPinjaman.getText().isEmpty() ? 0 : Double.parseDouble(txtPinjaman.getText());
            
            if (AnggotaController.tambahData(txtId.getText(), txtNama.getText(), txtAlamat.getText(), saldo, pinjaman, this)) {
                JOptionPane.showMessageDialog(this, "Anggota berhasil didaftarkan!");
                loadDataAnggota();
                clearFields();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Format Saldo/Pinjaman harus berupa angka tanpa koma!");
        }
    }

    private void editAnggota() {
        if (txtId.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih data dari tabel terlebih dahulu!");
            return;
        }
        try {
            double saldo = Double.parseDouble(txtSaldo.getText());
            double pinjaman = Double.parseDouble(txtPinjaman.getText());
            
            if (AnggotaController.editData(txtId.getText(), txtNama.getText(), txtAlamat.getText(), saldo, pinjaman, this)) {
                JOptionPane.showMessageDialog(this, "Data anggota berhasil diperbarui!");
                loadDataAnggota();
                clearFields();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Format Saldo/Pinjaman saat edit harus berupa angka tanpa koma!");
        }
    }

    private void prosesTransaksi() {
        String id = txtId.getText().trim();
        String jenis = (String) cbJenisTrans.getSelectedItem();
        String jumlahStr = txtJumlah.getText().trim();

        if (id.isEmpty() || jumlahStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih anggota dari tabel dan isi jumlah transaksi!"); return;
        }
        try {
            double jumlah = Double.parseDouble(jumlahStr);
            double saldoSaatIni = Double.parseDouble(txtSaldo.getText().trim()); 
            Transaksi transaksi;

            if (jenis.equals("Penarikan") && jumlah > saldoSaatIni) {
                JOptionPane.showMessageDialog(this, "Tarik Gagal: Saldo tidak mencukupi!"); return; 
            }
            if (jenis.equals("Pinjaman") && saldoSaatIni == 0) {
                JOptionPane.showMessageDialog(this, "Pinjaman Ditolak: Anggota tidak memiliki jaminan!"); return; 
            }

            if (jenis.equals("Simpanan")) transaksi = new Transaksi(id, jumlah);
            else if (jenis.equals("Penarikan")) transaksi = new Penarikan(id, jumlah);
            else transaksi = new Pinjaman(id, jumlah);

            transaksi.eksekusi();
            JOptionPane.showMessageDialog(this, "Transaksi " + jenis + " sukses!");
            loadDataAnggota(); clearFields();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Format jumlah uang transaksi salah!");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memproses transaksi: " + e.getMessage());
        }
    }

    private void clearFields() {
        txtId.setText(""); txtNama.setText(""); txtAlamat.setText(""); txtSaldo.setText("0"); txtPinjaman.setText("0"); txtJumlah.setText("");
        txtId.setEditable(true); txtId.setBackground(Color.WHITE); tableAnggota.clearSelection();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}