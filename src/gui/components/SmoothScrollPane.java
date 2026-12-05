package gui.components;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Rectangle;
import java.awt.event.MouseWheelEvent;
import java.awt.event.MouseWheelListener;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JViewport;
import javax.swing.Scrollable;
import javax.swing.SwingUtilities;

/**
 * Eliminates Swing JScrollPane stuttering/freezing caused by nested JTables/JTextAreas
 * capturing wheel events and slow 1-pixel default unit increments.
 */
public class SmoothScrollPane extends JScrollPane {
    private static final int SCROLL_SPEED_PX = 24;

    public SmoothScrollPane(Component view) {
        super(view);
        setBorder(null);
        getVerticalScrollBar().setUnitIncrement(SCROLL_SPEED_PX);
        getVerticalScrollBar().setBlockIncrement(160);
        getHorizontalScrollBar().setUnitIncrement(SCROLL_SPEED_PX);
        getViewport().setScrollMode(JViewport.BLIT_SCROLL_MODE);

        installWheelForwarding(this);
    }

    public static void installWheelForwarding(final JScrollPane outerScroll) {
        outerScroll.setWheelScrollingEnabled(true);
        MouseWheelListener forwarder = new MouseWheelListener() {
            @Override
            public void mouseWheelMoved(MouseWheelEvent e) {
                JScrollPane inner = findInnerScrollPane((Component) e.getSource(), outerScroll);
                if (inner != null && canScrollVertically(inner, e.getWheelRotation())) {
                    JScrollBar innerBar = inner.getVerticalScrollBar();
                    int delta = e.getUnitsToScroll() * Math.max(16, innerBar.getUnitIncrement());
                    innerBar.setValue(innerBar.getValue() + delta);
                    e.consume();
                    return;
                }
                JScrollBar bar = outerScroll.getVerticalScrollBar();
                if (bar != null && bar.isVisible()) {
                    int delta = e.getUnitsToScroll() * SCROLL_SPEED_PX;
                    bar.setValue(bar.getValue() + delta);
                    e.consume();
                }
            }
        };
        attachRecursive(outerScroll, forwarder);
    }

    private static void attachRecursive(Component comp, MouseWheelListener listener) {
        if (comp instanceof JScrollPane) {
            ((JScrollPane) comp).setWheelScrollingEnabled(false);
        }
        comp.addMouseWheelListener(listener);
        if (comp instanceof Container) {
            for (Component child : ((Container) comp).getComponents()) {
                attachRecursive(child, listener);
            }
        }
    }

    private static JScrollPane findInnerScrollPane(Component source, JScrollPane outer) {
        Component curr = source;
        while (curr != null && curr != outer) {
            if (curr instanceof JScrollPane) {
                return (JScrollPane) curr;
            }
            curr = curr.getParent();
        }
        return null;
    }

    private static boolean canScrollVertically(JScrollPane sp, int wheelRotation) {
        JScrollBar bar = sp.getVerticalScrollBar();
        if (bar == null || !bar.isVisible()) {
            return false;
        }
        if (wheelRotation > 0) {
            return bar.getValue() + bar.getVisibleAmount() < bar.getMaximum();
        } else if (wheelRotation < 0) {
            return bar.getValue() > bar.getMinimum();
        }
        return false;
    }

    /**
     * Scrollable vertical container that always tracks viewport width cleanly
     * without horizontal overflow or layout-induced scroll locks.
     */
    public static class ScrollablePanel extends JPanel implements Scrollable {
        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return SCROLL_SPEED_PX;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return Math.max(120, visibleRect.height - 40);
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }

    public void scrollToTop() {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                getVerticalScrollBar().setValue(0);
            }
        });
    }
}
