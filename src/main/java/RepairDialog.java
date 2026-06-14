import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class RepairDialog extends JDialog {
    private JTextField txtSprzet;
    private JTextField txtKoszt;
    private MainWindow parent;
    private static final String DB_URL = "jdbc:sqlite:serwis.db";

    public RepairDialog(MainWindow parent) {
        super(parent, "Nowe zgłoszenie", true);
        this.parent = parent;

        setSize(350, 180);
        setLocationRelativeTo(parent);
        setLayout(new GridLayout(3, 2, 10, 10));

        add(new JLabel("  Nazwa sprzętu:"));
        txtSprzet = new JTextField();
        add(txtSprzet);

        add(new JLabel("  Szacowany koszt:"));
        txtKoszt = new JTextField();
        add(txtKoszt);

        JButton btnCancel = new JButton("Anuluj");
        btnCancel.addActionListener(e -> dispose());
        add(btnCancel);

        JButton btnConfirm = new JButton("Zatwierdź");
        btnConfirm.addActionListener(e -> saveToDatabase());
        add(btnConfirm);
    }

    private void saveToDatabase() {
        String sprzet = txtSprzet.getText().trim();
        String kosztStr = txtKoszt.getText().trim();

        if (sprzet.isEmpty() || kosztStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Uzupełnij wszystkie pola!", "Błąd", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double koszt;
        try {
            koszt = Double.parseDouble(kosztStr.replace(",", "."));
            if (koszt < 0) {
                JOptionPane.showMessageDialog(this, "Koszt nie może być ujemny!", "Błąd", JOptionPane.WARNING_MESSAGE);
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Niepoprawny format kosztu!", "Błąd", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String sql = "INSERT INTO zgloszenia(sprzet, koszt_naprawy) VALUES(?, ?)";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, sprzet);
            pstmt.setDouble(2, koszt);
            pstmt.executeUpdate();

            dispose();
            parent.loadData();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Błąd zapisu: " + e.getMessage(), "Błąd", JOptionPane.ERROR_MESSAGE);
        }
    }
}