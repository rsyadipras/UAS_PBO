/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Frontend;

/**
 *
 * @author Risky Adi Prasetya
 */
import Backend.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.PrintStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

public class GameGUI extends JFrame {
    // --- Components untuk Hero ---
    private JTextField txtHeroName, txtHeroHP, txtHeroAP, txtHeroLevel;
    private JComboBox<String> cmbHeroStrategy;
    private JTable heroTable;
    private DefaultTableModel heroTableModel;
    
    // --- Components untuk Enemy ---
    private JTextField txtEnemyName, txtEnemyHP, txtEnemyAP, txtEnemyThreat;
    private JTable enemyTable;
    private DefaultTableModel enemyTableModel;
    
    // --- Components untuk Boss ---
    private JTextField txtBossName, txtBossHP, txtBossAP, txtBossThreat;
    
    // --- Components untuk Skill ---
    private JTextField txtSkillValue;
    private JComboBox<String> cmbSkillType;
    private JTable skillTable;
    private DefaultTableModel skillTableModel;
    
    // --- Components untuk Battle ---
    private JTextArea outputArea;
    private JComboBox<String> cmbBattleHero;
    
    // --- Data Storage ---
    private List<Player> heroList = new ArrayList<>();
    private List<Enemy> enemies = new ArrayList<>();
    private List<Skill> heroSkills = new ArrayList<>();
    
    public GameGUI() {
        setTitle("Kuis GUI - RPG Game Manager");
        setSize(1100, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) { e.printStackTrace(); }

        initComponents();
        initializeDefaultData();
    }

    private void initComponents() {
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        tabbedPane.addTab("Hero Manager", createHeroPanel());
        tabbedPane.addTab("Enemy & Boss", createEnemyPanel());
        tabbedPane.addTab("Skill Manager", createSkillPanel());
        tabbedPane.addTab("Battle Arena", createBattlePanel());
        
        add(tabbedPane);
    }

    // Hero manager
    private JPanel createHeroPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        // Panel Form input
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(createTitledBorder("Create / Edit Hero"));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Input Fields
        addFormRow(formPanel, gbc, 0, "Hero Name:", txtHeroName = new JTextField(15));
        addFormRow(formPanel, gbc, 1, "Max HP:", txtHeroHP = new JTextField(15));
        addFormRow(formPanel, gbc, 2, "Attack Power:", txtHeroAP = new JTextField(15));
        addFormRow(formPanel, gbc, 3, "Level:", txtHeroLevel = new JTextField(15));
        
        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(new JLabel("Strategy:"), gbc);
        gbc.gridx = 1;
        cmbHeroStrategy = new JComboBox<>(new String[]{"LevelScaled(+2/level)", "Fixed"});
        formPanel.add(cmbHeroStrategy, gbc);
        
