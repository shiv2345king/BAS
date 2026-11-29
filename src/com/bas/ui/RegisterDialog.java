package com.bas.ui;

import com.bas.config.AppColors;
import com.bas.dao.UserDAO;
import com.bas.model.User;
import com.bas.ui.components.RoundedButton;
import com.bas.ui.components.RoundedPanel;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/**
 * Registration Dialog for creating new accounts.
 * Supports Sign Up for ALL ROLES:
 * - 🛒 Shopkeeper (POS Billing & Inventory Management)
 * - 📖 Customer (Catalog Browsing & Orders)
 * - 🚚 Vendor (Book Supply & Deliveries)
 */
public class RegisterDialog extends JDialog {

    private final JTextField txtUsername = new JTextField(20);
    private final JPasswordField txtPassword = new JPasswordField(20);
    private final JTextField txtFullName = new JTextField(20);
    private final JTextField txtEmail = new JTextField(20);
    private final JTextField txtPhone = new JTextField(20);

    // Role choices covering all 4 system roles as requested
    private final JComboBox<RoleOption> cmbRole = new JComboBox<>(new RoleOption[]{
            new RoleOption("SHOPKEEPER", "Shopkeeper (POS & Inventory)"),
            new RoleOption("CUSTOMER", "Customer (Buy & Request Books)"),
            new RoleOption("VENDOR", "Vendor / Supplier (Wholesale)")
    });

    private final UserDAO userDAO = new UserDAO();

    public static class RoleOption {
        private final String roleKey;
        private final String displayLabel;

        public RoleOption(String roleKey, String displayLabel) {
            this.roleKey = roleKey;
            this.displayLabel = displayLabel;
        }

        public String getRoleKey() {
            return roleKey;
        }

        @Override
        public String toString() {
            return displayLabel;
        }
    }

    public RegisterDialog(JFrame parent) {
        super(parent, "Register Account - Bookshop Automation System", true);
        setSize(600, 700);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());
        getContentPane().setBackground(AppColors.BEIGE_CANVAS);

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(AppColors.BEIGE_SURFACE);
        headerPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, AppColors.BEIGE_BORDER),
                BorderFactory.createEmptyBorder(18, 24, 18, 24)
        ));

        JLabel title = new JLabel("Create Your Account");
        title.setFont(AppColors.FONT_TITLE);
        title.setForeground(AppColors.ESPRESSO_DARK);

        JLabel sub = new JLabel("Sign up as a Shopkeeper, Customer, or Vendor");
        sub.setFont(AppColors.FONT_SMALL);
        sub.setForeground(AppColors.TEXT_MUTED);

        headerPanel.add(title, BorderLayout.NORTH);
        headerPanel.add(sub, BorderLayout.SOUTH);
        add(headerPanel, BorderLayout.NORTH);

        // Form Card
        RoundedPanel formCard = new RoundedPanel(new GridBagLayout());
        formCard.setBackgroundColor(AppColors.CARD_WHITE);
        formCard.setBorderColor(AppColors.BEIGE_BORDER);
        formCard.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.gridx = 0;
        gbc.gridy = 0;

        addFormField(formCard, gbc, "Select Account Role *:", cmbRole);
        addFormField(formCard, gbc, "Full Name *:", txtFullName);
        addFormField(formCard, gbc, "Username *:", txtUsername);
        addFormField(formCard, gbc, "Password *:", txtPassword);
        addFormField(formCard, gbc, "Email Address:", txtEmail);
        addFormField(formCard, gbc, "Phone Number:", txtPhone);

        JPanel centerWrapper = new JPanel(new BorderLayout());
        centerWrapper.setOpaque(false);
        centerWrapper.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        centerWrapper.add(formCard, BorderLayout.CENTER);
        add(centerWrapper, BorderLayout.CENTER);

        // Footer Buttons
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 14));
        footer.setBackground(AppColors.BEIGE_CANVAS);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, AppColors.BEIGE_BORDER));

        RoundedButton btnCancel = new RoundedButton("Cancel", AppColors.BEIGE_SURFACE, AppColors.BEIGE_BORDER, AppColors.TEXT_DARK);
        btnCancel.addActionListener(e -> dispose());

        RoundedButton btnRegister = new RoundedButton("Create Account", AppColors.BEIGE_PRIMARY, AppColors.BEIGE_PRIMARY_HOVER, AppColors.CARD_WHITE);
        btnRegister.setPreferredSize(new Dimension(176, 46));
        btnRegister.addActionListener(e -> handleRegistration());

        footer.add(btnCancel);
        footer.add(btnRegister);
        add(footer, BorderLayout.SOUTH);
    }

    private void addFormField(JPanel panel, GridBagConstraints gbc, String label, java.awt.Component field) {
        gbc.gridx = 0;
        gbc.weightx = 0.35;
        JLabel lbl = new JLabel(label);
        lbl.setFont(AppColors.FONT_BODY_BOLD);
        lbl.setForeground(AppColors.TEXT_DARK);
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.65;
        if (field instanceof JTextField) {
            ((JTextField) field).setFont(AppColors.FONT_BODY);
            ((JTextField) field).setPreferredSize(new Dimension(264, 41));
            ((JTextField) field).setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(AppColors.BEIGE_BORDER, 1),
                    BorderFactory.createEmptyBorder(4, 8, 4, 8)
            ));
        } else if (field instanceof JComboBox) {
            field.setFont(AppColors.FONT_BODY);
            field.setPreferredSize(new Dimension(264, 41));
        }
        panel.add(field, gbc);
        gbc.gridy++;
    }

    private void handleRegistration() {
        RoleOption selectedRole = (RoleOption) cmbRole.getSelectedItem();
        String role = selectedRole != null ? selectedRole.getRoleKey() : "CUSTOMER";
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();
        String fullName = txtFullName.getText().trim();
        String email = txtEmail.getText().trim();
        String phone = txtPhone.getText().trim();

        if (username.isEmpty() || password.isEmpty() || fullName.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please fill in all mandatory fields (Name, Username, Password).",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        User newUser = new User(0, username, password, fullName, role, email, phone, null);
        boolean success = userDAO.register(newUser);
        if (success) {
            String roleName = role.replace("_", " ");
            JOptionPane.showMessageDialog(this,
                    "Account registered successfully as " + roleName + "!\n"
                            + "Username: " + username + "\n"
                            + "You can now log in immediately with your new credentials.",
                    "Registration Successful", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Username already exists or database constraint failed. Please choose another username.",
                    "Registration Failed", JOptionPane.ERROR_MESSAGE);
        }
    }
}
