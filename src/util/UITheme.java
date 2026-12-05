package util;

import java.awt.Color;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import model.ComplaintStatus;

public final class UITheme {
    public static final Color BG_PRIMARY = Color.decode("#F5F7FB");
    public static final Color BG_SIDEBAR = Color.decode("#14243A");
    public static final Color BG_SIDEBAR_HOVER = Color.decode("#1D3352");
    public static final Color BG_SIDEBAR_ACTIVE = Color.decode("#1B3657");
    public static final Color ACCENT = Color.decode("#16A6A1");
    public static final Color ACCENT_HOVER = Color.decode("#118B87");

    public static final Color TEXT_PRIMARY = Color.decode("#1E293B");
    public static final Color TEXT_SECONDARY = Color.decode("#64748B");
    public static final Color TEXT_ON_DARK = Color.decode("#F8FAFC");
    public static final Color TEXT_MUTED_DARK = Color.decode("#94A3B8");

    public static final Color CARD_BG = Color.decode("#FFFFFF");
    public static final Color BORDER = Color.decode("#E5EAF1");
    public static final Color ROW_ALT = Color.decode("#F8FAFC");
    public static final Color ROW_SELECT = Color.decode("#E6F6F5");

    public static final Color SUCCESS = Color.decode("#16A36A");
    public static final Color SUCCESS_BG = Color.decode("#DCFCE7");
    public static final Color WARNING = Color.decode("#E9A23B");
    public static final Color WARNING_BG = Color.decode("#FEF3C7");
    public static final Color ERROR = Color.decode("#DC5454");
    public static final Color ERROR_BG = Color.decode("#FEE2E2");
    public static final Color INFO = Color.decode("#2563EB");
    public static final Color INFO_BG = Color.decode("#DBEAFE");
    public static final Color IN_PROGRESS_COLOR = Color.decode("#0D9488");
    public static final Color IN_PROGRESS_BG = Color.decode("#CCFBF1");

    private static final String FONT_FAMILY = resolveFontFamily();

    public static final Font FONT_BRAND = new Font(FONT_FAMILY, Font.BOLD, 22);
    public static final Font FONT_PAGE_TITLE = new Font(FONT_FAMILY, Font.BOLD, 22);
    public static final Font FONT_SECTION_TITLE = new Font(FONT_FAMILY, Font.BOLD, 16);
    public static final Font FONT_STAT_VALUE = new Font(FONT_FAMILY, Font.BOLD, 28);
    public static final Font FONT_BODY = new Font(FONT_FAMILY, Font.PLAIN, 13);
    public static final Font FONT_BODY_BOLD = new Font(FONT_FAMILY, Font.BOLD, 13);
    public static final Font FONT_LABEL = new Font(FONT_FAMILY, Font.BOLD, 12);
    public static final Font FONT_SMALL = new Font(FONT_FAMILY, Font.PLAIN, 12);
    public static final Font FONT_TABLE_HEADER = new Font(FONT_FAMILY, Font.BOLD, 12);
    public static final Font FONT_BUTTON = new Font(FONT_FAMILY, Font.BOLD, 13);
    public static final Font FONT_BADGE = new Font(FONT_FAMILY, Font.BOLD, 11);

    public static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("MMM dd, yyyy");
    public static final DateTimeFormatter DATETIME_FORMAT = DateTimeFormatter.ofPattern("MMM dd, yyyy  HH:mm");

    private UITheme() {
    }

    private static String resolveFontFamily() {
        try {
            String[] available = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
            Set<String> set = new HashSet<String>(Arrays.asList(available));
            String[] candidates = new String[]{"Segoe UI", "Inter", "SF Pro Display", "Roboto", "DejaVu Sans"};
            for (String candidate : candidates) {
                if (set.contains(candidate)) {
                    return candidate;
                }
            }
        } catch (Exception ignored) {
        }
        return Font.SANS_SERIF;
    }

    public static String formatDate(LocalDateTime dt) {
        return dt == null ? "-" : dt.format(DATE_FORMAT);
    }

    public static String formatDateTime(LocalDateTime dt) {
        return dt == null ? "-" : dt.format(DATETIME_FORMAT);
    }

    public static Color statusForeground(ComplaintStatus status) {
        if (status == null) {
            return TEXT_SECONDARY;
        }
        switch (status) {
            case PENDING:
                return Color.decode("#B45309");
            case ASSIGNED:
                return INFO;
            case IN_PROGRESS:
                return IN_PROGRESS_COLOR;
            case RESOLVED:
                return SUCCESS;
            default:
                return TEXT_SECONDARY;
        }
    }

    public static Color statusBackground(ComplaintStatus status) {
        if (status == null) {
            return BG_PRIMARY;
        }
        switch (status) {
            case PENDING:
                return WARNING_BG;
            case ASSIGNED:
                return INFO_BG;
            case IN_PROGRESS:
                return IN_PROGRESS_BG;
            case RESOLVED:
                return SUCCESS_BG;
            default:
                return BG_PRIMARY;
        }
    }
}
