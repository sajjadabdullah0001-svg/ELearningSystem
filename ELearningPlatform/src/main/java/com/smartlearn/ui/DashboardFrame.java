package com.smartlearn.ui;

import com.smartlearn.model.Course;
import com.smartlearn.model.LearningMaterial;
import com.smartlearn.model.StudentCertificate;
import com.smartlearn.model.User;
import com.smartlearn.model.enums.UserRole;
import com.smartlearn.service.AdminService;
import com.smartlearn.service.BackupService;
import com.smartlearn.service.StudentService;
import com.smartlearn.service.TeacherService;
import com.smartlearn.service.impl.AdminServiceImpl;
import com.smartlearn.service.impl.BackupServiceImpl;
import com.smartlearn.service.impl.StudentServiceImpl;
import com.smartlearn.service.impl.TeacherServiceImpl;
import java.awt.*;
import java.io.File;
import java.net.URI;
import java.util.List;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;

public class DashboardFrame extends JFrame {

    private final User currentUser;
    private final BackupService backupService = new BackupServiceImpl();
    private final AdminService adminService = new AdminServiceImpl();
    private final TeacherService teacherService = new TeacherServiceImpl();
    private final StudentService studentService = new StudentServiceImpl();

    public DashboardFrame(User user) {
        this.currentUser = user;
        setTitle("SmartLearn Offline - " + user.dashboardTitle());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(new Dimension(1100, 680));
        setLocationRelativeTo(null);
        setContentPane(buildRoot());
    }

