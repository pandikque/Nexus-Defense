package view;

import controller.GameController;
import dao.PlayerDAO;
import dao.ScoreDAO;
import exception.InvalidPlayerException;
import exception.InsufficientCreditsException;
import model.Player;
import model.Score;
import model.Tower;
import util.GameSaveData;
import util.SavedTower;
import util.SaveManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Comparator;
import java.util.Map;
import java.util.HashMap;

public class GameFrame extends JFrame {
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cards = new JPanel(cardLayout);
    private final Map<String, Component> cardViews = new HashMap<>();
    private final PlayerDAO playerDAO = new PlayerDAO();
    private final ScoreDAO scoreDAO = new ScoreDAO();
    private final SaveManager saveManager = new SaveManager();

    private Player currentPlayer;
    private GameController gameController;
    private GamePanel gamePanel;
    private Thread gameThread;
    private volatile boolean running;
    private volatile boolean paused;
    private JComboBox<String> towerBox;
    private JLabel gameStatus;
    private JButton pauseButton;

    private static final Color BG = new Color(10, 17, 30);
    private static final Color PANEL = new Color(19, 31, 49);
    private static final Color CYAN = new Color(65, 220, 230);
    private static final Color TEXT = new Color(225, 237, 248);

    public GameFrame() {
        super("NEXUS DEFENSE");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1120, 760));
        setSize(1240, 820);
        setLocationRelativeTo(null);
        setCard("login", buildLoginPanel());
        setContentPane(cards);
        showCard("login");
    }

    private void showCard(String name) {
        cardLayout.show(cards, name);
        cards.revalidate();
        cards.repaint();
    }

    private void setCard(String name, Component component) {
        Component previous = cardViews.put(name, component);
        if (previous != null) cards.remove(previous);
        cards.add(component, name);
    }

    private JPanel basePanel() {
        JPanel panel = new JPanel(new BorderLayout(18, 18));
        panel.setBackground(BG);
        panel.setBorder(new EmptyBorder(24, 30, 24, 30));
        return panel;
    }

    private JLabel heading(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(TEXT);
        label.setFont(new Font("SansSerif", Font.BOLD, 27));
        return label;
    }

    private JButton actionButton(String text) {
        JButton button = new JButton(text);
        button.setFocusPainted(false);
        button.setFont(new Font("SansSerif", Font.BOLD, 14));
        button.setForeground(Color.BLACK);
        button.setBackground(new Color(28, 117, 145));
        button.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private JTextField textField(int columns) {
        JTextField field = new JTextField(columns);
        field.setFont(new Font("SansSerif", Font.PLAIN, 16));
        field.setBackground(new Color(238, 245, 250));
        field.setForeground(new Color(20, 30, 42));
        return field;
    }

    private JPanel buildLoginPanel() {
        JPanel root = basePanel();
        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setBorder(new EmptyBorder(90, 250, 90, 250));

        JLabel title = heading("NEXUS DEFENSE");
        title.setFont(new Font("SansSerif", Font.BOLD, 42));
        title.setForeground(CYAN);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel subtitle = new JLabel("DEFEND THE CORE • STRATEGY TOWER DEFENSE");
        subtitle.setForeground(new Color(155, 180, 202));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JTextField username = textField(22);
        username.setMaximumSize(new Dimension(380, 42));
        username.setAlignmentX(Component.CENTER_ALIGNMENT);
        username.setToolTipText("Masukkan username profil");

        JButton login = actionButton("MASUK");
        JButton register = actionButton("BUAT PROFIL");
        login.setAlignmentX(Component.CENTER_ALIGNMENT);
        register.setAlignmentX(Component.CENTER_ALIGNMENT);

        login.addActionListener(e -> loginPlayer(username.getText()));
        register.addActionListener(e -> registerPlayer(username.getText()));
        username.addActionListener(e -> loginPlayer(username.getText()));

        center.add(title);
        center.add(Box.createVerticalStrut(10));
        center.add(subtitle);
        center.add(Box.createVerticalStrut(38));
        JLabel userLabel = new JLabel("USERNAME");
        userLabel.setForeground(TEXT);
        userLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        center.add(userLabel);
        center.add(Box.createVerticalStrut(8));
        center.add(username);
        center.add(Box.createVerticalStrut(18));
        center.add(login);
        center.add(Box.createVerticalStrut(10));
        center.add(register);

        JLabel footer = new JLabel("Java Swing  •  Java2D  •  MySQL");
        footer.setForeground(new Color(115, 140, 164));
        footer.setHorizontalAlignment(SwingConstants.CENTER);
        root.add(center, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);
        return root;
    }

    private void loginPlayer(String rawUsername) {
        String username = rawUsername == null ? "" : rawUsername.trim();
        if (username.isEmpty()) {
            showError("Username wajib diisi.");
            return;
        }
        try {
            currentPlayer = playerDAO.findPlayerOrThrow(username);
            showMenu();
        } catch (exception.AppException ex) {
            showError(ex.getMessage());
        }
    }

    private void registerPlayer(String rawUsername) {
        String username = rawUsername == null ? "" : rawUsername.trim();
        if (username.isEmpty() || username.length() > 50) {
            showError("Username wajib diisi dan maksimal 50 karakter.");
            return;
        }
        try {
            if (playerDAO.getPlayerByUsername(username) != null) {
                showError("Username sudah digunakan.");
                return;
            }
            currentPlayer = playerDAO.addPlayer(username);
            if (currentPlayer == null) {
                showError("Profil gagal dibuat.");
                return;
            }
            showMenu();
        } catch (SQLException ex) {
            showError("Profil gagal dibuat. Pastikan database aktif.\n" + ex.getMessage());
        }
    }

    private void showMenu() {
        JPanel root = basePanel();
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(heading("NEXUS DEFENSE"), BorderLayout.WEST);
        JLabel playerLabel = new JLabel("PLAYER  " + currentPlayer.getUsername());
        playerLabel.setForeground(CYAN);
        playerLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
        top.add(playerLabel, BorderLayout.EAST);

        JPanel menu = new JPanel(new GridLayout(0, 1, 12, 12));
        menu.setOpaque(false);
        menu.setBorder(new EmptyBorder(55, 280, 55, 280));

        JButton play = actionButton("MULAI PERMAINAN");
        JButton continueButton = actionButton("LANJUTKAN SAVE");
        JButton leaderboard = actionButton("LEADERBOARD");
        JButton profiles = actionButton("KELOLA PROFIL");
        JButton logout = actionButton("KELUAR KE LOGIN");

        continueButton.setEnabled(saveManager.hasSave());
        play.addActionListener(e -> chooseDifficultyAndStart());
        continueButton.addActionListener(e -> continueSavedGame());
        leaderboard.addActionListener(e -> showLeaderboard());
        profiles.addActionListener(e -> showProfiles());
        logout.addActionListener(e -> {
            stopGameLoop();
            currentPlayer = null;
            setContentPane(cards);
            cards.removeAll();
            cardViews.clear();
            setCard("login", buildLoginPanel());
            showCard("login");
        });

        menu.add(play);
        menu.add(continueButton);
        menu.add(leaderboard);
        menu.add(profiles);
        menu.add(logout);
        root.add(top, BorderLayout.NORTH);
        root.add(menu, BorderLayout.CENTER);
        setCard("menu", root);
        showCard("menu");
    }

    private void chooseDifficultyAndStart() {
        String[] levels = {"Easy", "Normal", "Hard"};
        String selected = (String) JOptionPane.showInputDialog(this,
                "Pilih tingkat kesulitan:", "New Game",
                JOptionPane.QUESTION_MESSAGE, null, levels, "Normal");
        if (selected == null) return;
        startNewGame(selected);
    }

    private void startNewGame(String difficulty) {
        stopGameLoop();
        currentPlayer.setScore(0);
        gameController = new GameController(currentPlayer, difficulty);
        buildGameScreen();
        gameController.startGame();
        startGameLoop();
    }

    private void continueSavedGame() {
        try {
            GameSaveData data = saveManager.load();
            if (currentPlayer == null || data.getPlayerId() != currentPlayer.getPlayerId()) {
                showError("Save ini milik profil lain. Masuk dengan profil yang sesuai.");
                return;
            }
            int towerCost = 0;
            for (SavedTower tower : data.getTowers()) {
                switch (tower.getType()) {
                    case "PulseTurret": towerCost += 150; break;
                    case "RocketLauncher": towerCost += 250; break;
                    case "TeslaTower": towerCost += 300; break;
                    case "IceTower": towerCost += 200; break;
                }
            }
            currentPlayer = new Player(data.getPlayerId(), data.getUsername(),
                    data.getCredits() + towerCost);
            currentPlayer.setScore(data.getScore());
            gameController = new GameController(currentPlayer, data.getDifficulty());
            for (SavedTower tower : data.getTowers()) {
                if (!gameController.buyTower(tower.getType(), tower.getX(), tower.getY())) {
                    throw new IOException("Tower dari save tidak dapat dipulihkan.");
                }
            }
            gameController.prepareResume(data.getWave());
            buildGameScreen();
            gameController.startGame();
            startGameLoop();
        } catch (Exception ex) {
            showError("Save game gagal dimuat.\n" + ex.getMessage());
        }
    }

    private void buildGameScreen() {
        JPanel root = basePanel();
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(heading("BATTLE ARENA"), BorderLayout.WEST);
        gameStatus = new JLabel();
        gameStatus.setForeground(CYAN);
        gameStatus.setFont(new Font("SansSerif", Font.BOLD, 15));
        header.add(gameStatus, BorderLayout.EAST);

        gamePanel = new GamePanel(gameController, this::placeSelectedTower);
        JPanel side = new JPanel();
        side.setBackground(PANEL);
        side.setBorder(new EmptyBorder(16, 14, 16, 14));
        side.setPreferredSize(new Dimension(230, 0));
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));

        JLabel towerLabel = new JLabel("TOWER SHOP");
        towerLabel.setForeground(CYAN);
        towerLabel.setFont(new Font("SansSerif", Font.BOLD, 17));
        towerBox = new JComboBox<>(new String[]{
                "PulseTurret - 150", "RocketLauncher - 250",
                "TeslaTower - 300", "IceTower - 200"
        });
        towerBox.setMaximumSize(new Dimension(205, 34));
        JLabel hint = new JLabel("<html><body style='width:180px'>Pilih tower, lalu klik arena untuk memasangnya.</body></html>");
        hint.setForeground(TEXT);
        JButton pause = actionButton("PAUSE");
        pauseButton = pause;
        JButton save = actionButton("SIMPAN GAME");
        JButton back = actionButton("MENU UTAMA");

        pause.addActionListener(e -> togglePause());
        save.addActionListener(e -> saveCurrentGame());
        back.addActionListener(e -> {
            stopGameLoop();
            saveCreditsToDatabase();
            showMenu();
        });

        side.add(towerLabel);
        side.add(Box.createVerticalStrut(12));
        side.add(towerBox);
        side.add(Box.createVerticalStrut(8));
        side.add(hint);
        side.add(Box.createVerticalStrut(24));
        side.add(pause);
        side.add(Box.createVerticalStrut(10));
        side.add(save);
        side.add(Box.createVerticalStrut(10));
        side.add(back);
        side.add(Box.createVerticalGlue());

        JPanel center = new JPanel(new BorderLayout(12, 12));
        center.setOpaque(false);
        center.add(gamePanel, BorderLayout.CENTER);
        center.add(side, BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);
        root.add(center, BorderLayout.CENTER);
        setCard("game", root);
        showCard("game");
        refreshGameStatus();
    }

    private void placeSelectedTower(double x, double y) {
        if (paused || !running) return;
        String selected = (String)towerBox.getSelectedItem();
        if (selected == null) return;
        String type = selected.split(" - ")[0];
        try {
            gameController.getTowerController().buyTowerOrThrow(type, x, y);
            gamePanel.repaint();
            refreshGameStatus();
        } catch (InvalidPlayerException | InsufficientCreditsException ex) {
            showError(ex.getMessage());
        }
    }

    private void togglePause() {
        paused = !paused;
        if (pauseButton != null) pauseButton.setText(paused ? "LANJUT" : "PAUSE");
        if (gamePanel != null) gamePanel.repaint();
    }

    private void startGameLoop() {
        running = true;
        paused = false;
        gameThread = new Thread(() -> {
            long previous = System.nanoTime();
            while (running && !Thread.currentThread().isInterrupted()) {
                if (!paused) {
                    long now = System.nanoTime();
                    double delta = Math.min(0.05, (now - previous) / 1_000_000_000.0);
                    previous = now;
                    gameController.update(delta);
                    if (gamePanel != null) gamePanel.advanceAnimation(delta);
                    SwingUtilities.invokeLater(() -> {
                        if (gamePanel != null) gamePanel.repaint();
                        refreshGameStatus();
                        if (gameController.isGameOver()) finishGame();
                    });
                    if (gameController.isGameOver()) break;
                } else {
                    previous = System.nanoTime();
                }
                try {
                    Thread.sleep(16);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                }
            }
        }, "NexusDefense-GameLoop");
        gameThread.setDaemon(true);
        gameThread.start();
    }

    private void stopGameLoop() {
        running = false;
        if (gameThread != null) {
            gameThread.interrupt();
            gameThread = null;
        }
    }

    private void refreshGameStatus() {
        if (gameStatus == null || gameController == null) return;
        Player p = gameController.getGameManager().getPlayer();
        double hp = gameController.getGameManager().getNexusCore().getHp();
        int wave = gameController.getGameManager().getWaveManager().getCurrentWave();
        Map<String, Integer> counts = gameController.getTowerController().getTowerCounts();
        int towerTotal = counts.values().stream().mapToInt(Integer::intValue).sum();
        gameStatus.setText("WAVE " + wave + "   |   NEXUS " + (int)hp
                + "   |   SCORE " + p.getScore() + "   |   CREDITS " + p.getCredits()
                + "   |   TOWERS " + towerTotal);
    }

    private void finishGame() {
        if (!running) return;
        stopGameLoop();
        saveCreditsToDatabase();
        JOptionPane.showMessageDialog(this,
                "NEXUS DESTROYED\n\nScore: " + currentPlayer.getScore()
                + "\nWave: " + gameController.getGameManager().getWaveManager().getCurrentWave(),
                "GAME OVER", JOptionPane.INFORMATION_MESSAGE);
        showMenu();
    }

    private void saveCreditsToDatabase() {
        try {
            playerDAO.updateCredits(currentPlayer.getPlayerId(), currentPlayer.getCredits());
        } catch (SQLException ex) {
            showError("Kredit gagal diperbarui ke database.\n" + ex.getMessage());
        }
    }

    private void saveCurrentGame() {
        try {
            List<SavedTower> savedTowers = new ArrayList<>();
            for (Tower tower : gameController.getTowerController().getTowers()) {
                savedTowers.add(new SavedTower(tower.getTowerType(), tower.getX(), tower.getY()));
            }
            GameSaveData data = new GameSaveData(currentPlayer.getPlayerId(),
                    currentPlayer.getUsername(), currentPlayer.getCredits(),
                    currentPlayer.getScore(), gameController.getDifficulty(),
                    gameController.getGameManager().getWaveManager().getCurrentWave(),
                    savedTowers);
            saveManager.save(data);
            JOptionPane.showMessageDialog(this, "Progress permainan berhasil disimpan.");
        } catch (IOException ex) {
            showError("Save game gagal.\n" + ex.getMessage());
        }
    }

    private void showLeaderboard() {
        try {
            List<Score> scores = scoreDAO.getLeaderboard();
            scores.sort(Comparator.comparingInt(Score::getScore).reversed());
            String[] columns = {"Rank", "Username", "Score", "Wave", "Tanggal"};
            DefaultTableModel model = new DefaultTableModel(columns, 0) {
                @Override public boolean isCellEditable(int row, int col) { return false; }
            };
            int rank = 1;
            for (Score score : scores) {
                model.addRow(new Object[]{rank++, score.getUsername(), score.getScore(),
                        score.getWaveReached(), score.getCreatedAt()});
            }
            JTable table = new JTable(model);
            table.setRowHeight(26);
            JScrollPane scroll = new JScrollPane(table);
            scroll.setPreferredSize(new Dimension(680, 330));
            JButton export = actionButton("EKSPOR CSV");
            JButton close = actionButton("TUTUP");
            JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            actions.add(export);
            actions.add(close);
            JPanel panel = new JPanel(new BorderLayout(8, 8));
            panel.setBorder(new EmptyBorder(12, 12, 12, 12));
            panel.add(scroll, BorderLayout.CENTER);
            panel.add(actions, BorderLayout.SOUTH);
            JDialog dialog = new JDialog(this, "LEADERBOARD", true);
            dialog.setContentPane(panel);
            dialog.pack();
            dialog.setLocationRelativeTo(this);
            export.addActionListener(e -> exportLeaderboard(scores));
            close.addActionListener(e -> dialog.dispose());
            dialog.setVisible(true);
        } catch (SQLException ex) {
            showError("Leaderboard tidak dapat dimuat.\n" + ex.getMessage());
        }
    }

    private void exportLeaderboard(List<Score> scores) {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("nexus_leaderboard.csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try (FileWriter writer = new FileWriter(chooser.getSelectedFile())) {
            writer.write("rank,username,score,wave_reached,created_at\n");
            int rank = 1;
            for (Score score : scores) {
                writer.write(rank++ + ",\"" + score.getUsername().replace("\"", "\"\"")
                        + "\"," + score.getScore() + "," + score.getWaveReached()
                        + ",\"" + score.getCreatedAt() + "\"\n");
            }
            JOptionPane.showMessageDialog(this, "Leaderboard berhasil diekspor.");
        } catch (IOException ex) {
            showError("Ekspor CSV gagal.\n" + ex.getMessage());
        }
    }

    private void showProfiles() {
        try {
            List<Player> players = playerDAO.getAllPlayers();
            if (players.isEmpty()) {
                showError("Belum ada profil pemain.");
                return;
            }
            JComboBox<Player> combo = new JComboBox<>(players.toArray(new Player[0]));
            combo.setRenderer(new DefaultListCellRenderer() {
                @Override public Component getListCellRendererComponent(JList<?> list, Object value,
                        int index, boolean selected, boolean focus) {
                    super.getListCellRendererComponent(list, value, index, selected, focus);
                    if (value instanceof Player) {
                        Player p = (Player)value;
                        setText(p.getUsername() + "  (ID " + p.getPlayerId() + ")");
                    }
                    return this;
                }
            });
            JTextField newName = textField(18);
            JPanel form = new JPanel(new GridLayout(0, 1, 6, 6));
            form.add(new JLabel("Pilih profil"));
            form.add(combo);
            form.add(new JLabel("Username baru"));
            form.add(newName);
            Object[] options = {"UBAH USERNAME", "HAPUS PROFIL", "TUTUP"};
            int choice = JOptionPane.showOptionDialog(this, form, "KELOLA PROFIL",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, options, options[0]);
            Player selected = (Player)combo.getSelectedItem();
            if (selected == null || choice == 2 || choice == JOptionPane.CLOSED_OPTION) return;
            if (choice == 0) {
                String updated = newName.getText().trim();
                if (updated.isEmpty() || updated.length() > 50) {
                    showError("Username baru wajib diisi (maksimal 50 karakter).");
                    return;
                }
                if (playerDAO.updateUsername(selected.getPlayerId(), updated)) {
                    if (currentPlayer.getPlayerId() == selected.getPlayerId()) {
                        currentPlayer = playerDAO.getPlayerById(selected.getPlayerId());
                    }
                    showInfo("Username berhasil diperbarui.");
                    showMenu();
                }
            } else if (choice == 1) {
                int confirm = JOptionPane.showConfirmDialog(this,
                        "Hapus profil " + selected.getUsername() + " beserta riwayat skornya?",
                        "Konfirmasi", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    playerDAO.deletePlayer(selected.getPlayerId());
                    if (currentPlayer.getPlayerId() == selected.getPlayerId()) {
                        currentPlayer = null;
                        cards.removeAll();
                        cardViews.clear();
                        setCard("login", buildLoginPanel());
                        showCard("login");
                    } else {
                        showInfo("Profil berhasil dihapus.");
                    }
                }
            }
        } catch (SQLException ex) {
            showError("Pengelolaan profil gagal.\n" + ex.getMessage());
        }
    }

    private void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "NEXUS DEFENSE", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "NEXUS DEFENSE", JOptionPane.ERROR_MESSAGE);
    }
}
