package model;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import Controller.DB_Connection;
import Security.PasswordUtil;

public class RegisterForm extends JFrame {
    private JTextField txtFullName, txtUsername, txtTC, txtPosta, txtTel;
    private JPasswordField txtPassword, txtPasswordConfirm;
    private JButton btnRegister;

    public RegisterForm() {
        setTitle("Müşteri Kayıt Formu");
        setSize(450, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.setBackground(new Color(245, 245, 245));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

     
        JLabel lblTitle = new JLabel("Müşteri Kayıt Formu", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 22));
        lblTitle.setForeground(new Color(50, 50, 50));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(lblTitle, gbc);
        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.WEST;

        int row = 1;

        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(new JLabel("Ad Soyad:"), gbc);
        txtFullName = new JTextField();
        txtFullName.setPreferredSize(new Dimension(250, 30));
        gbc.gridx = 1;
        panel.add(txtFullName, gbc);

       
        row++;
        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(new JLabel("Kullanıcı Adı:"), gbc);
        txtUsername = new JTextField();
        txtUsername.setPreferredSize(new Dimension(250, 30));
        gbc.gridx = 1;
        panel.add(txtUsername, gbc);

      
        row++;
        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(new JLabel("TC Kimlik No:"), gbc);
        txtTC = new JTextField();
        txtTC.setPreferredSize(new Dimension(250, 30));
        gbc.gridx = 1;
        panel.add(txtTC, gbc);

        row++;
        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(new JLabel("E-Posta:"), gbc);
        txtPosta = new JTextField();
        txtPosta.setPreferredSize(new Dimension(250, 30));
        gbc.gridx = 1;
        panel.add(txtPosta, gbc);

       
        row++;
        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(new JLabel("Telefon Numarası:"), gbc);
        txtTel = new JTextField();
        txtTel.setPreferredSize(new Dimension(250, 30));
        gbc.gridx = 1;
        panel.add(txtTel, gbc);

     
        row++;
        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(new JLabel("Şifre:"), gbc);
        txtPassword = new JPasswordField();
        txtPassword.setPreferredSize(new Dimension(250, 30));
        JPanel passPanel1 = new JPanel(new BorderLayout());
        passPanel1.add(txtPassword, BorderLayout.CENTER);
        JButton btnToggle1 = new JButton("👁");
        btnToggle1.setMargin(new Insets(0, 0, 0, 0));
        btnToggle1.setPreferredSize(new Dimension(30, 30));
        btnToggle1.addActionListener(e -> {
            if (txtPassword.getEchoChar() != '\u0000') txtPassword.setEchoChar('\u0000');
            else txtPassword.setEchoChar('•');
        });
        passPanel1.add(btnToggle1, BorderLayout.EAST);
        gbc.gridx = 1;
        panel.add(passPanel1, gbc);

       
        row++;
        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(new JLabel("Şifre Tekrar:"), gbc);
        txtPasswordConfirm = new JPasswordField();
        txtPasswordConfirm.setPreferredSize(new Dimension(250, 30));
        JPanel passPanel2 = new JPanel(new BorderLayout());
        passPanel2.add(txtPasswordConfirm, BorderLayout.CENTER);
        JButton btnToggle2 = new JButton("👁");
        btnToggle2.setMargin(new Insets(0, 0, 0, 0));
        btnToggle2.setPreferredSize(new Dimension(30, 30));
        btnToggle2.addActionListener(e -> {
            if (txtPasswordConfirm.getEchoChar() != '\u0000') txtPasswordConfirm.setEchoChar('\u0000');
            else txtPasswordConfirm.setEchoChar('•');
        });
        passPanel2.add(btnToggle2, BorderLayout.EAST);
        gbc.gridx = 1;
        panel.add(passPanel2, gbc);

        row++;
        btnRegister = new JButton("Kayıt Ol");
        btnRegister.setBackground(new Color(70, 130, 180));
        btnRegister.setForeground(Color.WHITE);
        btnRegister.setFocusPainted(false);
        btnRegister.setPreferredSize(new Dimension(200, 40));
        btnRegister.setFont(new Font("Arial", Font.BOLD, 14));
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(btnRegister, gbc);

        btnRegister.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnRegister.setBackground(new Color(100, 149, 237));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnRegister.setBackground(new Color(70, 130, 180));
            }
        });

        add(panel);
        btnRegister.addActionListener(e -> registerUser());
        getRootPane().setDefaultButton(btnRegister);
    }

  
    private boolean isUserNameTaken(String username) {
        String sql = "SELECT COUNT(*) FROM users WHERE username = ?";
        try (Connection conn = DB_Connection.connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    private void registerUser() {
        String fullName = txtFullName.getText().trim();
        String username = txtUsername.getText().trim();
        String tcno = txtTC.getText().trim();
        String posta = txtPosta.getText().trim();
        String tel = txtTel.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();
        String passwordConfirm = new String(txtPasswordConfirm.getPassword()).trim();

        if (fullName.isEmpty() || username.isEmpty() || password.isEmpty() || passwordConfirm.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Lütfen tüm alanları doldurun.");
            return;
        }
        
        if (!tcno.matches("\\d{11}")) {
            JOptionPane.showMessageDialog(this, "TC Kimlik No 11 haneli rakam olmalı!");
            return;
        }
        if (!posta.matches("^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$")) {
            JOptionPane.showMessageDialog(this, "Geçerli bir e-posta girin!");
            return;
        }
        if (!tel.matches("05\\d{9}")) {
            JOptionPane.showMessageDialog(this, "Geçerli bir telefon numarası girin (05XXXXXXXXX)!");
            return;
        }
        
        if (!password.equals(passwordConfirm)) {
            JOptionPane.showMessageDialog(this, "Şifreler eşleşmiyor!");
            return;
        }
        if (password.length() < 8 || !password.matches(".*[a-z].*") ||
            !password.matches(".*[A-Z].*") || !password.matches(".*[0-9].*") ||
            !password.matches(".*[!@#$%^&*()_+\\-\\[\\]{};':\"\\\\|,.<>\\/?].*")) {
            JOptionPane.showMessageDialog(this, "Şifre güvenlik kurallarına uymuyor!");
            return;
        }
        if (isUserNameTaken(username)) {
            JOptionPane.showMessageDialog(this, "Bu kullanıcı adı zaten alınmış!");
            return;
        }

        try {
            byte[] salt = PasswordUtil.getSalt();
            String hashedPassword = PasswordUtil.hashPassword(password, salt);
            String saltStr = PasswordUtil.saltToString(salt);
            String dbRole = "customer";
            boolean isApproved = true;

            String sql = "INSERT INTO users (full_name, username, tc_no, email, phone, password, salt, role, approved) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
            try (Connection conn = DB_Connection.connect(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            	stmt.setString(1, fullName);
            	stmt.setString(2, username);
                stmt.setString(3, tcno);
                stmt.setString(4, posta);
                stmt.setString(5, tel);
                stmt.setString(6, hashedPassword);
                stmt.setString(7, saltStr);
                stmt.setString(8, dbRole);
                stmt.setBoolean(9, isApproved);

                int rows = stmt.executeUpdate();
                if (rows > 0) {
                    JOptionPane.showMessageDialog(this, "Kayıt başarılı! Giriş yapabilirsiniz.");
                    this.dispose();
                    new LoginFrame().setVisible(true);
                } else {
                    JOptionPane.showMessageDialog(this, "Kayıt başarısız.");
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Hata: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new RegisterForm().setVisible(true));
    }
}
