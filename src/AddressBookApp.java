import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.ArrayList;

/**
 * AddressBookApp.java
 * A simple address book Swing application for UTS.
 * - Uses OOP: Contact class, AddressBookModel class, and AddressBookApp (UI).
 * - Components: JFrame, JPanel, JTextArea, JList, JButton, JTextField, JScrollPane.
 * - Supports add, update, delete, save, load.
 *
 * Save/load implemented using Java object serialization (no external libs).
 *
 * To compile: javac AddressBookApp.java
 * To run:     java AddressBookApp
 */
public class AddressBookApp {

    // ---------- Model classes ----------
    /**
     * Contact: represents one contact entry.
     */
    public static class Contact implements Serializable {
        private static final long serialVersionUID = 1L;
        private String name;
        private String phone;
        private String email;
        private String address;

        public Contact(String name, String phone, String email, String address) {
            this.name = name != null ? name.trim() : "";
            this.phone = phone != null ? phone.trim() : "";
            this.email = email != null ? email.trim() : "";
            this.address = address != null ? address.trim() : "";
        }

        // Getters / setters
        public String getName() { return name; }
        public String getPhone() { return phone; }
        public String getEmail() { return email; }
        public String getAddress() { return address; }
        public void setName(String name) { this.name = name != null ? name.trim() : ""; }
        public void setPhone(String phone) { this.phone = phone != null ? phone.trim() : ""; }
        public void setEmail(String email) { this.email = email != null ? email.trim() : ""; }
        public void setAddress(String address) { this.address = address != null ? address.trim() : ""; }

        @Override
        public String toString() {
            // What appears in the JList
            if (name.isEmpty()) return "(No name)";
            return name;
        }
    }

    /**
     * AddressBookModel: stores contacts and handles save/load.
     */
    public static class AddressBookModel {
        private ArrayList<Contact> contacts = new ArrayList<>();

        public void add(Contact c) { contacts.add(c); }
        public void remove(int index) { contacts.remove(index); }
        public void update(int index, Contact c) { contacts.set(index, c); }
        public Contact get(int index) { return contacts.get(index); }
        public int size() { return contacts.size(); }
        public ArrayList<Contact> all() { return contacts; }
        public void setAll(ArrayList<Contact> list) { contacts = list != null ? list : new ArrayList<>(); }

