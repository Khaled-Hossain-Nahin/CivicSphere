package util;

import java.awt.Color;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import model.ComplaintStatus;

public final class UITheme {
    public enum Mode {
        LIGHT,
        DARK
    }

    public static final class Palette {
        public final Color bgPrimary;
        public final Color bgSidebar;
        public final Color bgSidebarHover;
        public final Color bgSidebarActive;
        public final Color primary;
        public final Color primaryHover;
        public final Color neonHighlight;
        public final Color accent;
        public final Color accentHover;

        public final Color textPrimary;
        public final Color textSecondary;
        public final Color textOnDark;
        public final Color textMutedDark;

        public final Color cardBg;
        public final Color border;
        public final Color rowAlt;
        public final Color rowSelect;

        public final Color success;
        public final Color successBg;
        public final Color warning;
        public final Color warningBg;
        public final Color error;
        public final Color errorBg;
        public final Color info;
        public final Color infoBg;
        public final Color inProgressColor;
        public final Color inProgressBg;

        private Palette(
                Color bgPrimary, Color bgSidebar, Color bgSidebarHover, Color bgSidebarActive,
                Color primary, Color primaryHover, Color neonHighlight, Color accent, Color accentHover,
                Color textPrimary, Color textSecondary, Color textOnDark, Color textMutedDark,
                Color cardBg, Color border, Color rowAlt, Color rowSelect,
                Color success, Color successBg, Color warning, Color warningBg,
                Color error, Color errorBg, Color info, Color infoBg,
                Color inProgressColor, Color inProgressBg) {
            this.bgPrimary = bgPrimary;
            this.bgSidebar = bgSidebar;
            this.bgSidebarHover = bgSidebarHover;
            this.bgSidebarActive = bgSidebarActive;
            this.primary = primary;
            this.primaryHover = primaryHover;
            this.neonHighlight = neonHighlight;
            this.accent = accent;
            this.accentHover = accentHover;
            this.textPrimary = textPrimary;
            this.textSecondary = textSecondary;
            this.textOnDark = textOnDark;
            this.textMutedDark = textMutedDark;
            this.cardBg = cardBg;
            this.border = border;
            this.rowAlt = rowAlt;
            this.rowSelect = rowSelect;
            this.success = success;
            this.successBg = successBg;
            this.warning = warning;
            this.warningBg = warningBg;
            this.error = error;
            this.errorBg = errorBg;
            this.info = info;
            this.infoBg = infoBg;
            this.inProgressColor = inProgressColor;
            this.inProgressBg = inProgressBg;
        }
    }

    private static final Palette LIGHT_PALETTE = new Palette(
            Color.decode("#F8FAFF"), 
            Color.decode("#FFFFFF"), 
            Color.decode("#EFF4FF"), 
            Color.decode("#E0EAFF"), 
            Color.decode("#315BFF"), 
            Color.decode("#2347D6"),
            Color.decode("#315BFF"), 
            Color.decode("#315BFF"), 
            Color.decode("#2347D6"), 
            Color.decode("#0F172A"), 
            Color.decode("#475569"),
            Color.decode("#0F172A"), 
            Color.decode("#64748B"), 
            Color.decode("#FFFFFF"),
            Color.decode("#DCE4F2"), 
            Color.decode("#F3F6FC"),
            Color.decode("#E3ECFF"), 
            Color.decode("#16A36A"),
            Color.decode("#DCFCE7"), 
            Color.decode("#D97706"),
            Color.decode("#FEF3C7"), 
            Color.decode("#DC2626"), 
            Color.decode("#FEE2E2"), 
            Color.decode("#315BFF"), 
            Color.decode("#DBEAFE"), 
            Color.decode("#0284C7"), 
            Color.decode("#E0F2FE")  
    );

    private static final Palette DARK_PALETTE = new Palette(
            Color.decode("#050B16"), 
            Color.decode("#081120"), 
            Color.decode("#101F38"), 
            Color.decode("#152847"), 
            Color.decode("#315BFF"), 
            Color.decode("#4A6FFF"), 
            Color.decode("#00D9FF"), 
            Color.decode("#00D9FF"),
            Color.decode("#33E3FF"), 
            Color.decode("#F5F7FA"), 
            Color.decode("#94A3B8"), 
            Color.decode("#F5F7FA"), 
            Color.decode("#7D92B0"), 
            Color.decode("#101B2B"), 
            Color.decode("#263A55"), 
            Color.decode("#0C1624"), 
            Color.decode("#162942"), 
            Color.decode("#10B981"), 
            Color.decode("#064E3B"), 
            Color.decode("#F59E0B"), 
            Color.decode("#451A03"), 
            Color.decode("#EF4444"), 
            Color.decode("#450A0A"),
            Color.decode("#315BFF"), 
            Color.decode("#172554"), 
            Color.decode("#00D9FF"),
            Color.decode("#083344")  
    );

