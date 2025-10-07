package model;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

import Controller.DB_Connection;
import Controller.ReportsDAO;
import Controller.RequestDAO;
import Controller.UserDAO;
import Controller.UserFormDialog;
import Security.PasswordUtil;

import java.awt.*;
import java.util.List;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.renderer.category.BarRenderer;

import java.awt.Color;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.jfree.data.general.DefaultPieDataset;
import org.jfree.data.category.DefaultCategoryDataset;

public class AdminDashboard extends JFrame {

	private int currentUserId;
	private String username;
	 
	private JPanel contentPanel; 
	private JPanel reportPanel;
	private JLabel lblApproved;
	private JLabel lblRejected;
	private ReportsDAO reportsDAO;
	private JPasswordField txtPassword;


	 public AdminDashboard(int currentUserId, String username) {
	        this.currentUserId = currentUserId;
	        this.username = username;
	   
	        
        setTitle("Admin Paneli");
        setSize(650, 350);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        reportsDAO = new ReportsDAO();

        JPanel mainPanel = new JPanel(new BorderLayout());
        getContentPane().add(mainPanel);

        JPanel sideMenu = new JPanel(new GridBagLayout());
        sideMenu.setBackground(new Color(45, 45, 45));
        sideMenu.setPreferredSize(new Dimension(200, getHeight()));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.NORTH;

        JButton btnUsers = createMenuButton("Kullanıcılar 📋");
        sideMenu.add(btnUsers, gbc);

        gbc.gridy++;
        JButton btnRequests = createMenuButton("Talepler 📦");
        sideMenu.add(btnRequests, gbc);

        gbc.gridy++;
        JButton btnReports = createMenuButton("Raporlar 📊");
        sideMenu.add(btnReports, gbc);

        gbc.gridy++;
        JButton btnSettings = createMenuButton("Ayarlar ⚙️");
        sideMenu.add(btnSettings, gbc);

        mainPanel.add(sideMenu, BorderLayout.WEST);

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        topPanel.setBackground(Color.black);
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

        btnUsers.addActionListener(e -> showUsersTable());
        btnRequests.addActionListener(e -> showRequestsTable());
        btnReports.addActionListener(e -> showReports());
        btnSettings.addActionListener(e -> showSettings());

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

	

    public void showUsersTable() {
        UserDAO dao = new UserDAO();

        try {
            List<User> users = dao.getUsers("", "ALL", "ALL");

            String[] columnNames = { "ID","Kullanıcı Adı","Ad Soyad", "Rol", "Durum", "Oluşturma Zamanı" };
            DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

            for (User u : users) {
            	Object[] row = {
            		    u.getid(),
            		    u.getusername(),
            		    u.getfullname(), 
            		    u.getrole(),     
            		    u.getis_activite(),
            		    u.getcreatedAt()   
            		};
                model.addRow(row);
            }

            JTable table = new JTable(model);
            table.setRowHeight(25);

            TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
            table.setRowSorter(sorter);

            JTextField txtSearch = new JTextField();
            txtSearch.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
                public void insertUpdate(javax.swing.event.DocumentEvent e) { search(); }
                public void removeUpdate(javax.swing.event.DocumentEvent e) { search(); }
                public void changedUpdate(javax.swing.event.DocumentEvent e) { search(); }

                private void search() {
                    String text = txtSearch.getText();
                    if (text.trim().length() == 0) {
                        sorter.setRowFilter(null);
                    } else {
                        sorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
                    }
                }
            });

            JScrollPane scrollPane = new JScrollPane(table);
            JPanel topSearchPanel = new JPanel(new BorderLayout());
            topSearchPanel.add(new JLabel("Ara: "), BorderLayout.WEST);
            topSearchPanel.add(txtSearch, BorderLayout.CENTER);

            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            JButton btnAddUser = new JButton("Personel Ekle");
            JButton btnEditUser = new JButton("Düzenle");
            JButton btnDeleteUser = new JButton("Sil");
            btnAddUser.setBackground(new Color(40, 167, 69));
            btnEditUser.setBackground(new Color(108, 117, 125));
            btnDeleteUser.setBackground(new Color(220, 53, 69));
            buttonPanel.add(btnAddUser);
            buttonPanel.add(btnDeleteUser);
            buttonPanel.add(btnEditUser);
            
            btnAddUser.addActionListener(e -> {
                UserFormDialog dialog = new UserFormDialog(this, null); 
                dialog.setVisible(true);
                showUsersTable(); 
            });
            btnEditUser.addActionListener(e -> {
                int selectedRow = table.getSelectedRow();
                if (selectedRow == -1) {
                    JOptionPane.showMessageDialog(this, "Lütfen düzenlemek için bir kullanıcı seçin.");
                    return;
                }
                int userId = (int) model.getValueAt(selectedRow, 0);
                User user = dao.getUserById(userId); 
                if (user != null) {
                    UserFormDialog dialog = new UserFormDialog(this, user); 
                    dialog.setVisible(true);
                    showUsersTable();
                } else {
                    JOptionPane.showMessageDialog(this, "Kullanıcı bulunamadı!");
                }
            });

            btnDeleteUser.addActionListener(e -> {
                int selectedRow = table.getSelectedRow();
                if (selectedRow == -1) {
                    JOptionPane.showMessageDialog(this, "Lütfen silmek için bir kullanıcı seçin.");
                    return;
                }
                int confirm = JOptionPane.showConfirmDialog(this, "Bu kullanıcıyı silmek istediğinize emin misiniz?", "Onay", JOptionPane.YES_NO_OPTION);
                if (confirm != JOptionPane.YES_OPTION) return;

                int userId = (int) model.getValueAt(selectedRow, 0);
                if (dao.deleteUser(userId)) {
                    JOptionPane.showMessageDialog(this, "Kullanıcı silindi.");
                    showUsersTable();
                } else {
                    JOptionPane.showMessageDialog(this, "Kullanıcı silinirken hata oluştu.");
                }
            });

            contentPanel.removeAll();
            contentPanel.setLayout(new BorderLayout());
            contentPanel.add(topSearchPanel, BorderLayout.NORTH);
            contentPanel.add(scrollPane, BorderLayout.CENTER);
            contentPanel.add(buttonPanel, BorderLayout.SOUTH);
            contentPanel.revalidate();
            contentPanel.repaint();

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Kullanıcılar yüklenirken hata oluştu!");
        }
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

