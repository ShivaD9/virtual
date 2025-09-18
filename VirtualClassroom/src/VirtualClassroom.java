import javax.swing.*;
//import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
//import java.awt.event.*;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

/**
 * VirtualClassroom.java
 *
 * A simple Java Swing front-end mockup for a "Java Virtual Classroom".
 * This is only a front-end UI simulation. Real features such as live video,
 * audio, screen sharing, recording, and persistence require backend services
 * and native/third-party libraries (WebRTC, media codecs, server APIs, DB).
 *
 * How to run:
 * 1. Save this file as VirtualClassroom.java
 * 2. javac VirtualClassroom.java
 * 3. java VirtualClassroom
 *
 * This single-file demo covers:
 * - Video panel placeholder with Start/Stop video & Screen Share buttons
 * - Chat panel with public/private messaging
 * - File upload (local) and shared file list
 * - Assignments panel (submit + teacher grading)
 * - Attendance check-in
 * - Simple moderation: mute/unmute simulated
 * - Session recording toggle (simulated; writes a small log)
 */
public class VirtualClassroom extends JFrame {

    // UI Components
    private JPanel videoPanel;
    private JButton btnStartVideo, btnShareScreen, btnRecord, btnMuteAll;
    private JTextArea chatArea;
    private JTextField chatInput;
    private JComboBox<String> cmbRecipients;
    private DefaultListModel<String> filesListModel;
    private DefaultTableModel attendanceModel;
    private JComboBox<String> roleCombo;

    // Simulated state
    private boolean videoOn = false;
    private boolean recording = false;
    private boolean muted = false;
    private java.util.List<String> participants = new ArrayList<>();

    public VirtualClassroom() {
        super("Java Virtual Classroom - Demo");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);

        // Add some mock participants
        participants.add("Teacher Alice");
        participants.add("Student Bob");
        participants.add("Student Carol");

