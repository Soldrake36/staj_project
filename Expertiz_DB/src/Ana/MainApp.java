package Ana;

import java.sql.Connection;
import Controller.DB_Connection;
import Controller.Expertiz;
import Controller.ExpertizDAO;
import model.LoginFrame;
import java.util.List;

public class MainApp {
    public static void main(String[] args) {
        Connection conn = DB_Connection.connect();
        if (conn != null) {
            System.out.println("✅ Veritabanına bağlandı!");

            // Silme işlemi buraya yazılmalı, main metodun içinde
            /*int silinecekId = 1;  // Silmek istediğin expertiz kaydının ID'si
            boolean silindi = dao.silExpertiz(silinecekId);
            if (silindi) {
                System.out.println("Expertiz başarıyla silindi.");
            } else {
                System.out.println("Silme işlemi başarısız.");
            }
        } else {
            System.out.println("❌ Bağlantı başarısız!");
        }
*/
        new LoginFrame().setVisible(true);
    }
}}
