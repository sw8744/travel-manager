
package kr.ac.konkuk;

import javax.swing.*;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.SQLException;
import java.util.List;

public class Main extends JFrame {

    private TripListPanel tripPanel;

    private Main() {
        super("여행 관리 프로그램");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        setContentPane(new AuthPanel(
                new UserManager(), this::showTrips));

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (tripPanel == null || tripPanel.saveTrips()) {
                    dispose();
                }
            }
        });

        pack();
        setLocationRelativeTo(null);
    }

    private void showTrips(User user) {
        try {
            Database db = new Database();
            TripStore store = new TripStore();
            store.initialize();

            int userId = db.getUserNumber(user.getId());

            List<Trip> trips = store.loadTrips(userId);

            TravelCautionManager manager =
                    new TravelCautionManager();

            tripPanel = new TripListPanel(
                    userId, trips, manager, store);

            setTitle("여행 관리 프로그램");
            setContentPane(tripPanel);

            setMinimumSize(new Dimension(960, 640));
            pack();
            setLocationRelativeTo(null);
            revalidate();
            repaint();

        } catch (SQLException | IllegalStateException e) {
            JOptionPane.showMessageDialog(
                    this, e.getMessage(),
                    "여행 관리", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        for (String arg : args) {
            if (arg.equals("--console")) {
                MainConsole.main(args);
                return;
            }
        }

        SwingUtilities.invokeLater(() -> {
            try {
                new Database().initialize();
                new Main().setVisible(true);
            } catch (IllegalStateException e) {
                JOptionPane.showMessageDialog(
                        null, e.getMessage(),
                        "여행 관리", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
