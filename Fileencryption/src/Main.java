import javax.swing.*;
import java.io.File;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            //invokelater will make happen all the functions smoothly
            FileChooserUI chooser = new FileChooserUI();
            File file = chooser.chooseFile();
            if (file == null) {
                System.out.println("No file selected.");
                return;
            }

            String[] options = {"Encrypt", "Decrypt", "Cancel"};
            int choice = JOptionPane.showOptionDialog(
                    null,
                    "Selected: " + file.getName() + "\nChoose action:",
                    "Encrypt/Decrypt",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    options,
                    options[0]
            );

            if (choice == 2 || choice == JOptionPane.CLOSED_OPTION) {
                System.out.println("Cancelled.");
                return;
            }

            // Ask password
            JPasswordField pf = new JPasswordField();
            int res = JOptionPane.showConfirmDialog(null, pf, "Enter password", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (res != JOptionPane.OK_OPTION) {
                System.out.println("No password entered. Aborting.");
                return;
            }
            String password = new String(pf.getPassword()); //pf.getPassword will return the password in the char array ,hence we are converting it to the string for the encrytpion and the decryption
            if (password.isEmpty()) {
                System.out.println("Empty password not allowed. Aborting.");
                return;
            }

            try {
                // Read whole file (your FileHandler). OK for small/medium files.
                byte[] data = FileHandler.readFile(file);

                if (choice == 0) { // Encrypt
                    byte[] encrypted = AES.encryptWithPassword(data, password); //it will hold the encrypted byte with the salt, iv, remaining cipher text
                    File out = new File(file.getParent(), "enc_" + file.getName()); //creating a new file for storing the cipher message without affecting the original file
                    FileHandler.writeFile(out, encrypted); //storing the encrypted file in the new file
                    System.out.println("Encrypted -> " + out.getAbsolutePath());
                } else { // Decrypt
                    byte[] decrypted = AES.decryptWithPassword(data, password);
                    File out = new File(file.getParent(), "dec_" + file.getName());
                    FileHandler.writeFile(out, decrypted);
                    System.out.println("Decrypted -> " + out.getAbsolutePath());
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(null, "Operation failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
