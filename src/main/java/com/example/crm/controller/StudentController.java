package com.example.crm.controller;

import com.example.crm.model.Student;
import com.example.crm.service.ExcelExportService;
import com.example.crm.service.StudentService;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService;
    private final ExcelExportService excelExportService;

    public StudentController(StudentService studentService, ExcelExportService excelExportService) {
        this.studentService = studentService;
        this.excelExportService = excelExportService;
    }

    /**
     * Додати нового студента.
     * ВИПРАВЛЕНО: saveStudent -> save
     */
    @PostMapping
    public Student addStudent(@RequestBody Student student) {
        return studentService.save(student);
    }

    /**
     * Отримати всіх студентів.
     * ВИПРАВЛЕНО: getAllStudents -> getAll
     */
    @GetMapping
    public List<Student> getAllStudents() {
        return studentService.getAll();
    }

    /**
     * Експорт у Excel.
     * ВИПРАВЛЕНО: getAllStudents -> getAll
     */
    @GetMapping("/export")
    public ResponseEntity<InputStreamResource> exportToExcel() throws IOException {
        // 1. Отримуємо дані через оновлений метод getAll()
        List<Student> students = studentService.getAll();

        // 2. Генерація Excel
        ByteArrayInputStream in = excelExportService.exportTableToExcel(students);

        // 3. Заголовки
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Disposition", "attachment; filename=students_report.xlsx");

        return ResponseEntity.ok()
                .headers(headers)
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(new InputStreamResource(in));
    }
}