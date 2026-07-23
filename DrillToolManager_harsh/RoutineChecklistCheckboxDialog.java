import javax.swing.*;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.io.*;

public class RoutineChecklistCheckboxDialog extends JDialog {
    private JCheckBox[] checkBoxes;
    private JComboBox<String> userDropdown; 
    private String[] clickTimestamps; // Stores exact time each box is clicked

    // Exact checkpoints from Ascent's ME-F-16-16 check sheet
    private String[] checklistItems = {
        ">4.20mm NPTH drills should be given in rout layer only",
        "Inner routing clockwise and Outer routing anti-clockwise",
        "Predrill only for inner rout (Dia: Router bit size - 0.05mm)",
        "If the inner cutout is in Round shape, drill need to be added irrespective of size",
        "Copy locating holes from drill layer to rout layer",
        "Provide rout compensation & Compare Rout layer with outline",
        "Ensure route program minimizes spindle up-down movement",
        "For WOC programs compensate the program & verify the correctness & also ensure correctness of route program by reloading it into CAM.",
        "Pip routing direction not required",
        "Outer edge separate tool, inner rout separate tool",
        "Small cutout up to 3mm use 1mm router bit only",
        "Predrill only at starting point chain routing required ",
        "All small box cutout only corner edges holes in drilling dept stage. Merged drill or overlaped drill not required,drill to drill minimum gap 1 mm.",
        "All woc program predrill not required.",
        "While predrill making time Each & tool predrill select and copy individually not at one stretch. ",
        "Woc Outer predrill making time make outer tool separate dia (i.e 2.02) and inner 2.0mm as is to be modifiy and make predrills.",
        "Any type of outer routing must start from rightside top corner.",
        "Pcb to Pcb gap minimum 2.5 mm required,incase below 2 mm gap mention in programme ex T091.6 gap 1.6 only.",
        "All step and repeat program we need x and y repeat value compulsory.",
        "All andrew parts should be 1.05 mm x slot routing, going and return same way.",
        "Program should be in sequence for all flipflop or any program.",
        "Any single side PCB we need only mirror routing.",
        "Some customer gives special tolerance ex +/- side then take avg value(verify with mech drawing)."
    };

    // List of CAM Engineers (You can add more real names here later)
    private String[] camEngineers = {
        "Operator A (CAM Dept)",
        "Operator B (CAM Dept)"
    };

    public RoutineChecklistCheckboxDialog(Frame parent) {
        super(parent, "Ascent ME-F-16-16 Checksheet", false); 
        setAlwaysOnTop(true); 
        setLayout(new BorderLayout(10, 10));

        // --- Header ---
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JLabel titleLabel = new JLabel("Routine CAM Checklist", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Tahoma", Font.BOLD, 16));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // --- User Selection Panel ---
        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        userPanel.add(new JLabel("Checked By: "));
        userDropdown = new JComboBox<>(camEngineers);
        userPanel.add(userDropdown);
        
        header.add(titleLabel);
        header.add(Box.createVerticalStrut(5));
        header.add(userPanel); 
        add(header, BorderLayout.NORTH);

        // --- Checkbox List (Scrollable) ---
        JPanel checkPanel = new JPanel();
        checkPanel.setLayout(new BoxLayout(checkPanel, BoxLayout.Y_AXIS));
        checkPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        checkBoxes = new JCheckBox[checklistItems.length];
        clickTimestamps = new String[checklistItems.length]; // NEW: Initialize the array

        for (int i = 0; i < checklistItems.length; i++) {
            checkBoxes[i] = new JCheckBox("<html>" + checklistItems[i] + "</html>");
            checkBoxes[i].setFont(new Font("Tahoma", Font.PLAIN, 13));
            
            // NEW: Add the click listener to record the exact time
            final int index = i; 
            checkBoxes[i].addActionListener(e -> {
                if (checkBoxes[index].isSelected()) {
                    clickTimestamps[index] = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                } else {
                    clickTimestamps[index] = null; // Clear if unchecked
                }
            });

            checkPanel.add(checkBoxes[i]);
            checkPanel.add(Box.createVerticalStrut(10));
        }

        JScrollPane scrollPane = new JScrollPane(checkPanel);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);

        // --- Footer ---
        JButton submitBtn = new JButton("Submit & Log to CSV");
        submitBtn.setFont(new Font("Tahoma", Font.BOLD, 12));
        submitBtn.setBackground(new Color(200, 230, 200));
        submitBtn.addActionListener(e -> submitChecklist());
        
        JPanel footer = new JPanel();
        footer.setBorder(BorderFactory.createEmptyBorder(5, 10, 10, 10));
        footer.add(submitBtn);
        add(footer, BorderLayout.SOUTH);

        setSize(480, 520);
        if (parent != null) {
            setLocation(parent.getLocation().x + parent.getWidth(), parent.getLocation().y);
        }
    }

    private void submitChecklist() {
        int checkedCount = 0;
        for (JCheckBox cb : checkBoxes) {
            if (cb.isSelected()) checkedCount++;
        }

        if (checkedCount < checkBoxes.length) {
            int result = JOptionPane.showConfirmDialog(this, 
                "You have only verified " + checkedCount + " out of " + checkBoxes.length + " items.\nAre you sure you want to submit an incomplete check?", 
                "Incomplete Checklist", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (result != JOptionPane.YES_OPTION) return; 
        }

        String submitTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String selectedUser = (String) userDropdown.getSelectedItem();
        
        // 1. Gather all the lines into a List first
        java.util.List<String> logLines = new java.util.ArrayList<>();
        
        for (int i = 0; i < checkBoxes.length; i++) {
            String status = checkBoxes[i].isSelected() ? "PASS" : "FAIL/SKIPPED";
            
            // Use the exact click time if they clicked it, otherwise use submit time
            String actionTime = (clickTimestamps[i] != null) ? clickTimestamps[i] : submitTime;
            
            // Create the CSV line and add it to our list
            String line = actionTime + ",\"" + selectedUser + "\",\"" + checklistItems[i] + "\"," + status;
            logLines.add(line);
        }
        
        // 2. Sort the lines chronologically based on the timestamp at the start of the string
        java.util.Collections.sort(logLines);
        
        // 3. Write the sorted list to the CSV
        try (PrintWriter pw = new PrintWriter(new FileWriter("routine_checklist_log.csv", true))) {
            pw.println("--- Checklist Submitted at " + submitTime + " by " + selectedUser + " ---");
            
            for (String sortedLine : logLines) {
                pw.println(sortedLine);
            }
            
            pw.println("------------------------------------------------------------------");
        } catch (IOException ex) {
            ex.printStackTrace();
        }

        JOptionPane.showMessageDialog(this, "Checklist successfully logged for " + selectedUser + "!");
        dispose(); 
    }
}