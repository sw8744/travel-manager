package kr.ac.konkuk;

import javax.swing.*;
import java.awt.*;

public class TravelCautionPanel extends JPanel {
    private final JTextArea textArea = new JTextArea();

    public TravelCautionPanel(Trip trip, TravelCautionManager manager) {
        setLayout(new BorderLayout());
        textArea.setEditable(false);
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setText(manager.getCautionText(trip.getCityId()));
        textArea.setCaretPosition(0);
        add(new JScrollPane(textArea), BorderLayout.CENTER);
    }
}
