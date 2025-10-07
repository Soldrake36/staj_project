	/*	package Ana;
		
		import org.apache.poi.ss.usermodel.*;
		import org.apache.poi.xssf.usermodel.XSSFWorkbook;
		
		import java.io.FileOutputStream;
		
		public class ExcelExample {
		    public static void main(String[] args) {
		        // Yeni bir workbook oluşturuyoruz
		        Workbook workbook = new XSSFWorkbook();
		
		        // Yeni bir sheet ekliyoruz
		        Sheet sheet = workbook.createSheet("TestSheet");
		
		        // İlk satırı oluşturuyoruz
		        Row row = sheet.createRow(0);
		
		        // Hücrelere veri ekliyoruz
		        Cell cell1 = row.createCell(0);
		        cell1.setCellValue("Merhaba");
		
		        Cell cell2 = row.createCell(1);
		        cell2.setCellValue("Ferhat");
		
		        try {
		            // Excel dosyasını kaydediyoruz
		            FileOutputStream fileOut = new FileOutputStream("TestExcel.xlsx");
		            workbook.write(fileOut);
		            fileOut.close();
		
		            // Workbook'u kapatıyoruz
		            workbook.close();
		
		            System.out.println("Excel dosyası başarıyla oluşturuldu!");
		        } catch (Exception e) {
		            e.printStackTrace();
		        }
		    }
		}*/
