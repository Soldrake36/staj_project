package Controller;

import Security.PasswordUtil;
import model.AdminDashboard;
import model.User;

import javax.swing.*;
import java.awt.*;

public class UserFormDialog extends JDialog {

    private JTextField txtFullName, txtUsername, txtTC, txtPosta, txtTel;
    private JPasswordField txtPassword, txtConfirmPassword;
    private JComboBox<String> cmbis_activite;
    private JComboBox<String> cmbRole; 
    private JButton btnSave, btnCancel;
    

    private User user;
    private AdminDashboard parent;

    public UserFormDialog(AdminDashboard parent, User user) {
        super(parent, true);
        this.parent = parent;
        this.user = user;

        setTitle(user == null ? "Yeni Personel" : "Personel Düzenle");
        setSize(420, 500);
        setLocationRelativeTo(parent);
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

    
        gbc.gridx = 0;
        gbc.gridy = 0;
        add(new JLabel("Ad Soyad:"), gbc);
        gbc.gridx = 1;
        txtFullName = new JTextField(20);
        add(txtFullName, gbc);

        
        gbc.gridx = 0;
        gbc.gridy = 1;
        add(new JLabel("Kullanıcı Adı:"), gbc);
        gbc.gridx = 1;
        txtUsername = new JTextField(20);
        add(txtUsername, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        add(new JLabel("TC kimlik numarası:"), gbc);
        gbc.gridx = 1;
        txtTC = new JTextField(20);
        add(txtTC, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        add(new JLabel("E-Posta adresi:"), gbc);
        gbc.gridx = 1;
        txtPosta = new JTextField(20);
        add(txtPosta, gbc);

        gbc.gridx = 0;
        gbc.gridy = 4;
        add(new JLabel("Telefon numarası:"), gbc);
        gbc.gridx = 1;
        txtTel = new JTextField(20);
        add(txtTel, gbc);

        gbc.gridx = 0;
        gbc.gridy = 5;
        add(new JLabel("Şifre:"), gbc);
        gbc.gridx = 1;
        JPanel passPanel1 = new JPanel(new BorderLayout());
        txtPassword = new JPasswordField(20);
        JButton btnTogglePass1 = new JButton("👁");
        btnTogglePass1.setMargin(new Insets(0, 0, 0, 0));
        btnTogglePass1.addActionListener(ev -> {
            if (txtPassword.getEchoChar() != '\u0000')
                txtPassword.setEchoChar('\u0000');
            else
                txtPassword.setEchoChar('•');
        });
        passPanel1.add(txtPassword, BorderLayout.CENTER);
        passPanel1.add(btnTogglePass1, BorderLayout.EAST);
        add(passPanel1, gbc);

        gbc.gridx = 0;
        gbc.gridy = 6;
        add(new JLabel("Şifre Tekrar:"), gbc);
        gbc.gridx = 1;
        JPanel passPanel2 = new JPanel(new BorderLayout());
        txtConfirmPassword = new JPasswordField(20);
        JButton btnTogglePass2 = new JButton("👁");
        btnTogglePass2.setMargin(new Insets(0, 0, 0, 0));
        btnTogglePass2.addActionListener(ev -> {
            if (txtConfirmPassword.getEchoChar() != '\u0000')
                txtConfirmPassword.setEchoChar('\u0000');
            else
                txtConfirmPassword.setEchoChar('•');
        });
        passPanel2.add(txtConfirmPassword, BorderLayout.CENTER);
        passPanel2.add(btnTogglePass2, BorderLayout.EAST);
        add(passPanel2, gbc);

        gbc.gridx = 0;
        gbc.gridy = 7;
        add(new JLabel("Rol:"), gbc);
        gbc.gridx = 1;
        cmbRole = new JComboBox<>(new String[]{"staff", "admin"});
        add(cmbRole, gbc);
        
        gbc.gridx = 0;
        gbc.gridy = 8;
        add(new JLabel("Durum:"), gbc);
        gbc.gridx = 1;
        cmbis_activite = new JComboBox<>(new String[]{"active", "inactive"});
        add(cmbis_activite, gbc);

        gbc.gridx = 0;
        gbc.gridy = 9;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        JPanel panelButtons = new JPanel();
        btnSave = new JButton("Kaydet");
        btnCancel = new JButton("İptal");

        btnSave.setBackground(Color.GREEN);
        btnSave.setForeground(Color.BLACK);
        btnCancel.setBackground(Color.RED);
        btnCancel.setForeground(Color.BLACK);

        panelButtons.add(btnSave);
        panelButtons.add(btnCancel);
        add(panelButtons, gbc);

        if (user != null) {
            txtFullName.setText(user.getfullname());
            txtUsername.setText(user.getusername());
            txtTC.setText(user.gettcno());
            txtPosta.setText(user.getposta());
            txtTel.setText(user.gettel());
            cmbRole.setSelectedItem(user.getrole());
            cmbis_activite.setSelectedItem(user.getis_activite() ? "active" : "inactive");
        }

        btnSave.addActionListener(e -> saveUser());
        btnCancel.addActionListener(e -> dispose());
    }

    private void saveUser() {
        String fullName = txtFullName.getText().trim();
        String username = txtUsername.getText().trim();
        String tcno = txtTC.getText().trim();
        String posta = txtPosta.getText().trim();
        String Tel = txtTel.getText().trim();
        String role = cmbRole.getSelectedItem().toString();
        boolean is_activite = cmbis_activite.getSelectedItem().toString().equalsIgnoreCase("active");
        String password = new String(txtPassword.getPassword()).trim();
        String confirmPassword = new String(txtConfirmPassword.getPassword()).trim();

        try {
            UserDAO dao = new UserDAO();
            Integer excludeId = user != null ? user.getid() : null;

            if (user == null) {
                if (fullName.isEmpty() || username.isEmpty() || tcno.isEmpty() || posta.isEmpty() || Tel.isEmpty()
                        || password.isEmpty() || confirmPassword.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Lütfen tüm alanları doldurun!");
                    return;
                }
            } else {
            	if (username.isEmpty()) username = user.getusername();
                if (fullName.isEmpty()) fullName = user.getfullname();
                if (tcno.isEmpty()) tcno = user.gettcno();
                if (posta.isEmpty()) posta = user.getposta();
                if (Tel.isEmpty()) Tel = user.gettel();
            }

            if (!tcno.matches("\\d{11}")) {
                JOptionPane.showMessageDialog(this, "TC Kimlik No 11 haneli rakam olmalı!");
                return;
            }
            if (!posta.matches("^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$")) {
                JOptionPane.showMessageDialog(this, "Geçerli bir e-posta girin!");
                return;
            }
            if (!Tel.matches("05\\d{9}")) {
                JOptionPane.showMessageDialog(this, "Geçerli bir telefon numarası girin (05XXXXXXXXX)!");
                return;
            }
            
            if (password.length() < 8 || !password.matches(".*[a-z].*") ||
                    !password.matches(".*[A-Z].*") || !password.matches(".*[0-9].*") ||
                    !password.matches(".*[!@#$%^&*()_+\\-\\[\\]{};':\"\\\\|,.<>\\/?].*")) {
                    JOptionPane.showMessageDialog(this, "Şifre güvenlik kurallarına uymuyor!");
                    return;
                }
            
            if (!password.isEmpty() && !password.equals(confirmPassword)) {
                JOptionPane.showMessageDialog(this, "Şifreler eşleşmiyor!");
                return;
            }

            if (!dao.isUsernameUnique(username, excludeId)) {
                JOptionPane.showMessageDialog(this, "Bu kullanıcı adı zaten mevcut!");
                return;
            }

            String passwordHash = null;
            String saltStr = null;

            if (!password.isEmpty()) {
                byte[] salt = PasswordUtil.getSalt();
                passwordHash = PasswordUtil.hashPassword(password, salt);
                saltStr = PasswordUtil.saltToString(salt);
            }

            if (user == null) {
                User newUser = new User(0, username, fullName, tcno, posta, Tel,role, is_activite, null);
                dao.insertUser(newUser, passwordHash, saltStr);
                JOptionPane.showMessageDialog(this, "Personel başarıyla eklendi!");
            } else {
            	user.setusername(username);
                user.setfullname(fullName);
                user.setrole(role);
                user.settcno(tcno);
                user.setposta(posta);
                user.settel(Tel);
                user.setis_activite(is_activite);
                dao.updateUser(user);

                if (passwordHash != null) {
                    dao.resetPassword(user.getid(), passwordHash, saltStr);
                }

                JOptionPane.showMessageDialog(this, "Personel başarıyla güncellendi!");
            }

            dispose();
            parent.showUsersTable();

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Kullanıcı kaydedilirken hata oluştu!");
        }
    }
}
