import javax.swing.*;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.io.*;

public class RoutineChecklistDialog extends JDialog {
    private JLabel stepLabel;
    private JTextArea stepDescription;
    private JProgressBar progressBar;
    private int currentStep = 0;

    // These titles and descriptions are extracted directly from ME-F-16-16 Checksheet
    private String[] titles = {
        "Outline & Registration", 
        "Drill to Rout Guidelines", 
        "Routing Direction & Predrills", 
        "Tooling & Compensation",
        "Final Sequence Verification"
    };

    private String[] descriptions = {
        "• Check for Outline to Cu (Rout - 0.3 to 0.20mm).\n• Register drill layer up to 30 to 50 microns with respect to Cu layers.",
        "• >4.20mm NPTH drills should be given in rout layer only.\n• If the inner cutout is in Round shape, a drill needs to be added irrespective of size.",
        "• Inner routing clockwise and Outer routing anti-clockwise.\n• Predrill only for inner rout.\n• Predrill dia: Router bit size - 0.05mm.",
        "• Copy locating holes from drill layer to rout layer.\n• Provide rout compensation.\n• Compare Rout layer with outline to check for correctness.",
        "• Ensure route program such that spindle up-down movement is minimum.\n• Any type of outer routing must start from right-side top corner.\n• Outer edge separate tool, inner rout separate tool."
    };

    public RoutineChecklistDialog(Frame parent) {
        super(parent, "Ascent Circuits - ME-F-16-16 Checksheet", true);
        setLayout(new BorderLayout(15, 15));

        // --- Header Section ---
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        stepLabel = new JLabel("Step 1: " + titles[0], SwingConstants.CENTER);
        stepLabel.setFont(new Font("Tahoma", Font.BOLD, 16));
        stepLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel userLabel = new JLabel("Checked By: Harsha (Intern)", SwingConstants.CENTER);
        userLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Add Progress Bar
        progressBar = new JProgressBar(0, titles.length - 1);
        progressBar.setValue(0);
        progressBar.setStringPainted(true);

        header.add(stepLabel);
        header.add(Box.createVerticalStrut(5));
        header.add(userLabel);
        header.add(Box.createVerticalStrut(10));
        header.add(progressBar);

        // --- Body Section ---
        stepDescription = new JTextArea(descriptions[0]);
        stepDescription.setFont(new Font("Tahoma", Font.PLAIN, 14));
        stepDescription.setWrapStyleWord(true);
        stepDescription.setLineWrap(true);
        stepDescription.setEditable(false);
        stepDescription.setBackground(new Color(245, 245, 245));
        stepDescription.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // --- Footer Section ---
        JPanel btnPanel = new JPanel();
        JButton prevBtn = new JButton("Back");
        JButton nextBtn = new JButton("Verify & Next");
        
        nextBtn.addActionListener(e -> nextStep());
        prevBtn.addActionListener(e -> prevStep());

        btnPanel.add(prevBtn);
        btnPanel.add(nextBtn);

        // Add everything to the Dialog
        add(header, BorderLayout.NORTH);
        add(new JScrollPane(stepDescription), BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);

        setSize(550, 350);
        setLocationRelativeTo(parent);
    }

    private void nextStep() {
        logAction(titles[currentStep], "VERIFIED");
        currentStep++;
        
        if (currentStep < titles.length) {
            updateUI();
        } else {
            JOptionPane.showMessageDialog(this, "Routine Checklist Completed and Logged Successfully!");
            dispose();
        }
    }

    private void prevStep() {
        if (currentStep > 0) {
            currentStep--;
            updateUI();
        }
    }

    private void updateUI() {
        stepLabel.setText("Step " + (currentStep + 1) + ": " + titles[currentStep]);
        stepDescription.setText(descriptions[currentStep]);
        
        // Update progress bar
        progressBar.setValue(currentStep);
        int percentage = (int) (((double) currentStep / (titles.length - 1)) * 100);
        progressBar.setString(percentage + "% Complete");
    }

    private void logAction(String step, String status) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        try (PrintWriter pw = new PrintWriter(new FileWriter("routine_checklist_log.csv", true))) {
            // Logs data silently to the CSV
            pw.println(timestamp + ",Harsha,Intern," + step + "," + status);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}