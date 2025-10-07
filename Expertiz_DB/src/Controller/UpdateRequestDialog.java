package Controller;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class UpdateRequestDialog extends JDialog {
    private JTextField txtTitle;
    private JTextArea txtDescription;
    private JButton btnSave, btnCancel;

    private int requestId;
    private boolean updated = false;

    public UpdateRequestDialog(JFrame parent, int requestId, String title, String description, String status) {
        super(parent, "Talep Güncelle", true);
        this.requestId = requestId;

        setLayout(new BorderLayout());
        setSize(400, 300);
        setLocationRelativeTo(parent);

        
        JPanel formPanel = new JPanel(new GridLayout(4, 1, 5, 5));
        formPanel.add(new JLabel("Başlık:"));
        txtTitle = new JTextField(title);
        formPanel.add(txtTitle);

        formPanel.add(new JLabel("Açıklama:"));
        txtDescription = new JTextArea(description, 3, 20);
        formPanel.add(new JScrollPane(txtDescription));

        
        JLabel lblStatus = new JLabel("Durum: " + status);
        formPanel.add(lblStatus);

        add(formPanel, BorderLayout.CENTER);

   
        JPanel buttonPanel = new JPanel();
        btnSave = new JButton("Kaydet");
        btnCancel = new JButton("İptal");
        buttonPanel.add(btnSave);
        buttonPanel.add(btnCancel);
        add(buttonPanel, BorderLayout.SOUTH);


        btnSave.addActionListener(e -> saveUpdate());
        btnCancel.addActionListener(e -> dispose());
    }

    private void saveUpdate() {
        String newTitle = txtTitle.getText().trim();
        String newDescription = txtDescription.getText().trim();

        if (newTitle.isEmpty() || newDescription.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Başlık ve açıklama boş olamaz.");
            return;
        }

        try (Connection conn = DB_Connection.connect()) {
            String sql = "UPDATE expertise_requests SET title = ?, description = ? WHERE id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, newTitle);
            stmt.setString(2, newDescription);
            stmt.setInt(3, requestId);

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "Talep başarıyla güncellendi.");
                updated = true;
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Güncelleme başarısız.");
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Güncelleme sırasında hata oluştu.");
        }
    }

    public boolean isUpdated() {
        return updated;
    }
}
