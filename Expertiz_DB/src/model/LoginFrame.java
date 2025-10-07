package model;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import Controller.DB_Connection;
import Security.PasswordUtil;
import Security.ResetPasswordFrame;

public class LoginFrame extends JFrame {
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JLabel lblMessage;
    private JButton btnLogin, btnForgotPassword, btnRegister;

    public LoginFrame() {
        setTitle("Giriş Ekranı");
        setSize(450, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);

      
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(245, 245, 245));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        add(mainPanel);

     
        JLabel lblTitle = new JLabel("Hoşgeldiniz", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 24));
        lblTitle.setForeground(new Color(50, 50, 50));
        mainPanel.add(lblTitle, BorderLayout.NORTH);

     
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(new Color(245, 245, 245));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

  
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Kullanıcı adı:"), gbc);

        gbc.gridx = 1;
        txtUsername = new JTextField(20);
        formPanel.add(txtUsername, gbc);

    
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Şifre:"), gbc);

        gbc.gridx = 1;
        txtPassword = new JPasswordField(20);
        JButton btnToggle = new JButton("👁");
        btnToggle.setMargin(new Insets(0,0,0,0));
        btnToggle.addActionListener(e -> {
            if(txtPassword.getEchoChar() != '\u0000') {
                txtPassword.setEchoChar('\u0000');
            } else {
                txtPassword.setEchoChar('•');
            }
        });
        JPanel passwordPanel = new JPanel(new BorderLayout());
        passwordPanel.add(txtPassword, BorderLayout.CENTER);
        passwordPanel.add(btnToggle, BorderLayout.EAST);
        formPanel.add(passwordPanel, gbc);

        mainPanel.add(formPanel, BorderLayout.CENTER);

     
        lblMessage = new JLabel(" ", SwingConstants.CENTER);
        lblMessage.setForeground(Color.RED);
        lblMessage.setFont(new Font("Arial", Font.PLAIN, 12));
        mainPanel.add(lblMessage, BorderLayout.SOUTH);

      
        JPanel buttonPanel = new JPanel(new BorderLayout());
        buttonPanel.setBackground(new Color(245, 245, 245));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttons.setBackground(new Color(245, 245, 245));
        btnLogin = new JButton("Giriş Yap");
        btnLogin.setBackground(new Color(40, 167, 69));
        btnLogin.setForeground(Color.WHITE);
        btnRegister = new JButton("Kayıt Ol");
        btnRegister.setBackground(new Color(0, 123, 255));
        btnRegister.setForeground(Color.WHITE);
        btnForgotPassword = new JButton("Şifremi Unuttum");
        btnForgotPassword.setBackground(new Color(255, 193, 7));
        btnForgotPassword.setForeground(Color.BLACK);

        buttons.add(btnLogin);
        buttons.add(btnRegister);
        buttons.add(btnForgotPassword);

      
        lblMessage = new JLabel(" ", SwingConstants.CENTER);
        lblMessage.setForeground(Color.RED);
        lblMessage.setFont(new Font("Arial", Font.PLAIN, 12));

      
        buttonPanel.add(buttons, BorderLayout.CENTER);
        buttonPanel.add(lblMessage, BorderLayout.SOUTH);

     
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

      
        btnLogin.addActionListener(e -> login());
        btnRegister.addActionListener(e -> new RegisterForm().setVisible(true));
        btnForgotPassword.addActionListener(e -> new ResetPasswordFrame().setVisible(true));
    }

    private void login() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            lblMessage.setText("Lütfen kullanıcı adı ve şifreyi girin!");
            return;
        }

        try (Connection conn = DB_Connection.connect()) {
            String sql = "SELECT id, password, salt, role, is_activite FROM users WHERE username = ?";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, username);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        String dbHash = rs.getString("password");
                        String saltStr = rs.getString("salt");
                        String role = rs.getString("role");
                        boolean isActive = rs.getBoolean("is_activite");
                        int userId = rs.getInt("id");

                        if (!isActive && role.equalsIgnoreCase("staff")) {
                            lblMessage.setText("Personel hesabınız henüz admin tarafından onaylanmadı.");
                            return;
                        }

                        byte[] salt = PasswordUtil.stringToSalt(saltStr);
                        String inputHash = PasswordUtil.hashPassword(password, salt);

                        if (inputHash.equals(dbHash)) {
                            dispose();

                            switch (role.toLowerCase()) {
                                case "customer":
                                    new CustomerDashboard(userId, username).setVisible(true);
                                    break;
                                case "staff":
                                    new StaffDashboard(userId, username).setVisible(true);
                                    break;
                                case "admin":
                                    new AdminDashboard(userId, username).setVisible(true);
                                    break;
                                default:
                                    JOptionPane.showMessageDialog(null, "Tanımlanamayan rol: " + role);
                            }

                        } else {
                        	lblMessage.setForeground(Color.RED);
                            lblMessage.setText("Hatalı kullanıcı adı veya şifre!");
                        }
                    } else {
                    	lblMessage.setForeground(Color.RED);
                        lblMessage.setText("Hatalı kullanıcı adı veya şifre!");
                    }
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            lblMessage.setText("Bağlantı hatası!");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