        // Save to file using serialization
        public void saveToFile(File file) throws IOException {
            try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file))) {
                oos.writeObject(contacts);
            }
        }

        // Load from file using serialization
        @SuppressWarnings("unchecked")
        public void loadFromFile(File file) throws IOException, ClassNotFoundException {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
                Object obj = ois.readObject();
                if (obj instanceof ArrayList) {
                    contacts = (ArrayList<Contact>) obj;
                } else {
                    throw new IOException("Invalid file format.");
                }
            }
        }
    }

    // ---------- UI ----------
    private JFrame frame;
    private DefaultListModel<Contact> listModel;
    private JList<Contact> contactJList;
    private JTextField nameField, phoneField, emailField;
    private JTextArea addressArea;
    private AddressBookModel model;

    public AddressBookApp() {
        model = new AddressBookModel();
        setupUI();
    }

    private void setupUI() {
        // Try to set a platform look and feel for nicer appearance
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        frame = new JFrame("Aplikasi Buku Alamat - UTS");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 520);
        frame.setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(10,10));
        root.setBorder(new EmptyBorder(12,12,12,12));
        frame.setContentPane(root);

        // Left panel: list
        listModel = new DefaultListModel<>();
        contactJList = new JList<>(listModel);
        contactJList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        contactJList.setFixedCellHeight(28);
        contactJList.setFont(new Font("SansSerif", Font.PLAIN, 14));
        JScrollPane listScroll = new JScrollPane(contactJList);
        listScroll.setPreferredSize(new Dimension(260, 400));
        JPanel leftPanel = new JPanel(new BorderLayout(6,6));
        leftPanel.add(new JLabel("Daftar Kontak:"), BorderLayout.NORTH);
        leftPanel.add(listScroll, BorderLayout.CENTER);

        // Buttons under list
        JPanel listButtons = new JPanel(new GridLayout(1, 2, 8, 0));
        JButton btnNew = new JButton("Kontak Baru");
        JButton btnDelete = new JButton("Hapus");
        listButtons.add(btnNew);
        listButtons.add(btnDelete);
        leftPanel.add(listButtons, BorderLayout.SOUTH);

        // Right panel: form + actions
        JPanel rightPanel = new JPanel(new BorderLayout(8,8));
        JPanel form = new JPanel();
        form.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6,6,6,6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Name
        gbc.gridx=0; gbc.gridy=0; gbc.weightx=0;
        form.add(new JLabel("Nama:"), gbc);
        nameField = new JTextField();
        gbc.gridx=1; gbc.gridy=0; gbc.weightx=1;
        form.add(nameField, gbc);

        // Phone
        gbc.gridx=0; gbc.gridy=1; gbc.weightx=0;
        form.add(new JLabel("Telepon:"), gbc);
        phoneField = new JTextField();
        gbc.gridx=1; gbc.gridy=1; gbc.weightx=1;
        form.add(phoneField, gbc);

        // Email
        gbc.gridx=0; gbc.gridy=2; gbc.weightx=0;
        form.add(new JLabel("Email:"), gbc);
        emailField = new JTextField();
        gbc.gridx=1; gbc.gridy=2; gbc.weightx=1;
        form.add(emailField, gbc);

        // Address (textarea)
        gbc.gridx=0; gbc.gridy=3; gbc.weightx=0; gbc.anchor=GridBagConstraints.NORTHWEST;
        form.add(new JLabel("Alamat:"), gbc);
        addressArea = new JTextArea(6, 20);
        addressArea.setLineWrap(true);
        addressArea.setWrapStyleWord(true);
        JScrollPane addrScroll = new JScrollPane(addressArea);
        gbc.gridx=1; gbc.gridy=3; gbc.weightx=1; gbc.fill=GridBagConstraints.BOTH;
        form.add(addrScroll, gbc);

        // Action buttons (Save/Update/Clear)
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton btnAdd = new JButton("Tambah");
        JButton btnUpdate = new JButton("Ubah");
        JButton btnClear = new JButton("Bersihkan");
        actions.add(btnAdd);
        actions.add(btnUpdate);
        actions.add(btnClear);

        rightPanel.add(form, BorderLayout.CENTER);
        rightPanel.add(actions, BorderLayout.SOUTH);

        // Top toolbar for Save/Load and quick info
        JToolBar toolbar = new JToolBar();
        toolbar.setFloatable(false);
        JButton btnSaveFile = new JButton("Simpan (.dat)");
        JButton btnLoadFile = new JButton("Muat (.dat)");
        JButton btnAbout = new JButton("Tentang");
        toolbar.add(btnSaveFile);
        toolbar.add(btnLoadFile);
        toolbar.addSeparator();
        toolbar.add(btnAbout);

        root.add(toolbar, BorderLayout.NORTH);
        root.add(leftPanel, BorderLayout.WEST);
        root.add(rightPanel, BorderLayout.CENTER);

        // ---------- Event handlers ----------
        // When selecting from list, populate form
        contactJList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                Contact c = contactJList.getSelectedValue();
                if (c != null) populateForm(c);
            }
        });

        // New contact button: clear selection and form
        btnNew.addActionListener(e -> {
            contactJList.clearSelection();
            clearForm();
            nameField.requestFocus();
        });

        // Add contact
        btnAdd.addActionListener(e -> {
            String name = nameField.getText();
            if (name.trim().isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Nama tidak boleh kosong.", "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }
            Contact c = new Contact(name, phoneField.getText(), emailField.getText(), addressArea.getText());
            model.add(c);
            listModel.addElement(c);
            contactJList.setSelectedValue(c, true);
        });

        // Update contact
        btnUpdate.addActionListener(e -> {
            int idx = contactJList.getSelectedIndex();
            if (idx == -1) {
                JOptionPane.showMessageDialog(frame, "Pilih kontak yang ingin diubah.", "Info", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            String name = nameField.getText();
            if (name.trim().isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Nama tidak boleh kosong.", "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }
            Contact c = new Contact(name, phoneField.getText(), emailField.getText(), addressArea.getText());
            model.update(idx, c);
            listModel.set(idx, c); // update display
            contactJList.setSelectedIndex(idx);
        });

        // Clear form
        btnClear.addActionListener(e -> {
            contactJList.clearSelection();
            clearForm();
        });

        // Delete contact
        btnDelete.addActionListener(e -> {
            int idx = contactJList.getSelectedIndex();
            if (idx == -1) {
                JOptionPane.showMessageDialog(frame, "Pilih kontak untuk dihapus.", "Info", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            Contact c = listModel.get(idx);
            int confirm = JOptionPane.showConfirmDialog(frame, "Hapus kontak \"" + c.getName() + "\"?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                model.remove(idx);
                listModel.remove(idx);
                clearForm();
            }
        });

        // Save to file
        btnSaveFile.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            fc.setDialogTitle("Simpan data kontak");
            int ret = fc.showSaveDialog(frame);
            if (ret == JFileChooser.APPROVE_OPTION) {
                File f = fc.getSelectedFile();
                // ensure extension .dat
                if (!f.getName().toLowerCase().endsWith(".dat")) {
                    f = new File(f.getParentFile(), f.getName() + ".dat");
                }
                try {
                    // copy model data into an ArrayList and save
                    model.saveToFile(f);
                    JOptionPane.showMessageDialog(frame, "Berhasil menyimpan ke: " + f.getAbsolutePath(), "Sukses", JOptionPane.INFORMATION_MESSAGE);
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(frame, "Gagal menyimpan:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        // Load from file
        btnLoadFile.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            fc.setDialogTitle("Muat data kontak");
            int ret = fc.showOpenDialog(frame);
            if (ret == JFileChooser.APPROVE_OPTION) {
                File f = fc.getSelectedFile();
                try {
                    model.loadFromFile(f);
                    refreshListFromModel();
                    JOptionPane.showMessageDialog(frame, "Berhasil memuat dari: " + f.getAbsolutePath(), "Sukses", JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(frame, "Gagal memuat:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        // About
        btnAbout.addActionListener(e -> {
            String msg = "<html><b>Aplikasi Buku Alamat</b><br>UTS - Implementasi Java Swing & OOP<br><br>"
                    + "Fitur: tambah, ubah, hapus, simpan, muat.<br>"
                    + "Penulis: (Anda dapat menambahkan nama Anda di sini)</html>";
            JOptionPane.showMessageDialog(frame, msg, "Tentang", JOptionPane.INFORMATION_MESSAGE);
        });

        // Double click on list to edit (focus form)
        contactJList.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    Contact c = contactJList.getSelectedValue();
                    if (c != null) {
                        populateForm(c);
                        nameField.requestFocus();
                    }
                }
            }
        });

        // Nice default: add some sample contacts to demonstrate UI
        addSampleContacts();

        frame.setVisible(true);
    }

    private void addSampleContacts() {
        Contact a = new Contact("Adi Wijaya", "08123456789", "adi@example.com", "Jl. Mawar No.10\nKota Contoh");
        Contact b = new Contact("Siti Nur", "08234567890", "siti@example.com", "Jl. Melati No.5\nKecamatan X");
        model.add(a); model.add(b);
        listModel.addElement(a); listModel.addElement(b);
    }

    private void refreshListFromModel() {
        listModel.clear();
        for (Contact c : model.all()) listModel.addElement(c);
        clearForm();
    }

    private void populateForm(Contact c) {
        nameField.setText(c.getName());
        phoneField.setText(c.getPhone());
        emailField.setText(c.getEmail());
        addressArea.setText(c.getAddress());
    }

    private void clearForm() {
        nameField.setText("");
        phoneField.setText("");
        emailField.setText("");
        addressArea.setText("");
    }

    // ---------- Main ----------
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AddressBookApp());
    }
}
