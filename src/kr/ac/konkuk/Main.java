package kr.ac.konkuk;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.awt.Dimension;
import java.time.LocalDate;

public class Main extends JFrame {
    private Main() {
        super("여행 관리 프로그램");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setContentPane(new AuthPanel(new UserManager(), this::showPreview));
        pack();
        setLocationRelativeTo(null);
    }

    private void showPreview(User user) {
        int userId;
        try {
            userId = new Database().getUserNumber(user.getId());
        } catch (IllegalStateException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "여행 관리", JOptionPane.ERROR_MESSAGE);
            return;
        }
        LocalDate today = LocalDate.now();
        Trip preview = new Trip(1, userId, 0, today, today.plusDays(3));
        setTitle("여행 상세 미리보기 · 변경사항은 저장되지 않습니다");
        setContentPane(new TripDetailPanel(preview));
        pack();
        setMinimumSize(new Dimension(760, 440));
        setLocationRelativeTo(null);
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
                JOptionPane.showMessageDialog(null, e.getMessage(), "여행 관리", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