    private static Mode currentMode = Mode.DARK;
    private static final List<Runnable> themeListeners = new ArrayList<Runnable>();

    private static final String FONT_FAMILY = resolveFontFamily();

    public static final Font FONT_BRAND = new Font(FONT_FAMILY, Font.BOLD, 22);
    public static final Font FONT_PAGE_TITLE = new Font(FONT_FAMILY, Font.BOLD, 22);
    public static final Font FONT_SECTION_TITLE = new Font(FONT_FAMILY, Font.BOLD, 16);
public static final Font FONT_STAT_TITLE = new Font(FONT_FAMILY, Font.BOLD, 15);
public static final Font FONT_STAT_VALUE = new Font(FONT_FAMILY, Font.BOLD, 34);
public static final Font FONT_STAT_SUB   = new Font(FONT_FAMILY, Font.PLAIN, 13);    public static final Font FONT_BODY = new Font(FONT_FAMILY, Font.PLAIN, 13);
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

    public static Mode getMode() {
        return currentMode;
    }

    public static boolean isDark() {
        return currentMode == Mode.DARK;
    }

    public static Palette getPalette() {
        return currentMode == Mode.DARK ? DARK_PALETTE : LIGHT_PALETTE;
    }

    public static void setMode(Mode mode) {
        if (mode == null || mode == currentMode) {
            return;
        }
        currentMode = mode;
        notifyListeners();
    }

    public static void toggleMode() {
        setMode(currentMode == Mode.DARK ? Mode.LIGHT : Mode.DARK);
    }

    public static void addThemeListener(Runnable listener) {
        if (listener != null && !themeListeners.contains(listener)) {
            themeListeners.add(listener);
        }
    }

    public static void removeThemeListener(Runnable listener) {
        themeListeners.remove(listener);
    }

    private static void notifyListeners() {
        for (Runnable listener : new ArrayList<Runnable>(themeListeners)) {
            listener.run();
        }
    }

    public static Color bgPrimary() { return getPalette().bgPrimary; }
    public static Color bgSidebar() { return getPalette().bgSidebar; }
    public static Color bgSidebarHover() { return getPalette().bgSidebarHover; }
    public static Color bgSidebarActive() { return getPalette().bgSidebarActive; }
    public static Color primary() { return getPalette().primary; }
    public static Color primaryHover() { return getPalette().primaryHover; }
    public static Color neonHighlight() { return getPalette().neonHighlight; }
    public static Color accent() { return getPalette().accent; }
    public static Color accentHover() { return getPalette().accentHover; }

    public static Color textPrimary() { return getPalette().textPrimary; }
    public static Color textSecondary() { return getPalette().textSecondary; }
    public static Color textOnDark() { return getPalette().textOnDark; }
    public static Color textMutedDark() { return getPalette().textMutedDark; }

    public static Color cardBg() { return getPalette().cardBg; }
    public static Color border() { return getPalette().border; }
    public static Color rowAlt() { return getPalette().rowAlt; }
    public static Color rowSelect() { return getPalette().rowSelect; }

    public static Color success() { return getPalette().success; }
    public static Color successBg() { return getPalette().successBg; }
    public static Color warning() { return getPalette().warning; }
    public static Color warningBg() { return getPalette().warningBg; }
    public static Color error() { return getPalette().error; }
    public static Color errorBg() { return getPalette().errorBg; }
    public static Color info() { return getPalette().info; }
    public static Color infoBg() { return getPalette().infoBg; }
    public static Color inProgressColor() { return getPalette().inProgressColor; }
    public static Color inProgressBg() { return getPalette().inProgressBg; }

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
            return textSecondary();
        }
        switch (status) {
            case PENDING:
                return warning();
            case ASSIGNED:
                return info();
            case IN_PROGRESS:
                return inProgressColor();
            case RESOLVED:
                return success();
            default:
                return textSecondary();
        }
    }

    public static Color statusBackground(ComplaintStatus status) {
        if (status == null) {
            return bgPrimary();
        }
        switch (status) {
            case PENDING:
                return warningBg();
            case ASSIGNED:
                return infoBg();
            case IN_PROGRESS:
                return inProgressBg();
            case RESOLVED:
                return successBg();
            default:
                return bgPrimary();
        }
    }
}
