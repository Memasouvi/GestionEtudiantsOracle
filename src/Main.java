import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class Main extends JFrame {

    // --- Connexion Oracle (Docker oracle11g / 11g XE) ---
    private static final String DB_URL = "jdbc:oracle:thin:@localhost:1521:XE";
    private static final String DB_USER = "etudiant_app";
    private static final String DB_PASS = "etudiant123";

    private final JTextField txtNom = new JTextField();
    private final JTextField txtPrenom = new JTextField();
    private final JTextField txtEmail = new JTextField();
    private final JTextField txtTelephone = new JTextField();
    private final JTextField txtFiliere = new JTextField();
    private final JTextField txtNote = new JTextField();

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Nom", "Prenom", "Email", "Telephone", "Filiere", "Note", "Resultat", "Date inscription"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    public Main() {
        super("Gestion des Etudiants - Oracle");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 650);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // --- Header ---
        JLabel title = new JLabel("Gestion des Etudiants", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        title.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));

        JLabel subtitle = new JLabel("Enregistrer un etudiant dans Oracle Database puis verifier dans SQL Developer", SwingConstants.CENTER);
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setForeground(new Color(60, 60, 60));

        JPanel header = new JPanel(new GridLayout(2, 1));
        header.add(title);
        header.add(subtitle);
        add(header, BorderLayout.NORTH);

        // --- Form ---
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Informations de l'etudiant"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 8, 6, 8);
        c.fill = GridBagConstraints.HORIZONTAL;

        addField(form, c, 0, 0, "Nom * :", txtNom);
        addField(form, c, 1, 0, "Prenom :", txtPrenom);
        addField(form, c, 0, 1, "Email :", txtEmail);
        addField(form, c, 1, 1, "Telephone :", txtTelephone);
        addField(form, c, 0, 2, "Filiere :", txtFiliere);
        addField(form, c, 1, 2, "Note /20 * :", txtNote);

        // Buttons
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 5));
        JButton btnSave = new JButton("Enregistrer");
        JButton btnRefresh = new JButton("Actualiser");
        JButton btnDelete = new JButton("Supprimer");
        JButton btnClear = new JButton("Vider");

        stylePrimary(btnSave);
        buttons.add(btnSave);
        buttons.add(btnRefresh);
        buttons.add(btnDelete);
        buttons.add(btnClear);

        c.gridx = 0;
        c.gridy = 3;
        c.gridwidth = 4;
        c.anchor = GridBagConstraints.WEST;
        form.add(buttons, c);

        // --- Table ---
        table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createTitledBorder("Liste des etudiants (depuis Oracle)"));

        JPanel center = new JPanel(new BorderLayout(10, 10));
        center.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        center.add(form, BorderLayout.NORTH);
        center.add(scroll, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        // --- Status bar ---
        JLabel status = new JLabel(" Connexion: " + DB_URL + " | Utilisateur: " + DB_USER);
        status.setBorder(BorderFactory.createEmptyBorder(4, 8, 6, 8));
        status.setFont(new Font("SansSerif", Font.PLAIN, 12));
        add(status, BorderLayout.SOUTH);

        // --- Actions ---
        btnSave.addActionListener(e -> enregistrer());
        btnRefresh.addActionListener(e -> chargerEtudiants());
        btnDelete.addActionListener(e -> supprimerSelection());
        btnClear.addActionListener(e -> viderFormulaire());

        // Load data on startup
        chargerEtudiants();
    }

    private void addField(JPanel panel, GridBagConstraints c, int colBlock, int row, String label, JTextField field) {
        int base = colBlock * 2;
        c.gridwidth = 1;
        c.gridy = row;

        c.gridx = base;
        c.weightx = 0;
        panel.add(new JLabel(label), c);

        c.gridx = base + 1;
        c.weightx = 1;
        field.setPreferredSize(new Dimension(220, 28));
        panel.add(field, c);
    }

    private void stylePrimary(JButton btn) {
        btn.setBackground(new Color(33, 115, 70));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
    }

    private Connection getConnection() throws SQLException {
        try {
            Class.forName("oracle.jdbc.OracleDriver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver Oracle introuvable. Verifiez que ojdbc11.jar est dans le dossier lib.", e);
        }
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
    }

    private void chargerEtudiants() {
        model.setRowCount(0);
        String sql = "SELECT id, nom, prenom, email, telephone, filiere, note, resultat, " +
                "TO_CHAR(date_inscription, 'YYYY-MM-DD HH24:MI:SS') AS dt " +
                "FROM etudiant ORDER BY id DESC";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("nom"),
                        rs.getString("prenom"),
                        rs.getString("email"),
                        rs.getString("telephone"),
                        rs.getString("filiere"),
                        rs.getBigDecimal("note"),
                        rs.getString("resultat"),
                        rs.getString("dt")
                });
            }
        } catch (Exception ex) {
            showError("Erreur lors du chargement des etudiants", ex);
        }
    }

    private void enregistrer() {
        String nom = txtNom.getText().trim();
        String prenom = txtPrenom.getText().trim();
        String email = txtEmail.getText().trim();
        String telephone = txtTelephone.getText().trim();
        String filiere = txtFiliere.getText().trim();
        String noteStr = txtNote.getText().trim();

        if (nom.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Le nom est obligatoire.", "Validation", JOptionPane.WARNING_MESSAGE);
            txtNom.requestFocus();
            return;
        }

        double note;
        try {
            note = Double.parseDouble(noteStr.replace(',', '.'));
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "La note doit etre un nombre (ex: 12.5).", "Validation", JOptionPane.WARNING_MESSAGE);
            txtNote.requestFocus();
            return;
        }
        if (note < 0 || note > 20) {
            JOptionPane.showMessageDialog(this, "La note doit etre entre 0 et 20.", "Validation", JOptionPane.WARNING_MESSAGE);
            txtNote.requestFocus();
            return;
        }

        String resultat = (note >= 10.0) ? "Admis" : "Ajourne";

        String sql = "INSERT INTO etudiant (nom, prenom, email, telephone, filiere, note, resultat) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nom);
            ps.setString(2, prenom.isEmpty() ? null : prenom);
            ps.setString(3, email.isEmpty() ? null : email);
            ps.setString(4, telephone.isEmpty() ? null : telephone);
            ps.setString(5, filiere.isEmpty() ? null : filiere);
            ps.setDouble(6, note);
            ps.setString(7, resultat);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                JOptionPane.showMessageDialog(this,
                        "Etudiant enregistre avec succes dans Oracle.\n\n" +
                                "Nom: " + nom + " " + prenom + "\n" +
                                "Note: " + note + "/20\n" +
                                "Resultat: " + resultat,
                        "Succes", JOptionPane.INFORMATION_MESSAGE);
                viderFormulaire();
                chargerEtudiants();
            }
        } catch (Exception ex) {
            showError("Erreur lors de l'enregistrement dans Oracle", ex);
        }
    }

    private void supprimerSelection() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Selectionnez un etudiant dans le tableau.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        Object idObj = model.getValueAt(row, 0);
        String nom = String.valueOf(model.getValueAt(row, 1));
        String prenom = String.valueOf(model.getValueAt(row, 2));

        int confirm = JOptionPane.showConfirmDialog(this,
                "Supprimer l'etudiant: " + nom + " " + prenom + " (ID=" + idObj + ") ?",
                "Confirmation", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String sql = "DELETE FROM etudiant WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, Integer.parseInt(String.valueOf(idObj)));
            ps.executeUpdate();
            chargerEtudiants();
            JOptionPane.showMessageDialog(this, "Etudiant supprime.", "Succes", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            showError("Erreur lors de la suppression", ex);
        }
    }

    private void viderFormulaire() {
        txtNom.setText("");
        txtPrenom.setText("");
        txtEmail.setText("");
        txtTelephone.setText("");
        txtFiliere.setText("");
        txtNote.setText("");
        txtNom.requestFocus();
    }

    private void showError(String message, Exception ex) {
        ex.printStackTrace();
        String details = ex.getMessage();
        if (ex.getCause() != null && ex.getCause().getMessage() != null) {
            details += "\nCause: " + ex.getCause().getMessage();
        }
        JOptionPane.showMessageDialog(this,
                message + "\n\n" + details,
                "Erreur", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        SwingUtilities.invokeLater(() -> {
            Main app = new Main();
            app.setVisible(true);
        });
    }
}
