package gui.common;

import gui.components.Dialogs;
import gui.components.ModernButton;
import gui.components.RoundedPanel;
import gui.components.SmoothScrollPane;
import gui.components.StatusBadge;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.RenderingHints;
import java.io.File;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import model.Complaint;
import model.ComplaintHistoryEntry;
import model.ComplaintStatus;
import model.Role;
import model.User;
import service.CategoryService;
import service.ComplaintService;
import service.UserService;
import util.MediaStorageUtil;
import util.Session;
import util.UITheme;

public class ComplaintDetailsPanel extends JPanel {
    private final ComplaintService complaintService;
    private final UserService userService;
    private final CategoryService categoryService;
    private final Runnable onBack;
    private final Runnable onDataChanged;
    private final Consumer<Complaint> onEditComplaint;
    private final Runnable themeListener = this::refreshTheme;

    private Complaint currentComplaint;
    private String draftNote = "";
    private final SmoothScrollPane.ScrollablePanel bodyContainer = new SmoothScrollPane.ScrollablePanel();
    private final SmoothScrollPane scrollPane;
    private JTextArea activeNoteArea;

    public ComplaintDetailsPanel(ComplaintService complaintService, UserService userService,
                                 CategoryService categoryService, Runnable onBack,
                                 Runnable onDataChanged, Consumer<Complaint> onEditComplaint) {
        this.complaintService = complaintService;
        this.userService = userService;
        this.categoryService = categoryService;
        this.onBack = onBack;
        this.onDataChanged = onDataChanged;
        this.onEditComplaint = onEditComplaint;

        setLayout(new BorderLayout(0, 16));
        setBackground(UITheme.bgPrimary());
        setBorder(BorderFactory.createEmptyBorder(20, 24, 24, 24));

        bodyContainer.setLayout(new BoxLayout(bodyContainer, BoxLayout.Y_AXIS));
        bodyContainer.setBackground(UITheme.bgPrimary());

        scrollPane = new SmoothScrollPane(bodyContainer);
        scrollPane.getViewport().setBackground(UITheme.bgPrimary());
        add(scrollPane, BorderLayout.CENTER);

        UITheme.addThemeListener(themeListener);
    }

    public void refreshTheme() {
        setBackground(UITheme.bgPrimary());
        bodyContainer.setBackground(UITheme.bgPrimary());
        scrollPane.getViewport().setBackground(UITheme.bgPrimary());
        if (currentComplaint != null) {
            if (activeNoteArea != null) {
                draftNote = activeNoteArea.getText();
            }
            int vPos = scrollPane.getVerticalScrollBar().getValue();
            renderComplaint();
            SwingUtilities.invokeLater(() -> scrollPane.getVerticalScrollBar().setValue(vPos));
        } else {
            revalidate();
            repaint();
        }
    }

    public void loadComplaint(String complaintId) {
        try {
            this.currentComplaint = complaintService.getComplaintById(complaintId);
            this.draftNote = "";
            renderComplaint();
            scrollPane.scrollToTop();
        } catch (Exception ex) {
            Dialogs.showError(this, "Access Error", ex.getMessage());
            onBack.run();
        }
    }

