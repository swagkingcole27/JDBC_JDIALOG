import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class MainWindow extends JFrame {
    private JTable table;
    private DefaultTableModel tableModel;
    private static final String DB_URL = "jdbc:sqlite:serwis.db";

    public MainWindow() {
        setTitle("System Rejestracji Usterki w Serwisie (Maven)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 400);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        initDatabase();

        String[] columnNames = {"ID", "Sprzęt", "Koszt naprawy"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        JButton btnAdd = new JButton("Dodaj nowe zgłoszenie");
        btnAdd.addActionListener(e -> {
            RepairDialog dialog = new RepairDialog(this);
            dialog.setVisible(true);
        });

        JPanel panelBottom = new JPanel();
        panelBottom.add(btnAdd);
        add(panelBottom, BorderLayout.SOUTH);

        loadData();
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    private void initDatabase() {
        String sql = "CREATE TABLE IF NOT EXISTS zgloszenia ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "sprzet TEXT, "
                + "koszt_naprawy REAL);";
        try (Connection conn = connect();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Błąd bazy: " + e.getMessage(), "Błąd", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void loadData() {
        tableModel.setRowCount(0);
        String sql = "SELECT id, sprzet, koszt_naprawy FROM zgloszenia";

        try (Connection conn = connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                int id = rs.getInt("id");
                String sprzet = rs.getString("sprzet");
                double koszt = rs.getDouble("koszt_naprawy");
                tableModel.addRow(new Object[]{id, sprzet, koszt});
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Błąd ładowania: " + e.getMessage(), "Błąd", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new MainWindow().setVisible(true);
        });
    }
}