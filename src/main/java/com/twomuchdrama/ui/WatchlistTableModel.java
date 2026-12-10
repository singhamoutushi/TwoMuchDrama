package com.twomuchdrama.ui;

import com.twomuchdrama.model.WatchlistEntry;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

public class WatchlistTableModel extends AbstractTableModel {
    public static final String[] COLUMNS = {"Title", "Type", "Genre", "Year", "Progress", "My Rating", "Status", "Added"};

    private final List<WatchlistEntry> entries = new ArrayList<>();

    public void setEntries(List<WatchlistEntry> list) {
        entries.clear();
        entries.addAll(list);
        fireTableDataChanged();
    }

    public WatchlistEntry getEntry(int row) {
        return row >= 0 && row < entries.size() ? entries.get(row) : null;
    }

    public List<WatchlistEntry> getEntries() {
        return entries;
    }

    @Override
    public int getRowCount() {
        return entries.size();
    }

    @Override
    public int getColumnCount() {
        return COLUMNS.length;
    }

    @Override
    public String getColumnName(int column) {
        return COLUMNS[column];
    }

    @Override
    public Object getValueAt(int row, int column) {
        return entries.get(row);
    }

    @Override
    public Class<?> getColumnClass(int columnIndex) {
        return WatchlistEntry.class;
    }

    @Override
    public boolean isCellEditable(int row, int column) {
        return false;
    }
}