		JTextField txtSearch = new JTextField();
		txtSearch.setToolTipText("Ara...");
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
				if (text.trim().length() == 0) {
					sorter.setRowFilter(null);
				} else {
					sorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
				}
			}
		});

		JScrollPane scrollPane = new JScrollPane(tableRequests);

		JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
		JButton btnShow = new JButton("Göster");
		JButton btnApprove = new JButton("Onayla");
		JButton btnReject = new JButton("Reddet");
		btnShow.setBackground(new Color(108, 117, 125));
        btnShow.setForeground(Color.BLACK);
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
				JOptionPane.showMessageDialog(this, "Sadece Yeni veya Devam etmekte olan talepler onaylanabilir.");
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
				JOptionPane.showMessageDialog(this, "Sadece Yeni veya Devam etmekte olan talepler reddedilebilir.");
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
	private void showReports() {
	    contentPanel.removeAll();
	    contentPanel.setLayout(new BorderLayout());

	    JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
	    JButton btnRefresh = new JButton("↻ Yenile");
	    topPanel.add(btnRefresh);
	    contentPanel.add(topPanel, BorderLayout.NORTH);

	    // İlk veri çekme ve dataset oluşturma
	    int[] counts = reportsDAO.getRequestStatusCounts();

	    DefaultCategoryDataset barDataset = new DefaultCategoryDataset();
	    // Her kategori kendi serisi gibi eklendi
	    barDataset.addValue(counts[0], "Onaylanan", "Onaylanan");
	    barDataset.addValue(counts[1], "Reddedilen", "Reddedilen");
	    barDataset.addValue(counts[2], "Beklemede", "Beklemede");

	    JFreeChart barChart = ChartFactory.createBarChart(
	            "Talepler Durum Grafiği",
	            "Durum",
	            "Adet",
	            barDataset
	    );

	    // BarRenderer ile her seri için renk atama
	    CategoryPlot barPlot = barChart.getCategoryPlot();
	    BarRenderer renderer = (BarRenderer) barPlot.getRenderer();
	    renderer.setSeriesPaint(0, new Color(40, 167, 69));   // Onaylanan
	    renderer.setSeriesPaint(1, new Color(220, 53, 69));   // Reddedilen
	    renderer.setSeriesPaint(2, new Color(255, 193, 7));   // Beklemede

	    ChartPanel barChartPanel = new ChartPanel(barChart);

	    // Pasta grafiği
	    DefaultPieDataset pieDataset = new DefaultPieDataset();
	    pieDataset.setValue("Onaylandı", counts[0]);
	    pieDataset.setValue("Reddedildi", counts[1]);
	    pieDataset.setValue("Beklemede", counts[2]);

	    JFreeChart pieChart = ChartFactory.createPieChart(
	            "Talepler Durum Dağılımı",
	            pieDataset,
	            true, true, false
	    );

	    PiePlot piePlot = (PiePlot) pieChart.getPlot();
	    piePlot.setSectionPaint("Onaylandı", new Color(40, 167, 69));
	    piePlot.setSectionPaint("Reddedildi", new Color(220, 53, 69));
	    piePlot.setSectionPaint("Beklemede", new Color(255, 193, 7));
	    piePlot.setLabelGenerator(null);

	    ChartPanel pieChartPanel = new ChartPanel(pieChart);

	    // JTabbedPane
	    JTabbedPane kart = new JTabbedPane();
	    kart.add("Sütun Grafik", barChartPanel);
	    kart.add("Pasta Grafik", pieChartPanel);

	    contentPanel.add(kart, BorderLayout.CENTER);

	    // Yenile butonu
	    btnRefresh.addActionListener(e -> {
	        int[] newCounts = reportsDAO.getRequestStatusCounts();

	        // Bar grafiği güncelleme
	        DefaultCategoryDataset newBarDataset = new DefaultCategoryDataset();
	        newBarDataset.addValue(newCounts[0], "Onaylanan", "Onaylanan");
	        newBarDataset.addValue(newCounts[1], "Reddedilen", "Reddedilen");
	        newBarDataset.addValue(newCounts[2], "Beklemede", "Beklemede");

	        JFreeChart newBarChart = ChartFactory.createBarChart(
	                "Talepler Durum Grafiği",
	                "Durum",
	                "Adet",
	                newBarDataset
	        );
	        CategoryPlot newBarPlot = newBarChart.getCategoryPlot();
	        BarRenderer newRenderer = (BarRenderer) newBarPlot.getRenderer();
	        newRenderer.setSeriesPaint(0, new Color(40, 167, 69));
	        newRenderer.setSeriesPaint(1, new Color(220, 53, 69));
	        newRenderer.setSeriesPaint(2, new Color(255, 193, 7));

	        barChartPanel.setChart(newBarChart);

	        // Pasta grafiği güncelleme
	        DefaultPieDataset newPieDataset = new DefaultPieDataset();
	        newPieDataset.setValue("Onaylandı", newCounts[0]);
	        newPieDataset.setValue("Reddedildi", newCounts[1]);
	        newPieDataset.setValue("Beklemede", newCounts[2]);
	        JFreeChart newPieChart = ChartFactory.createPieChart(
	                "Talepler Durum Dağılımı",
	                newPieDataset,
	                true, true, false
	        );
	        PiePlot newPiePlot = (PiePlot) newPieChart.getPlot();
	        newPiePlot.setSectionPaint("Onaylandı", new Color(40, 167, 69));
	        newPiePlot.setSectionPaint("Reddedildi", new Color(220, 53, 69));
	        newPiePlot.setSectionPaint("Beklemede", new Color(255, 193, 7));
	        newPiePlot.setLabelGenerator(null);

	        pieChartPanel.setChart(newPieChart);

	        contentPanel.revalidate();
	        contentPanel.repaint();
	    });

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
	                    JOptionPane.showMessageDialog(AdminDashboard.this, "Eski şifre yanlış!");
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

	            JOptionPane.showMessageDialog(AdminDashboard.this, "Şifre başarıyla değiştirildi!");
	            txtOldPass.setText("");
	            txtNewPass.setText("");
	            txtConfirmPass.setText("");

	        } catch (SQLException ex) {
	            ex.printStackTrace();
	            JOptionPane.showMessageDialog(AdminDashboard.this, "Şifre değiştirme sırasında hata oluştu!");
	        } catch (Exception e1) {
				// TODO Auto-generated catch block
				e1.printStackTrace();
			}
	    });


	    contentPanel.revalidate();
	    contentPanel.repaint();
	}


	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> {
			new AdminDashboard(1, "admin").setVisible(true);
		});
	}
}