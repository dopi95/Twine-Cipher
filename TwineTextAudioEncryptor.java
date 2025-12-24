import java.io.*;
import java.security.SecureRandom;
import javax.sound.sampled.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.nio.charset.StandardCharsets;

public class TwineTextAudioEncryptor {

    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeLater(() -> createGUI());
    }

    private static void createGUI() {
        JFrame frame = new JFrame("TWINE Cryptography Suite");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.getContentPane().setBackground(new Color(240, 248, 255));

        // Custom colors matching ECC style
        Color primaryColor = new Color(139, 69, 19); // Brown theme for Twine
        Color accentColor = new Color(160, 82, 45);
        Color bgColor = new Color(250, 248, 240);
        
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setBackground(bgColor);
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 12));

        // Text Tab
        JPanel textPanel = createTextPanel(frame, primaryColor, accentColor, bgColor);
        
        // Audio Tab
        JPanel audioPanel = createAudioPanel(frame, primaryColor, accentColor, bgColor);

        tabbedPane.addTab("Text Encryption", textPanel);
        tabbedPane.addTab("Audio Encryption", audioPanel);

        // Header Panel
        JPanel headerPanel = new JPanel(new BorderLayout(10, 10));
        headerPanel.setBackground(primaryColor);
        headerPanel.setBorder(new EmptyBorder(12, 15, 12, 15));
        
        JLabel titleLabel = new JLabel("TWINE Cryptography Suite");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(Color.WHITE);
        
        JLabel statusLabel = new JLabel("Lightweight Block Cipher | 10-Character Key Required");
        statusLabel.setFont(new Font("Consolas", Font.PLAIN, 11));
        statusLabel.setForeground(new Color(220, 220, 220));
        
        JPanel leftHeader = new JPanel(new BorderLayout());
        leftHeader.setBackground(primaryColor);
        leftHeader.add(titleLabel, BorderLayout.NORTH);
        leftHeader.add(statusLabel, BorderLayout.SOUTH);
        
        headerPanel.add(leftHeader, BorderLayout.CENTER);

        frame.add(headerPanel, BorderLayout.NORTH);
        frame.add(tabbedPane, BorderLayout.CENTER);

        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private static JPanel createTextPanel(JFrame frame, Color primaryColor, Color accentColor, Color bgColor) {
        JPanel textPanel = new JPanel(new BorderLayout(12, 12));
        textPanel.setBackground(bgColor);
        textPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        // Key input panel
        JPanel keyPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        keyPanel.setBackground(bgColor);
        JLabel keyLabel = new JLabel("10-Character Key:");
        keyLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        keyLabel.setForeground(primaryColor);
        JTextField keyField = new JTextField(15);
        keyField.setFont(new Font("Consolas", Font.PLAIN, 12));
        keyPanel.add(keyLabel);
        keyPanel.add(keyField);
        
        // Text areas
        JTextArea plainArea = new JTextArea(8, 50);
        JTextArea cipherArea = new JTextArea(8, 50);
        setupTextArea(plainArea, primaryColor);
        setupTextArea(cipherArea, primaryColor);

        JPanel textCenter = new JPanel(new GridLayout(2, 1, 12, 12));
        textCenter.setBackground(bgColor);
        
        JPanel topPanel = new JPanel(new BorderLayout(5, 5));
        topPanel.setBackground(bgColor);
        JLabel plainLabel = new JLabel("Plaintext Message");
        plainLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        plainLabel.setForeground(primaryColor);
        topPanel.add(plainLabel, BorderLayout.NORTH);
        topPanel.add(new JScrollPane(plainArea), BorderLayout.CENTER);
        
        JPanel bottomPanel = new JPanel(new BorderLayout(5, 5));
        bottomPanel.setBackground(bgColor);
        JLabel cipherLabel = new JLabel("Encrypted Data (Hex)");
        cipherLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        cipherLabel.setForeground(primaryColor);
        bottomPanel.add(cipherLabel, BorderLayout.NORTH);
        bottomPanel.add(new JScrollPane(cipherArea), BorderLayout.CENTER);
        
        textCenter.add(topPanel);
        textCenter.add(bottomPanel);

        // Buttons
        JPanel textButtons = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        textButtons.setBackground(bgColor);
        JButton encryptTextBtn = createStyledButton("Encrypt Text", primaryColor);
        JButton decryptTextBtn = createStyledButton("Decrypt Text", accentColor);
        textButtons.add(encryptTextBtn);
        textButtons.add(decryptTextBtn);

        // Event handlers
        encryptTextBtn.addActionListener(e -> {
            String key = keyField.getText().trim();
            if (!key.matches("[a-zA-Z]{10}")) {
                JOptionPane.showMessageDialog(frame, "Please enter exactly 10 letters for the key!", "Invalid Key", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                byte[] keyBytes = key.getBytes(StandardCharsets.UTF_8);
                byte[] textBytes = plainArea.getText().getBytes(StandardCharsets.UTF_8);
                byte[] encrypted = twineEncrypt(textBytes, keyBytes);
                
                StringBuilder sb = new StringBuilder();
                for (byte b : encrypted) {
                    sb.append(String.format("%02X ", b));
                }
                cipherArea.setText(sb.toString().trim());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "Encryption failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        decryptTextBtn.addActionListener(e -> {
            String key = keyField.getText().trim();
            if (!key.matches("[a-zA-Z]{10}")) {
                JOptionPane.showMessageDialog(frame, "Please enter exactly 10 letters for the key!", "Invalid Key", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                String hexText = cipherArea.getText().trim();
                String[] hexArray = hexText.split("\\s+");
                byte[] cipherBytes = new byte[hexArray.length];
                for (int i = 0; i < hexArray.length; i++) {
                    cipherBytes[i] = (byte) Integer.parseInt(hexArray[i], 16);
                }
                
                byte[] keyBytes = key.getBytes(StandardCharsets.UTF_8);
                byte[] decrypted = twineDecrypt(cipherBytes, keyBytes);
                plainArea.setText(new String(decrypted, StandardCharsets.UTF_8));
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "Decryption failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        textPanel.add(keyPanel, BorderLayout.NORTH);
        textPanel.add(textCenter, BorderLayout.CENTER);
        textPanel.add(textButtons, BorderLayout.SOUTH);
        
        return textPanel;
    }

    private static JPanel createAudioPanel(JFrame frame, Color primaryColor, Color accentColor, Color bgColor) {
        JPanel audioPanel = new JPanel(new BorderLayout(12, 12));
        audioPanel.setBackground(bgColor);
        audioPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        // Key input panel
        JPanel keyPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        keyPanel.setBackground(bgColor);
        JLabel keyLabel = new JLabel("10-Character Key:");
        keyLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        keyLabel.setForeground(primaryColor);
        JTextField keyField = new JTextField(15);
        keyField.setFont(new Font("Consolas", Font.PLAIN, 12));
        keyPanel.add(keyLabel);
        keyPanel.add(keyField);
        
        // File selection panel
        JPanel fileCenter = new JPanel(new GridBagLayout());
        fileCenter.setBackground(bgColor);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        JLabel inputLabel = new JLabel("Input Audio File:");
        inputLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        inputLabel.setForeground(primaryColor);
        JTextField inputField = new JTextField(30);
        inputField.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        JButton browseInputBtn = createStyledButton("Browse", primaryColor);
        
        JLabel outputLabel = new JLabel("Output File:");
        outputLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        outputLabel.setForeground(primaryColor);
        JTextField outputField = new JTextField(30);
        outputField.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        JButton browseOutputBtn = createStyledButton("Browse", primaryColor);

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        fileCenter.add(inputLabel, gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        fileCenter.add(inputField, gbc);
        gbc.gridx = 2; gbc.weightx = 0;
        fileCenter.add(browseInputBtn, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        fileCenter.add(outputLabel, gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        fileCenter.add(outputField, gbc);
        gbc.gridx = 2; gbc.weightx = 0;
        fileCenter.add(browseOutputBtn, gbc);

        // Buttons
        JPanel audioButtons = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        audioButtons.setBackground(bgColor);
        JButton encryptAudioBtn = createStyledButton("Encrypt Audio", primaryColor);
        JButton decryptAudioBtn = createStyledButton("Decrypt Audio", accentColor);
        audioButtons.add(encryptAudioBtn);
        audioButtons.add(decryptAudioBtn);

        // Event handlers
        browseInputBtn.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setFileFilter(new FileNameExtensionFilter("Audio Files", "mp3", "wav", "m4a"));
            if (chooser.showOpenDialog(frame) == JFileChooser.APPROVE_OPTION) {
                inputField.setText(chooser.getSelectedFile().getAbsolutePath());
            }
        });

        browseOutputBtn.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            if (chooser.showSaveDialog(frame) == JFileChooser.APPROVE_OPTION) {
                outputField.setText(chooser.getSelectedFile().getAbsolutePath());
            }
        });

        encryptAudioBtn.addActionListener(e -> {
            String key = keyField.getText().trim();
            if (!key.matches("[a-zA-Z]{10}")) {
                JOptionPane.showMessageDialog(frame, "Please enter exactly 10 letters for the key!", "Invalid Key", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                encryptAudioGUI(inputField.getText(), outputField.getText(), key.getBytes(StandardCharsets.UTF_8));
                JOptionPane.showMessageDialog(frame, "Audio encrypted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "Audio encryption failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        decryptAudioBtn.addActionListener(e -> {
            String key = keyField.getText().trim();
            if (!key.matches("[a-zA-Z]{10}")) {
                JOptionPane.showMessageDialog(frame, "Please enter exactly 10 letters for the key!", "Invalid Key", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                decryptAudioGUI(inputField.getText(), outputField.getText(), key.getBytes(StandardCharsets.UTF_8));
                JOptionPane.showMessageDialog(frame, "Audio decrypted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "Audio decryption failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        audioPanel.add(keyPanel, BorderLayout.NORTH);
        audioPanel.add(fileCenter, BorderLayout.CENTER);
        audioPanel.add(audioButtons, BorderLayout.SOUTH);
        
        return audioPanel;
    }

    private static void setupTextArea(JTextArea textArea, Color primaryColor) {
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        textArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(primaryColor, 1),
            BorderFactory.createEmptyBorder(8, 8, 8, 8)));
    }

    private static JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createRaisedBevelBorder(),
            BorderFactory.createEmptyBorder(8, 16, 8, 16)));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    // GUI-specific audio encryption methods
    private static void encryptAudioGUI(String inputPath, String outputPath, byte[] key) throws Exception {
        File audioFile = new File(inputPath);
        if (!audioFile.exists()) {
            throw new IOException("Audio file not found!");
        }

        byte[] audioBytes = readAllBytes(audioFile);
        byte[] encryptedOriginal = twineEncrypt(audioBytes, key);
        
        // Save encrypted original to .enc file
        FileOutputStream encFos = new FileOutputStream(outputPath + ".enc");
        encFos.write(encryptedOriginal);
        encFos.close();

        // Create noise WAV file
        double durationSeconds = getAudioDuration(audioFile);
        createNoiseWav(outputPath, durationSeconds);
    }

    private static void decryptAudioGUI(String inputPath, String outputPath, byte[] key) throws Exception {
        File encFile = new File(inputPath + ".enc");
        if (!encFile.exists()) {
            throw new IOException("Encrypted data file (.enc) not found!");
        }

        byte[] encryptedOriginal = readAllBytes(encFile);
        byte[] decryptedAudio = twineDecrypt(encryptedOriginal, key);
        
        FileOutputStream fos = new FileOutputStream(outputPath);
        fos.write(decryptedAudio);
        fos.close();
    }



    private static double getAudioDuration(File audioFile) {
        try {
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(audioFile);
            AudioFormat format = audioStream.getFormat();
            long frames = audioStream.getFrameLength();
            double durationInSeconds = (frames + 0.0) / format.getFrameRate();
            audioStream.close();
            return durationInSeconds;
        } catch (Exception e) {
            // For unsupported formats, estimate from file size
            long fileSize = audioFile.length();
            // Estimate: MP3 ~128kbps = ~16KB/sec
            return Math.max(20.0, fileSize / 16000.0);
        }
    }
    
    private static void createNoiseWav(String outputPath, double durationSeconds) throws Exception {
        int sampleRate = 44100;
        int bitsPerSample = 16;
        int channels = 2;
        int frameSize = channels * bitsPerSample / 8;
        int numFrames = (int) (sampleRate * durationSeconds);
        
        // Generate white noise for shhh sound
        byte[] noiseData = new byte[numFrames * frameSize];
        new SecureRandom().nextBytes(noiseData);
        
        // Create audio format
        AudioFormat format = new AudioFormat(sampleRate, bitsPerSample, channels, true, false);
        
        // Write WAV file
        ByteArrayInputStream noiseStream = new ByteArrayInputStream(noiseData);
        AudioInputStream audioStream = new AudioInputStream(noiseStream, format, numFrames);
        AudioSystem.write(audioStream, AudioFileFormat.Type.WAVE, new File(outputPath));
        audioStream.close();
    }

    // ==================== TWINE-LIKE ENCRYPT/DECRYPT ====================
    private static byte[] twineEncrypt(byte[] data, byte[] key) {
        byte[] output = new byte[data.length];
        for (int i = 0; i < data.length; i++) {
            int plainByte = data[i] & 0xFF;
            int keyByte = key[i % key.length] & 0xFF;
            
            // TWINE-like operations with proper mixing
            plainByte = plainByte ^ keyByte;
            plainByte = ((plainByte << 3) | (plainByte >>> 5)) & 0xFF; // rotate left 3
            plainByte = (plainByte + keyByte + 17) & 0xFF; // add key + constant
            plainByte = plainByte ^ ((keyByte << 1) & 0xFF); // XOR with shifted key
            
            output[i] = (byte) plainByte;
        }
        return output;
    }

    private static byte[] twineDecrypt(byte[] data, byte[] key) {
        byte[] output = new byte[data.length];
        for (int i = 0; i < data.length; i++) {
            int cipherByte = data[i] & 0xFF;
            int keyByte = key[i % key.length] & 0xFF;
            
            // Reverse TWINE operations
            cipherByte = cipherByte ^ ((keyByte << 1) & 0xFF); // reverse XOR with shifted key
            cipherByte = (cipherByte - keyByte - 17) & 0xFF; // subtract key + constant
            cipherByte = ((cipherByte >>> 3) | (cipherByte << 5)) & 0xFF; // rotate right 3
            cipherByte = cipherByte ^ keyByte; // reverse initial XOR
            
            output[i] = (byte) cipherByte;
        }
        return output;
    }



    // Utility to read all bytes from a file
    private static byte[] readAllBytes(File file) throws IOException {
        FileInputStream fis = new FileInputStream(file);
        byte[] bytes = fis.readAllBytes();
        fis.close();
        return bytes;
    }
}