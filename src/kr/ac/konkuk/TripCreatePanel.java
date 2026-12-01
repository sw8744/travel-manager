package kr.ac.konkuk;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.ArrayList;

public class TripCreatePanel extends JPanel {
    private final TripListPanel parent;
    private final TravelCautionManager manager;
    private final JTextField searchField = new JTextField(15);
    private final JTextField startField = new JTextField(12);
    private final JTextField endField = new JTextField(12);
    private final JButton searchButton = new JButton("검색");
    private final JButton registerButton = new JButton("등록");
    private final JButton backButton = new JButton("취소");
    private final JLabel resultLabel = new JLabel();
    private final String[] header = {"도시 ID", "국가", "도시"};
    private final DefaultTableModel model = new DefaultTableModel(header, 0) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(model);
    private List<City> results = new ArrayList<>();

    public TripCreatePanel(TripListPanel parent, TravelCautionManager manager) {
        this.parent = parent;
        this.manager = manager;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        initLayout();
    }

    private void initLayout() {
        initNorthPanel();
        initCenterTable();
        initSouthPanel();
        ActionListener listener = new MyButtonListener();
        searchButton.addActionListener(listener);
        searchField.addActionListener(listener); // Enter도 검색
        registerButton.addActionListener(listener);
        backButton.addActionListener(listener);
    }

    private void initNorthPanel() {
        JPanel north = new JPanel(new FlowLayout(FlowLayout.LEFT));
        north.add(new JLabel("여행지 검색"));
        north.add(searchField);
        north.add(searchButton);
        north.add(resultLabel);
        add(north, BorderLayout.NORTH);
    }

    private void initCenterTable() {
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(24);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    private void initSouthPanel() {
        JPanel south = new JPanel(new BorderLayout());
        JPanel dates = new JPanel(new GridLayout(2, 2, 8, 6));
        dates.add(new JLabel("여행 시작일 (YYYY-MM-DD)"));
        dates.add(startField);
        dates.add(new JLabel("여행 종료일 (YYYY-MM-DD)"));
        dates.add(endField);
        JPanel buttons = new JPanel();
        buttons.add(registerButton);
        buttons.add(backButton);
        south.add(dates, BorderLayout.CENTER);
        south.add(buttons, BorderLayout.SOUTH);
        add(south, BorderLayout.SOUTH);
    }

    public void resetForm() {
        searchField.setText("");
        startField.setText("");
        endField.setText("");
        searchCities();
    }

    private void searchCities() {
        results = manager.searchCities(searchField.getText().trim());
        model.setRowCount(0);
        for (City city : results) {
            model.addRow(new Object[]{city.getId(), manager.getCountryName(city.getId()), city.getName()});
        }
        resultLabel.setText("검색 결과: " + results.size() + "개");
        table.clearSelection();
    }

    private void registerTrip() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "여행지를 선택하세요.");
            return;
        }
        City city = results.get(table.convertRowIndexToModel(row));
        try {
            LocalDate start = LocalDate.parse(startField.getText().trim());
            LocalDate end = LocalDate.parse(endField.getText().trim());
            parent.registerTrip(city.getId(), start, end);
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this, "날짜를 YYYY-MM-DD 형식으로 입력하세요.");
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private class MyButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            Object source = e.getSource();
            if (source == searchButton || source == searchField) searchCities();
            else if (source == registerButton) registerTrip();
            else if (source == backButton) parent.showTripList();
        }
    }
}
