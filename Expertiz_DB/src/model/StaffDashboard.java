package model;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import Controller.RequestDAO;
import Controller.UserDAO;
import Controller.DB_Connection;
import Controller.ReportsDAO;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import Security.PasswordUtil;
import java.util.List;

public class StaffDashboard extends JFrame {
	private int currentUserId;
	private String username;

	private JPanel contentPanel;
	private JTable tableUsers;
	private DefaultTableModel userTableModel;

	private JPanel reportPanel;
	private JLabel lblApproved,lblRejected;
	private ReportsDAO reportsDAO;

	 public StaffDashboard(int currentUserId, String username) {
	        this.currentUserId = currentUserId;
	        this.username = username;
	        
		setTitle("Personel Paneli");
		setSize(650, 350);
		setLocationRelativeTo(null);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

		reportsDAO = new ReportsDAO();

		
		JPanel mainPanel = new JPanel(new BorderLayout());
		getContentPane().add(mainPanel);

		
		JPanel sideMenu = new JPanel();
		sideMenu.setLayout(new GridBagLayout());
		sideMenu.setBackground(new Color(45, 45, 45));
		sideMenu.setPreferredSize(new Dimension(200, getHeight()));

		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(10, 10, 10, 10);
		gbc.gridx = 0;
		gbc.gridy = 0;
		gbc.anchor = GridBagConstraints.NORTH;

		JButton btnUsers = createMenuButton("Kullanıcılar 📦");
		sideMenu.add(btnUsers, gbc);

		gbc.gridy++;
		JButton btnRequest = createMenuButton("Talepler 📋");
		sideMenu.add(btnRequest, gbc);

		gbc.gridy++;
		JButton btnSetting = createMenuButton("Ayarlar ⚙️");
		sideMenu.add(btnSetting, gbc);

		mainPanel.add(sideMenu, BorderLayout.WEST);

	
		JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		topPanel.setBackground(Color.BLACK);
		JButton btnLogout = new JButton("Çıkış ❌");
		btnLogout.setBackground(new Color(220, 53, 69));
		btnLogout.setForeground(Color.WHITE);
		topPanel.add(btnLogout);
		mainPanel.add(topPanel, BorderLayout.NORTH);

		contentPanel = new JPanel(new BorderLayout());
		contentPanel.setBackground(Color.WHITE);
		JLabel lblPlaceholder = new JLabel("İçerikler burada görüntülenecek", SwingConstants.CENTER);
		contentPanel.add(lblPlaceholder, BorderLayout.CENTER);
		mainPanel.add(contentPanel, BorderLayout.CENTER);

		
		btnRequest.addActionListener(e -> showRequestsTable());
		btnUsers.addActionListener(e -> showUsersTable());
		btnSetting.addActionListener(e -> showSettings());
		btnLogout.addActionListener(e -> {
			int confirm = JOptionPane.showConfirmDialog(this, "Çıkış yapmak istediğinize emin misiniz?", "Onay",
					JOptionPane.YES_NO_OPTION);
			if (confirm == JOptionPane.YES_OPTION) {
				dispose();
				new LoginFrame().setVisible(true);
			}
		});
	}