    private JPanel buildRoot() {
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JPanel topPanel = new JPanel(new BorderLayout());
        JLabel top = new JLabel(currentUser.dashboardTitle() + " > " + currentUser.getName() + " | " + currentUser.getEmail());
        top.setFont(top.getFont().deriveFont(18f));
        JButton signOutButton = new JButton("Sign Out");
        signOutButton.addActionListener(e -> onSignOut());
        JButton backupButton = new JButton("Backup Database");
        backupButton.addActionListener(e -> {
            String path = backupService.createBackup();
            JOptionPane.showMessageDialog(this, "Backup created at:\n" + path);
        });
        JPanel topActions = new JPanel(new GridLayout(1, 2, 8, 8));
        topActions.add(backupButton);
        topActions.add(signOutButton);
        topPanel.add(top, BorderLayout.WEST);
        topPanel.add(topActions, BorderLayout.EAST);
        root.add(topPanel, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();

        if (currentUser.getRole() == UserRole.ADMIN) {
            tabs.add("Users", buildAdminUsersPanel());
            tabs.add("Courses", buildAdminCoursesPanel());
        }
        if (currentUser.getRole() == UserRole.TEACHER) {
            tabs.add("My Courses", buildTeacherCoursesPanel());
            tabs.add("Learning Materials", buildTeacherMaterialPanel());
        }
        if (currentUser.getRole() == UserRole.STUDENT) {
            tabs.add("Browse", buildStudentBrowsePanel());
            tabs.add("Enrollments", buildStudentEnrollmentPanel());
            tabs.add("Materials", buildStudentMaterialsPanel());
            tabs.add("Certificates", buildStudentCertificatePanel());
        }

        root.add(tabs, BorderLayout.CENTER);
        return root;
    }

    private JPanel buildAdminUsersPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        DefaultListModel<User> usersModel = new DefaultListModel<>();
        JList<User> usersList = new JList<>(usersModel);
        usersList.setCellRenderer((jList, value, index, isSelected, cellHasFocus) -> {
            JLabel label = new JLabel();
            label.setOpaque(true);
            
            label.setText(value == null ? "" : ("#" + value.getId() + " | " + value.getRole() + " | " + value.getName() + " | " + value.getEmail()));
            
            if (isSelected){
                label.setBackground(jList.getSelectionBackground());
                label.setForeground(jList.getSelectionForeground());
            }else{
                label.setBackground(jList.getBackground());
                label.setForeground(jList.getForeground());
            }
            
            return label;
        });
        refreshUsers(usersModel);

        JPanel form = new JPanel(new GridLayout(5, 2, 8, 8));
        JTextField name = new JTextField();
        JTextField email = new JTextField();
        JPasswordField password = new JPasswordField();
        JComboBox<UserRole> role = new JComboBox<>(UserRole.values());

        form.add(new JLabel("Name"));
        form.add(name);
        form.add(new JLabel("Email"));
        form.add(email);
        form.add(new JLabel("Password"));
        form.add(password);
        form.add(new JLabel("Role"));
        form.add(role);

        JButton create = new JButton("Create User");
        JButton delete = new JButton("Delete Selected User");
        create.addActionListener(e -> {
            adminService.createUser(name.getText().trim(), email.getText().trim(), new String(password.getPassword()), (UserRole) role.getSelectedItem());
            refreshUsers(usersModel);
            JOptionPane.showMessageDialog(this, "User created");
        });
        delete.addActionListener(e -> {
            User selected = usersList.getSelectedValue();
            if (selected == null) {
                JOptionPane.showMessageDialog(this, "Select a user first.");
                return;
            }
            if (selected.getId() == currentUser.getId()) {
                JOptionPane.showMessageDialog(this, "You cannot delete your current account.");
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(this, "Delete selected user?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                adminService.deleteUser(selected.getId());
                refreshUsers(usersModel);
            }
        });

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(usersList), BorderLayout.CENTER);
        JPanel actions = new JPanel(new GridLayout(1, 2, 8, 8));
        actions.add(create);
        actions.add(delete);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildAdminCoursesPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        DefaultListModel<Course> courseModel = new DefaultListModel<>();
        JList<Course> list = new JList<>(courseModel);
        list.setCellRenderer((jList, value, index, isSelected, cellHasFocus) -> {
            JLabel label = new JLabel();
            label.setOpaque(true);
            
            label.setText(value == null ? "" : ("#" + value.getId() + " | " + value.getTitle() + " | TeacherId=" + value.getTeacherId()));
            
            if (isSelected){
                label.setBackground(jList.getSelectionBackground());
                label.setForeground(jList.getSelectionForeground());
            }else{
                label.setBackground(jList.getBackground());
                label.setForeground(jList.getForeground());
            }
            
            return label;
        });
        refreshCourses(courseModel);

        List<User> teachers = adminService.getAllUsers().stream().filter(u -> u.getRole() == UserRole.TEACHER).toList();
        JComboBox<User> teacherDropdown = new JComboBox<>(teachers.toArray(new User[0]));
        teacherDropdown.setRenderer((jList, value, index, isSelected, cellHasFocus)
                -> new JLabel(value == null ? "" : ("#" + value.getId() + " " + value.getName() + " (" + value.getEmail() + ")")));

        JPanel form = new JPanel(new GridLayout(6, 2, 8, 8));
        JTextField title = new JTextField();
        JTextField desc = new JTextField();
        JTextField category = new JTextField("Programming");
        JTextField level = new JTextField("Beginner");

        form.add(new JLabel("Title"));
        form.add(title);
        form.add(new JLabel("Description"));
        form.add(desc);
        form.add(new JLabel("Teacher"));
        form.add(teacherDropdown);
        form.add(new JLabel("Category"));
        form.add(category);
        form.add(new JLabel("Level"));
        form.add(level);

        JButton create = new JButton("Create Course");
        JButton delete = new JButton("Delete Selected Course");
        create.addActionListener(e -> {
            User teacher = (User) teacherDropdown.getSelectedItem();
            if (teacher == null) {
                JOptionPane.showMessageDialog(this, "Create a teacher user first.");
                return;
            }
            adminService.createCourse(title.getText().trim(), desc.getText().trim(), teacher.getId(), category.getText().trim(), level.getText().trim());
            refreshCourses(courseModel);
            JOptionPane.showMessageDialog(this, "Course created");
        });
        delete.addActionListener(e -> {
            Course selectedCourse = list.getSelectedValue();
            if (selectedCourse == null) {
                JOptionPane.showMessageDialog(this, "Select a course first.");
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(this, "Delete selected course?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                adminService.deleteCourse(selectedCourse.getId());
                refreshCourses(courseModel);
            }
        });

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(list), BorderLayout.CENTER);
        JPanel actions = new JPanel(new GridLayout(1, 2, 8, 8));
        actions.add(create);
        actions.add(delete);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildTeacherCoursesPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        DefaultListModel<Course> model = new DefaultListModel<>();
        JList<Course> list = new JList<>(model);
        list.setCellRenderer((jList, value, index, isSelected, cellHasFocus) -> {
            JLabel label = new JLabel();
            label.setOpaque(true);
            
            label.setText(value == null ? "" : ("#" + value.getId() + " " + value.getTitle() + " (" + value.getLevel() + ")"));
            
            if (isSelected) {
                label.setBackground(list.getSelectionBackground());
                label.setForeground(list.getSelectionForeground());
            } else {
                label.setBackground(list.getBackground());
                label.setForeground(list.getForeground());
            }
            return label;
                });

        JPanel form = new JPanel(new GridLayout(6, 2, 8, 8));
        JTextField title = new JTextField();
        JTextField description = new JTextField();
        JTextField category = new JTextField("Programming");
        JTextField level = new JTextField("Beginner");
        JButton add = new JButton("Add My Course");
        JButton delete = new JButton("Delete Selected My Course");

        form.add(new JLabel("Title"));
        form.add(title);
        form.add(new JLabel("Description"));
        form.add(description);
        form.add(new JLabel("Category"));
        form.add(category);
        form.add(new JLabel("Level"));
        form.add(level);
        form.add(add);
        form.add(delete);

        Runnable refresh = () -> {
            model.clear();
            teacherService.getTeacherCourses(currentUser.getId()).forEach(model::addElement);
        };

        add.addActionListener(e -> {
            teacherService.createCourse(currentUser.getId(), title.getText().trim(), description.getText().trim(), category.getText().trim(), level.getText().trim());
            refresh.run();
            JOptionPane.showMessageDialog(this, "Course added");
        });
        delete.addActionListener(e -> {
            Course selected = list.getSelectedValue();
            if (selected == null) {
                JOptionPane.showMessageDialog(this, "Select a course first.");
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(this, "Delete selected course?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                teacherService.deleteCourse(currentUser.getId(), selected.getId());
                refresh.run();
            }
        });

        refresh.run();
        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(list), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildTeacherMaterialPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        List<Course> teacherCourses = teacherService.getTeacherCourses(currentUser.getId());
        JComboBox<Course> courseDropdown = new JComboBox<>(teacherCourses.toArray(new Course[0]));
        courseDropdown.setRenderer((jList, value, index, isSelected, cellHasFocus)
                -> new JLabel(value == null ? "" : ("#" + value.getId() + " " + value.getTitle())));

        JPanel form = new JPanel(new GridLayout(7, 2, 8, 8));
        JTextField topic = new JTextField();
        JTextField pdfPath = new JTextField();
        pdfPath.setEditable(false);
        JButton browsePdf = new JButton("Browse PDF");
        browsePdf.addActionListener(e -> choosePdfFile(pdfPath));

        JTextField videoLink = new JTextField("https://youtube.com/watch?v=example");
        JTextField duration = new JTextField("20");

        form.add(new JLabel("Course"));
        form.add(courseDropdown);
        form.add(new JLabel("Topic Name"));
        form.add(topic);
        form.add(new JLabel("PDF File"));
        form.add(pdfPath);
        form.add(new JLabel(""));
        form.add(browsePdf);
        form.add(new JLabel("Video Link"));
        form.add(videoLink);
        form.add(new JLabel("Duration (min)"));
        form.add(duration);

        JButton save = new JButton("Add Learning Material");
        save.addActionListener(e -> {
            Course selected = (Course) courseDropdown.getSelectedItem();
            if (selected == null) {
                JOptionPane.showMessageDialog(this, "No teacher course found.");
                return;
            }
            int id = teacherService.addLearningMaterial(
                    selected.getId(),
                    topic.getText().trim(),
                    pdfPath.getText().trim(),
                    videoLink.getText().trim(),
                    Integer.parseInt(duration.getText().trim())
            );
            JOptionPane.showMessageDialog(this, "Learning material added with ID: " + id);
        });

        panel.add(form, BorderLayout.CENTER);
        panel.add(save, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildStudentBrowsePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        DefaultListModel<Course> model = new DefaultListModel<>();
        studentService.getAllCourses().forEach(model::addElement);

        JList<Course> courseList = new JList<>(model);
        courseList.setCellRenderer((list, value, index, isSelected, cellHasFocus) -> {
            JLabel label = new JLabel();
            label.setOpaque(true); // Mandatory to show background color

            // Set the text content
            if (value != null) {
                label.setText("#" + value.getId() + " [" + value.getCategory() + "] "
                        + value.getTitle() + " - " + value.getLevel());
            }

            // Logic for selection color
            if (isSelected) {
                label.setBackground(list.getSelectionBackground());
                label.setForeground(list.getSelectionForeground());
            } else {
                label.setBackground(list.getBackground());
                label.setForeground(list.getForeground());
            }

            return label;
        });

        JButton enroll = new JButton("Enroll Selected Course");
        enroll.addActionListener(e -> {
            Course selected = courseList.getSelectedValue();
            if (selected == null) {
                JOptionPane.showMessageDialog(this, "Select a course first.");
                return;
            }
            studentService.enroll(currentUser.getId(), selected.getId());
            JOptionPane.showMessageDialog(this, "Enrollment completed for: " + selected.getTitle());
        });

        panel.add(new JScrollPane(courseList), BorderLayout.CENTER);
        panel.add(enroll, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildStudentEnrollmentPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        DefaultListModel<Course> model = new DefaultListModel<>();
        JList<Course> enrolledList = new JList<>(model);
        enrolledList.setCellRenderer((jList, value, index, isSelected, cellHasFocus) -> {
            JLabel label = new JLabel();
            label.setOpaque(true); // Mandatory to show background color
            if(value == null){
                label.setText("");
            }
            else{label.setText("#" + value.getId() + " | " + value.getTitle() + " | " + value.getCategory() + " | " + value.getLevel());}
            
             if (isSelected) {
                label.setBackground(jList.getSelectionBackground());
                label.setForeground(jList.getSelectionForeground());
            } else {
                label.setBackground(jList.getBackground());
                label.setForeground(jList.getForeground());
            }
            return label;
                });
        
        JButton refresh = new JButton("Refresh Progress");
        JButton drop = new JButton("Drop Selected Course");
        refresh.addActionListener(e -> {
            model.clear();
            studentService.getEnrolledCourses(currentUser.getId()).forEach(model::addElement);
        });
        drop.addActionListener(e -> {
            Course selected = enrolledList.getSelectedValue();
            if (selected == null) {
                JOptionPane.showMessageDialog(this, "Select an enrolled course first.");
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(this, "Drop selected course?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                studentService.dropEnrollment(currentUser.getId(), selected.getId());
                refresh.doClick();
            }
        });
        refresh.doClick();

        JPanel actions = new JPanel(new GridLayout(1, 2, 8, 8));
        actions.add(refresh);
        actions.add(drop);
        panel.add(new JScrollPane(enrolledList), BorderLayout.CENTER);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildStudentMaterialsPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        DefaultListModel<LearningMaterial> materialModel = new DefaultListModel<>();
        JList<LearningMaterial> materialList = new JList<>(materialModel);
        materialList.setCellRenderer((jList, value, index, isSelected, cellHasFocus) ->{
            JLabel label = new JLabel();
            label.setOpaque(true);
            if(value == null){
                label.setText("");
            }else{
                  label.setText(value.getCourseTitle() + " | " + value.getTopicName() + " | " + value.getDurationMinutes() + " min");
            }
            
             if (isSelected) {
                label.setBackground(jList.getSelectionBackground());
                label.setForeground(jList.getSelectionForeground());
            } else {
                label.setBackground(jList.getBackground());
                label.setForeground(jList.getForeground());
            }
             
            return label;
        });

        JButton refresh = new JButton("Refresh Materials");
        JButton openPdf = new JButton("Open Selected PDF");
        JButton openVideo = new JButton("Open Selected Video Link");

        refresh.addActionListener(e -> {
            materialModel.clear();
            studentService.getLearningMaterials(currentUser.getId()).forEach(materialModel::addElement);
        });

        openPdf.addActionListener(e -> {
            LearningMaterial material = materialList.getSelectedValue();
            if (material == null || material.getPdfPath() == null || material.getPdfPath().isBlank()) {
                JOptionPane.showMessageDialog(this, "Select a material with valid PDF.");
                return;
            }
            openPdfFile(material.getPdfPath());
        });

        openVideo.addActionListener(e -> {
            LearningMaterial material = materialList.getSelectedValue();
            if (material == null || material.getVideoLink() == null || material.getVideoLink().isBlank()) {
                JOptionPane.showMessageDialog(this, "Select a material with valid video link.");
                return;
            }
            openVideoLink(material.getVideoLink());
        });
        materialList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    LearningMaterial material = materialList.getSelectedValue();
                    if (material != null && material.getVideoLink() != null && !material.getVideoLink().isBlank()) {
                        openVideoLink(material.getVideoLink());
                    }
                }
            }
        });

        JPanel bottom = new JPanel(new GridLayout(1, 3, 8, 8));
        bottom.add(refresh);
        bottom.add(openPdf);
        bottom.add(openVideo);

        panel.add(new JScrollPane(materialList), BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);

        refresh.doClick();
        return panel;
    }