        initUI();
    }

    private void initUI() {
        JPanel toolbar = buildTopToolbar();
        JSplitPane mainSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        mainSplit.setResizeWeight(0.65);

        // Left: Video + Chat stacked
        JPanel leftPane = new JPanel(new BorderLayout(6, 6));
        leftPane.add(buildVideoPanel(), BorderLayout.CENTER);
        leftPane.add(buildChatPanel(), BorderLayout.SOUTH);

        // Right: Files, Assignments, Attendance
        JPanel rightPane = new JPanel();
        rightPane.setLayout(new BoxLayout(rightPane, BoxLayout.Y_AXIS));
        rightPane.add(buildFilesPanel());
        rightPane.add(Box.createVerticalStrut(8));
        rightPane.add(buildAssignmentsPanel());
        rightPane.add(Box.createVerticalStrut(8));
        rightPane.add(buildAttendancePanel());

        mainSplit.setLeftComponent(leftPane);
        mainSplit.setRightComponent(new JScrollPane(rightPane));

        getContentPane().setLayout(new BorderLayout(6, 6));
        getContentPane().add(toolbar, BorderLayout.NORTH);
        getContentPane().add(mainSplit, BorderLayout.CENTER);
    }

    private JPanel buildTopToolbar() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT));
        roleCombo = new JComboBox<>(new String[]{"Teacher", "Student"});
        p.add(new JLabel("Role:"));
        p.add(roleCombo);

        JButton btnAddParticipant = new JButton("Add Participant");
        btnAddParticipant.addActionListener(e -> addParticipantDialog());
        p.add(btnAddParticipant);

        JButton btnClearChat = new JButton("Clear Chat");
        btnClearChat.addActionListener(e -> chatArea.setText(""));
        p.add(btnClearChat);

        return p;
    }

    private JPanel buildVideoPanel() {
        videoPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                // Simple placeholder drawing for video area
                g.setColor(Color.DARK_GRAY);
                g.fillRect(0, 0, getWidth(), getHeight());
                g.setColor(Color.WHITE);
                String text = videoOn ? "Live Video (simulated)" : "Video Off - Placeholder";
                FontMetrics fm = g.getFontMetrics();
                int tw = fm.stringWidth(text);
                g.drawString(text, Math.max(10, (getWidth() - tw) / 2), getHeight() / 2);
            }
        };
        videoPanel.setPreferredSize(new Dimension(700, 360));
        videoPanel.setBorder(BorderFactory.createTitledBorder("Video / Screen Share"));

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnStartVideo = new JButton("Start Video");
        btnStartVideo.addActionListener(e -> toggleVideo());
        controls.add(btnStartVideo);

        btnShareScreen = new JButton("Share Screen");
        btnShareScreen.addActionListener(e -> JOptionPane.showMessageDialog(this, "Screen sharing simulated (no real capture)."));
        controls.add(btnShareScreen);

        btnRecord = new JButton("Start Recording");
        btnRecord.addActionListener(e -> toggleRecording());
        controls.add(btnRecord);

        btnMuteAll = new JButton("Mute All");
        btnMuteAll.addActionListener(e -> toggleMute());
        controls.add(btnMuteAll);

        JPanel container = new JPanel(new BorderLayout());
        container.add(videoPanel, BorderLayout.CENTER);
        container.add(controls, BorderLayout.SOUTH);
        return container;
    }

    private JPanel buildChatPanel() {
        JPanel chatPanel = new JPanel(new BorderLayout(4, 4));
        chatPanel.setBorder(BorderFactory.createTitledBorder("Chat / Messaging"));

        chatArea = new JTextArea(8, 20);
        chatArea.setEditable(false);
        JScrollPane scroll = new JScrollPane(chatArea);
        chatPanel.add(scroll, BorderLayout.CENTER);

        JPanel inputRow = new JPanel(new BorderLayout(4, 4));
        chatInput = new JTextField();
        inputRow.add(chatInput, BorderLayout.CENTER);

        JPanel rightSide = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        cmbRecipients = new JComboBox<>();
        refreshRecipients();
        rightSide.add(cmbRecipients);

        JButton btnSend = new JButton("Send");
        btnSend.addActionListener(e -> sendChat());
        rightSide.add(btnSend);

        inputRow.add(rightSide, BorderLayout.EAST);
        chatPanel.add(inputRow, BorderLayout.SOUTH);

        // Enter sends
        chatInput.addActionListener(e -> sendChat());

        return chatPanel;
    }

    private JPanel buildFilesPanel() {
        JPanel p = new JPanel(new BorderLayout(4, 4));
        p.setBorder(BorderFactory.createTitledBorder("Content Sharing / Files"));
        filesListModel = new DefaultListModel<>();
        JList<String> filesList = new JList<>(filesListModel);
        filesList.setVisibleRowCount(6);
        p.add(new JScrollPane(filesList), BorderLayout.CENTER);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnUpload = new JButton("Upload File");
        btnUpload.addActionListener(e -> uploadFile());
        btnRow.add(btnUpload);

        JButton btnOpen = new JButton("Open Selected");
        btnOpen.addActionListener(e -> {
            String sel = filesList.getSelectedValue();
            if (sel != null) JOptionPane.showMessageDialog(this, "Opening file (simulated): " + sel);
        });
        btnRow.add(btnOpen);

        p.add(btnRow, BorderLayout.SOUTH);
        return p;
    }

    private JPanel buildAssignmentsPanel() {
        JPanel p = new JPanel(new BorderLayout(4, 4));
        p.setBorder(BorderFactory.createTitledBorder("Assignments"));

        DefaultListModel<String> assignments = new DefaultListModel<>();
        assignments.addElement("Assignment 1: Intro Essay");
        assignments.addElement("Assignment 2: Coding Task");
        JList<String> assignList = new JList<>(assignments);
        p.add(new JScrollPane(assignList), BorderLayout.CENTER);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnSubmit = new JButton("Submit Assignment");
        btnSubmit.addActionListener(e -> submitAssignment(assignList.getSelectedValue()));
        controls.add(btnSubmit);

        JButton btnGrade = new JButton("Grade Selected (Teacher)");
        btnGrade.addActionListener(e -> gradeAssignment(assignList.getSelectedValue()));
        controls.add(btnGrade);

        p.add(controls, BorderLayout.SOUTH);
        return p;
    }

    private JPanel buildAttendancePanel() {
        JPanel p = new JPanel(new BorderLayout(4, 4));
        p.setBorder(BorderFactory.createTitledBorder("Attendance"));

        attendanceModel = new DefaultTableModel(new Object[]{"Name", "Checked In", "Last Seen"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(attendanceModel);
        refreshAttendanceModel();
        p.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnCheckIn = new JButton("Check In (Me)");
        btnCheckIn.addActionListener(e -> checkInSelf());
        controls.add(btnCheckIn);

        JButton btnMarkAll = new JButton("Mark All Present (Teacher)");
        btnMarkAll.addActionListener(e -> markAllPresent());
        controls.add(btnMarkAll);

        p.add(controls, BorderLayout.SOUTH);
        return p;
    }

    // -- Actions & helpers --

    private void toggleVideo() {
        videoOn = !videoOn;
        btnStartVideo.setText(videoOn ? "Stop Video" : "Start Video");
        videoPanel.repaint();
        appendSystemMessage(videoOn ? "Video started." : "Video stopped.");
    }

    private void toggleRecording() {
        recording = !recording;
        btnRecord.setText(recording ? "Stop Recording" : "Start Recording");
        String ts = new SimpleDateFormat("HH:mm:ss").format(new Date());
        appendSystemMessage(recording ? "Recording started at " + ts : "Recording stopped at " + ts);
        if (recording) {
            // simulate writing a little recording log
            // In a real app we'd start capturing audio/video streams
        }
    }

    private void toggleMute() {
        muted = !muted;
        btnMuteAll.setText(muted ? "Unmute All" : "Mute All");
        appendSystemMessage(muted ? "All participants muted (simulated)." : "Participants unmuted.");
    }

    private void sendChat() {
        String text = chatInput.getText().trim();
        if (text.isEmpty()) return;
        String recipient = (String) cmbRecipients.getSelectedItem();
        String role = (String) roleCombo.getSelectedItem();
        String sender = role.equals("Teacher") ? "Teacher Alice" : "You (Student)";
        String prefix = recipient == null || recipient.equals("All") ? "[All]" : "[Private to " + recipient + "]";
        chatArea.append(String.format("%s %s: %s\n", prefix, sender, text));
        chatInput.setText("");

        if (recording) {
            // append to simulated recording log
        }
    }

    private void refreshRecipients() {
        cmbRecipients.removeAllItems();
        cmbRecipients.addItem("All");
        for (String p : participants) cmbRecipients.addItem(p);
    }

    private void uploadFile() {
        JFileChooser chooser = new JFileChooser();
        int res = chooser.showOpenDialog(this);
        if (res == JFileChooser.APPROVE_OPTION) {
            File f = chooser.getSelectedFile();
            filesListModel.addElement(f.getName() + " (" + readableFileSize(f.length()) + ")");
            appendSystemMessage("File uploaded: " + f.getName());
        }
    }

    private void submitAssignment(String assignmentName) {
        if (assignmentName == null) {
            JOptionPane.showMessageDialog(this, "Select an assignment to submit.");
            return;
        }
        if (roleCombo.getSelectedItem().equals("Teacher")) {
            JOptionPane.showMessageDialog(this, "Teachers cannot submit assignments (switch to Student role).");
            return;
        }
        JFileChooser chooser = new JFileChooser();
        int res = chooser.showOpenDialog(this);
        if (res == JFileChooser.APPROVE_OPTION) {
            File f = chooser.getSelectedFile();
            appendSystemMessage("Submitted " + assignmentName + ": " + f.getName());
            JOptionPane.showMessageDialog(this, "Assignment submitted (simulated): " + f.getName());
        }
    }

    private void gradeAssignment(String assignmentName) {
        if (!roleCombo.getSelectedItem().equals("Teacher")) {
            JOptionPane.showMessageDialog(this, "Only teachers can grade assignments. Switch role to Teacher.");
            return;
        }
        if (assignmentName == null) {
            JOptionPane.showMessageDialog(this, "Select an assignment to grade.");
            return;
        }
        String student = (String) JOptionPane.showInputDialog(this, "Which student?", "Grade",
                JOptionPane.QUESTION_MESSAGE, null, participants.toArray(), participants.get(0));
        if (student == null) return;
        String grade = JOptionPane.showInputDialog(this, "Enter grade for " + student + " on " + assignmentName + ":");
        if (grade != null) {
            appendSystemMessage("Graded " + student + " for " + assignmentName + ": " + grade);
            JOptionPane.showMessageDialog(this, "Grade saved (simulated)." + "\n" + student + ": " + grade);
        }
    }

    private void checkInSelf() {
        String me = roleCombo.getSelectedItem().equals("Teacher") ? "Teacher Alice" : "You (Student)";
        markPresent(me);
    }

    private void markAllPresent() {
        if (!roleCombo.getSelectedItem().equals("Teacher")) {
            JOptionPane.showMessageDialog(this, "Only a teacher can mark all present.");
            return;
        }
        for (String p : participants) markPresent(p);
    }

    private void markPresent(String name) {
        boolean found = false;
        for (int r = 0; r < attendanceModel.getRowCount(); r++) {
            if (attendanceModel.getValueAt(r, 0).equals(name)) {
                attendanceModel.setValueAt("Yes", r, 1);
                attendanceModel.setValueAt(new SimpleDateFormat("HH:mm:ss").format(new Date()), r, 2);
                found = true;
                break;
            }
        }
        if (!found) {
            attendanceModel.addRow(new Object[]{name, "Yes", new SimpleDateFormat("HH:mm:ss").format(new Date())});
        }
        appendSystemMessage(name + " checked in.");
    }

    private void refreshAttendanceModel() {
        attendanceModel.setRowCount(0);
        for (String p : participants) {
            attendanceModel.addRow(new Object[]{p, "No", "-"});
        }
    }

    private void appendSystemMessage(String msg) {
        chatArea.append("[System] " + msg + "\n");
    }

    private void addParticipantDialog() {
        String name = JOptionPane.showInputDialog(this, "Participant name:", "Add Participant", JOptionPane.PLAIN_MESSAGE);
        if (name != null && !name.trim().isEmpty()) {
            participants.add(name.trim());
            refreshRecipients();
            refreshAttendanceModel();
            appendSystemMessage("Added participant: " + name);
        }
    }

    // tiny util
    private static String readableFileSize(long size) {
        if (size <= 0) return "0 B";
        final String[] units = new String[]{"B", "KB", "MB", "GB", "TB"};
        int digitGroups = (int) (Math.log10(size) / Math.log10(1024));
        return String.format("%.1f %s", size / Math.pow(1024, digitGroups), units[digitGroups]);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            VirtualClassroom app = new VirtualClassroom();
            app.setVisible(true);
        });
    }
}