	private JButton createMenuButton(String text) {
		JButton button = new JButton(text);
		button.setPreferredSize(new Dimension(160, 40));
		button.setFocusPainted(false);
		button.setBackground(new Color(70, 70, 70));
		button.setForeground(Color.WHITE);
		return button;
	}

	
	private void showUsersTable() {
		UserDAO dao = new UserDAO();
		List<User> users = null;
		try {
			users = dao.getUsers(null, "ALL", "ALL"); 
		} catch (SQLException e) {
			e.printStackTrace();
			JOptionPane.showMessageDialog(this, "Kullanıcılar yüklenirken hata oluştu!");
			return;
		}

		String[] columnNames = { "ID", "Ad Soyad", "Kullanıcı Adı", "Rol", "Durum", "Oluşturulma Tarihi" };
		Object[][] data = new Object[users.size()][];
		for (int i = 0; i < users.size(); i++) {
			User u = users.get(i);
			data[i] = new Object[] { u.getid(), u.getfullname(), u.getusername(), u.getrole(), u.getis_activite(),
					u.getcreatedAt() };
		}

		userTableModel = new DefaultTableModel(data, columnNames) {
			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};

		tableUsers = new JTable(userTableModel);
		tableUsers.setRowHeight(25);

		
		JTextField txtSearch = new JTextField();
		txtSearch.setToolTipText("Ara...");
		TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(userTableModel);
		tableUsers.setRowSorter(sorter);

		txtSearch.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
			public void insertUpdate(javax.swing.event.DocumentEvent e) {
				search();
			}

			public void removeUpdate(javax.swing.event.DocumentEvent e) {
				search();
			}

			public void changedUpdate(javax.swing.event.DocumentEvent e) {
				search();
			}

			private void search() {
				String text = txtSearch.getText();
				if (text.trim().length() == 0)
					sorter.setRowFilter(null);
				else
					sorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
			}
		});

		JScrollPane scrollPane = new JScrollPane(tableUsers);

		JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
		JButton btnDelete = new JButton("Sil");
		JButton btnUpdate = new JButton("Güncelle");
		btnDelete.setBackground(new Color(220, 53, 69));
		 btnUpdate.setBackground(new Color(108, 117, 125));
		buttonPanel.add(btnDelete);
		buttonPanel.add(btnUpdate);

		
		btnDelete.addActionListener(e -> {
			int selectedRow = tableUsers.getSelectedRow();
			if (selectedRow == -1) {
				JOptionPane.showMessageDialog(this, "Silmek için bir kullanıcı seçin.");
				return;
			}
			int userId = (int) userTableModel.getValueAt(selectedRow, 0);
			int confirm = JOptionPane.showConfirmDialog(this, "Bu kullanıcıyı silmek istediğinize emin misiniz?",
					"Onay", JOptionPane.YES_NO_OPTION);
			if (confirm == JOptionPane.YES_OPTION) {
				if (dao.deleteUser(userId)) {
					JOptionPane.showMessageDialog(this, "Kullanıcı silindi.");
					showUsersTable();
				} else {
					JOptionPane.showMessageDialog(this, "Kullanıcı silinemedi!");
				}
			}
		});

		btnUpdate.addActionListener(e -> {
			int selectedRow = tableUsers.getSelectedRow();
			if (selectedRow == -1) {
				JOptionPane.showMessageDialog(this, "Güncellemek için bir kullanıcı seçin.");
				return;
			}

			int userId = (int) userTableModel.getValueAt(selectedRow, 0);
			String fullName = (String) userTableModel.getValueAt(selectedRow, 1);
			String username = (String) userTableModel.getValueAt(selectedRow, 2);
			String role = (String) userTableModel.getValueAt(selectedRow, 3);
			boolean is_activite = (boolean) userTableModel.getValueAt(selectedRow, 4);
			Timestamp createdAt = (Timestamp) userTableModel.getValueAt(selectedRow, 5);

			
			JComboBox<String> cmbStatusUpdate = new JComboBox<>(new String[] { "active", "inactive" });
			cmbStatusUpdate.setSelectedItem(is_activite ? "active" : "inactive");

			JTextField txtFullNameUpdate = new JTextField(fullName);
			JTextField txtUsernameUpdate = new JTextField(username);
			JTextField txtTC = new JTextField();
			JTextField txtPosta = new JTextField();
			JTextField txtTel = new JTextField();
			JTextField txtRoleUpdate = new JTextField(role);

			Object[] inputs = { "Ad Soyad:", txtFullNameUpdate,
					"Kullanıcı Adı:", txtUsernameUpdate,
					"Rol:",txtRoleUpdate,
					"Durum:", cmbStatusUpdate };

			int result = JOptionPane.showConfirmDialog(this, inputs, "Kullanıcıyı Güncelle",
					JOptionPane.OK_CANCEL_OPTION);
			if (result == JOptionPane.OK_OPTION) {
				User updatedUser = new User(
						userId, 
						txtFullNameUpdate.getText(),
						txtUsernameUpdate.getText(),
						txtTC.getText(),
						txtPosta.getText(),
						txtTel.getText(),
						txtRoleUpdate.getText(),
						cmbStatusUpdate.getSelectedItem().toString().equalsIgnoreCase("active"), 
						createdAt);

				try {

					if (dao.updateUser(updatedUser)) {
						JOptionPane.showMessageDialog(this, "Kullanıcı güncellendi.");
						showUsersTable();
					} else {
						JOptionPane.showMessageDialog(this, "Güncelleme başarısız!");
					}
				} catch (SQLException ex) {
					ex.printStackTrace();
					JOptionPane.showMessageDialog(this, "Güncelleme sırasında hata oluştu!");
				}
			}
		});

		JPanel topPanel = new JPanel(new BorderLayout());
		topPanel.add(new JLabel("Ara: "), BorderLayout.WEST);
		topPanel.add(txtSearch, BorderLayout.CENTER);

		contentPanel.removeAll();
		contentPanel.setLayout(new BorderLayout());
		contentPanel.add(topPanel, BorderLayout.NORTH);
		contentPanel.add(scrollPane, BorderLayout.CENTER);
		contentPanel.add(buttonPanel, BorderLayout.SOUTH);
		contentPanel.revalidate();
		contentPanel.repaint();
	}

	private JTable tableRequests;

	private void showRequestsTable() {
		RequestDAO dao = new RequestDAO();
		List<Object[]> requests = dao.getAllRequests();

		String[] columnNames = { "ID", "Müşteri", "Başlık", "Durum", "Oluşturma zamanı" };
		Object[][] data = new Object[requests.size()][];
		for (int i = 0; i < requests.size(); i++) {
			data[i] = requests.get(i);
		}

		DefaultTableModel model = new DefaultTableModel(data, columnNames) {
			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};

	
		tableRequests = new JTable(model);
		tableRequests.setRowHeight(25);
		tableRequests.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

		// Arama filtresi
		JTextField txtSearch = new JTextField();
		TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
		tableRequests.setRowSorter(sorter);

		txtSearch.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
			public void insertUpdate(javax.swing.event.DocumentEvent e) {
				search();
			}

			public void removeUpdate(javax.swing.event.DocumentEvent e) {
				search();
			}

			public void changedUpdate(javax.swing.event.DocumentEvent e) {
				search();
			}

			private void search() {
				String text = txtSearch.getText();
				if (text.trim().length() == 0)
					sorter.setRowFilter(null);
				else
					sorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
			}
		});

		JScrollPane scrollPane = new JScrollPane(tableRequests);

	
		JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
		JButton btnShow = new JButton("Göster");
		JButton btnApprove = new JButton("Onayla");
		JButton btnReject = new JButton("Reddet");
		btnShow.setBackground(new Color(108, 117, 125));
        btnShow.setForeground(Color.WHITE);
        btnApprove.setBackground(new Color(40, 167, 69));
        btnApprove.setForeground(Color.BLACK);
        btnReject.setBackground(new Color(220, 53, 69));
        btnReject.setForeground(Color.BLACK);

		buttonPanel.add(btnShow);
		buttonPanel.add(btnApprove);
		buttonPanel.add(btnReject);

	
		btnShow.addActionListener(e -> {
			int selectedRow = tableRequests.getSelectedRow();
			if (selectedRow == -1) {
				JOptionPane.showMessageDialog(this, "Lütfen bir talep seçin.", "Uyarı", JOptionPane.WARNING_MESSAGE);
				return;
			}
			selectedRow = tableRequests.convertRowIndexToModel(selectedRow);
			int requestId = (int) tableRequests.getModel().getValueAt(selectedRow, 0);

			
			String description = RequestDAO.getDescriptionById(requestId); 

			
			JOptionPane.showMessageDialog(this, description, "Talep Açıklaması", JOptionPane.INFORMATION_MESSAGE);
		});

		
		btnApprove.addActionListener(e -> {
			int selectedRow = tableRequests.getSelectedRow();
			if (selectedRow == -1) {
				JOptionPane.showMessageDialog(this, "Lütfen onaylamak için bir talep seçin.");
				return;
			}
			String status = (String) model.getValueAt(selectedRow, 3);
			if (!status.equals("Beklemede") && !status.equals("Devam etmekte")) {
				JOptionPane.showMessageDialog(this, "Sadece Beklemede veya Devam etmekte olan talepler onaylanabilir.");
				return;
			}
			int requestId = (int) model.getValueAt(selectedRow, 0);
			RequestDAO.updateStatus(requestId, "Onaylandı");
			JOptionPane.showMessageDialog(this, "Talep onaylandı.");
			showRequestsTable();
		});

	
		btnReject.addActionListener(e -> {
			int selectedRow = tableRequests.getSelectedRow();
			if (selectedRow == -1) {
				JOptionPane.showMessageDialog(this, "Lütfen reddetmek için bir talep seçin.");
				return;
			}
			String status = (String) model.getValueAt(selectedRow, 3);
			if (!status.equals("Beklemede") && !status.equals("Devam etmekte")) {
				JOptionPane.showMessageDialog(this,
						"Sadece Beklemede veya Devam etmekte olan talepler reddedilebilir.");
				return;
			}
			int requestId = (int) model.getValueAt(selectedRow, 0);
			RequestDAO.updateStatus(requestId, "Reddedildi");
			JOptionPane.showMessageDialog(this, "Talep reddedildi.");
			showRequestsTable();
		});

		
		JPanel topPanel = new JPanel(new BorderLayout());
		topPanel.add(new JLabel("Ara: "), BorderLayout.WEST);
		topPanel.add(txtSearch, BorderLayout.CENTER);

		contentPanel.removeAll();
		contentPanel.setLayout(new BorderLayout());
		contentPanel.add(topPanel, BorderLayout.NORTH);
		contentPanel.add(scrollPane, BorderLayout.CENTER);
		contentPanel.add(buttonPanel, BorderLayout.SOUTH);
		contentPanel.revalidate();
		contentPanel.repaint();
	}

	private void showSettings() {
	    contentPanel.removeAll();
	    contentPanel.setLayout(new GridBagLayout());
	    GridBagConstraints gbc = new GridBagConstraints();
	    gbc.insets = new Insets(5, 5, 5, 5);
	    gbc.fill = GridBagConstraints.HORIZONTAL;

	    JLabel lblOldPass = new JLabel("Eski Şifre:");
	    JPasswordField txtOldPass = new JPasswordField(20);
	    JButton btnToggle1 = new JButton("👁");
	    btnToggle1.setMargin(new Insets(0, 0, 0, 0));
	    btnToggle1.addActionListener(e -> {
	        if (txtOldPass.getEchoChar() != '\u0000') {
	            txtOldPass.setEchoChar('\u0000');
	        } else {
	            txtOldPass.setEchoChar('•');
	        }
	    });
	    JPanel passPanel1 = new JPanel(new BorderLayout());
	    passPanel1.add(txtOldPass, BorderLayout.CENTER);
	    passPanel1.add(btnToggle1, BorderLayout.EAST);

	  
	    JLabel lblNewPass = new JLabel("Yeni Şifre:");
	    JPasswordField txtNewPass = new JPasswordField(20);
	    JButton btnToggle2 = new JButton("👁");
	    btnToggle2.setMargin(new Insets(0, 0, 0, 0));
	    btnToggle2.addActionListener(e -> {
	        if (txtNewPass.getEchoChar() != '\u0000') {
	            txtNewPass.setEchoChar('\u0000');
	        } else {
	            txtNewPass.setEchoChar('•');
	        }
	    });
	    JPanel passPanel2 = new JPanel(new BorderLayout());
	    passPanel2.add(txtNewPass, BorderLayout.CENTER);
	    passPanel2.add(btnToggle2, BorderLayout.EAST);

	   
	    JLabel lblConfirmPass = new JLabel("Yeni Şifre Tekrar:");
	    JPasswordField txtConfirmPass = new JPasswordField(20);
	    JButton btnToggle3 = new JButton("👁");
	    btnToggle3.setMargin(new Insets(0, 0, 0, 0));
	    btnToggle3.addActionListener(e -> {
	        if (txtConfirmPass.getEchoChar() != '\u0000') {
	            txtConfirmPass.setEchoChar('\u0000');
	        } else {
	            txtConfirmPass.setEchoChar('•');
	        }
	    });
	    JPanel passPanel3 = new JPanel(new BorderLayout());
	    passPanel3.add(txtConfirmPass, BorderLayout.CENTER);
	    passPanel3.add(btnToggle3, BorderLayout.EAST);

	    JButton btnChange = new JButton("Şifreyi Değiştir");

	    gbc.gridx = 0; gbc.gridy = 0;
	    contentPanel.add(lblOldPass, gbc);
	    gbc.gridx = 1;
	    contentPanel.add(passPanel1, gbc);

	    gbc.gridx = 0; gbc.gridy = 1;
	    contentPanel.add(lblNewPass, gbc);
	    gbc.gridx = 1;
	    contentPanel.add(passPanel2, gbc);

	    gbc.gridx = 0; gbc.gridy = 2;
	    contentPanel.add(lblConfirmPass, gbc);
	    gbc.gridx = 1;
	    contentPanel.add(passPanel3, gbc);

	    gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
	    contentPanel.add(btnChange, gbc);

	    btnChange.addActionListener(e -> {
	        String oldPass = new String(txtOldPass.getPassword());
	        String newPass = new String(txtNewPass.getPassword());

	        try (Connection conn = DB_Connection.connect()) {
	           
	            String sqlCheck = "SELECT password, salt FROM users WHERE id = ?";
	            PreparedStatement stmtCheck = conn.prepareStatement(sqlCheck);
	            stmtCheck.setInt(1, currentUserId);
	            ResultSet rs = stmtCheck.executeQuery();
	            if (rs.next()) {
	                String dbHash = rs.getString("password");
	                String saltStr = rs.getString("salt");
	                byte[] salt = PasswordUtil.stringToSalt(saltStr);
	                String oldPassHash = PasswordUtil.hashPassword(oldPass, salt);

	                if (!oldPassHash.equals(dbHash)) {
	                    JOptionPane.showMessageDialog(StaffDashboard.this, "Eski şifre yanlış!");
	                    return;
	                }
	                
	                String NewPass = new String(txtNewPass.getPassword());
	                String confirmPass = new String(txtConfirmPass.getPassword());

	                if (!NewPass.equals(confirmPass)) {
	                    JOptionPane.showMessageDialog(this, "Yeni şifreler eşleşmiyor!");
	                    return;
	                }

	                if (NewPass.length() < 8 || !NewPass.matches(".*[a-z].*") ||
	                    !NewPass.matches(".*[A-Z].*") || !NewPass.matches(".*[0-9].*") ||
	                    !NewPass.matches(".*[!@#$%^&*()_+\\-\\[\\]{};':\"\\\\|,.<>\\/?].*")) {
	                    JOptionPane.showMessageDialog(this, "Şifre güvenlik kurallarına uymuyor!");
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
	            stmtUpdate.setInt(3, currentUserId);
	            stmtUpdate.executeUpdate();

	            JOptionPane.showMessageDialog(StaffDashboard.this, "Şifre başarıyla değiştirildi!");
	            txtOldPass.setText("");
	            txtNewPass.setText("");
	            txtConfirmPass.setText("");

	        } catch (SQLException ex) {
	            ex.printStackTrace();
	            JOptionPane.showMessageDialog(StaffDashboard.this, "Şifre değiştirme sırasında hata oluştu!");
	        } catch (Exception e1) {
				e1.printStackTrace();
			}
	    });


	    contentPanel.revalidate();
	    contentPanel.repaint();
	}
	

	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> new StaffDashboard(1,"staff").setVisible(true));
	}
}