    private void renderComplaint() {
        setBackground(UITheme.bgPrimary());
        bodyContainer.setBackground(UITheme.bgPrimary());
        scrollPane.getViewport().setBackground(UITheme.bgPrimary());
        bodyContainer.removeAll();
        activeNoteArea = null;

        if (currentComplaint == null) {
            bodyContainer.revalidate();
            bodyContainer.repaint();
            return;
        }

        User currentUser = Session.getCurrentUser();

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);
        topRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));

        JPanel leftTop = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        leftTop.setOpaque(false);
        ModernButton backBtn = new ModernButton("Back", ModernButton.Variant.SECONDARY);
        backBtn.addActionListener(e -> onBack.run());
        JLabel idLbl = new JLabel("Complaint " + currentComplaint.getId());
        idLbl.setFont(UITheme.FONT_PAGE_TITLE);
        idLbl.setForeground(UITheme.textPrimary());
        leftTop.add(backBtn);
        leftTop.add(idLbl);
        leftTop.add(new StatusBadge(currentComplaint.getStatus()));
        topRow.add(leftTop, BorderLayout.WEST);

        if (currentUser != null && currentUser.getRole() == Role.CITIZEN
                && currentComplaint.getCitizenId().equals(currentUser.getId())
                && onEditComplaint != null) {
            JPanel rightTop = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
            rightTop.setOpaque(false);
            ModernButton editBtn = new ModernButton("Edit Complaint", ModernButton.Variant.PRIMARY);
            editBtn.setEnabled(currentComplaint.getStatus() != ComplaintStatus.RESOLVED);
            editBtn.setToolTipText(currentComplaint.getStatus() == ComplaintStatus.RESOLVED
                    ? "Resolved complaints cannot be edited."
                    : "Edit category, location, description, or attachments");
            editBtn.addActionListener(e -> onEditComplaint.accept(currentComplaint));
            rightTop.add(editBtn);
            topRow.add(rightTop, BorderLayout.EAST);
        }

        bodyContainer.add(topRow);
        bodyContainer.add(Box.createVerticalStrut(16));

        RoundedPanel metaCard = new RoundedPanel(new GridLayout(2, 3, 18, 14), 12);
        metaCard.setBackground(UITheme.cardBg());
        metaCard.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));
        metaCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 134));

        metaCard.add(makeMetaCell("Category", categoryService.getCategoryNameById(currentComplaint.getCategoryId())));
        metaCard.add(makeMetaCell("Location", currentComplaint.getLocation()));
        metaCard.add(makeMetaCell("Submitted By", userService.getUserNameById(currentComplaint.getCitizenId())));
        metaCard.add(makeMetaCell("Submitted On", UITheme.formatDateTime(currentComplaint.getCreatedAt())));
        metaCard.add(makeMetaCell("Assigned Officer",
                currentComplaint.getAssignedOfficerId() == null ? "Not Yet Assigned"
                        : userService.getUserNameById(currentComplaint.getAssignedOfficerId())));
        metaCard.add(makeMetaCell("Resolved On",
                currentComplaint.getResolvedAt() == null ? "Pending Resolution"
                        : UITheme.formatDateTime(currentComplaint.getResolvedAt())));

        bodyContainer.add(metaCard);
        bodyContainer.add(Box.createVerticalStrut(16));

        RoundedPanel descCard = new RoundedPanel(new BorderLayout(0, 8), 12);
        descCard.setBackground(UITheme.cardBg());
        descCard.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));
        descCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 190));

        JLabel descTitle = new JLabel("Problem Description");
        descTitle.setFont(UITheme.FONT_SECTION_TITLE);
        descTitle.setForeground(UITheme.textPrimary());
        descCard.add(descTitle, BorderLayout.NORTH);

        JTextArea descArea = new JTextArea(currentComplaint.getDescription());
        descArea.setFont(UITheme.FONT_BODY);
        descArea.setForeground(UITheme.textPrimary());
        descArea.setCaretColor(UITheme.textPrimary());
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setEditable(false);
        descArea.setOpaque(false);
        descCard.add(descArea, BorderLayout.CENTER);

        bodyContainer.add(descCard);
        bodyContainer.add(Box.createVerticalStrut(16));

        List<String> attachments = currentComplaint.getAttachmentPaths();
        if (!attachments.isEmpty()) {
            bodyContainer.add(buildAttachmentsCard(attachments));
            bodyContainer.add(Box.createVerticalStrut(16));
        }

        if (currentComplaint.getStatus() == ComplaintStatus.RESOLVED && currentComplaint.getResolutionNotes() != null) {
            RoundedPanel resCard = new RoundedPanel(new BorderLayout(0, 8), 12);
            resCard.setBackground(UITheme.successBg());
            resCard.setBorderColor(UITheme.success());
            resCard.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
            resCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 160));

            JLabel resTitle = new JLabel("Official Resolution Notes");
            resTitle.setFont(UITheme.FONT_SECTION_TITLE);
            resTitle.setForeground(UITheme.success());
            resCard.add(resTitle, BorderLayout.NORTH);

            JTextArea resText = new JTextArea(currentComplaint.getResolutionNotes());
            resText.setFont(UITheme.FONT_BODY);
            resText.setForeground(UITheme.textPrimary());
            resText.setCaretColor(UITheme.textPrimary());
            resText.setLineWrap(true);
            resText.setWrapStyleWord(true);
            resText.setEditable(false);
            resText.setOpaque(false);
            resCard.add(resText, BorderLayout.CENTER);

            bodyContainer.add(resCard);
            bodyContainer.add(Box.createVerticalStrut(16));
        }

        if (currentUser != null && currentUser.getRole() == Role.OFFICER) {
            bodyContainer.add(buildOfficerActionCard());
            bodyContainer.add(Box.createVerticalStrut(16));
        } else if (currentUser != null && currentUser.getRole() == Role.ADMIN) {
            bodyContainer.add(buildAdminActionCard());
            bodyContainer.add(Box.createVerticalStrut(16));
        }

        bodyContainer.add(buildTimelineCard());
        bodyContainer.add(Box.createVerticalStrut(20));

        SmoothScrollPane.installWheelForwarding(scrollPane);
        bodyContainer.revalidate();
        bodyContainer.repaint();
    }

    private RoundedPanel buildAttachmentsCard(List<String> attachments) {
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 12), 12);
        card.setBackground(UITheme.cardBg());
        card.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 240));

        JLabel title = new JLabel("Attached Evidence (" + attachments.size() + ")");
        title.setFont(UITheme.FONT_SECTION_TITLE);
        title.setForeground(UITheme.textPrimary());
        card.add(title, BorderLayout.NORTH);

        JPanel grid = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 6));
        grid.setOpaque(false);

        for (final String path : attachments) {
            final File file = new File(path);
            RoundedPanel itemCard = new RoundedPanel(new BorderLayout(0, 6), 10);
            itemCard.setBackground(UITheme.bgPrimary());
            itemCard.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
            itemCard.setPreferredSize(new Dimension(210, 155));

            boolean isImg = MediaStorageUtil.isImageFile(path);
            JLabel preview = new JLabel("", SwingConstants.CENTER);
            preview.setPreferredSize(new Dimension(180, 82));
            if (isImg && file.exists()) {
                ImageIcon raw = new ImageIcon(file.getAbsolutePath());
                if (raw.getIconWidth() > 0 && raw.getIconHeight() > 0) {
                    Image scaled = raw.getImage().getScaledInstance(170, 78, Image.SCALE_SMOOTH);
                    preview.setIcon(new ImageIcon(scaled));
                } else {
                    preview.setText("[IMAGE]");
                }
            } else {
                preview.setText(isImg ? "[IMAGE]" : "[VIDEO FILE]");
                preview.setFont(UITheme.FONT_BODY_BOLD);
                preview.setForeground(UITheme.neonHighlight());
            }
            itemCard.add(preview, BorderLayout.NORTH);

            JLabel nameLbl = new JLabel(file.getName(), SwingConstants.CENTER);
            nameLbl.setFont(UITheme.FONT_SMALL);
            nameLbl.setForeground(UITheme.textPrimary());
            itemCard.add(nameLbl, BorderLayout.CENTER);

            ModernButton openBtn = new ModernButton(isImg ? "Preview" : "Open Video", ModernButton.Variant.SECONDARY);
            openBtn.setFont(UITheme.FONT_BADGE);
            openBtn.setPreferredSize(new Dimension(110, 28));
            openBtn.addActionListener(e -> openMediaFile(file, isImg));
            JPanel btnWrap = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
            btnWrap.setOpaque(false);
            btnWrap.add(openBtn);
            itemCard.add(btnWrap, BorderLayout.SOUTH);

            grid.add(itemCard);
        }

        card.add(grid, BorderLayout.CENTER);
        return card;
    }

    private void openMediaFile(File file, boolean isImage) {
        if (!file.exists()) {
            Dialogs.showError(this, "File Not Found", "The attached file could not be found at: " + file.getPath());
            return;
        }
        if (isImage) {
            Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
            JDialog previewDlg = new JDialog(owner, "Image Preview - " + file.getName(), true);
            previewDlg.setSize(760, 560);
            previewDlg.setLocationRelativeTo(owner);

            ImageIcon raw = new ImageIcon(file.getAbsolutePath());
            int w = raw.getIconWidth();
            int h = raw.getIconHeight();
            if (w > 700 || h > 480) {
                double scale = Math.min(700.0 / w, 480.0 / h);
                Image scaled = raw.getImage().getScaledInstance((int) (w * scale), (int) (h * scale), Image.SCALE_SMOOTH);
                raw = new ImageIcon(scaled);
            }
            JLabel imgLabel = new JLabel(raw, SwingConstants.CENTER);
            JScrollPane imgScroll = new JScrollPane(imgLabel);
            imgScroll.getViewport().setBackground(UITheme.bgPrimary());
            previewDlg.setContentPane(imgScroll);
            previewDlg.setVisible(true);
            return;
        }

        try {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(file);
            } else {
                Dialogs.showWarning(this, "Unsupported", "Desktop media player launch is not supported on this OS. File path: " + file.getAbsolutePath());
            }
        } catch (Exception ex) {
            Dialogs.showError(this, "Unable to Open Video", "Could not launch system video player: " + ex.getMessage());
        }
    }

    private JPanel makeMetaCell(String label, String value) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel l = new JLabel(label);
        l.setFont(UITheme.FONT_SMALL);
        l.setForeground(UITheme.textSecondary());
        JLabel v = new JLabel(value);
        v.setFont(UITheme.FONT_BODY_BOLD);
        v.setForeground(UITheme.textPrimary());
        p.add(l);
        p.add(Box.createVerticalStrut(3));
        p.add(v);
        return p;
    }

    private RoundedPanel buildAdminActionCard() {
        RoundedPanel card = new RoundedPanel(new BorderLayout(12, 0), 12);
        card.setBackground(UITheme.cardBg());
        card.setBorder(BorderFactory.createEmptyBorder(16, 22, 16, 22));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 84));

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        JLabel t = new JLabel("Administrator Actions");
        t.setFont(UITheme.FONT_SECTION_TITLE);
        t.setForeground(UITheme.textPrimary());
        JLabel s = new JLabel(currentComplaint.getStatus() == ComplaintStatus.RESOLVED
                ? "This complaint is resolved and can no longer be reassigned."
                : "Assign or reassign an active field officer to handle this complaint.");
        s.setFont(UITheme.FONT_SMALL);
        s.setForeground(UITheme.textSecondary());
        left.add(t);
        left.add(Box.createVerticalStrut(2));
        left.add(s);
        card.add(left, BorderLayout.CENTER);

        ModernButton assignBtn = new ModernButton(
                currentComplaint.getAssignedOfficerId() == null ? "Assign Officer" : "Reassign Officer",
                ModernButton.Variant.PRIMARY);
        assignBtn.setEnabled(currentComplaint.getStatus() != ComplaintStatus.RESOLVED);
        assignBtn.addActionListener(e -> {
            Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
            AssignOfficerDialog dialog = new AssignOfficerDialog(
                    owner, currentComplaint, complaintService, userService, categoryService);
            dialog.setVisible(true);
            if (dialog.isAssigned()) {
                onDataChanged.run();
                loadComplaint(currentComplaint.getId());
            }
        });
        card.add(assignBtn, BorderLayout.EAST);
        return card;
    }

    private RoundedPanel buildOfficerActionCard() {
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 12), 12);
        card.setBackground(UITheme.cardBg());
        card.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 290));

        JLabel title = new JLabel("Officer Processing & Status Update");
        title.setFont(UITheme.FONT_SECTION_TITLE);
        title.setForeground(UITheme.textPrimary());
        card.add(title, BorderLayout.NORTH);

        if (currentComplaint.getStatus() == ComplaintStatus.RESOLVED) {
            JLabel done = new JLabel("This complaint has been marked as Resolved. No further status updates are permitted.");
            done.setFont(UITheme.FONT_BODY);
            done.setForeground(UITheme.success());
            card.add(done, BorderLayout.CENTER);
            return card;
        }

        JPanel form = new JPanel(new BorderLayout(0, 8));
        form.setOpaque(false);

        JLabel noteLbl = new JLabel(currentComplaint.getStatus() == ComplaintStatus.ASSIGNED
                ? "Initial Work Progress Note (required to start work)"
                : "Progress Update or Final Resolution Notes (required)");
        noteLbl.setFont(UITheme.FONT_LABEL);
        noteLbl.setForeground(UITheme.textPrimary());
        form.add(noteLbl, BorderLayout.NORTH);

        JTextArea noteArea = new JTextArea(draftNote, 4, 40);
        activeNoteArea = noteArea;
        noteArea.setFont(UITheme.FONT_BODY);
        noteArea.setBackground(UITheme.bgPrimary());
        noteArea.setForeground(UITheme.textPrimary());
        noteArea.setCaretColor(UITheme.textPrimary());
        noteArea.setLineWrap(true);
        noteArea.setWrapStyleWord(true);
        noteArea.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        JScrollPane sp = new JScrollPane(noteArea);
        sp.setBorder(BorderFactory.createLineBorder(UITheme.border(), 1, true));
        form.add(sp, BorderLayout.CENTER);

        card.add(form, BorderLayout.CENTER);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btns.setOpaque(false);

        if (currentComplaint.getStatus() == ComplaintStatus.ASSIGNED) {
            ModernButton startBtn = new ModernButton("Start Work (Set In Progress)", ModernButton.Variant.PRIMARY);
            startBtn.addActionListener(e -> {
                startBtn.setEnabled(false);
                try {
                    complaintService.startComplaintProgress(currentComplaint.getId(), noteArea.getText());
                    Dialogs.showSuccess(this, "Status Updated", "Complaint status changed to In Progress.");
                    onDataChanged.run();
                    loadComplaint(currentComplaint.getId());
                } catch (Exception ex) {
                    Dialogs.showError(this, "Update Failed", ex.getMessage());
                    startBtn.setEnabled(true);
                }
            });
            btns.add(startBtn);
        } else if (currentComplaint.getStatus() == ComplaintStatus.IN_PROGRESS) {
            ModernButton progressBtn = new ModernButton("Add Progress Note", ModernButton.Variant.SECONDARY);
            progressBtn.addActionListener(e -> {
                progressBtn.setEnabled(false);
                try {
                    complaintService.addProgressNote(currentComplaint.getId(), noteArea.getText());
                    Dialogs.showSuccess(this, "Progress Logged", "Progress note added to complaint history.");
                    onDataChanged.run();
                    loadComplaint(currentComplaint.getId());
                } catch (Exception ex) {
                    Dialogs.showError(this, "Update Failed", ex.getMessage());
                    progressBtn.setEnabled(true);
                }
            });

            ModernButton resolveBtn = new ModernButton("Mark as Resolved", ModernButton.Variant.SUCCESS);
            resolveBtn.addActionListener(e -> {
                if (noteArea.getText().trim().isEmpty()) {
                    Dialogs.showWarning(this, "Resolution Notes Required",
                            "Please enter resolution notes describing how the problem was fixed before resolving.");
                    return;
                }
                if (!Dialogs.confirm(this, "Confirm Resolution",
                        "Mark complaint " + currentComplaint.getId() + " as RESOLVED? Resolved complaints cannot be modified.")) {
                    return;
                }
                resolveBtn.setEnabled(false);
                try {
                    complaintService.resolveComplaint(currentComplaint.getId(), noteArea.getText());
                    Dialogs.showSuccess(this, "Complaint Resolved", "Complaint has been marked as Resolved.");
                    onDataChanged.run();
                    loadComplaint(currentComplaint.getId());
                } catch (Exception ex) {
                    Dialogs.showError(this, "Resolution Failed", ex.getMessage());
                    resolveBtn.setEnabled(true);
                }
            });
            btns.add(progressBtn);
            btns.add(resolveBtn);
        }

        card.add(btns, BorderLayout.SOUTH);
        return card;
    }

    private RoundedPanel buildTimelineCard() {
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 14), 12);
        card.setBackground(UITheme.cardBg());
        card.setBorder(BorderFactory.createEmptyBorder(18, 22, 22, 22));

        JLabel title = new JLabel("Status Timeline & Activity History");
        title.setFont(UITheme.FONT_SECTION_TITLE);
        title.setForeground(UITheme.textPrimary());
        card.add(title, BorderLayout.NORTH);

        JPanel timelineList = new JPanel();
        timelineList.setOpaque(false);
        timelineList.setLayout(new BoxLayout(timelineList, BoxLayout.Y_AXIS));

        List<ComplaintHistoryEntry> history = currentComplaint.getHistory();

        for (int i = 0; i < history.size(); i++) {
            ComplaintHistoryEntry entry = history.get(i);
            boolean isLastEvent = (i == history.size() - 1) && currentComplaint.getStatus() == ComplaintStatus.RESOLVED;
            timelineList.add(new TimelineRow(
                    entry.getStatus().getDisplayName(),
                    UITheme.formatDateTime(entry.getTimestamp()) + "  -  " + entry.getActorName()
                            + " (" + entry.getActorRole().getDisplayName() + ")",
                    entry.getNote(),
                    true,
                    !isLastEvent,
                    UITheme.statusForeground(entry.getStatus())
            ));
        }

        ComplaintStatus st = currentComplaint.getStatus();
        if (st == ComplaintStatus.PENDING) {
            timelineList.add(new TimelineRow("Complaint Assigned", "Awaiting administrator assignment", "", false, true, UITheme.border()));
            timelineList.add(new TimelineRow("Work In Progress", "Not started yet", "", false, true, UITheme.border()));
            timelineList.add(new TimelineRow("Complaint Resolved", "Pending completion", "", false, false, UITheme.border()));
        } else if (st == ComplaintStatus.ASSIGNED) {
            timelineList.add(new TimelineRow("Work In Progress", "Awaiting officer to begin field work", "", false, true, UITheme.border()));
            timelineList.add(new TimelineRow("Complaint Resolved", "Pending completion", "", false, false, UITheme.border()));
        } else if (st == ComplaintStatus.IN_PROGRESS) {
            timelineList.add(new TimelineRow("Complaint Resolved", "Pending officer resolution", "", false, false, UITheme.border()));
        }

        card.add(timelineList, BorderLayout.CENTER);
        return card;
    }

    private static class TimelineRow extends JPanel {
        private final boolean completed;
        private final boolean drawLineDown;
        private final Color nodeColor;

        TimelineRow(String stageTitle, String meta, String note, boolean completed, boolean drawLineDown, Color nodeColor) {
            this.completed = completed;
            this.drawLineDown = drawLineDown;
            this.nodeColor = nodeColor;
            setOpaque(false);
            setLayout(new BorderLayout());
            setBorder(BorderFactory.createEmptyBorder(4, 34, 14, 8));

            JPanel textPanel = new JPanel();
            textPanel.setOpaque(false);
            textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));

            JLabel titleLbl = new JLabel(stageTitle);
            titleLbl.setFont(UITheme.FONT_BODY_BOLD);
            titleLbl.setForeground(completed ? UITheme.textPrimary() : UITheme.textSecondary());

            JLabel metaLbl = new JLabel(meta);
            metaLbl.setFont(UITheme.FONT_SMALL);
            metaLbl.setForeground(UITheme.textSecondary());

            textPanel.add(titleLbl);
            textPanel.add(Box.createVerticalStrut(2));
            textPanel.add(metaLbl);

            if (note != null && !note.isEmpty()) {
                JLabel noteLbl = new JLabel("<html><body style='width: 580px'>" + note + "</body></html>");
                noteLbl.setFont(UITheme.FONT_BODY);
                noteLbl.setForeground(UITheme.textPrimary());
                textPanel.add(Box.createVerticalStrut(4));
                textPanel.add(noteLbl);
            }

            add(textPanel, BorderLayout.CENTER);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int cx = 12;
            int cy = 12;
            if (drawLineDown) {
                g2.setColor(completed ? UITheme.border() : UITheme.rowSelect());
                g2.drawLine(cx, cy + 7, cx, getHeight());
            }

            if (completed) {
                g2.setColor(nodeColor);
                g2.fillOval(cx - 6, cy - 6, 12, 12);
            } else {
                g2.setColor(UITheme.cardBg());
                g2.fillOval(cx - 6, cy - 6, 12, 12);
                g2.setColor(UITheme.border());
                g2.drawOval(cx - 6, cy - 6, 12, 12);
            }
            g2.dispose();
        }
    }
}