package Security;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import Controller.DB_Connection;
import model.LoginFrame;

public class ResetPasswordFrame extends JFrame {

    private JTextField txtUsername;
    private JPasswordField txtNewPassword, txtConfirmPassword;
    private JButton btnReset;

    public ResetPasswordFrame() {
        setTitle("Şifre Sıfırlama");
        setSize(350, 200);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new GridLayout(4, 2, 10, 10));

        add(new JLabel("Kullanıcı Adı:"));
        txtUsername = new JTextField();
        add(txtUsername);

        add(new JLabel("Yeni Şifre:"));
        txtNewPassword = new JPasswordField();
        add(txtNewPassword);

        add(new JLabel("Yeni Şifre Tekrar:"));
        txtConfirmPassword = new JPasswordField();
        add(txtConfirmPassword);

        btnReset = new JButton("Şifreyi Sıfırla");
        add(btnReset);
        add(new JLabel()); // boşluk

        btnReset.addActionListener(e -> resetPassword());
    }

    private void resetPassword() {
        String username = txtUsername.getText().trim();
        String newPassword = new String(txtNewPassword.getPassword()).trim();
        String confirmPassword = new String(txtConfirmPassword.getPassword()).trim();

        if (username.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Lütfen tüm alanları doldurun.");
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, "Şifreler eşleşmiyor.");
            return;
        }

        try {
            // 🔹 Yeni salt üret
            byte[] salt = PasswordUtil.getSalt();
            String hashedPassword = PasswordUtil.hashPassword(newPassword, salt);
            String saltStr = PasswordUtil.saltToString(salt);

            String sql = "UPDATE users SET password = ?, salt = ? WHERE username = ?";
            try (Connection conn = DB_Connection.connect();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setString(1, hashedPassword);
                stmt.setString(2, saltStr);
                stmt.setString(3, username);

                int rows = stmt.executeUpdate();
                if (rows > 0) {
                    JOptionPane.showMessageDialog(this, "Şifre başarıyla güncellendi!");
                    this.dispose();
                    new LoginFrame().setVisible(true);
                } else {
                    JOptionPane.showMessageDialog(this, "Kullanıcı adı bulunamadı.");
                }

            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Veritabanı hatası: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ResetPasswordFrame().setVisible(true));
    }
}
