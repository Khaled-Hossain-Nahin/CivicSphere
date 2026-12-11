package gui.citizen;

import gui.components.Dialogs;
import gui.components.ModernButton;
import gui.components.ModernComboBox;
import gui.components.ModernTextField;
import gui.components.RoundedPanel;
import gui.components.SmoothScrollPane;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingWorker;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import model.Category;
import model.Complaint;
import service.CategoryService;
import service.ComplaintService;
import util.MediaStorageUtil;
import util.UITheme;
import util.Validator;

public class SubmitComplaintPanel extends JPanel {
    private final ComplaintService complaintService;
    private final CategoryService categoryService;
    private final Runnable onSubmitted;
    private final Runnable onCancel;

    private String editingComplaintId = null;

    private final JLabel titleLabel = new JLabel("Report a Community Problem");
    private final JLabel subtitleLabel = new JLabel("Provide accurate details and optional photos or videos so officers can inspect quickly.");
    private final ModernComboBox<Category> categoryCombo = new ModernComboBox<Category>();
    private final ModernTextField locationField = new ModernTextField("e.g., Main Road near Block C Intersection");
    private final JTextArea descArea = new JTextArea(5, 40);
    private final JScrollPane descScroll;
    private final JLabel charCountLabel = new JLabel("0 / " + Validator.MAX_DESCRIPTION_LENGTH);
    private final JPanel attachmentsListPanel = new JPanel();
    private final List<File> selectedFiles = new ArrayList<File>();
    private final JLabel errorLabel = new JLabel(" ");
    private final ModernButton submitBtn = new ModernButton("Submit Complaint", ModernButton.Variant.PRIMARY);
    private final List<JLabel> formLabels = new ArrayList<JLabel>();
    private final SmoothScrollPane formScroll;

