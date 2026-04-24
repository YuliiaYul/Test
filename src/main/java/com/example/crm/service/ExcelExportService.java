package com.example.crm.service;

import com.example.crm.model.Student;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.TableModel;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;

@Service
public class ExcelExportService {

    /**
     * Універсальний метод для експорту будь-якої JTable в Excel
     * @param table Таблиця, дані якої треба експортувати
     * @param defaultFileName Назва файлу за замовчуванням (наприклад, "Звіт_Учні")
     */
    public void exportTableToExcel(JTable table, String defaultFileName) {
        // 1. Викликаємо вікно вибору місця збереження
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Зберегти звіт у Excel");
        fileChooser.setSelectedFile(new java.io.File(defaultFileName + ".xlsx"));
        fileChooser.setFileFilter(new FileNameExtensionFilter("Excel файли (*.xlsx)", "xlsx"));

        int userSelection = fileChooser.showSaveDialog(null);

        if (userSelection == JFileChooser.APPROVE_OPTION) {
            java.io.File fileToSave = fileChooser.getSelectedFile();
            String filePath = fileToSave.getAbsolutePath();

            // Додаємо розширення .xlsx, якщо користувач забув його написати
            if (!filePath.toLowerCase().endsWith(".xlsx")) {
                filePath += ".xlsx";
            }

            try (Workbook workbook = new XSSFWorkbook()) {
                Sheet sheet = workbook.createSheet("Звіт CRM");
                TableModel model = table.getModel();

                // 2. Створюємо стиль для заголовків (Жирний шрифт)
                CellStyle headerStyle = workbook.createCellStyle();
                Font font = workbook.createFont();
                font.setBold(true);
                headerStyle.setFont(font);

                // 3. Записуємо заголовки колонок
                Row headerRow = sheet.createRow(0);
                for (int col = 0; col < model.getColumnCount(); col++) {
                    Cell cell = headerRow.createCell(col);
                    cell.setCellValue(model.getColumnName(col));
                    cell.setCellStyle(headerStyle);
                }

                // 4. Записуємо дані з таблиці
                for (int row = 0; row < model.getRowCount(); row++) {
                    Row excelRow = sheet.createRow(row + 1);
                    for (int col = 0; col < model.getColumnCount(); col++) {
                        Object value = model.getValueAt(row, col);
                        if (value != null) {
                            excelRow.createCell(col).setCellValue(value.toString());
                        }
                    }
                }

                // 5. Автоматично підганяємо ширину колонок
                for (int col = 0; col < model.getColumnCount(); col++) {
                    sheet.autoSizeColumn(col);
                }

                // 6. Записуємо файл на диск
                try (FileOutputStream fileOut = new FileOutputStream(filePath)) {
                    workbook.write(fileOut);
                    JOptionPane.showMessageDialog(null, "Файл успішно збережено за адресою:\n" + filePath);
                }

            } catch (IOException e) {
                JOptionPane.showMessageDialog(null, "Помилка при збереженні файлу: " + e.getMessage(), "Помилка", JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        }
    }
    public ByteArrayInputStream exportTableToExcel(List<Student> students) throws IOException {
        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("Students");

            // Створюємо заголовок
            Row headerRow = sheet.createRow(0);
            String[] columns = {"ID", "Прізвище", "Ім'я", "Телефон", "Дисципліни"};
            for (int i = 0; i < columns.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(columns[i]);
            }

            // Заповнюємо даними зі списку
            int rowIdx = 1;
            for (Student student : students) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(student.getId() != null ? student.getId() : 0);
                row.createCell(1).setCellValue(student.getLastName());
                row.createCell(2).setCellValue(student.getFirstName());
                row.createCell(3).setCellValue(student.getPhone());
                row.createCell(4).setCellValue(student.getDisciplines());
            }

            workbook.write(out);
            return new ByteArrayInputStream(out.toByteArray());
        }
    }
}