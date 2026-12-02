package kr.ac.konkuk;

import javax.swing.*;
import java.awt.*;
import java.util.Map;

public class TravelCautionPanel extends JPanel {
    private final Color background = new Color(245, 247, 250);
    private final Color blue = new Color(0, 113, 227);

    public TravelCautionPanel(Trip trip, TravelCautionManager manager) {
        setLayout(new BorderLayout(12, 12));
        setBackground(background);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        int cityId = trip.getCityId();
        JPanel header = new JPanel(new GridLayout(3, 1, 0, 4));
        header.setOpaque(false);
        JLabel guide = new JLabel("TRAVEL GUIDE");
        guide.setForeground(blue);
        JLabel title = new JLabel(manager.getCountryName(cityId) + " · "
                + manager.getCityName(cityId));
        title.setFont(title.getFont().deriveFont(Font.BOLD, 24f));
        header.add(guide);
        header.add(title);
        header.add(new JLabel("출발 전 확인해야 할 여행 유의사항"));
        add(header, BorderLayout.NORTH);

        Map<String, String> sections = manager.getCautionSections(cityId);
        if (sections.isEmpty()) {
            JTextArea message = new JTextArea(manager.getCautionText(cityId));
            message.setEditable(false);
            message.setLineWrap(true);
            message.setWrapStyleWord(true);
            add(new JScrollPane(message), BorderLayout.CENTER);
            return;
        }

        // 두 열로 배치하고, 긴 유의사항도 전체를 읽을 수 있도록 스크롤을 제공한다.
        JPanel cards = new JPanel(new GridLayout(0, 2, 12, 12));
        cards.setBackground(background);
        for (Map.Entry<String, String> section : sections.entrySet()) {
            cards.add(createCard(section.getKey(), section.getValue()));
        }
        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(background);
        content.add(cards, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);
    }

    private JPanel createCard(String category, String note) {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(218, 224, 232)),
                BorderFactory.createEmptyBorder(14, 14, 14, 14)));

        JLabel heading = new JLabel(category);
        heading.setForeground(blue);
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 17f));
        card.add(heading, BorderLayout.NORTH);

        JTextArea text = new JTextArea(note.isEmpty()
                ? "등록된 유의사항이 없습니다." : note);
        text.setEditable(false);
        text.setLineWrap(true);
        text.setWrapStyleWord(true);
        text.setOpaque(false);
        text.setFont(UIManager.getFont("Label.font").deriveFont(14f));
        // 320px 기준으로 줄바꿈된 전체 높이를 확보한다.
        text.setSize(320, Short.MAX_VALUE);
        Dimension size = text.getPreferredSize();
        text.setPreferredSize(new Dimension(320, Math.max(72, size.height + 8)));
        text.setCaretPosition(0);
        card.add(text, BorderLayout.CENTER);
        return card;
    }
}