    public SubmitComplaintPanel(ComplaintService complaintService, CategoryService categoryService,
                                Runnable onSubmitted, Runnable onCancel) {
        this.complaintService = complaintService;
        this.categoryService = categoryService;
        this.onSubmitted = onSubmitted;
        this.onCancel = onCancel;

        setLayout(new BorderLayout());
        setBackground(UITheme.bgPrimary());
        setBorder(BorderFactory.createEmptyBorder(20, 24, 24, 24));

        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 14), 12);
        card.setBackground(UITheme.cardBg());
        card.setBorder(BorderFactory.createEmptyBorder(24, 28, 22, 28));

        JPanel header = new JPanel(new BorderLayout(0, 4));
        header.setOpaque(false);
        titleLabel.setFont(UITheme.FONT_PAGE_TITLE);
        titleLabel.setForeground(UITheme.textPrimary());
        subtitleLabel.setFont(UITheme.FONT_BODY);
        subtitleLabel.setForeground(UITheme.textSecondary());
        header.add(titleLabel, BorderLayout.NORTH);
        header.add(subtitleLabel, BorderLayout.SOUTH);
        card.add(header, BorderLayout.NORTH);

        SmoothScrollPane.ScrollablePanel form = new SmoothScrollPane.ScrollablePanel();
        form.setLayout(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        int row = 0;
        gbc.gridy = row++;
        gbc.insets = new Insets(6, 0, 5, 0);
        form.add(makeLabel("Problem Category *"), gbc);

        categoryCombo.setPreferredSize(new Dimension(300, 38));
        categoryCombo.setMinimumSize(new Dimension(200, 38));
        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 16, 0);
        form.add(categoryCombo, gbc);

        gbc.gridy = row++;
        gbc.insets = new Insets(4, 0, 5, 0);
        form.add(makeLabel("Problem Location *"), gbc);

        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 16, 0);
        form.add(locationField, gbc);

        JPanel descHeader = new JPanel(new BorderLayout());
        descHeader.setOpaque(false);
        descHeader.add(makeLabel("Detailed Description *"), BorderLayout.WEST);
        charCountLabel.setFont(UITheme.FONT_SMALL);
        charCountLabel.setForeground(UITheme.textSecondary());
        descHeader.add(charCountLabel, BorderLayout.EAST);

        gbc.gridy = row++;
        gbc.insets = new Insets(4, 0, 5, 0);
        form.add(descHeader, gbc);

        descArea.setFont(UITheme.FONT_BODY);
        descArea.setBackground(UITheme.bgPrimary());
        descArea.setForeground(UITheme.textPrimary());
        descArea.setCaretColor(UITheme.textPrimary());
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        descArea.getDocument().addDocumentListener(new DocumentListener() {
            private void update() {
                int len = descArea.getText().length();
                charCountLabel.setText(len + " / " + Validator.MAX_DESCRIPTION_LENGTH);
                charCountLabel.setForeground(len > Validator.MAX_DESCRIPTION_LENGTH ? UITheme.error() : UITheme.textSecondary());
            }
            @Override public void insertUpdate(DocumentEvent e) { update(); }
            @Override public void removeUpdate(DocumentEvent e) { update(); }
            @Override public void changedUpdate(DocumentEvent e) { update(); }
        });

        descScroll = new JScrollPane(descArea);
        descScroll.setBorder(BorderFactory.createLineBorder(UITheme.border(), 1, true));
        descScroll.setPreferredSize(new Dimension(500, 125));

        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 14, 0);
        form.add(descScroll, gbc);

        JPanel mediaHeader = new JPanel(new BorderLayout());
        mediaHeader.setOpaque(false);
        mediaHeader.add(makeLabel("Evidence Photos / Videos (Optional — JPG, PNG, GIF, MP4, MOV, AVI, MKV)"), BorderLayout.WEST);

        ModernButton addMediaBtn = new ModernButton("+ Attach Photo / Video", ModernButton.Variant.SECONDARY);
        addMediaBtn.setFont(UITheme.FONT_SMALL);
        addMediaBtn.setPreferredSize(new Dimension(175, 34));
        addMediaBtn.addActionListener(e -> chooseMediaFiles());
        mediaHeader.add(addMediaBtn, BorderLayout.EAST);

        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 6, 0);
        form.add(mediaHeader, gbc);

        attachmentsListPanel.setLayout(new BoxLayout(attachmentsListPanel, BoxLayout.Y_AXIS));
        attachmentsListPanel.setBackground(UITheme.bgPrimary());
        attachmentsListPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.border(), 1, true),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        renderAttachmentList();

        gbc.gridy = row++;
        gbc.insets = new Insets(0, 0, 10, 0);
        form.add(attachmentsListPanel, gbc);

        errorLabel.setFont(UITheme.FONT_SMALL);
        errorLabel.setForeground(UITheme.error());
        gbc.gridy = row;
        gbc.insets = new Insets(0, 0, 4, 0);
        form.add(errorLabel, gbc);

        formScroll = new SmoothScrollPane(form);
        formScroll.getViewport().setBackground(UITheme.cardBg());
        card.add(formScroll, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        actions.setOpaque(false);
        ModernButton cancelBtn = new ModernButton("Cancel", ModernButton.Variant.SECONDARY);
        cancelBtn.addActionListener(e -> {
            resetForm();
            onCancel.run();
        });
        submitBtn.addActionListener(e -> handleSubmit());
        actions.add(cancelBtn);
        actions.add(submitBtn);
        card.add(actions, BorderLayout.SOUTH);

        add(card, BorderLayout.CENTER);
    }

    public void refreshTheme() {
        setBackground(UITheme.bgPrimary());
        titleLabel.setForeground(UITheme.textPrimary());
        subtitleLabel.setForeground(UITheme.textSecondary());
        for (JLabel lbl : formLabels) {
            lbl.setForeground(UITheme.textPrimary());
        }
        int len = descArea.getText().length();
        charCountLabel.setForeground(len > Validator.MAX_DESCRIPTION_LENGTH ? UITheme.error() : UITheme.textSecondary());
        descArea.setBackground(UITheme.bgPrimary());
        descArea.setForeground(UITheme.textPrimary());
        descArea.setCaretColor(UITheme.textPrimary());
        descScroll.setBorder(BorderFactory.createLineBorder(UITheme.border(), 1, true));
        formScroll.getViewport().setBackground(UITheme.cardBg());
        categoryCombo.repaint();
        locationField.repaint();
        renderAttachmentList();
        revalidate();
        repaint();
    }

    private void chooseMediaFiles() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Select Photos or Videos");
        chooser.setMultiSelectionEnabled(true);
        chooser.setFileFilter(new FileNameExtensionFilter(
                "Images & Videos (JPG, PNG, GIF, BMP, MP4, MOV, AVI, MKV)",
                "jpg", "jpeg", "png", "gif", "bmp", "webp", "mp4", "mov", "avi", "mkv", "wmv", "webm", "m4v"
        ));
        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File[] chosen = chooser.getSelectedFiles();
            if (chosen != null) {
                for (File f : chosen) {
                    if (!MediaStorageUtil.isSupportedMedia(f)) {
                        Dialogs.showWarning(this, "Unsupported File",
                                "Skipped unsupported file: " + f.getName());
                        continue;
                    }
                    boolean alreadyAdded = false;
                    for (File existing : selectedFiles) {
                        if (existing.getAbsolutePath().equals(f.getAbsolutePath())) {
                            alreadyAdded = true;
                            break;
                        }
                    }
                    if (!alreadyAdded) {
                        selectedFiles.add(f);
                    }
                }
                renderAttachmentList();
            }
        }
    }

    private void renderAttachmentList() {
        attachmentsListPanel.setBackground(UITheme.bgPrimary());
        attachmentsListPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.border(), 1, true),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        attachmentsListPanel.removeAll();
        if (selectedFiles.isEmpty()) {
            JLabel empty = new JLabel("No photos or videos attached yet.");
            empty.setFont(UITheme.FONT_SMALL);
            empty.setForeground(UITheme.textSecondary());
            attachmentsListPanel.add(empty);
        } else {
            for (int i = 0; i < selectedFiles.size(); i++) {
                final int idx = i;
                File f = selectedFiles.get(i);
                JPanel row = new JPanel(new BorderLayout(8, 0));
                row.setOpaque(false);
                row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));

                String tag = MediaStorageUtil.isVideoFile(f.getName()) ? "[VIDEO] " : "[IMAGE] ";
                JLabel nameLbl = new JLabel(tag + f.getName());
                nameLbl.setFont(UITheme.FONT_SMALL);
                nameLbl.setForeground(UITheme.textPrimary());
                row.add(nameLbl, BorderLayout.CENTER);

                ModernButton removeBtn = new ModernButton("Remove", ModernButton.Variant.GHOST);
                removeBtn.setFont(UITheme.FONT_BADGE);
                removeBtn.setForeground(UITheme.error());
                removeBtn.setPreferredSize(new Dimension(78, 26));
                removeBtn.addActionListener(e -> {
                    selectedFiles.remove(idx);
                    renderAttachmentList();
                });
                row.add(removeBtn, BorderLayout.EAST);

                attachmentsListPanel.add(row);
                if (i < selectedFiles.size() - 1) {
                    attachmentsListPanel.add(Box.createVerticalStrut(4));
                }
            }
        }
        attachmentsListPanel.revalidate();
        attachmentsListPanel.repaint();
    }

    private JLabel makeLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UITheme.FONT_LABEL);
        l.setForeground(UITheme.textPrimary());
        formLabels.add(l);
        return l;
    }

    public void startNewComplaintMode() {
        this.editingComplaintId = null;
        titleLabel.setText("Report a Community Problem");
        subtitleLabel.setText("Provide accurate details and optional photos or videos so officers can inspect quickly.");
        submitBtn.setText("Submit Complaint");
        refreshCategories();
        resetForm();
    }

    public void startEditComplaintMode(Complaint complaint) {
        this.editingComplaintId = complaint.getId();
        titleLabel.setText("Edit Complaint " + complaint.getId());
        subtitleLabel.setText("Update the category, location, description, or attached photos/videos for this complaint.");
        submitBtn.setText("Save Changes");

        categoryCombo.removeAllItems();
        List<Category> active = categoryService.getActiveCategories();
        Category toSelect = null;
        for (Category c : active) {
            categoryCombo.addItem(c);
            if (c.getId().equals(complaint.getCategoryId())) {
                toSelect = c;
            }
        }
        if (toSelect == null) {
            Category existingCat = categoryService.findById(complaint.getCategoryId());
            if (existingCat != null) {
                categoryCombo.addItem(existingCat);
                toSelect = existingCat;
            }
        }
        if (toSelect != null) {
            categoryCombo.setSelectedItem(toSelect);
        }

        locationField.setText(complaint.getLocation());
        descArea.setText(complaint.getDescription());
        selectedFiles.clear();
        for (String path : complaint.getAttachmentPaths()) {
            selectedFiles.add(new File(path));
        }
        renderAttachmentList();
        errorLabel.setText(" ");
    }

    public void refreshCategories() {
        categoryCombo.removeAllItems();
        List<Category> active = categoryService.getActiveCategories();
        for (Category c : active) {
            categoryCombo.addItem(c);
        }
        if (categoryCombo.getItemCount() > 0) {
            categoryCombo.setSelectedIndex(0);
        }
        categoryCombo.repaint();
        errorLabel.setText(" ");
    }

    public void resetForm() {
        locationField.setText("");
        descArea.setText("");
        selectedFiles.clear();
        renderAttachmentList();
        errorLabel.setText(" ");
        if (categoryCombo.getItemCount() > 0) {
            categoryCombo.setSelectedIndex(0);
        }
    }

    private void handleSubmit() {
        errorLabel.setText(" ");
        final Category selected = (Category) categoryCombo.getSelectedItem();
        if (selected == null) {
            errorLabel.setText("Please select a complaint category.");
            return;
        }
        final String location = locationField.getText().trim();
        final String description = descArea.getText().trim();
        if (location.isEmpty()) {
            errorLabel.setText("Problem location is required.");
            return;
        }
        if (description.isEmpty()) {
            errorLabel.setText("Detailed description is required.");
            return;
        }
        if (description.length() > Validator.MAX_DESCRIPTION_LENGTH) {
            errorLabel.setText("Description cannot exceed " + Validator.MAX_DESCRIPTION_LENGTH + " characters.");
            return;
        }

        final boolean isEdit = editingComplaintId != null;
        final String targetId = editingComplaintId;
        final List<File> filesCopy = new ArrayList<File>(selectedFiles);

        if (!Dialogs.confirm(this, isEdit ? "Save Complaint Changes" : "Submit Complaint",
                isEdit ? "Save your changes to complaint " + targetId + "?"
                       : "Submit this complaint under category '" + selected.getName() + "'?")) {
            return;
        }

        submitBtn.setEnabled(false);
        submitBtn.setText(isEdit ? "Saving..." : "Submitting...");

        SwingWorker<String, Void> worker = new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                if (isEdit) {
                    complaintService.updateComplaintByCitizen(targetId, selected.getId(), location, description, filesCopy);
                    return targetId;
                } else {
                    Complaint created = complaintService.submitComplaint(selected.getId(), location, description, filesCopy);
                    return created.getId();
                }
            }

            @Override
            protected void done() {
                try {
                    String id = get();
                    editingComplaintId = null;
                    resetForm();
                    submitBtn.setEnabled(true);
                    submitBtn.setText("Submit Complaint");
                    Dialogs.showSuccess(SubmitComplaintPanel.this,
                            isEdit ? "Complaint Updated" : "Complaint Submitted",
                            isEdit ? "Your updates to complaint (" + id + ") have been saved."
                                   : "Your complaint (" + id + ") has been submitted with status PENDING.");
                    onSubmitted.run();
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    errorLabel.setText(cause.getMessage());
                    submitBtn.setEnabled(true);
                    submitBtn.setText(isEdit ? "Save Changes" : "Submit Complaint");
                }
            }
        };
        worker.execute();
    }
}