    private JPanel buildStudentCertificatePanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));

        JComboBox<Course> enrolledCourseDropdown = new JComboBox<>(studentService.getEnrolledCourses(currentUser.getId()).toArray(new Course[0]));
        enrolledCourseDropdown.setRenderer((jList, value, index, isSelected, cellHasFocus)
                -> new JLabel(value == null ? "" : ("#" + value.getId() + " " + value.getTitle())));

        DefaultListModel<StudentCertificate> certModel = new DefaultListModel<>();
        JList<StudentCertificate> certList = new JList<>(certModel);
        certList.setCellRenderer((jList, value, index, isSelected, cellHasFocus) ->{
            JLabel label = new JLabel();
            label.setOpaque(true);
            
            label.setText(value == null ? "" : (value.getCourseTitle() + " | " + value.getIssueDate() + " | " + value.getCertificateCode()));
            
             if (isSelected) {
                label.setBackground(jList.getSelectionBackground());
                label.setForeground(jList.getSelectionForeground());
            } else {
                label.setBackground(jList.getBackground());
                label.setForeground(jList.getForeground());
            }
            
            return label;
        });

        JButton generate = new JButton("Generate Certificate");
        JButton view = new JButton("Open Certificate");
        JButton delete = new JButton("Delete Certificate");
        JButton refresh = new JButton("Refresh Certificate List");

        generate.addActionListener(e -> {
            Course selectedCourse = (Course) enrolledCourseDropdown.getSelectedItem();
            if (selectedCourse == null) {
                JOptionPane.showMessageDialog(this, "Enroll in a course first.");
                return;
            }
            String code = studentService.generateCertificate(currentUser.getId(), selectedCourse.getId());
            JOptionPane.showMessageDialog(this, "Certificate generated: " + code);
            refresh.doClick();
        });

        view.addActionListener(e -> {
            StudentCertificate cert = certList.getSelectedValue();
            if (cert == null) {
                JOptionPane.showMessageDialog(this, "Select certificate to open.");
                return;
            }
            String certForm = "SmartLearn Certificate\n\n"
                    + "Course: " + cert.getCourseTitle() + "\n"
                    + "Student: " + currentUser.getName() + "\n"
                    + "Issue Date: " + cert.getIssueDate() + "\n"
                    + "Certificate Code: " + cert.getCertificateCode();
            JOptionPane.showMessageDialog(this, certForm, "Certificate", JOptionPane.INFORMATION_MESSAGE);
        });

        delete.addActionListener(e -> {
            StudentCertificate cert = certList.getSelectedValue();
            if (cert == null) {
                JOptionPane.showMessageDialog(this, "Select certificate to delete.");
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(this, "Delete selected certificate?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                studentService.deleteCertificate(currentUser.getId(), cert.getId());
                refresh.doClick();
            }
        });

        refresh.addActionListener(e -> {
            certModel.clear();
            studentService.getCertificateHistory(currentUser.getId()).forEach(certModel::addElement);
        });
        refresh.doClick();

        JPanel top = new JPanel(new GridLayout(2, 2, 8, 8));
        top.add(new JLabel("Enrolled Course"));
        top.add(enrolledCourseDropdown);
        top.add(generate);
        top.add(refresh);

        JPanel actions = new JPanel(new GridLayout(1, 2, 8, 8));
        actions.add(view);
        actions.add(delete);

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(certList), BorderLayout.CENTER);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private void choosePdfFile(JTextField targetField) {
        JFileChooser chooser = new JFileChooser();
        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            targetField.setText(file.getAbsolutePath());
        }
    }

    private void openPdfFile(String path) {
        try {
            File file = new File(path);
            if (!file.exists()) {
                JOptionPane.showMessageDialog(this, "PDF file not found: " + path);
                return;
            }
            if (!Desktop.isDesktopSupported()) {
                JOptionPane.showMessageDialog(this, "Desktop open operation is not supported.");
                return;
            }
            Desktop.getDesktop().open(file);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Cannot open PDF: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openVideoLink(String url) {
        try {
            if (!Desktop.isDesktopSupported()) {
                JOptionPane.showMessageDialog(this, "Desktop browse operation is not supported.");
                return;
            }
            String safeUrl = url.trim();
            if (!safeUrl.startsWith("http://") && !safeUrl.startsWith("https://")) {
                safeUrl = "https://" + safeUrl;
            }
            Desktop.getDesktop().browse(new URI(safeUrl));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Cannot open video link: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshUsers(DefaultListModel<User> model) {
        model.clear();
        adminService.getAllUsers().forEach(model::addElement);
    }

    private void refreshCourses(DefaultListModel<Course> model) {
        model.clear();
        adminService.getAllCourses().forEach(model::addElement);
    }

    private void onSignOut() {
        int option = JOptionPane.showConfirmDialog(
                this,
                "Do you want to sign out?",
                "Confirm Sign Out",
                JOptionPane.YES_NO_OPTION
        );
        if (option != JOptionPane.YES_OPTION) {
            return;
        }
        dispose();
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