        // Buttons Panel
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 5));
        JButton btnAdd = new JButton("Save New");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");
        JButton btnClear = new JButton("Clear");
        
        btnAdd.addActionListener(e -> addHero());
        btnUpdate.addActionListener(e -> updateHero());
        btnDelete.addActionListener(e -> deleteHero());
        btnClear.addActionListener(e -> clearHeroForm());
        
        btnPanel.add(btnAdd); btnPanel.add(btnUpdate); btnPanel.add(btnDelete); btnPanel.add(btnClear);
        
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2; 
        formPanel.add(btnPanel, gbc);
        
        // --- RIGHT: TABLE LIST ---
        JPanel listPanel = new JPanel(new BorderLayout(5, 5));
        listPanel.setBorder(createTitledBorder("Hero List"));
        
        heroTableModel = new DefaultTableModel(new String[]{"Name", "HP", "AP", "Lvl", "Strategy"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        heroTable = new JTable(heroTableModel);
        heroTable.setRowHeight(25);
        heroTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) loadSelectedHero();
        });
        
        listPanel.add(new JScrollPane(heroTable), BorderLayout.CENTER);

        // Layout Split
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, formPanel, listPanel);
        splitPane.setDividerLocation(450);
        splitPane.setResizeWeight(0.4);
        
        mainPanel.add(splitPane, BorderLayout.CENTER);
        return mainPanel;
    }

    private JPanel createEnemyPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        // === TOP FORM CONTAINER ===
        JPanel topContainer = new JPanel(new GridLayout(1, 2, 20, 0));

        // ===== MONSTER FORM =====
        // Monster form
        JPanel monsterPanel = new JPanel(new GridBagLayout());
        monsterPanel.setBorder(createTitledBorder("Add Monster"));

        GridBagConstraints gbcM = new GridBagConstraints();
        gbcM.insets = new Insets(5,5,5,5);
        gbcM.fill = GridBagConstraints.HORIZONTAL;
        gbcM.anchor = GridBagConstraints.WEST;

        addFormRow(monsterPanel, gbcM, 0, "Name:", txtEnemyName = new JTextField(10));
        addFormRow(monsterPanel, gbcM, 1, "HP:", txtEnemyHP = new JTextField(10));
        addFormRow(monsterPanel, gbcM, 2, "AP:", txtEnemyAP = new JTextField(10));
        addFormRow(monsterPanel, gbcM, 3, "Threat:", txtEnemyThreat = new JTextField(10));

        JButton btnAddMonster = new JButton("Add Monster");
        gbcM.gridx = 0; gbcM.gridy = 4; gbcM.gridwidth = 2;
        monsterPanel.add(btnAddMonster, gbcM);


        // Boss form
        JPanel bossPanel = new JPanel(new GridBagLayout());
        bossPanel.setBorder(createTitledBorder("Add Boss Monster"));

        GridBagConstraints gbcB = new GridBagConstraints();
        gbcB.insets = new Insets(5,5,5,5);
        gbcB.fill = GridBagConstraints.HORIZONTAL;
        gbcB.anchor = GridBagConstraints.WEST;

        addFormRow(bossPanel, gbcB, 0, "Name:", txtBossName = new JTextField(10));
        addFormRow(bossPanel, gbcB, 1, "HP:", txtBossHP = new JTextField(10));
        addFormRow(bossPanel, gbcB, 2, "AP:", txtBossAP = new JTextField(10));
        addFormRow(bossPanel, gbcB, 3, "Threat:", txtBossThreat = new JTextField(10));

        JButton btnAddBoss = new JButton("Add Boss");
        gbcB.gridx = 0; gbcB.gridy = 4; gbcB.gridwidth = 2;
        bossPanel.add(btnAddBoss, gbcB);

        btnAddBoss.addActionListener(e -> addEnemy(true));

        // Tambahkan kedua panel
        topContainer.add(monsterPanel);
        topContainer.add(bossPanel);

        // ===== TABLE LIST SECTION =====
        JPanel bottomPanel = new JPanel(new BorderLayout(5, 5));
        bottomPanel.setBorder(createTitledBorder("Enemy List"));

        enemyTableModel = new DefaultTableModel(
            new String[]{"Type", "Name", "HP", "AP", "Threat"}, 0
        ) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        enemyTable = new JTable(enemyTableModel);
        enemyTable.setRowHeight(25);
        enemyTable.getSelectionModel().addListSelectionListener(
            e -> { if (!e.getValueIsAdjusting()) loadSelectedEnemy(); }
        );

        JPanel btnBottom = new JPanel(new FlowLayout());
        JButton btnUpdateEnemy = new JButton("Update Selected");
        JButton btnDeleteEnemy = new JButton("Delete Selected");

        btnBottom.add(btnUpdateEnemy);
        btnBottom.add(btnDeleteEnemy);

        btnUpdateEnemy.addActionListener(e -> updateEnemy());
        btnDeleteEnemy.addActionListener(e -> deleteEnemy());

        bottomPanel.add(new JScrollPane(enemyTable), BorderLayout.CENTER);
        bottomPanel.add(btnBottom, BorderLayout.SOUTH);

        // Add ke mainPanel
        mainPanel.add(topContainer, BorderLayout.NORTH);
        mainPanel.add(bottomPanel, BorderLayout.CENTER);

        return mainPanel;
    }


    // Skill Manager
    private JPanel createSkillPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        // Form
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(createTitledBorder("Manage Skills"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8,8,8,8); gbc.fill=GridBagConstraints.HORIZONTAL;
        
        gbc.gridx=0; gbc.gridy=0; formPanel.add(new JLabel("Skill Type:"), gbc);
        gbc.gridx=1; cmbSkillType = new JComboBox<>(new String[]{"PiercingStrike", "HealSkill"}); formPanel.add(cmbSkillType, gbc);
        
        gbc.gridx=0; gbc.gridy=1; formPanel.add(new JLabel("Value:"), gbc);
        gbc.gridx=1; txtSkillValue = new JTextField(15); formPanel.add(txtSkillValue, gbc);
        
        JPanel btnPanel = new JPanel(new FlowLayout());
        JButton btnAdd = new JButton("Add");
        JButton btnUpdate = new JButton("Update");
        JButton btnRemove = new JButton("Remove");
        
        btnAdd.addActionListener(e -> addSkill());
        btnUpdate.addActionListener(e -> updateSkill());
        btnRemove.addActionListener(e -> deleteSkill());
        
        btnPanel.add(btnAdd); btnPanel.add(btnUpdate); btnPanel.add(btnRemove);
        gbc.gridx=0; gbc.gridy=2; gbc.gridwidth=2; formPanel.add(btnPanel, gbc);
        
        // Table
        skillTableModel = new DefaultTableModel(new String[]{"Type", "Value", "Info"}, 0) {
             @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        skillTable = new JTable(skillTableModel);
        skillTable.setRowHeight(25);
        skillTable.getSelectionModel().addListSelectionListener(e -> {
            if(!e.getValueIsAdjusting()) loadSelectedSkill();
        });

        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBorder(createTitledBorder("Skill List"));
        tablePanel.add(new JScrollPane(skillTable), BorderLayout.CENTER);

        mainPanel.add(formPanel, BorderLayout.NORTH);
        mainPanel.add(tablePanel, BorderLayout.CENTER);
        return mainPanel;
    }

    // Battle Panel
    private JPanel createBattlePanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        controlPanel.setBorder(createTitledBorder("Battle Controls"));
        
        controlPanel.add(new JLabel("Select Hero for Battle:"));
        cmbBattleHero = new JComboBox<>();
        cmbBattleHero.setPreferredSize(new Dimension(200, 30));
        controlPanel.add(cmbBattleHero);
        
        JButton btnStart = new JButton("START BATTLE");
        styleButton(btnStart, new Color(52, 152, 219));
        btnStart.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnStart.addActionListener(e -> startBattle());
        
        JButton btnClear = new JButton("Clear Log");
        styleButton(btnClear, new Color(149, 165, 166));
        btnClear.addActionListener(e -> outputArea.setText(""));
        
        controlPanel.add(btnStart);
        controlPanel.add(btnClear);
        
        JPanel outputPanel = new JPanel(new BorderLayout());
        outputPanel.setBorder(createTitledBorder("Battle Output Log"));
        
        outputArea = new JTextArea();
        outputArea.setEditable(false);
        outputArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        outputArea.setBackground(new Color(44, 62, 80)); // Dark Theme
        outputArea.setForeground(new Color(236, 240, 241)); // Light Text
        outputArea.setMargin(new Insets(10, 10, 10, 10));
        
        outputPanel.add(new JScrollPane(outputArea), BorderLayout.CENTER);
        
        mainPanel.add(controlPanel, BorderLayout.NORTH);
        mainPanel.add(outputPanel, BorderLayout.CENTER);
        return mainPanel;
    }

    // --- Helper UI Methods ---
    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String label, Component comp) {
        gbc.gridx = 0; gbc.gridy = row; 
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1; 
        panel.add(comp, gbc);
    }
    
    private void styleButton(JButton btn, Color bg) {
        btn.setBackground(bg);
        btn.setForeground(Color.BLACK);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
    }
    
    private TitledBorder createTitledBorder(String title) {
        return BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(189, 195, 199), 1), 
            title, TitledBorder.LEFT, TitledBorder.TOP, 
            new Font("Segoe UI", Font.BOLD, 14), Color.BLACK
        );
    }

    // Logic CRUD
    private void initializeDefaultData() {
        // Default Hero
        heroList.add(new Player("HeroVipkas", 120, 25, 5, new LevelScaledStrategy(2)));
        refreshHeroTable();
        
        // Default Skills
        heroSkills.add(new HealSkill(15));
        heroSkills.add(new PiercingStrike(1.2));
        refreshSkillTable();
        
        // Default Enemies
        enemies.add(new BossMonster("Dragon", 150, 28, 5, new FixedStrategy()));
        enemies.add(new Monster("Troll", 80, 12, 2, new FixedStrategy()));
        refreshEnemyTable();
        
        outputArea.setText("System Ready. Default Data Loaded.");
    }

    // --- HERO CRUD ---
    private void refreshHeroTable() {
        heroTableModel.setRowCount(0);
        cmbBattleHero.removeAllItems();
        for(Player p : heroList) {
            String strat = (p.getStrategy() instanceof LevelScaledStrategy) ? "LevelScaled" : "Fixed";
            heroTableModel.addRow(new Object[]{p.getName(), p.getMaxHealth(), p.getAttackPower(), p.getLevel(), strat});
            cmbBattleHero.addItem(p.getName());
        }
    }
    
    private void loadSelectedHero() {
        int row = heroTable.getSelectedRow();
        if(row >= 0) {
            Player p = heroList.get(row);
            txtHeroName.setText(p.getName());
            txtHeroHP.setText(String.valueOf(p.getMaxHealth()));
            txtHeroAP.setText(String.valueOf(p.getAttackPower()));
            txtHeroLevel.setText(String.valueOf(p.getLevel()));
            cmbHeroStrategy.setSelectedIndex(p.getStrategy() instanceof LevelScaledStrategy ? 0 : 1);
        }
    }

    private void addHero() {
        try {
            heroList.add(createHeroFromForm());
            refreshHeroTable();
            clearHeroForm();
            JOptionPane.showMessageDialog(this, "Hero Added Successfully!");
        } catch(Exception e) { JOptionPane.showMessageDialog(this, "Invalid Input!", "Error", JOptionPane.ERROR_MESSAGE); }
    }
    
    private void updateHero() {
        int row = heroTable.getSelectedRow();
        if(row >= 0) {
            try {
                heroList.set(row, createHeroFromForm());
                refreshHeroTable();
                JOptionPane.showMessageDialog(this, "Hero Updated!");
            } catch(Exception e) { JOptionPane.showMessageDialog(this, "Invalid Input!", "Error", JOptionPane.ERROR_MESSAGE); }
        } else {
             JOptionPane.showMessageDialog(this, "Select a hero to update!", "Warning", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void deleteHero() {
        int row = heroTable.getSelectedRow();
        if(row >= 0) {
            int confirm = JOptionPane.showConfirmDialog(this, "Delete this hero?", "Confirm", JOptionPane.YES_NO_OPTION);
            if(confirm == JOptionPane.YES_OPTION) {
                heroList.remove(row);
                refreshHeroTable();
                clearHeroForm();
            }
        } else {
             JOptionPane.showMessageDialog(this, "Select a hero to delete!", "Warning", JOptionPane.WARNING_MESSAGE);
        }
    }
    
    private Player createHeroFromForm() {
        String name = txtHeroName.getText();
        int hp = Integer.parseInt(txtHeroHP.getText());
        int ap = Integer.parseInt(txtHeroAP.getText());
        int lvl = Integer.parseInt(txtHeroLevel.getText());
        AttackStrategy strat = cmbHeroStrategy.getSelectedIndex() == 0 ? new LevelScaledStrategy(2) : new FixedStrategy();
        return new Player(name, hp, ap, lvl, strat);
    }
    
    private void clearHeroForm() {
        txtHeroName.setText(""); txtHeroHP.setText(""); txtHeroAP.setText(""); txtHeroLevel.setText("");
        heroTable.clearSelection();
    }

    // --- ENEMY CRUD ---
    private void refreshEnemyTable() {
        enemyTableModel.setRowCount(0);
        for(Enemy e : enemies) {
            String type = (e instanceof BossMonster) ? "Boss" : "Monster";
            enemyTableModel.addRow(new Object[]{type, e.getName(), e.getMaxHealth(), e.getAttackPower(), e.getThreatLevel()});
        }
    }
    
    private void loadSelectedEnemy() {
    int row = enemyTable.getSelectedRow();
    if (row < 0) return;

    Enemy e = enemies.get(row);

    if (e instanceof BossMonster) {
        // isi form boss
        txtBossName.setText(e.getName());
        txtBossHP.setText(String.valueOf(e.getMaxHealth()));
        txtBossAP.setText(String.valueOf(e.getAttackPower()));
        txtBossThreat.setText(String.valueOf(e.getThreatLevel()));

        // kosongkan form monster
        txtEnemyName.setText("");
        txtEnemyHP.setText("");
        txtEnemyAP.setText("");
        txtEnemyThreat.setText("");

    } else {
        // isi form monster
        txtEnemyName.setText(e.getName());
        txtEnemyHP.setText(String.valueOf(e.getMaxHealth()));
        txtEnemyAP.setText(String.valueOf(e.getAttackPower()));
        txtEnemyThreat.setText(String.valueOf(e.getThreatLevel()));

        // kosongkan form boss
        txtBossName.setText("");
        txtBossHP.setText("");
        txtBossAP.setText("");
        txtBossThreat.setText("");
    }
}

    private void addEnemy(boolean isBoss) {
        try {
            String name; int hp, ap, threat;
            if(isBoss) {
                name = txtBossName.getText(); hp = Integer.parseInt(txtBossHP.getText());
                ap = Integer.parseInt(txtBossAP.getText()); threat = Integer.parseInt(txtBossThreat.getText());
                enemies.add(new BossMonster(name, hp, ap, threat, new FixedStrategy()));
                txtBossName.setText(""); txtBossHP.setText(""); txtBossAP.setText(""); txtBossThreat.setText("");
            } else {
                name = txtEnemyName.getText(); hp = Integer.parseInt(txtEnemyHP.getText());
                ap = Integer.parseInt(txtEnemyAP.getText()); threat = Integer.parseInt(txtEnemyThreat.getText());
                enemies.add(new Monster(name, hp, ap, threat, new FixedStrategy()));
                txtEnemyName.setText(""); txtEnemyHP.setText(""); txtEnemyAP.setText(""); txtEnemyThreat.setText("");
            }
            refreshEnemyTable();
        } catch(Exception e) { JOptionPane.showMessageDialog(this, "Invalid Input!"); }
    }
    
    private void updateEnemy() {
        int row = enemyTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select an enemy to update!");
            return;
        }

        Enemy old = enemies.get(row);

        try {
            if (old instanceof BossMonster) {
                // --- update boss ---
                String name = txtBossName.getText();
                int hp = Integer.parseInt(txtBossHP.getText());
                int ap = Integer.parseInt(txtBossAP.getText());
                int threat = Integer.parseInt(txtBossThreat.getText());

                enemies.set(row, new BossMonster(name, hp, ap, threat, new FixedStrategy()));
            } else {
                // --- update monster ---
                String name = txtEnemyName.getText();
                int hp = Integer.parseInt(txtEnemyHP.getText());
                int ap = Integer.parseInt(txtEnemyAP.getText());
                int threat = Integer.parseInt(txtEnemyThreat.getText());

                enemies.set(row, new Monster(name, hp, ap, threat, new FixedStrategy()));
            }

            refreshEnemyTable();
            JOptionPane.showMessageDialog(this, "Enemy updated successfully!");

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, 
                "Invalid input! Please fill the correct form for the selected type.",
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteEnemy() {
        int row = enemyTable.getSelectedRow();
        if(row >= 0) {
            enemies.remove(row);
            refreshEnemyTable();
        }
    }

    // --- SKILL CRUD ---
    private void refreshSkillTable() {
        skillTableModel.setRowCount(0);
        for(Skill s : heroSkills) {
            String type = (s instanceof PiercingStrike) ? "PiercingStrike" : "HealSkill";
            String val = (s instanceof PiercingStrike) ? ""+((PiercingStrike)s).getMultiplier() : ""+((HealSkill)s).amount;
            skillTableModel.addRow(new Object[]{type, val, s.toString()});
        }
    }
    
    private void loadSelectedSkill() {
        int row = skillTable.getSelectedRow();
        if(row >= 0) {
            Skill s = heroSkills.get(row);
            if(s instanceof PiercingStrike) {
                cmbSkillType.setSelectedItem("PiercingStrike");
                txtSkillValue.setText(String.valueOf(((PiercingStrike)s).getMultiplier()));
            } else {
                cmbSkillType.setSelectedItem("HealSkill");
                txtSkillValue.setText(String.valueOf(((HealSkill)s).amount));
            }
        }
    }

    private void addSkill() {
        try {
            heroSkills.add(createSkillFromForm());
            refreshSkillTable();
            txtSkillValue.setText("");
        } catch(Exception e) { JOptionPane.showMessageDialog(this, "Input Error"); }
    }
    
    private void updateSkill() {
        int row = skillTable.getSelectedRow();
        if(row >= 0) {
            try {
                heroSkills.set(row, createSkillFromForm());
                refreshSkillTable();
            } catch(Exception e) { JOptionPane.showMessageDialog(this, "Input Error"); }
        }
    }

    private void deleteSkill() {
        int row = skillTable.getSelectedRow();
        if(row >= 0) {
            heroSkills.remove(row);
            refreshSkillTable();
        }
    }
    
    private Skill createSkillFromForm() {
        String type = (String) cmbSkillType.getSelectedItem();
        double val = Double.parseDouble(txtSkillValue.getText());
        if(type.equals("PiercingStrike")) return new PiercingStrike(val);
        else return new HealSkill((int)val);
    }

    // --- BATTLE LOGIC ---
    private void startBattle() {
        if (heroList.isEmpty() || enemies.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Need at least 1 Hero and 1 Enemy!");
            return;
        }
        int heroIdx = cmbBattleHero.getSelectedIndex();
        if(heroIdx == -1) return;
        
        // Clone hero
        Player source = heroList.get(heroIdx);
        Player battleHero = new Player(source.getName(), source.getMaxHealth(), source.getAttackPower(), source.getLevel(), source.getStrategy());
        for(Skill s : heroSkills) battleHero.addSkill(s);
        
        // Default Effects as per original code requirements
        battleHero.addEffect(new Shield(10, 3));
        battleHero.addEffect(new Regen(8, 4));
        
        List<Character> teamA = new ArrayList<>(); teamA.add(battleHero);
        List<Character> teamB = new ArrayList<>();
        for(Enemy e : enemies) {
            if(e instanceof BossMonster) teamB.add(new BossMonster(e.getName(), e.getMaxHealth(), e.getAttackPower(), e.getThreatLevel(), e.getStrategy()));
            else teamB.add(new Monster(e.getName(), e.getMaxHealth(), e.getAttackPower(), e.getThreatLevel(), e.getStrategy()));
        }
        
        outputArea.setText("");
        BattleOutputCapture capture = new BattleOutputCapture();
        PrintStream oldOut = System.out;
        System.setOut(new PrintStream(capture));
        
        try {
            new Battle(teamA, teamB).run();
            outputArea.setText(capture.getOutput());
        } catch(Exception e) { e.printStackTrace(); }
        finally { System.setOut(oldOut); }
    }
    
    private class BattleOutputCapture extends java.io.OutputStream {
        private StringBuilder sb = new StringBuilder();
        @Override public void write(int b) { sb.append((char) b); }
        public String getOutput() { return sb.toString(); }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch(Exception e){}
            new GameGUI().setVisible(true);
        });
    }
}