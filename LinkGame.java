package LinkLink;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;

public class LinkGame extends JFrame implements ActionListener {
    private static final int ROWS = 5;
    private static final int COLS = 10;
    private static final int TYPES = 6;
    private static final int TIME_LIMIT = 60;
    private JButton[][] btnGrid;
    private JLabel timeLabel;
    private JButton resetBtn;
    private Timer timer;
    private int remainingTime;
    private JButton firstSelect;
    private int[][] gridData;
    private boolean[][] isEliminated;
    private ImageIcon[] imgIcons = new ImageIcon[6];
    private ImageIcon defaultIcon;
    private int score = 0;
    private JLabel scoreLabel;
    private JButton exitBtn;
    private JButton newGameBtn;
    public LinkGame() {
        setTitle("开心削削乐");
        setSize(850, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        initDefaultIcon();
        loadImages();
        remainingTime = TIME_LIMIT;
        gridData = new int[ROWS][COLS];
        isEliminated = new boolean[ROWS][COLS];
        btnGrid = new JButton[ROWS][COLS];
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        scoreLabel = new JLabel("得分：" + score);
        scoreLabel.setFont(new Font("", Font.BOLD, 16));
        scoreLabel.setForeground(Color.BLUE);
        topPanel.add(scoreLabel);
        timeLabel = new JLabel("剩余时间：" + remainingTime + "秒");
        timeLabel.setFont(new Font("", Font.BOLD, 16));
        timeLabel.setForeground(Color.RED);
        topPanel.add(timeLabel);
        JPanel gamePanel = new JPanel(new GridLayout(ROWS, COLS, 5, 5));
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                JButton btn = new JButton();
                btn.setPreferredSize(new Dimension(70, 70));
                btn.setOpaque(true);
                btn.setContentAreaFilled(true);
                btn.setBorderPainted(true);
                btn.addMouseListener(new MouseAdapter() {
                    public void mouseClicked(MouseEvent e) {
                        handleBtnClick((JButton) e.getSource());
                    }
                });
                btnGrid[r][c] = btn;
                gamePanel.add(btn);
            }
        }
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 50, 10));
        exitBtn = new JButton("退出");
        exitBtn.setFont(new Font("", Font.BOLD, 16));
        exitBtn.setForeground(Color.WHITE);
        exitBtn.setForeground(Color.BLACK);
        exitBtn.addActionListener(this);
        bottomPanel.add(exitBtn);
        resetBtn = new JButton("重列");
        resetBtn.setFont(new Font("", Font.BOLD, 16));
        resetBtn.setForeground(Color.WHITE);
        resetBtn.setForeground(Color.BLACK);
        resetBtn.setPreferredSize(new Dimension(80, 30));
        resetBtn.addActionListener(this);
        bottomPanel.add(resetBtn);
        newGameBtn = new JButton("再来一局");
        newGameBtn.setFont(new Font("", Font.BOLD, 16));
        newGameBtn.setForeground(Color.WHITE);
        newGameBtn.setForeground(Color.BLACK);
        newGameBtn.addActionListener(this);
        bottomPanel.add(newGameBtn);
        add(topPanel, BorderLayout.NORTH);
        add(gamePanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
        newGame();
    }
    private void initDefaultIcon() {
        Image img = new BufferedImage(70, 70, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = (Graphics2D) img.getGraphics();
        g.setColor(Color.RED);
        g.fillRect(0, 0, 70, 70);
        g.setColor(Color.WHITE);
        g.setFont(new Font("", Font.BOLD, 16));
        g.drawString("缺图", 20, 45);
        g.dispose();
        defaultIcon = new ImageIcon(img);
    }
    private void loadImages() {
        try {
            String[] names = {
                    "bear.png", "bird.png", "fox.png",
                    "frog.png", "eagle.png", "ox.png"
            };
            for (int i = 0; i < names.length; i++) {
                java.net.URL url = getClass().getResource(names[i]);
                if (url == null) {
                    JOptionPane.showMessageDialog(this, "找不到图片：" + names[i] + "，显示缺图标识");
                    imgIcons[i] = defaultIcon;
                    continue;
                }
                ImageIcon icon = new ImageIcon(url);
                Image scaledImg = icon.getImage().getScaledInstance(70, 70, Image.SCALE_SMOOTH);
                imgIcons[i] = new ImageIcon(scaledImg);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "图片加载失败：" + e.getMessage());
            java.util.Arrays.fill(imgIcons, defaultIcon);
            e.printStackTrace();
        }
    }
    private void generateRandomLayout() {
        ArrayList<Integer> list = new ArrayList<>();
        int pairs = ROWS * COLS / 2;
        Random random = new Random();
        for (int i = 0; i < pairs; i++) {
            int type = random.nextInt(TYPES) + 1;
            list.add(type);
            list.add(type);
        }
        Collections.shuffle(list);
        int idx = 0;
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                gridData[r][c] = list.get(idx++);
                isEliminated[r][c] = false;
                updateBtnDisplay(r, c);
            }
        }
        firstSelect = null;
    }
    private void newGame() {
        if (timer != null) timer.stop();
        remainingTime = TIME_LIMIT;
        timeLabel.setText("剩余时间：" + remainingTime + "秒");
        score = 0;
        scoreLabel.setText("得分：" + score);
        generateRandomLayout();
        firstSelect = null;
        startTimer();
    }
    private void updateBtnDisplay(int r, int c) {
        JButton btn = btnGrid[r][c];
        btn.setBorder(null);
        if (gridData[r][c] == 0 || isEliminated[r][c]) {
            btn.setIcon(null);
            btn.setBackground(Color.LIGHT_GRAY);
            btn.setEnabled(false);
        } else {
            btn.setIcon(imgIcons[gridData[r][c] - 1]);
            btn.setBackground(Color.WHITE);
            btn.setEnabled(true);
        }
    }
    private void handleBtnClick(JButton btn) {
        int r1 = -1, c1 = -1;
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                if (btnGrid[r][c] == btn) {
                    r1 = r;
                    c1 = c;
                    break;
                }
            }
        }
        if (r1 == -1 || c1 == -1 || isEliminated[r1][c1]) return;
        if (firstSelect == null) {
            firstSelect = btn;
            btn.setBorder(BorderFactory.createLineBorder(Color.RED, 3));
            return;
        }
        int r2 = -1, c2 = -1;
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                if (btnGrid[r][c] == firstSelect) {
                    r2 = r;
                    c2 = c;
                    break;
                }
            }
        }
        if (r1 == r2 && c1 == c2) return;
        if (gridData[r1][c1] == gridData[r2][c2] && isConnectable(r1, c1, r2, c2)) {
            gridData[r1][c1] = 0;
            gridData[r2][c2] = 0;
            isEliminated[r1][c1] = true;
            isEliminated[r2][c2] = true;
            score += 10;
            scoreLabel.setText("得分：" + score);
            updateBtnDisplay(r1, c1);
            updateBtnDisplay(r2, c2);
            boolean allEliminated = true;
            for (int r = 0; r < ROWS; r++) {
                for (int c = 0; c < COLS; c++) {
                    if (!isEliminated[r][c]) {
                        allEliminated = false;
                        break;
                    }
                }
                if (!allEliminated) break;
            }
            if (allEliminated) {
                timer.stop();
                JOptionPane.showMessageDialog(this, "恭喜！全部消除，最终得分：" + score);
                newGame();
            }
        }
        firstSelect.setBorder(null);
        firstSelect = null;
    }
    private boolean isConnectable(int r1, int c1, int r2, int c2) {
        return isDirectConnect(r1, c1, r2, c2) || isOneTurnConnect(r1, c1, r2, c2);
    }
    private boolean isDirectConnect(int r1, int c1, int r2, int c2) {
        if (r1 == r2) {
            for (int c = Math.min(c1, c2) + 1; c < Math.max(c1, c2); c++) {
                if (gridData[r1][c] != 0) return false;
            }
            return true;
        }
        if (c1 == c2) {
            for (int r = Math.min(r1, r2) + 1; r < Math.max(r1, r2); r++) {
                if (gridData[r][c1] != 0) return false;
            }
            return true;
        }
        return false;
    }
    private boolean isOneTurnConnect(int r1, int c1, int r2, int c2) {
        return (gridData[r1][c2] == 0 && isDirectConnect(r1, c1, r1, c2) && isDirectConnect(r1, c2, r2, c2))
                || (gridData[r2][c1] == 0 && isDirectConnect(r1, c1, r2, c1) && isDirectConnect(r2, c1, r2, c2));
    }
    private void startTimer() {
        if (timer != null) timer.stop();
        remainingTime = TIME_LIMIT;
        timer = new Timer(1000, e -> {
            remainingTime--;
            timeLabel.setText("剩余时间：" + remainingTime + "秒");
            if (remainingTime <= 0) {
                timer.stop();
                JOptionPane.showMessageDialog(this, "时间到，游戏结束！最终得分：" + score);
                newGame();
            }
        });
        timer.start();
    }
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == resetBtn) {
            int confirm = JOptionPane.showConfirmDialog(this, "确定重列当前布局吗？", "提示", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                newGame();
            }
        }else if (e.getSource() == newGameBtn) {
            int confirm = JOptionPane.showConfirmDialog(this, "确定开始全新一局吗？", "提示", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                newGame();
            }
        }else if (e.getSource() == exitBtn) {
            int confirm = JOptionPane.showConfirmDialog(this, "确定退出游戏吗？", "提示", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                dispose();
                System.exit(0);
            }
        }
    }
    public static void main(String[] args) {
        new LinkGame().setVisible(true);
    }
}