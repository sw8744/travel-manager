package kr.ac.konkuk;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.ArrayList;

public class TripCreatePanel extends JPanel {
    private final TripListPanel parent;
    private final TravelCautionManager manager;
    private final WorldMapPanel worldMap;
    private final DefaultListModel<String> countryModel = new DefaultListModel<>();
    private final JList<String> countryList = new JList<>(countryModel);
    private List<Country> countries = new ArrayList<>();
    private boolean updatingCountries = false;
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
        this.worldMap = new WorldMapPanel(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                searchField.setText("");
                refreshCountries();
            }
        });
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        initLayout();
        refreshCountries();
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
        add(worldMap, BorderLayout.NORTH);
    }

    private void initCenterTable() {
        JPanel center = new JPanel(new BorderLayout(8, 8));
        JPanel search = new JPanel(new FlowLayout(FlowLayout.LEFT));
        search.add(new JLabel("도시 검색"));
        search.add(searchField);
        search.add(searchButton);
        search.add(resultLabel);
        center.add(search, BorderLayout.NORTH);

        JPanel countryPanel = new JPanel(new BorderLayout(0, 4));
        countryPanel.add(new JLabel("국가 선택"), BorderLayout.NORTH);
        countryList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        countryList.setFixedCellHeight(26);
        countryList.addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting() && !updatingCountries) searchCities();
            }
        });
        JScrollPane countryScroll = new JScrollPane(countryList);
        countryScroll.setPreferredSize(new Dimension(190, 150));
        countryPanel.add(countryScroll, BorderLayout.CENTER);
        center.add(countryPanel, BorderLayout.WEST);

        JPanel cityPanel = new JPanel(new BorderLayout(0, 4));
        cityPanel.add(new JLabel("도시 선택"), BorderLayout.NORTH);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(24);
        cityPanel.add(new JScrollPane(table), BorderLayout.CENTER);
        center.add(cityPanel, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);
    }

    // 대륙 변경 시 해당 대륙의 국가 목록부터 다시 채운다.
    private void refreshCountries() {
        countries = manager.getCountriesByContinent(worldMap.getSelectedContinent());
        updatingCountries = true;
        countryModel.clear();
        countryModel.addElement("전체 국가");
        for (Country country : countries) countryModel.addElement(country.getName());
        countryList.setSelectedIndex(0);
        countryList.ensureIndexIsVisible(0);
        updatingCountries = false;
        searchCities();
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
        worldMap.setSelectedContinent("전체");
        refreshCountries();
    }

    private void searchCities() {
        int index = countryList.getSelectedIndex();
        int countryId = -1;
        if (index > 0) countryId = countries.get(index - 1).getId();
        results = manager.searchCities(searchField.getText().trim(),
                worldMap.getSelectedContinent(), countryId);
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
