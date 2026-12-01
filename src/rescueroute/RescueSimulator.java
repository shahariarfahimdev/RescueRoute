package rescueroute;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class RescueSimulator extends JFrame {

    String[][] map = {
        {"S","1","1","0","1","1","P","1"},
        {"1","0","1","0","1","0","1","1"},
        {"1","1","2","2","1","1","1","0"},
        {"0","1","0","1","0","1","1","1"},
        {"P","1","1","1","1","G","0","1"},
        {"1","0","2","0","1","1","1","P"},
        {"1","1","1","1","0","1","1","1"},
        {"1","0","1","1","1","1","1","H"}
    };

    int row = 0, col = 0;
    int fuel = 100;
    int rescued = 0;
    int moves = 0;
    int passengers = 0;
    int step = 0;

    boolean paused = false;
    boolean finished = false;

    List<int[]> route = new ArrayList<>();

    Color navy = new Color(20, 28, 42);
    Color panelColor = new Color(30, 41, 59);
    Color blue = new Color(59, 130, 246);

    JLabel status = new JLabel("Ready for mission");
    JLabel fuelLabel = new JLabel("Fuel: 100%");
    JLabel rescueLabel = new JLabel("Rescued: 0/3");
    JLabel moveLabel = new JLabel("Moves: 0");
    JLabel passengerLabel = new JLabel("Passengers: 0");
    JLabel timeLabel = new JLabel("Execution: 0 ms");

    JButton start = new JButton("Start Mission");
    JButton pause = new JButton("Pause");
    JButton reset = new JButton("Reset");

    JComboBox<String> speed = new JComboBox<>(
        new String[]{"Slow", "Medium", "Fast"}
    );

    JProgressBar fuelBar = new JProgressBar(0, 100);

    JTextArea history = new JTextArea();

    javax.swing.Timer timer;

    JPanel board = new JPanel() {

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g;

            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            int size = Math.min(getWidth()/8, getHeight()/8);

            int offsetX = (getWidth() - size*8)/2;
            int offsetY = (getHeight() - size*8)/2;

            for (int r = 0; r < 8; r++) {
                for (int c = 0; c < 8; c++) {

                    int x = offsetX + c*size;
                    int y = offsetY + r*size;

                    String tile = map[r][c];

                    switch (tile) {

                        case "0":
                            g2.setColor(new Color(35,45,60));
                            break;

                        case "2":
                            g2.setColor(new Color(180,130,70));
                            break;

                        default:
                            g2.setColor(new Color(190,200,210));
                    }

                    g2.fillRect(x,y,size,size);

                    g2.setColor(new Color(110,120,135));
                    g2.drawRect(x,y,size,size);

                    // Highlight planned route

                    for (int i = step; i < route.size(); i++) {

                        int[] p = route.get(i);

                        if (p[0] == r && p[1] == c) {

                            g2.setColor(new Color(59,130,246,90));
                            g2.fillRect(x,y,size,size);
                        }
                    }

                    // Blocked buildings

                    if (tile.equals("0")) {

                        g2.setColor(new Color(65,75,90));

                        g2.fillRoundRect(
                            x+8,y+8,size-16,size-16,8,8
                        );

                        g2.setColor(new Color(130,145,160));

                        for (int i=0; i<2; i++)
                            for (int j=0; j<2; j++)
                                g2.fillRect(
                                    x+15+i*size/3,
                                    y+15+j*size/3,
                                    size/6,size/6
                                );
                    }

                    // Stranded civilian

                    if (tile.equals("P")) {

                        g2.setColor(Color.ORANGE);
                        g2.fillOval(x+10,y+10,size-20,size-20);

                        g2.setColor(Color.BLACK);
                        g2.setFont(new Font("Arial",Font.BOLD,13));

                        g2.drawString("SOS",
                            x+size/2-13,y+size/2+5);
                    }

                    // Hospital

                    if (tile.equals("H")) {

                        g2.setColor(Color.WHITE);
                        g2.fillRoundRect(
                            x+8,y+8,size-16,size-16,10,10);

                        g2.setColor(Color.RED);

                        g2.fillRect(
                            x+size/2-5,y+15,10,size-30);

                        g2.fillRect(
                            x+15,y+size/2-5,size-30,10);
                    }

                    // Fuel station

                    if (tile.equals("G")) {

                        g2.setColor(new Color(0,150,120));

                        g2.fillRoundRect(
                            x+8,y+8,size-16,size-16,12,12);

                        g2.setColor(Color.WHITE);

                        g2.drawString("FUEL",
                            x+size/2-16,y+size/2+5);
                    }

                    // Starting base

                    if (tile.equals("S")) {

                        g2.setColor(blue);

                        g2.drawString("BASE",
                            x+size/2-17,y+size/2+5);
                    }
                }
            }

            // Draw rescue vehicle

            int x = offsetX + col*size;
            int y = offsetY + row*size;

            g2.setColor(Color.BLACK);

            g2.fillRoundRect(
                x+8,y+8,size-16,size-16,12,12);

            g2.setColor(Color.WHITE);

            g2.fillRoundRect(
                x+12,y+5,size-24,size-10,10,10);

            g2.setColor(new Color(70,160,220));

            g2.fillRoundRect(
                x+16,y+10,size-32,12,5,5);

            g2.setColor(Color.RED);

            g2.fillRect(
                x+size/2-4,y+size/2-12,8,24);

            g2.fillRect(
                x+size/2-12,y+size/2-4,24,8);

            // Emergency lights

            g2.setColor(Color.RED);
            g2.fillOval(x+15,y+5,8,8);

            g2.setColor(Color.BLUE);
            g2.fillOval(x+size-23,y+5,8,8);
        }
    };

    public RescueSimulator() {

        setTitle("RescueRoute - Emergency Response Simulator");
        setSize(1150, 850);
        setMinimumSize(new Dimension(950,750));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        getContentPane().setBackground(navy);

        JPanel controls = new JPanel(
            new GridLayout(0,1,8,10)
        );

        controls.setBackground(panelColor);
        controls.setPreferredSize(new Dimension(280,700));

        controls.setBorder(
            BorderFactory.createEmptyBorder(20,20,20,20)
        );

        JLabel title = new JLabel("RESCUEROUTE");

        title.setFont(new Font("Arial",Font.BOLD,25));
        title.setForeground(Color.WHITE);

        controls.add(title);

        JLabel subtitle = new JLabel("Emergency Response");

        subtitle.setForeground(Color.LIGHT_GRAY);
        controls.add(subtitle);

        JLabel[] labels = {
            status, fuelLabel, rescueLabel,
            passengerLabel, moveLabel, timeLabel
        };

        for (JLabel label : labels) {
            label.setForeground(Color.WHITE);
            label.setFont(new Font("Arial",Font.PLAIN,14));
        }

        controls.add(status);
        controls.add(fuelLabel);

        fuelBar.setValue(100);
        fuelBar.setStringPainted(true);
        fuelBar.setForeground(new Color(34,197,94));

        controls.add(fuelBar);
        controls.add(rescueLabel);
        controls.add(passengerLabel);
        controls.add(moveLabel);
        controls.add(timeLabel);

        JLabel speedLabel = new JLabel("Animation Speed");
        speedLabel.setForeground(Color.WHITE);

        controls.add(speedLabel);
        controls.add(speed);

        speed.setSelectedIndex(1);

        styleButton(start,new Color(22,163,74));
        styleButton(pause,blue);
        styleButton(reset,new Color(220,38,38));

        controls.add(start);
        controls.add(pause);
        controls.add(reset);

        pause.setEnabled(false);

        board.setBackground(navy);

        history.setEditable(false);
        history.setBackground(new Color(15,23,42));
        history.setForeground(new Color(200,220,240));

        history.setFont(
            new Font("Monospaced",Font.PLAIN,13)
        );

        history.setText("RescueRoute initialized.\n");

        JScrollPane log = new JScrollPane(history);

        log.setPreferredSize(new Dimension(800,150));

        log.setBorder(
            BorderFactory.createTitledBorder("Mission Activity")
        );

        add(controls,BorderLayout.WEST);
        add(board,BorderLayout.CENTER);
        add(log,BorderLayout.SOUTH);

        start.addActionListener(e -> startMission());
        pause.addActionListener(e -> pauseMission());
        reset.addActionListener(e -> resetMission());

        speed.addActionListener(e -> {
            if (timer != null)
                timer.setDelay(getDelay());
        });

        setVisible(true);
    }

    void styleButton(JButton button, Color color) {

        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setFont(new Font("Arial",Font.BOLD,14));

        button.setCursor(
            Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );
    }

    int getDelay() {

        return speed.getSelectedIndex() == 0 ? 700 :
               speed.getSelectedIndex() == 2 ? 100 : 350;
    }

    void startMission() {

        if (finished) return;

        if (timer != null && timer.isRunning()) return;

        start.setEnabled(false);
        pause.setEnabled(true);

        history.append("Mission started.\n");

        timer = new javax.swing.Timer(
            getDelay(), e -> advance()
        );

        timer.start();
    }

    void advance() {

        if (paused || finished) return;

        if (rescued == 3) {

            finishMission(true);
            return;
        }

        if (step >= route.size()) {

            chooseDestination();

            if (route.isEmpty()) {

                finishMission(false);
                return;
            }
        }

        int[] next = route.get(step++);

        int cost = map[next[0]][next[1]].equals("2") ? 3 : 1;

        if (fuel < cost) {

            status.setText("Out of fuel!");
            finishMission(false);
            return;
        }

        String direction =
            next[0] < row ? "UP" :
            next[0] > row ? "DOWN" :
            next[1] < col ? "LEFT" : "RIGHT";

        row = next[0];
        col = next[1];

        moves++;
        fuel -= cost;

        String tile = map[row][col];

        if (tile.equals("P") && passengers == 0) {

            passengers++;
            map[row][col] = "1";

            history.append(
                "Civilian picked up at ("+row+","+col+")\n"
            );

            route.clear();
            step = 0;
        }

        if (tile.equals("H") && passengers > 0) {

            rescued += passengers;
            passengers = 0;

            history.append(
                "Civilian delivered to hospital.\n"
            );

            route.clear();
            step = 0;
        }

        if (tile.equals("G")) {

            fuel = 100;

            history.append("Vehicle refueled.\n");
        }

        history.append(
            "Move "+moves+": "+direction+
            " | Position: ("+row+","+col+")"+
            " | Fuel: "+fuel+"%\n"
        );

        history.setCaretPosition(
            history.getDocument().getLength()
        );

        updateLabels();
        board.repaint();

        if (rescued == 3)
            finishMission(true);
    }

    void chooseDestination() {

        long begin = System.nanoTime();

        route = new ArrayList<>();
        step = 0;

        String target = passengers > 0 ? "H" : "P";

        int best = Integer.MAX_VALUE;

        for (int r=0; r<8; r++) {
            for (int c=0; c<8; c++) {

                if (!map[r][c].equals(target)) continue;

                List<int[]> path =
                    Solution.findPath(map,row,col,r,c);

                if (path.isEmpty()) continue;

                int cost = Solution.pathCost(map,path);

                if (cost < best) {

                    best = cost;
                    route = path;
                }
            }
        }

        // Locate fuel station

        List<int[]> fuelRoute = new ArrayList<>();

        int stationRow = -1;
        int stationCol = -1;

        for (int r=0; r<8; r++) {
            for (int c=0; c<8; c++) {

                if (map[r][c].equals("G")) {

                    stationRow = r;
                    stationCol = c;

                    fuelRoute =
                        Solution.findPath(map,row,col,r,c);
                }
            }
        }

        int fuelCost = Solution.pathCost(map,fuelRoute);

        int reserve = 0;

        if (!route.isEmpty() && stationRow >= 0) {

            int[] destination = route.get(route.size()-1);

            List<int[]> returnToFuel =
                Solution.findPath(
                    map,destination[0],destination[1],
                    stationRow,stationCol
                );

            reserve = Solution.pathCost(map,returnToFuel);
        }

        // Refuel before the next destination if necessary

        if (!route.isEmpty() &&
            fuel < best + reserve &&
            !fuelRoute.isEmpty() &&
            fuel >= fuelCost) {

            route = fuelRoute;
            target = "G";
        }

        double elapsed =
            (System.nanoTime()-begin)/1000000.0;

        timeLabel.setText(
            String.format("Execution: %.3f ms",elapsed)
        );

        status.setText(
            target.equals("P") ? "Searching for civilian" :
            target.equals("H") ? "Driving to hospital" :
                                 "Driving to fuel station"
        );

        history.append("New route calculated.\n");

        board.repaint();
    }

    void pauseMission() {

        if (finished || timer == null) return;

        paused = !paused;

        pause.setText(paused ? "Resume" : "Pause");

        history.append(
            paused ? "Mission paused.\n" :
                     "Mission resumed.\n"
        );
    }

    void updateLabels() {

        fuelLabel.setText("Fuel: "+fuel+"%");
        fuelBar.setValue(fuel);

        fuelBar.setForeground(
            fuel < 25 ? Color.RED :
            fuel < 50 ? Color.ORANGE :
                        new Color(34,197,94)
        );

        rescueLabel.setText("Rescued: "+rescued+"/3");

        passengerLabel.setText(
            "Passengers: "+passengers+"/1"
        );

        moveLabel.setText("Moves: "+moves);
    }

    void finishMission(boolean success) {

        finished = true;

        if (timer != null) timer.stop();

        start.setEnabled(false);
        pause.setEnabled(false);

        status.setText(
            success ? "Mission Complete!" : "Mission Failed"
        );

        history.append(
            success ? "All civilians rescued!\n" :
                      "Unable to complete mission.\n"
        );

        JOptionPane.showMessageDialog(this,

            (success ? "MISSION COMPLETE!" : "MISSION FAILED")+

            "\n\nCivilians rescued: "+rescued+"/3"+
            "\nTotal moves: "+moves+
            "\nRemaining fuel: "+fuel+"%"
        );
    }

    void resetMission() {

        if (timer != null) timer.stop();

        dispose();

        new RescueSimulator();
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(RescueSimulator::new);
    }
}