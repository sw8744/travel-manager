package kr.ac.konkuk;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class TripListPanel extends JPanel {
    private final int userId;
    private final List<Trip> trips;
    private final TravelCautionManager manager;
    private final TripStore store;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cards = new JPanel(cardLayout);
    private final JPanel listPanel = new JPanel(new BorderLayout(8, 8));
    private final JPanel detailPanel = new JPanel(new BorderLayout(8, 8));
    private final TripCreatePanel createPanel;
    private final JButton createButton = new JButton("새 여행 등록");
    private final JButton selectButton = new JButton("여행 선택");
    private final String[] header = {"ID", "국가", "여행지", "시작일", "종료일", "D-day"};
    private final DefaultTableModel model = new DefaultTableModel(header, 0) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(model);

    // store가 null이면 독립 시연용: 메모리에서만 관리한다.
    public TripListPanel(int userId, List<Trip> trips,
                         TravelCautionManager manager, TripStore store) {
        this.userId = userId;
        this.trips = new ArrayList<>(trips);
        this.manager = manager;
        this.store = store;
        this.createPanel = new TripCreatePanel(this, manager);
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(960, 640));
        initLayout();
        showTripList();
    }

    private void initLayout() {
        initNorthPanel();
        initCenterTable();
        initSouthPanel();
        listPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        cards.add(listPanel, "list");
        cards.add(createPanel, "create");
        cards.add(detailPanel, "detail");
        add(cards, BorderLayout.CENTER);
    }

    private void initNorthPanel() {
        JPanel north = new JPanel(new FlowLayout(FlowLayout.LEFT));
        north.add(new JLabel("나의 여행 목록" + (store == null ? " (테스트: 저장 안 됨)" : "")));
        listPanel.add(north, BorderLayout.NORTH);
    }

    private void initCenterTable() {
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(25);
        listPanel.add(new JScrollPane(table), BorderLayout.CENTER);
    }

    private void initSouthPanel() {
        JPanel south = new JPanel();
        south.add(createButton);
        south.add(selectButton);
        ActionListener listener = new MyButtonListener();
        createButton.addActionListener(listener);
        selectButton.addActionListener(listener);
        listPanel.add(south, BorderLayout.SOUTH);
    }

    private void initTableData() {
        model.setRowCount(0);
        for (Trip trip : trips) {
            model.addRow(new Object[]{trip.getTripId(), manager.getCountryName(trip.getCityId()),
                    manager.getCityName(trip.getCityId()), trip.getStartDate(),
                    trip.getEndDate(), getDday(trip)});
        }
    }

    private String getDday(Trip trip) {
        long days = ChronoUnit.DAYS.between(LocalDate.now(), trip.getStartDate());
        if (days > 0) return "D-" + days;
        if (days == 0) return "D-day";
        if (!LocalDate.now().isAfter(trip.getEndDate())) return "여행 중";
        return "여행 종료";
    }

    public void showTripList() {
        initTableData();
        cardLayout.show(cards, "list");
    }

    private int nextTripId() {
        int next = 1;
        for (Trip trip : trips) {
            if (trip.getTripId() >= next) next = trip.getTripId() + 1;
        }
        return next;
    }

    public void registerTrip(int cityId, LocalDate start, LocalDate end) {
        Trip trip = new Trip(nextTripId(), userId, cityId, start, end);
        trips.add(trip);
        if (!saveTrips()) {
            trips.remove(trip);
            return;
        }
        showTripDetail(trip);
    }

    private void selectTrip() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "여행을 선택하세요.");
            return;
        }
        showTripDetail(trips.get(table.convertRowIndexToModel(row)));
    }

    private void showTripDetail(Trip trip) {
        detailPanel.removeAll();
        detailPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JLabel title = new JLabel(manager.getCityName(trip.getCityId()) + " 여행  |  "
                + trip.getStartDate() + " ~ " + trip.getEndDate() + "  |  " + getDday(trip));
        detailPanel.add(title, BorderLayout.NORTH);

        // 유의사항을 첫 번째 탭으로 표시한다. 팀원의 상세 GUI는 그대로 연결한다.
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("여행 유의사항", new TravelCautionPanel(trip, manager));
        tabs.addTab("세부 여행 관리", new TripDetailPanel(trip));
        detailPanel.add(tabs, BorderLayout.CENTER);

        JButton backButton = new JButton("여행 목록으로 돌아가기");
        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (saveTrips()) showTripList();
            }
        });
        JButton saveButton = new JButton("저장");
        saveButton.setEnabled(store != null);
        saveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (saveTrips()) JOptionPane.showMessageDialog(TripListPanel.this, "저장했습니다.");
            }
        });
        JPanel south = new JPanel();
        south.add(backButton);
        south.add(saveButton);
        detailPanel.add(south, BorderLayout.SOUTH);
        detailPanel.revalidate();
        detailPanel.repaint();
        cardLayout.show(cards, "detail");
    }

    // 통합 JFrame에서도 창 종료 전에 호출한다.
    public boolean saveTrips() {
        if (store == null) return true;
        try {
            store.saveTrips(userId, trips);
            return true;
        } catch (IllegalStateException | IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "저장 오류", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private class MyButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (e.getSource() == createButton) {
                createPanel.resetForm();
                cardLayout.show(cards, "create");
            } else if (e.getSource() == selectButton) {
                selectTrip();
            }
        }
    }
}
