package com.twomuchdrama.ui;

import com.twomuchdrama.model.WatchlistEntry;
import com.twomuchdrama.ui.components.ContentCard;
import com.twomuchdrama.ui.components.WrapLayout;
import com.twomuchdrama.util.UITheme;

import javax.swing.JPanel;
import javax.swing.Scrollable;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.LayoutManager;
import java.awt.Rectangle;
import java.util.List;

public abstract class BasePage extends JPanel implements Refreshable {
    protected final DashboardFrame app;

    protected BasePage(DashboardFrame app, LayoutManager layout) {
        super(layout);
        this.app = app;
        setBackground(UITheme.BACKGROUND);
    }

    protected JPanel cardGrid(List<WatchlistEntry> entries, int limit) {
        JPanel grid = new JPanel(new WrapLayout(FlowLayout.LEFT, 16, 16));
        grid.setOpaque(false);
        int count = 0;
        for (WatchlistEntry e : entries) {
            if (limit > 0 && count++ >= limit) break;
            grid.add(new ContentCard(e, () -> app.openDetails(e)));
        }
        return grid;
    }

    public static class ScrollablePanel extends JPanel implements Scrollable {
        public ScrollablePanel(LayoutManager layout) {
            super(layout);
            setBackground(UITheme.BACKGROUND);
        }

        @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        @Override public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 18; }
        @Override public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return r.height - 40; }
        @Override public boolean getScrollableTracksViewportWidth() { return true; }
        @Override public boolean getScrollableTracksViewportHeight() { return false; }
    }

    protected static <T extends Component> T left(T c) {
        if (c instanceof javax.swing.JComponent jc) jc.setAlignmentX(Component.LEFT_ALIGNMENT);
        return c;
    }
}
