package kr.ac.konkuk;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

// 대륙 선택 UI: 외부 지도 API나 이미지 파일 없이 실행한다.
public class WorldMapPanel extends JPanel {
    private final String[] continents = {"아시아", "유럽", "북아메리카", "남아메리카", "아프리카", "오세아니아"};
    private final JToggleButton[] buttons = new JToggleButton[7];
    private final MapCanvas map = new MapCanvas();
    private final ActionListener listener;
    private String selectedContinent = "전체";
    private final Color selectedColor = new Color(0, 113, 227);
    private final Color landColor = new Color(218, 222, 228);

    public WorldMapPanel(ActionListener listener) {
        this.listener = listener;
        setLayout(new BorderLayout(0, 4));
        setBackground(Color.WHITE);
        JLabel title = new JLabel("어디로 떠나시나요?  대륙을 선택하세요.", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
        add(title, BorderLayout.NORTH);
        add(map, BorderLayout.CENTER);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 2));
        controls.setBackground(Color.WHITE);
        ButtonGroup group = new ButtonGroup();
        for (int i = 0; i < buttons.length; i++) {
            String name = i == 0 ? "전체" : continents[i - 1];
            buttons[i] = new JToggleButton(name);
            buttons[i].setActionCommand(name);
            buttons[i].addActionListener(new MyButtonListener());
            group.add(buttons[i]);
            controls.add(buttons[i]);
        }
        buttons[0].setSelected(true);
        add(controls, BorderLayout.SOUTH);
    }

    public String getSelectedContinent() {
        return selectedContinent;
    }

    // 화면 초기화용: 리스너를 호출하지 않고 선택 상태만 변경한다.
    public void setSelectedContinent(String name) {
        for (JToggleButton button : buttons) {
            if (button.getActionCommand().equals(name)) {
                selectedContinent = name;
                button.setSelected(true);
                map.repaint();
                return;
            }
        }
        throw new IllegalArgumentException("알 수 없는 대륙: " + name);
    }

    private void selectContinent(String name) {
        setSelectedContinent(name);
        listener.actionPerformed(new ActionEvent(this, ActionEvent.ACTION_PERFORMED, name));
    }

    private class MyButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            selectContinent(e.getActionCommand());
        }
    }

    // JPanel의 paintComponent를 이용한 지도 그리기, MouseAdapter를 이용한 클릭 처리.
    private class MapCanvas extends JPanel {
        private final Polygon[][] shapes = new Polygon[6][];

        MapCanvas() {
            setBackground(Color.WHITE);
            setPreferredSize(new Dimension(720, 212));
            for (int i = 0; i < OUTLINES.length; i++) {
                shapes[i] = new Polygon[OUTLINES[i].length];
                for (int j = 0; j < OUTLINES[i].length; j++) {
                    Polygon polygon = new Polygon();
                    int[] points = OUTLINES[i][j];
                    for (int k = 0; k < points.length; k += 2) {
                        polygon.addPoint(points[k], points[k + 1]);
                    }
                    shapes[i][j] = polygon;
                }
            }
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setToolTipText("지도 또는 아래 버튼에서 대륙을 선택하세요.");
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (getWidth() <= 0 || getHeight() <= 0) return;
                    double x = (e.getX() - offsetX()) / scale();
                    double y = (e.getY() - offsetY()) / scale();
                    for (int i = 0; i < shapes.length; i++) {
                        for (Polygon polygon : shapes[i]) {
                            if (polygon.contains(x, y)) {
                                selectContinent(continents[i]);
                                return;
                            }
                        }
                    }
                }
            });
        }

        private double scale() {
            return Math.min(getWidth() / 720.0, getHeight() / 300.0);
        }

        private double offsetX() { return (getWidth() - 720 * scale()) / 2; }
        private double offsetY() { return (getHeight() - 300 * scale()) / 2; }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getWidth() <= 0 || getHeight() <= 0) return;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.translate(offsetX(), offsetY());
            g2.scale(scale(), scale());
            g2.setStroke(new BasicStroke(1.5f));
            for (int i = 0; i < shapes.length; i++) {
                boolean selected = continents[i].equals(selectedContinent);
                for (Polygon polygon : shapes[i]) {
                    g2.setColor(selected ? selectedColor : landColor);
                    g2.fillPolygon(polygon);
                    g2.setColor(Color.WHITE);
                    g2.drawPolygon(polygon);
                }
            }
            g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 15));
            String[] labels = {"아시아", "유럽", "북미", "남미", "아프리카", "오세아니아"};
            int[][] positions = {{550, 92}, {390, 70}, {150, 78}, {242, 200}, {390, 166}, {625, 220}};
            for (int i = 0; i < labels.length; i++) {
                g2.setColor(continents[i].equals(selectedContinent) ? Color.WHITE : new Color(81, 91, 107));
                int width = g2.getFontMetrics().stringWidth(labels[i]);
                g2.drawString(labels[i], positions[i][0] - width / 2, positions[i][1]);
            }
            g2.dispose();
        }
    }

    // Natural Earth 1:110m public-domain outlines, simplified and merged by continent.
    // 좌표는 경도/위도를 화면용 정수 좌표로 변환한 데이터이다. (x,y 쌍)
    // 국경 표시 및 정밀 지리 판정 목적이 아닌 대륙 선택용 약도이다.
    private static final int[][][] OUTLINES = {
        { // Asia
            {473, 134, 447, 145, 445, 135, 429, 114, 432, 97, 415, 97, 412, 91, 427, 86, 441, 88, 443, 86, 440, 83, 457, 86, 461, 89, 458, 95, 468, 96, 465, 90, 469, 88, 467, 86, 466, 88, 461, 81, 466, 79, 466, 76, 458, 77, 453, 73, 455, 69, 462, 67, 471, 69, 483, 68, 480, 68, 481, 30, 497, 34, 493, 28, 498, 24, 505, 24, 504, 27, 507, 33, 503, 37, 505, 38, 510, 34, 506, 27, 509, 24, 513, 28, 515, 25, 523, 26, 521, 23, 569, 15, 588, 18, 579, 22, 614, 23, 623, 28, 625, 26, 640, 27, 638, 25, 641, 24, 678, 28, 682, 31, 720, 32, 720, 40, 715, 41, 718, 45, 701, 50, 687, 50, 684, 54, 686, 55, 684, 60, 674, 68, 672, 56, 689, 45, 680, 49, 679, 46, 673, 47, 668, 50, 670, 52, 644, 52, 630, 61, 640, 62, 643, 66, 636, 77, 615, 90, 618, 100, 613, 101, 611, 91, 602, 92, 603, 88, 596, 92, 598, 95, 605, 95, 598, 100, 604, 107, 603, 114, 592, 124, 581, 129, 577, 127, 572, 130, 579, 143, 578, 147, 570, 153, 560, 143, 558, 152, 566, 159, 568, 167, 563, 164, 557, 154, 554, 136, 548, 138, 549, 134, 543, 124, 534, 127, 521, 138, 520, 149, 515, 154, 507, 138, 505, 127, 501, 128, 493, 119, 467, 116, 458, 109, 457, 113, 464, 122, 473, 117, 474, 122, 480, 125},
            {598, 168, 592, 178, 590, 178, 580, 176, 578, 169, 594, 156, 598, 159, 595, 164},
            {572, 182, 565, 178, 551, 159, 555, 160, 568, 170, 572, 176},
            {636, 185, 636, 181, 626, 178, 624, 176, 627, 174, 621, 172, 628, 172, 631, 177, 635, 173, 642, 175, 642, 188},
            {642, 98, 632, 103, 630, 101, 622, 102, 624, 104, 621, 108, 619, 103, 625, 99, 631, 99, 643, 87},
            {20, 38, 14, 41, 3, 38, 0, 40, 0, 32},
            {610, 167, 600, 171, 607, 171, 603, 174, 606, 181, 602, 175, 600, 181, 598, 176, 600, 169},
            {642, 87, 640, 85, 644, 79, 651, 81, 651, 83},
            {605, 142, 608, 145, 601, 142, 601, 133, 604, 133},
            {647, 78, 644, 76, 645, 61, 649, 72, 646, 71, 645, 74},
            {611, 159, 607, 154, 604, 156, 611, 150, 613, 156},
            {575, 182, 591, 187, 571, 184},
            {560, 10, 542, 9, 552, 7},
            {498, 17, 483, 19, 480, 20, 480, 18}
        },
        { // Europe
            {342, 96, 341, 84, 357, 82, 358, 78, 351, 73, 357, 73, 356, 70, 376, 63, 377, 56, 381, 55, 379, 59, 382, 62, 399, 61, 403, 55, 408, 56, 407, 52, 418, 50, 403, 49, 403, 44, 411, 40, 408, 38, 396, 45, 394, 47, 398, 50, 392, 58, 386, 59, 381, 51, 371, 53, 370, 46, 398, 30, 416, 28, 442, 35, 437, 38, 426, 37, 434, 42, 434, 40, 448, 38, 447, 33, 453, 34, 453, 37, 467, 32, 480, 33, 480, 68, 462, 67, 455, 69, 453, 73, 458, 77, 453, 81, 456, 88, 433, 80, 438, 75, 430, 77, 433, 80, 428, 81, 425, 79, 427, 78, 421, 77, 416, 86, 405, 89, 408, 94, 406, 97, 403, 96, 399, 86, 386, 79, 385, 82, 397, 90, 394, 89, 392, 94, 391, 90, 378, 81, 366, 84, 356, 97, 348, 98},
            {350, 60, 348, 54, 354, 53, 352, 55, 356, 55, 354, 58, 363, 65, 363, 67, 348, 70, 353, 67, 349, 66, 354, 62},
            {320, 43, 311, 39, 331, 37, 333, 40},
            {480, 18, 471, 25, 475, 29, 463, 27, 471, 20},
            {403, 12, 392, 16, 381, 11},
            {341, 62, 345, 60, 349, 61, 343, 67, 340, 66},
            {395, 9, 406, 9, 415, 10, 406, 11}
        },
        { // North America
            {166, 114, 166, 129, 171, 134, 186, 127, 182, 138, 193, 139, 193, 149, 197, 152, 204, 152, 205, 155, 202, 152, 198, 156, 189, 150, 185, 143, 153, 133, 130, 106, 141, 124, 136, 121, 125, 104, 119, 101, 111, 89, 111, 74, 115, 76, 114, 72, 109, 69, 105, 68, 92, 54, 66, 48, 57, 52, 59, 47, 43, 58, 30, 61, 46, 52, 36, 53, 29, 49, 29, 46, 38, 40, 24, 39, 37, 38, 26, 33, 47, 27, 87, 32, 104, 29, 142, 35, 144, 33, 157, 35, 165, 33, 168, 35, 172, 32, 167, 28, 172, 26, 185, 36, 189, 30, 198, 33, 197, 36, 188, 37, 172, 48, 171, 52, 175, 56, 195, 60, 200, 68, 203, 65, 200, 61, 207, 57, 203, 52, 205, 50, 204, 45, 212, 45, 221, 48, 225, 54, 231, 49, 236, 57, 248, 63, 249, 66, 240, 70, 227, 70, 218, 76, 230, 72, 231, 78, 234, 79, 237, 78, 239, 76, 240, 78, 229, 83, 228, 81, 231, 79, 226, 80, 219, 84, 220, 87, 209, 91, 210, 93, 208, 96, 207, 92, 209, 99, 197, 107, 199, 120, 193, 110, 183, 109, 181, 112, 171, 111},
            {318, 5, 296, 6, 336, 7, 320, 10, 325, 10, 321, 12, 323, 16, 317, 17, 321, 21, 313, 23, 315, 26, 310, 25, 316, 29, 309, 27, 307, 30, 315, 30, 280, 39, 274, 45, 273, 50, 263, 48, 257, 43, 252, 36, 258, 30, 251, 31, 251, 28, 257, 29, 248, 27, 251, 25, 243, 19, 223, 18, 217, 16, 226, 15, 213, 14, 239, 6, 271, 7, 266, 5, 290, 3},
            {204, 25, 226, 32, 222, 33, 236, 36, 232, 40, 224, 37, 230, 45, 205, 42, 204, 39, 212, 39, 214, 35, 202, 30, 183, 29, 180, 26, 195, 22, 199, 26},
            {177, 6, 214, 4, 236, 5, 206, 11, 209, 13, 199, 18, 181, 17, 183, 14, 190, 15, 184, 13, 190, 11, 186, 9, 196, 9},
            {158, 31, 133, 33, 125, 30, 135, 29, 121, 27, 130, 23, 144, 27, 145, 24},
            {129, 23, 114, 28, 108, 26, 112, 23, 110, 21},
            {171, 8, 188, 11, 174, 13, 167, 10},
            {246, 70, 253, 72, 254, 77, 241, 74, 248, 67},
            {180, 21, 166, 16, 200, 20},
            {149, 19, 125, 20, 129, 17, 142, 19, 139, 17, 141, 16},
            {195, 124, 211, 130, 204, 130, 196, 125, 190, 126},
            {164, 24, 167, 27, 155, 25, 159, 22, 166, 23},
            {198, 43, 194, 42, 186, 43, 188, 39},
            {171, 26, 169, 22, 179, 22},
            {127, 16, 120, 18, 114, 18, 122, 15}
        },
        { // South America
            {224, 275, 217, 278, 210, 275, 209, 267, 215, 255, 211, 256, 217, 235, 219, 207, 208, 199, 197, 179, 200, 175, 198, 174, 200, 168, 206, 162, 205, 153, 216, 145, 217, 152, 220, 146, 224, 149, 236, 149, 246, 158, 257, 162, 259, 170, 271, 175, 280, 176, 289, 180, 291, 185, 283, 196, 278, 214, 265, 220, 262, 227, 252, 239, 243, 238, 246, 244, 235, 248, 235, 252, 230, 252, 233, 255, 225, 261, 229, 264, 222, 271},
            {230, 279, 215, 279, 211, 276, 218, 278, 223, 275}
        },
        { // Africa
            {344, 161, 325, 141, 328, 123, 348, 98, 356, 100, 373, 96, 382, 96, 381, 102, 398, 109, 403, 104, 418, 108, 429, 108, 428, 114, 425, 110, 425, 113, 435, 133, 445, 147, 449, 149, 462, 147, 457, 159, 438, 179, 442, 199, 430, 210, 431, 218, 425, 221, 424, 228, 416, 236, 400, 240, 397, 238, 384, 206, 387, 191, 384, 180, 378, 172, 379, 163, 372, 161, 369, 157},
            {460, 202, 454, 220, 448, 220, 449, 202, 458, 194}
        },
        { // Oceania
            {619, 233, 596, 240, 590, 238, 592, 234, 587, 222, 587, 215, 602, 209, 611, 198, 619, 200, 625, 192, 633, 194, 631, 200, 640, 205, 645, 191, 653, 208, 666, 222, 666, 233, 660, 245, 653, 248, 641, 246, 636, 239, 634, 241, 636, 236, 632, 240, 629, 235},
            {642, 175, 655, 182, 654, 185, 661, 191, 649, 185, 642, 188},
            {693, 262, 706, 251, 708, 253, 706, 258, 699, 263},
            {710, 253, 708, 249, 709, 245, 705, 239, 712, 245, 717, 245},
            {656, 256, 652, 257, 649, 251, 657, 252}
        }
    };
}
