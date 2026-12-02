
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
    private final JButton deleteButton = new JButton("여행 삭제");

    private final String[] header = {
            "ID", "국가", "여행지", "시작일", "종료일", "D-day"
    };

    private final DefaultTableModel model = new DefaultTableModel(header, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable table = new JTable(model);

    // store가 null이면 독립 테스트용으로 실행한다.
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

    // 전체 화면 구성
    private void initLayout() {
        initNorthPanel();
        initCenterTable();
        initSouthPanel();

        listPanel.setBorder(
                BorderFactory.createEmptyBorder(10, 10, 10, 10));

        cards.add(listPanel, "list");
        cards.add(createPanel, "create");
        cards.add(detailPanel, "detail");

        add(cards, BorderLayout.CENTER);
    }

    // 상단 제목
    private void initNorthPanel() {
        JPanel north = new JPanel(new FlowLayout(FlowLayout.LEFT));

        north.add(new JLabel("나의 여행 목록"
                + (store == null ? " (테스트: 저장 안 됨)" : "")));

        listPanel.add(north, BorderLayout.NORTH);
    }

    // 여행 목록 테이블
    private void initCenterTable() {
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(25);

        listPanel.add(new JScrollPane(table), BorderLayout.CENTER);
    }

    // 하단 버튼 및 이벤트 등록
    private void initSouthPanel() {
        JPanel south = new JPanel();

        south.add(createButton);
        south.add(selectButton);
        south.add(deleteButton);

        ActionListener listener = new MyButtonListener();

        createButton.addActionListener(listener);
        selectButton.addActionListener(listener);
        deleteButton.addActionListener(listener);

        listPanel.add(south, BorderLayout.SOUTH);
    }

    // 여행 목록 데이터 갱신
    private void initTableData() {
        model.setRowCount(0);

        for (Trip trip : trips) {
            model.addRow(new Object[]{
                    trip.getTripId(),
                    manager.getCountryName(trip.getCityId()),
                    manager.getCityName(trip.getCityId()),
                    trip.getStartDate(),
                    trip.getEndDate(),
                    getDday(trip)
            });
        }
    }

    // 여행 시작일까지 남은 날짜 계산
    private String getDday(Trip trip) {
        long days = ChronoUnit.DAYS.between(
                LocalDate.now(), trip.getStartDate());

        if (days > 0)
            return "D-" + days;

        if (days == 0)
            return "D-day";

        if (!LocalDate.now().isAfter(trip.getEndDate()))
            return "여행 중";

        return "여행 종료";
    }

    // 여행 목록 화면 표시
    public void showTripList() {
        initTableData();
        cardLayout.show(cards, "list");
    }

    // 새로운 여행 ID 생성
    private int nextTripId() {
        int next = 1;

        for (Trip trip : trips) {
            if (trip.getTripId() >= next) {
                next = trip.getTripId() + 1;
            }
        }

        return next;
    }

    // 여행 등록
    public void registerTrip(int cityId, LocalDate start, LocalDate end) {
        Trip trip = new Trip(
                nextTripId(), userId, cityId, start, end);

        trips.add(trip);

        // 저장 실패 시 등록 취소
        if (!saveTrips()) {
            trips.remove(trip);
            return;
        }

        showTripDetail(trip);
    }

    // 여행 선택
    private void selectTrip() {
        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "여행을 선택하세요.");
            return;
        }

        int index = table.convertRowIndexToModel(row);
        Trip trip = trips.get(index);

        showTripDetail(trip);
    }

    // 여행 삭제
    private void deleteTrip() {
        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(
                    this, "삭제할 여행을 선택하세요.");
            return;
        }

        int index = table.convertRowIndexToModel(row);
        Trip trip = trips.get(index);

        int answer = JOptionPane.showConfirmDialog(
                this,
                manager.getCityName(trip.getCityId())
                        + " 여행을 삭제하시겠습니까?\n"
                        + "할 일, 항공권, 숙박, 일정도 함께 삭제됩니다.",
                "여행 삭제",
                JOptionPane.YES_NO_OPTION
        );

        if (answer == JOptionPane.YES_OPTION) {
            trips.remove(index);

            // DB 저장 실패 시 기존 객체 복원
            if (!saveTrips()) {
                trips.add(index, trip);
                return;
            }

            // 삭제된 여행의 상세 화면 제거
            detailPanel.removeAll();

            // 여행 목록 갱신
            showTripList();

            JOptionPane.showMessageDialog(
                    this, "여행이 삭제되었습니다.");
        }
    }

    // 여행 상세 화면
    private void showTripDetail(Trip trip) {
        detailPanel.removeAll();

        detailPanel.setBorder(
                BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel title = new JLabel(
                manager.getCityName(trip.getCityId())
                        + " 여행  |  "
                        + trip.getStartDate()
                        + " ~ "
                        + trip.getEndDate()
                        + "  |  "
                        + getDday(trip)
        );

        detailPanel.add(title, BorderLayout.NORTH);

        // 여행 유의사항 및 팀원의 상세 관리 화면 연결
        JTabbedPane tabs = new JTabbedPane();

        tabs.addTab(
                "여행 유의사항",
                new TravelCautionPanel(trip, manager)
        );

        tabs.addTab(
                "세부 여행 관리",
                new TripDetailPanel(trip)
        );

        detailPanel.add(tabs, BorderLayout.CENTER);

        JButton backButton = new JButton("여행 목록으로 돌아가기");

        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (saveTrips()) {
                    showTripList();
                }
            }
        });

        JButton saveButton = new JButton("저장");

        saveButton.setEnabled(store != null);

        saveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (saveTrips()) {
                    JOptionPane.showMessageDialog(
                            TripListPanel.this, "저장했습니다.");
                }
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

    // 여행 데이터 저장
    public boolean saveTrips() {
        if (store == null)
            return true;

        try {
            store.saveTrips(userId, trips);
            return true;

        } catch (IllegalStateException | IllegalArgumentException e) {
            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "저장 오류",
                    JOptionPane.ERROR_MESSAGE
            );

            return false;
        }
    }

    // 버튼 이벤트 처리
    private class MyButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (e.getSource() == createButton) {
                createPanel.resetForm();
                cardLayout.show(cards, "create");

            } else if (e.getSource() == selectButton) {
                selectTrip();

            } else if (e.getSource() == deleteButton) {
                deleteTrip();
            }
        }
    }
}
