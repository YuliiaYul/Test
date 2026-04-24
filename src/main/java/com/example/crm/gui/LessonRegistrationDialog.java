package com.example.crm.gui;

import com.example.crm.model.*;
import com.example.crm.service.*;
import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class LessonRegistrationDialog extends JDialog {

    private final AudienceScheduleService scheduleService;
    private final InventoryService inventoryService;
    private final TeacherService teacherService;
    private final DisciplineService disciplineService;
    private final StudentService studentService;
    private final GroupService groupService;

    private JComboBox<String> teacherCombo, studentCombo, groupCombo, addressCombo, roomCombo, timeCombo, dayOfWeekCombo;
    private JRadioButton studentRadio, groupRadio;
    private JComboBox<Discipline> disciplineCombo;
    private JTextField startDateField, endDateField;

    private DefaultListModel<String> queueModel = new DefaultListModel<>();
    private JList<String> queueList = new JList<>(queueModel);
    private List<AudienceSchedule> pendingLessons = new ArrayList<>();

    private final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private final String[] ukrDays = {"Понеділок", "Вівторок", "Середа", "Четвер", "П'ятниця", "Субота", "Неділя"};

    public LessonRegistrationDialog(Frame parent,
                                    AudienceScheduleService scheduleService,
                                    InventoryService inventoryService,
                                    TeacherService teacherService,
                                    DisciplineService disciplineService,
                                    StudentService studentService,
                                    GroupService groupService) {
        super(parent, "Реєстрація занять", true);
        this.scheduleService = scheduleService;
        this.inventoryService = inventoryService;
        this.teacherService = teacherService;
        this.disciplineService = disciplineService;
        this.studentService = studentService;
        this.groupService = groupService;

        setSize(550, 850);
        setLayout(new BorderLayout(10, 10));
        setLocationRelativeTo(parent);

        add(createFormPanel(), BorderLayout.CENTER);
        add(createFooterPanel(), BorderLayout.SOUTH);
    }

    private JPanel createFormPanel() {
        JPanel main = new JPanel();
        main.setLayout(new BoxLayout(main, BoxLayout.Y_AXIS));
        main.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // 1. Секція: Хто та що
        JPanel common = new JPanel(new GridBagLayout());
        common.setBorder(BorderFactory.createTitledBorder("Параметри заняття"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(4, 5, 4, 5);
        gbc.weightx = 1.0;

        teacherCombo = new JComboBox<>();
        teacherService.getAll().forEach(t -> teacherCombo.addItem(t.getLastName() + " " + t.getFirstName()));

        studentRadio = new JRadioButton("Індивідуально (Учень)", true);
        groupRadio = new JRadioButton("Групове (Група)");
        ButtonGroup typeGroup = new ButtonGroup();
        typeGroup.add(studentRadio);
        typeGroup.add(groupRadio);

        studentCombo = new JComboBox<>();
        studentService.getAll().forEach(s -> studentCombo.addItem(s.getLastName() + " " + s.getFirstName()));

        groupCombo = new JComboBox<>();
        groupService.getAll().forEach(g -> groupCombo.addItem(g.getName()));
        groupCombo.setEnabled(false);

        studentRadio.addActionListener(e -> {
            studentCombo.setEnabled(true);
            groupCombo.setEnabled(false);
        });
        groupRadio.addActionListener(e -> {
            studentCombo.setEnabled(false);
            groupCombo.setEnabled(true);
        });

        disciplineCombo = new JComboBox<>();
        disciplineService.getAll().forEach(disciplineCombo::addItem);
        disciplineCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Discipline) setText(((Discipline) value).getContent());
                return this;
            }
        });

        gbc.gridx = 0; gbc.gridy = 0; common.add(new JLabel("Викладач:"), gbc);
        gbc.gridx = 1; common.add(teacherCombo, gbc);
        gbc.gridx = 0; gbc.gridy = 1; common.add(studentRadio, gbc);
        gbc.gridx = 1; common.add(studentCombo, gbc);
        gbc.gridx = 0; gbc.gridy = 2; common.add(groupRadio, gbc);
        gbc.gridx = 1; common.add(groupCombo, gbc);
        gbc.gridx = 0; gbc.gridy = 3; common.add(new JLabel("Дисципліна:"), gbc);
        gbc.gridx = 1; common.add(disciplineCombo, gbc);

        main.add(common);

        // 2. Секція: Де та коли
        JPanel locTime = new JPanel(new GridLayout(3, 2, 5, 5));
        locTime.setBorder(BorderFactory.createTitledBorder("Місце та час"));

        addressCombo = new JComboBox<>();
        inventoryService.getAll().stream().map(Inventory::getAddress).distinct().forEach(addressCombo::addItem);
        addressCombo.addActionListener(e -> updateRooms());
        roomCombo = new JComboBox<>();
        updateRooms();

        timeCombo = new JComboBox<>();
        LocalTime t = LocalTime.of(8, 0);
        while (t.isBefore(LocalTime.of(22, 0))) {
            timeCombo.addItem(t.toString());
            t = t.plusMinutes(30);
        }

        locTime.add(new JLabel("Адреса:")); locTime.add(addressCombo);
        locTime.add(new JLabel("Приміщення:")); locTime.add(roomCombo);
        locTime.add(new JLabel("Час початку:")); locTime.add(timeCombo);
        main.add(locTime);

        // 3. Секція: Планувальник
        JPanel periodPanel = new JPanel(new GridLayout(4, 2, 5, 5));
        periodPanel.setBorder(BorderFactory.createTitledBorder("Налаштування періоду"));

        dayOfWeekCombo = new JComboBox<>(ukrDays);
        startDateField = new JTextField(LocalDate.now().format(dtf));
        endDateField = new JTextField(LocalDate.now().plusMonths(1).format(dtf));

        JButton addBtn = new JButton("Згенерувати та додати у список  +");
        addBtn.setFont(new Font("Arial", Font.BOLD, 12));
        addBtn.setBackground(new Color(220, 240, 255));
        addBtn.addActionListener(e -> generateLessons());

        periodPanel.add(new JLabel("День тижня:")); periodPanel.add(dayOfWeekCombo);
        periodPanel.add(new JLabel("Дата З:")); periodPanel.add(startDateField);
        periodPanel.add(new JLabel("Дата ПО:")); periodPanel.add(endDateField);
        periodPanel.add(new JLabel("")); periodPanel.add(addBtn);
        main.add(periodPanel);

        // 4. Секція: Черга
        JPanel listPanel = new JPanel(new BorderLayout());
        listPanel.setBorder(BorderFactory.createTitledBorder("Буде зареєстровано (черга):"));
        queueList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listPanel.add(new JScrollPane(queueList), BorderLayout.CENTER);

        JPanel listButtons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton removeSelectedBtn = new JButton("Видалити обране");
        removeSelectedBtn.addActionListener(e -> {
            int idx = queueList.getSelectedIndex();
            if (idx != -1) { queueModel.remove(idx); pendingLessons.remove(idx); }
        });

        JButton clearAllBtn = new JButton("Очистити все");
        clearAllBtn.addActionListener(e -> {
            if (queueModel.getSize() > 0 && JOptionPane.showConfirmDialog(this, "Очистити чергу?") == JOptionPane.YES_OPTION) {
                queueModel.clear(); pendingLessons.clear();
            }
        });

        listButtons.add(removeSelectedBtn); listButtons.add(clearAllBtn);
        listPanel.add(listButtons, BorderLayout.SOUTH);
        main.add(listPanel);

        return main;
    }

    private void generateLessons() {
        try {
            LocalDate start = LocalDate.parse(startDateField.getText(), dtf);
            LocalDate end = LocalDate.parse(endDateField.getText(), dtf);
            int targetDayIdx = dayOfWeekCombo.getSelectedIndex() + 1;

            String room = (String) roomCombo.getSelectedItem();
            String startTimeStr = (String) timeCombo.getSelectedItem();
            Discipline disc = (Discipline) disciplineCombo.getSelectedItem();
            int duration = (disc != null && disc.getDuration() != null) ? disc.getDuration() : 60;
            String disciplineName = (disc != null) ? disc.getContent() : "";

            String attendeeName = studentRadio.isSelected() ?
                    (String) studentCombo.getSelectedItem() :
                    (String) groupCombo.getSelectedItem();

            if (attendeeName == null) {
                JOptionPane.showMessageDialog(this, "Оберіть учня або групу!");
                return;
            }

            int count = 0;
            LocalDate current = start;
            while (!current.isAfter(end)) {
                if (current.getDayOfWeek().getValue() == targetDayIdx) {
                    AudienceSchedule s = new AudienceSchedule();
                    s.setLessonDate(current);
                    s.setRoomNumber(room);
                    s.setLessonTime(startTimeStr + "-" + LocalTime.parse(startTimeStr).plusMinutes(duration));
                    s.setTeacherName((String) teacherCombo.getSelectedItem());
                    s.setGroupName(attendeeName);
                    s.setDiscipline(disciplineName);
                    s.setDayOfWeek(ukrDays[targetDayIdx-1]);

                    pendingLessons.add(s);
                    queueModel.addElement(String.format("%s (%s) | %s | %s", current, ukrDays[targetDayIdx-1], startTimeStr, attendeeName));
                    count++;
                }
                current = current.plusDays(1);
            }
            if (count == 0) JOptionPane.showMessageDialog(this, "Занять не знайдено!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Помилка формату дат!");
        }
    }

    private void updateRooms() {
        roomCombo.removeAllItems();
        String selected = (String) addressCombo.getSelectedItem();
        inventoryService.getAll().stream()
                .filter(i -> i.getAddress() != null && i.getAddress().equals(selected))
                .map(Inventory::getRoomNumber)
                .forEach(roomCombo::addItem);
    }

    private void attemptSave() {
        if (pendingLessons.isEmpty()) return;

        StringBuilder errors = new StringBuilder();
        int success = 0;
        for (AudienceSchedule lesson : pendingLessons) {
            try {
                scheduleService.save(lesson);
                success++;
            } catch (Exception ex) {
                errors.append("• ").append(formatErrorMessage(ex.getMessage(), lesson)).append("\n");
            }
        }
        if (errors.length() > 0) {
            JOptionPane.showMessageDialog(this, "Успішно: " + success + "\nКонфлікти:\n" + errors.toString(), "Результат", JOptionPane.WARNING_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Всі заняття (" + success + ") додано!");
            dispose();
        }
    }

    private JPanel createFooterPanel() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton save = new JButton("Підтвердити та зберегти все");
        save.setBackground(new Color(180, 255, 180));
        save.addActionListener(e -> attemptSave());
        p.add(save);
        return p;
    }

    private String formatErrorMessage(String rawError, AudienceSchedule lesson) {
        String info = lesson.getLessonDate().format(dtf) + " " + lesson.getLessonTime();
        if (rawError.toLowerCase().contains("teacher")) return "Викладач зайнятий: " + info;
        if (rawError.toLowerCase().contains("room")) return "Аудиторія зайнята: " + info;
        return rawError + " (" + info + ")";
    }

    public void setLessonData(AudienceSchedule lesson) {
        teacherCombo.setSelectedItem(lesson.getTeacherName());

        boolean isStudent = false;
        for (int i = 0; i < studentCombo.getItemCount(); i++) {
            if (studentCombo.getItemAt(i).equals(lesson.getGroupName())) {
                studentCombo.setSelectedIndex(i);
                studentRadio.setSelected(true);
                studentCombo.setEnabled(true);
                groupCombo.setEnabled(false);
                isStudent = true;
                break;
            }
        }

        if (!isStudent) {
            groupRadio.setSelected(true);
            groupCombo.setSelectedItem(lesson.getGroupName());
            groupCombo.setEnabled(true);
            studentCombo.setEnabled(false);
        }

        startDateField.setText(lesson.getLessonDate().format(dtf));
        endDateField.setText(lesson.getLessonDate().format(dtf));
        timeCombo.setSelectedItem(lesson.getLessonTime().split("-")[0]);

        for (int i = 0; i < disciplineCombo.getItemCount(); i++) {
            if (disciplineCombo.getItemAt(i).getContent().equals(lesson.getDiscipline())) {
                disciplineCombo.setSelectedIndex(i);
                break;
            }
        }
    }
}