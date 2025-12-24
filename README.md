# TWINE Cryptography Suite

A Java-based cryptographic application implementing a TWINE-like lightweight block cipher for both text and audio encryption. This project provides a user-friendly GUI interface for secure encryption and decryption operations.

## Features

### 🔐 Text Encryption
- **Secure Text Encryption**: Encrypt and decrypt text messages using TWINE-like cipher
- **Hex Output**: Encrypted data displayed in hexadecimal format
- **Real-time Processing**: Instant encryption/decryption with visual feedback

### 🎵 Audio Encryption
- **Audio File Support**: Encrypt audio files (MP3, WAV, M4A)
- **Steganographic Approach**: Creates noise WAV files while storing encrypted data separately
- **Format Preservation**: Maintains audio duration and properties

### 🛡️ Security Features
- **10-Character Key**: Uses exactly 10 alphabetic characters for encryption
- **TWINE-like Algorithm**: Implements lightweight block cipher operations
- **Secure Operations**: Bit rotation, XOR operations, and key mixing

## Requirements

- **Java**: JDK 8 or higher
- **Operating System**: Windows, macOS, or Linux
- **Memory**: Minimum 512MB RAM
- **Audio Support**: Java Sound API (included in JDK)

## Installation

1. **Clone the repository**:
   ```bash
   git clone https://github.com/dopi95/Twine-Cipher.git
   cd Twine-Cipher
   ```

2. **Compile the Java file**:
   ```bash
   javac TwineTextAudioEncryptor.java
   ```

3. **Run the application**:
   ```bash
   java TwineTextAudioEncryptor
   ```

## Usage

### Text Encryption

1. **Launch the application** and navigate to the "Text Encryption" tab
2. **Enter your 10-character key** (alphabetic characters only)
3. **Type your message** in the "Plaintext Message" area
4. **Click "Encrypt Text"** to generate encrypted hex output
5. **Click "Decrypt Text"** to recover the original message

### Audio Encryption

1. **Navigate to the "Audio Encryption" tab**
2. **Enter your 10-character key** (alphabetic characters only)
3. **Select input audio file** using the "Browse" button
4. **Choose output location** for the encrypted files
5. **Click "Encrypt Audio"** to create:
   - `.enc` file containing encrypted audio data
   - `.wav` file with noise audio (same duration)
6. **Click "Decrypt Audio"** to recover the original audio file

## Algorithm Details

### TWINE-like Cipher Implementation

The application implements a simplified version of the TWINE lightweight block cipher:

```java
// Encryption Process
plainByte = plainByte ^ keyByte;                    // XOR with key
plainByte = ((plainByte << 3) | (plainByte >>> 5)) & 0xFF; // Rotate left 3 bits
plainByte = (plainByte + keyByte + 17) & 0xFF;     // Add key + constant
plainByte = plainByte ^ ((keyByte << 1) & 0xFF);   // XOR with shifted key
```

### Key Features
- **Bit Rotation**: 3-bit left rotation for confusion
- **Key Mixing**: Multiple XOR operations with key variations
- **Constant Addition**: Adds cryptographic strength
- **Byte-level Operations**: Processes data byte by byte

## File Structure

```
Twine-Cipher/
├── TwineTextAudioEncryptor.java    # Main application file
├── TwineTextAudioEncryptor.class   # Compiled Java bytecode
└── README.md                       # Project documentation
```

## Security Considerations

⚠️ **Important Security Notes**:

- This is an **educational implementation** of TWINE-like cipher
- **Not recommended for production use** without proper cryptographic review
- Key should be **kept secret** and **not shared**
- Use **strong, random 10-character keys** for better security
- Audio encryption creates **two files** - keep both secure

## GUI Interface

### Design Features
- **Modern UI**: Clean, professional interface with brown theme
- **Tabbed Layout**: Separate tabs for text and audio encryption
- **File Browsers**: Easy file selection for audio operations
- **Error Handling**: User-friendly error messages and validation
- **Status Feedback**: Success/failure notifications

### Color Scheme
- **Primary Color**: Brown (#8B4513) - representing TWINE theme
- **Accent Color**: Saddle Brown (#A0522D)
- **Background**: Light cream (#FAF8F0)

## Supported Audio Formats

### Input Formats
- **MP3**: MPEG Audio Layer 3
- **WAV**: Waveform Audio File Format
- **M4A**: MPEG-4 Audio

### Output Format
- **Encrypted Data**: `.enc` binary file
- **Noise Audio**: `.wav` file (white noise)

## Error Handling

The application includes comprehensive error handling for:
- **Invalid Keys**: Non-alphabetic or incorrect length keys
- **File Operations**: Missing files, permission issues
- **Audio Processing**: Unsupported formats, corrupted files
- **Encryption/Decryption**: Data corruption, key mismatches

## Disclaimer

This software is provided for **educational purposes only**. The TWINE-like implementation is simplified and should not be used for securing sensitive data in production environments. Always use well-established, peer-reviewed cryptographic libraries for real-world applications.

## Author

**dopi95** - [GitHub Profile](https://github.com/dopi95)

## Acknowledgments

- Inspired by the TWINE lightweight block cipher
- Built with Java Swing for cross-platform compatibility
- Uses Java Sound API for audio processing

---

**⭐ Star this repository if you find it helpful!**