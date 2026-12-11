package gui.common;

import gui.components.Dialogs;
import gui.components.ModernButton;
import gui.components.ModernComboBox;
import gui.components.ModernTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import model.Complaint;
import model.Officer;
import service.CategoryService;
import service.ComplaintService;
import service.UserService;
import util.UITheme;

public class AssignOfficerDialog extends JDialog {
    private final Complaint complaint;
    private final ComplaintService complaintService;
    private final UserService userService;
    private final CategoryService categoryService;
    private boolean assigned = false;

    public AssignOfficerDialog(Frame owner, Complaint complaint, ComplaintService complaintService,
                               UserService userService, CategoryService categoryService) {
        super(owner, complaint.getAssignedOfficerId() == null ? "Assign Officer" : "Reassign Officer", true);
        this.complaint = complaint;
        this.complaintService = complaintService;
        this.userService = userService;
        this.categoryService = categoryService;
        buildUI();
        setSize(480, 360);
        setLocationRelativeTo(owner);
        setResizable(false);
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(UITheme.cardBg());
        root.setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));

        JLabel title = new JLabel(complaint.getAssignedOfficerId() == null
                ? "Assign Officer to Complaint " + complaint.getId()
                : "Reassign Complaint " + complaint.getId());
        title.setFont(UITheme.FONT_SECTION_TITLE);
        title.setForeground(UITheme.textPrimary());
        root.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridx = 0;

        int row = 0;
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 8, 0);
        JLabel info = new JLabel("<html><b>Category:</b> " + categoryService.getCategoryNameById(complaint.getCategoryId())
                + "<br/><b>Location:</b> " + complaint.getLocation() + "</html>");
        info.setFont(UITheme.FONT_BODY);
        info.setForeground(UITheme.textSecondary());
        form.add(info, gbc);

        gbc.gridy = row++;
        gbc.insets = new Insets(8, 0, 4, 0);
        JLabel officerLbl = new JLabel("Select Active Officer");
        officerLbl.setFont(UITheme.FONT_LABEL);
        officerLbl.setForeground(UITheme.textPrimary());
        form.add(officerLbl, gbc);

        ModernComboBox<Officer> officerBox = new ModernComboBox<Officer>();
        try {
            List<Officer> activeOfficers = userService.getActiveOfficers();
            for (Officer o : activeOfficers) {
                officerBox.addItem(o);
            }
        } catch (Exception ex) {
            Dialogs.showError(this, "Error", ex.getMessage());
        }
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 10, 0);
        form.add(officerBox, gbc);

        gbc.gridy = row++;
        gbc.insets = new Insets(4, 0, 4, 0);
        JLabel noteLbl = new JLabel("Assignment Note (optional)");
        noteLbl.setFont(UITheme.FONT_LABEL);
        noteLbl.setForeground(UITheme.textPrimary());
        form.add(noteLbl, gbc);

        ModernTextField noteField = new ModernTextField("e.g., Inspect site within 24 hours");
        gbc.gridy = row;
        gbc.insets = new Insets(0, 0, 6, 0);
        form.add(noteField, gbc);

        root.add(form, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        ModernButton cancelBtn = new ModernButton("Cancel", ModernButton.Variant.SECONDARY);
        cancelBtn.addActionListener(e -> dispose());

        ModernButton confirmBtn = new ModernButton("Confirm Assignment", ModernButton.Variant.PRIMARY);
        if (officerBox.getItemCount() == 0) {
            confirmBtn.setEnabled(false);
        }
        confirmBtn.addActionListener(e -> {
            Officer selected = (Officer) officerBox.getSelectedItem();
            if (selected == null) {
                Dialogs.showWarning(this, "No Officer Selected", "Please create and activate at least one officer first.");
                return;
            }
            confirmBtn.setEnabled(false);
            try {
                complaintService.assignOfficer(complaint.getId(), selected.getId(), noteField.getText());
                assigned = true;
                Dialogs.showSuccess(this, "Assignment Saved",
                        "Complaint " + complaint.getId() + " has been assigned to " + selected.getFullName() + ".");
                dispose();
            } catch (Exception ex) {
                Dialogs.showError(this, "Assignment Failed", ex.getMessage());
                confirmBtn.setEnabled(true);
            }
        });

        actions.add(cancelBtn);
        actions.add(confirmBtn);
        root.add(actions, BorderLayout.SOUTH);
        setContentPane(root);
    }

    public boolean isAssigned() {
        return assigned;
    }
}