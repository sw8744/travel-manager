package kr.ac.konkuk;

import javax.swing.*;
import java.sql.SQLException;
import java.util.ArrayList;

// 단독 테스트용: 여행 데이터는 실제 DB에 저장하지 않는다.
public class TripSwingTest extends JFrame {
    public TripSwingTest() throws SQLException {
        super("여행 등록 및 유의사항 Swing 테스트");
        TravelCautionManager manager = new TravelCautionManager();
        setContentPane(new TripListPanel(1, new ArrayList<Trip>(), manager, null));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    new TripSwingTest();
                } catch (SQLException | IllegalStateException e) {
                    JOptionPane.showMessageDialog(null, e.getMessage(), "DB 오류", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }
}
