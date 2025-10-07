package model;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import Controller.DB_Connection;
import Controller.UpdateRequestDialog;
import Security.PasswordUtil;

public class CustomerDashboard extends JFrame {
    private JTextField txtTitle;
    private JTextArea txtDescription;
    private JButton btnCreate, btnDelete, btnUpdate, btnSetting;
    private JTable tblRequests;
    private DefaultTableModel tblModel;
    private int customerId;
    private String username;

    public CustomerDashboard(int customerId, String username) {
        this.customerId = customerId;
        this.username = username;

        setTitle("Müşteri Paneli");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // Üst panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBorder(new EmptyBorder(5, 10, 5, 10));
        JLabel lblWelcome = new JLabel("Hoş geldin, " + username);
        JButton btnLogout = new JButton("Çıkış ❌");
        btnLogout.setBackground(new Color(220, 53, 69));
		btnLogout.setForeground(Color.WHITE);
        headerPanel.add(lblWelcome, BorderLayout.WEST);
        headerPanel.add(btnLogout, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        btnLogout.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, "Çıkış yapmak istediğinize emin misiniz?", "Onay", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                dispose();
                new LoginFrame().setVisible(true);
            }
        });

        // Orta panel
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        add(mainPanel, BorderLayout.CENTER);

        JPanel topPanel = new JPanel(new GridBagLayout());
        topPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        topPanel.add(new JLabel("Başlık:"), gbc);

        gbc.gridx = 1;
        txtTitle = new JTextField(30);
        topPanel.add(txtTitle, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        topPanel.add(new JLabel("Açıklama:"), gbc);

        gbc.gridx = 1;
        txtDescription = new JTextArea(3, 30);
        txtDescription.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        topPanel.add(new JScrollPane(txtDescription), gbc);

        mainPanel.add(topPanel, BorderLayout.NORTH);

        // Buton paneli
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonPanel.setBackground(new Color(245, 245, 245));

        btnCreate = new JButton("Talep Oluştur");
        btnCreate.setBackground(new Color(40, 167, 69));
        btnCreate.setForeground(Color.BLACK);

        btnDelete = new JButton("Seçili Talebi Sil");
        btnDelete.setBackground(new Color(220, 53, 69));
        btnDelete.setForeground(Color.BLACK);

        btnUpdate = new JButton("Talebi Güncelle");
        btnUpdate.setBackground(new Color(108, 117, 125));
        btnUpdate.setForeground(Color.BLACK);

        btnSetting = new JButton("Ayarlar");
        btnSetting.setBackground(new Color(0, 123, 255));
        btnSetting.setForeground(Color.BLACK);

        buttonPanel.add(btnCreate);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnSetting);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        // Tablo
        tblModel = new DefaultTableModel(new String[]{"ID", "Başlık", "Açıklama", "Durum"}, 0);
        tblRequests = new JTable(tblModel);
        tblRequests.setRowHeight(25);
        mainPanel.add(new JScrollPane(tblRequests), BorderLayout.CENTER);

        // Eventler
        btnCreate.addActionListener(e -> createRequest());
        btnDelete.addActionListener(e -> deleteRequest());
        btnUpdate.addActionListener(e -> openUpdateDialog());
        btnSetting.addActionListener(e -> showSettingsPanel());

        loadRequests();
    }

    private void createRequest() {
        String title = txtTitle.getText().trim();
        String description = txtDescription.getText().trim();

        if (title.isEmpty() || description.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Lütfen başlık ve açıklamayı doldurun.");
            return;
        }

        try (Connection conn = DB_Connection.connect()) {
            String sql = "INSERT INTO expertise_requests (customer_id, title, description, status, created_at) VALUES (?, ?, ?, 'Beklemede', NOW())";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, customerId);
            stmt.setString(2, title);
            stmt.setString(3, description);
            stmt.executeUpdate();

            JOptionPane.showMessageDialog(this, "Talep başarıyla oluşturuldu.");
            txtTitle.setText("");
            txtDescription.setText("");
            loadRequests();
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Talep oluşturulurken hata oluştu.");
        }
    }

    private void deleteRequest() {
        int selectedRow = tblRequests.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Lütfen silmek için bir talep seçin.");
            return;
        }

        int requestId = (int) tblModel.getValueAt(selectedRow, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Bu talebi silmek istediğinize emin misiniz?", "Onay", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DB_Connection.connect()) {
                String sql = "DELETE FROM expertise_requests WHERE id = ?";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setInt(1, requestId);
                stmt.executeUpdate();

                JOptionPane.showMessageDialog(this, "Talep başarıyla silindi.");
                loadRequests();
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Silme işlemi sırasında hata oluştu.");
            }
        }
    }

    private void openUpdateDialog() {
        int selectedRow = tblRequests.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Lütfen güncellemek için bir talep seçin.");
            return;
        }

        int requestId = (int) tblModel.getValueAt(selectedRow, 0);
        String title = (String) tblModel.getValueAt(selectedRow, 1);
        String description = (String) tblModel.getValueAt(selectedRow, 2);
        String status = (String) tblModel.getValueAt(selectedRow, 3);

        UpdateRequestDialog dialog = new UpdateRequestDialog(this, requestId, title, description, status);
        dialog.setVisible(true);

        if (dialog.isUpdated()) {
            loadRequests();
        }
    }

    private void loadRequests() {
        tblModel.setRowCount(0);

        try (Connection conn = DB_Connection.connect()) {
            String sql = "SELECT id, title, description, status FROM expertise_requests WHERE customer_id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, customerId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Object[] row = {
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("description"),
                        rs.getString("status"),
                };
                tblModel.addRow(row);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Talepler yüklenirken hata oluştu.");
        }
    }

    private void showSettingsPanel() {
        JFrame settingsFrame = new JFrame("Şifre Değiştir");
        settingsFrame.setSize(450, 250);
        settingsFrame.setLocationRelativeTo(this);
        settingsFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Eski Şifre
        JLabel lblOldPass = new JLabel("Eski Şifre:");
        JPasswordField txtOldPass = new JPasswordField(20);
        JButton btnToggle1 = new JButton("👁");
        btnToggle1.setMargin(new Insets(0, 0, 0, 0));
        btnToggle1.addActionListener(e -> {
            if (txtOldPass.getEchoChar() != '\u0000') {
                txtOldPass.setEchoChar('•');
            } else {
                txtOldPass.setEchoChar('\u0000');
            }
        });
        JPanel passPanel1 = new JPanel(new BorderLayout());
        passPanel1.add(txtOldPass, BorderLayout.CENTER);
        passPanel1.add(btnToggle1, BorderLayout.EAST);

        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(lblOldPass, gbc);
        gbc.gridx = 1;
        panel.add(passPanel1, gbc);

        // Yeni Şifre
        JLabel lblNewPass = new JLabel("Yeni Şifre:");
        JPasswordField txtNewPass = new JPasswordField(20);
        JButton btnToggle2 = new JButton("👁");
        btnToggle2.setMargin(new Insets(0, 0, 0, 0));
        btnToggle2.addActionListener(e -> {
            if (txtNewPass.getEchoChar() != '\u0000') {
                txtNewPass.setEchoChar('•');
            } else {
                txtNewPass.setEchoChar('\u0000');
            }
        });
        JPanel passPanel2 = new JPanel(new BorderLayout());
        passPanel2.add(txtNewPass, BorderLayout.CENTER);
        passPanel2.add(btnToggle2, BorderLayout.EAST);

        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(lblNewPass, gbc);
        gbc.gridx = 1;
        panel.add(passPanel2, gbc);

        // Yeni Şifre Tekrar
        JLabel lblConfirmPass = new JLabel("Yeni Şifre Tekrar:");
        JPasswordField txtConfirmPass = new JPasswordField(20);
        JButton btnToggle3 = new JButton("👁");
        btnToggle3.setMargin(new Insets(0, 0, 0, 0));
        btnToggle3.addActionListener(e -> {
            if (txtConfirmPass.getEchoChar() != '\u0000') {
                txtConfirmPass.setEchoChar('•');
            } else {
                txtConfirmPass.setEchoChar('\u0000');
            }
        });
        JPanel passPanel3 = new JPanel(new BorderLayout());
        passPanel3.add(txtConfirmPass, BorderLayout.CENTER);
        passPanel3.add(btnToggle3, BorderLayout.EAST);

        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(lblConfirmPass, gbc);
        gbc.gridx = 1;
        panel.add(passPanel3, gbc);

        // Şifreyi Güncelle Butonu
        JButton btnChange = new JButton("Şifreyi Güncelle");
        gbc.gridx = 0; gbc.gridy = 3;
        gbc.gridwidth = 2;
        panel.add(btnChange, gbc);

        settingsFrame.add(panel);
        settingsFrame.setVisible(true);

        // Buton aksiyonu (şifre kontrolleri ve DB güncellemesi)
        btnChange.addActionListener(e -> {
            String oldPass = new String(txtOldPass.getPassword());
            String newPass = new String(txtNewPass.getPassword());
            String confirmPass = new String(txtConfirmPass.getPassword());

            if (!newPass.equals(confirmPass)) {
                JOptionPane.showMessageDialog(settingsFrame, "Yeni şifreler eşleşmiyor!");
                return;
            }

            if (newPass.length() < 8 || !newPass.matches(".*[a-z].*") ||
                !newPass.matches(".*[A-Z].*") || !newPass.matches(".*\\d.*") ||
                !newPass.matches(".*[!@#$%^&*()_+\\-\\[\\]{};':\"\\\\|,.<>/?].*")) {
                JOptionPane.showMessageDialog(settingsFrame, "Şifre güvenlik kurallarına uymuyor!");
                return;
            }

            try (Connection conn = DB_Connection.connect()) {
                String sqlCheck = "SELECT password, salt FROM users WHERE id = ?";
                PreparedStatement stmtCheck = conn.prepareStatement(sqlCheck);
                stmtCheck.setInt(1, customerId);
                ResultSet rs = stmtCheck.executeQuery();

                if (rs.next()) {
                    String dbHash = rs.getString("password");
                    String saltStr = rs.getString("salt");
                    byte[] salt = PasswordUtil.stringToSalt(saltStr);
                    String oldPassHash = PasswordUtil.hashPassword(oldPass, salt);

                    if (!oldPassHash.equals(dbHash)) {
                        JOptionPane.showMessageDialog(settingsFrame, "Eski şifre yanlış!");
                        return;
                    }
                }

                byte[] newSalt = PasswordUtil.getSalt();
                String newHash = PasswordUtil.hashPassword(newPass, newSalt);
                String newSaltStr = PasswordUtil.saltToString(newSalt);

                String sqlUpdate = "UPDATE users SET password = ?, salt = ? WHERE id = ?";
                PreparedStatement stmtUpdate = conn.prepareStatement(sqlUpdate);
                stmtUpdate.setString(1, newHash);
                stmtUpdate.setString(2, newSaltStr);
                stmtUpdate.setInt(3, customerId);
                stmtUpdate.executeUpdate();

                JOptionPane.showMessageDialog(settingsFrame, "Şifre başarıyla değiştirildi!");
                settingsFrame.dispose();

            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(settingsFrame, "Şifre değiştirme sırasında hata oluştu!");
            }
        });
    }


    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CustomerDashboard(1, "Ferhat").setVisible(true));
    }
}
