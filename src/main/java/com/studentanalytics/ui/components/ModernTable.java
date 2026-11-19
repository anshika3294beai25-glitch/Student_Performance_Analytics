package com.studentanalytics.ui.components;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableModel;
import java.awt.*;

/**
 * Modern JTable with polished aesthetics, custom headers, and badge renderers.
 */
public class ModernTable extends JTable {

    public ModernTable(TableModel model) {
        super(model);
        initStyle();
    }

    public ModernTable() {
        super();
        initStyle();
    }

    private void initStyle() {
        setRowHeight(36);
        setShowGrid(true);
        setGridColor(UITheme.TABLE_GRID);
        setSelectionBackground(UITheme.TABLE_SELECTION);
        setSelectionForeground(UITheme.TEXT_MAIN);
        setFont(UITheme.FONT_REGULAR);
        setFillsViewportHeight(true);

        // Header customization
        JTableHeader header = getTableHeader();
        header.setFont(UITheme.FONT_HEADER);
        header.setBackground(UITheme.TABLE_HEADER_BG);
        header.setForeground(UITheme.TEXT_MAIN);
        header.setPreferredSize(new Dimension(0, 38));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.CARD_BORDER));

        // Default cell renderer with alternate row backgrounds
        setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : UITheme.TABLE_ROW_ALT);
                    c.setForeground(UITheme.TEXT_MAIN);
                }
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                return c;
            }
        });
    }

    @Override
    public Component prepareRenderer(TableCellRenderer renderer, int row, int column) {
        Component c = super.prepareRenderer(renderer, row, column);

        // If the cell contains Grade or Status, decorate with badge colors
        Object val = getValueAt(row, column);
        if (!isRowSelected(row) && val != null) {
            String str = val.toString().trim();
            if ("PASS".equalsIgnoreCase(str) || "A+".equalsIgnoreCase(str)) {
                c.setForeground(new Color(5, 150, 105)); // green
            } else if ("FAIL".equalsIgnoreCase(str) || "F".equalsIgnoreCase(str)) {
                c.setForeground(new Color(220, 38, 38)); // red
            } else if ("A".equalsIgnoreCase(str) || "B".equalsIgnoreCase(str)) {
                c.setForeground(UITheme.PRIMARY_BLUE);
            }
        }
        return c;
    }

    /**
     * Creates a standardized JScrollPane wrapping this table.
     */
    public JScrollPane createScrollPane() {
        JScrollPane scrollPane = new JScrollPane(this);
        scrollPane.setBorder(BorderFactory.createLineBorder(UITheme.CARD_BORDER, 1));
        scrollPane.getViewport().setBackground(Color.WHITE);
        return scrollPane;
    }
}
