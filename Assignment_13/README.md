# Assignment 7: UDP Berkeley Socket File Transfer Protocol

This project implements a file transfer system between two machines using **UDP Berkeley Sockets** (`DatagramSocket` and `DatagramPacket` in Java) over wired (Ethernet) or wireless (Wi-Fi) networks.

It specifically **differentiates and categorizes** four types of files:
1. **Script Files** (`.py`, `.sh`, `.js`, `.bat`, etc.)
2. **Text Files** (`.txt`, `.csv`, `.md`, `.log`, `.json`, etc.)
3. **Audio Files** (`.wav`, `.mp3`, `.aac`, etc.)
4. **Video Files** (`.mp4`, `.mkv`, `.avi`, etc.)

---

## 📂 Included Files

| File Name | Category | Description |
| :--- | :--- | :--- |
| `ServerUDP.java` | Program | UDP Server: Listens on UDP port 9876, classifies files, and transmits chunks with Stop-and-Wait ARQ reliability. |
| `ClientUDP.java` | Program | UDP Client: Interactive menu, requests files from server, receives datagrams, saves them with category tags, and provides type-specific previews. |
| `sample_script.py` | **Script** | Sample Python statistical calculation script for testing. |
| `sample_text.txt` | **Text** | Sample formatted text document. |
| `sample_audio.wav` | **Audio** | Sample 16-bit PCM WAV audio file (440 Hz sound wave). |
| `sample_audio.mp3` | **Audio** | Sample MP3 audio track. |
| `sample_video.mp4` | **Video** | Sample MP4 video container stream. |

---

## ⚙️ How Category Differentiation Works

When a file is transferred over UDP:
1. **Server Detection**: The server checks the file extension and tags the metadata packet with the category (`SCRIPT`, `TEXT`, `AUDIO`, `VIDEO`).
2. **Chunked Binary Datagram Transfer**: The file is sliced into 1 KB datagram chunks with sequence indices (`chunkIndex`, `length`, `payload`).
3. **Stop-and-Wait Reliability**: The sender transmits each chunk and waits for an `ACK:<index>` packet from the receiver before proceeding, ensuring zero packet loss over wireless/wired links.
4. **Client-Side Differentiation**:
   - **Script (`.py`, `.sh`, `.js`)**: Saved as `received_script_<name>`, displays language info and formats a syntax preview in the terminal.
   - **Text (`.txt`, `.csv`, `.md`)**: Saved as `received_text_<name>`, displays word/character statistics and prints a console preview.
   - **Audio (`.wav`, `.mp3`)**: Saved as `received_audio_<name>`, verifies binary PCM/MP3 waveform preservation, and confirms playback readiness in VLC/Media Player.
   - **Video (`.mp4`, `.mkv`)**: Saved as `received_video_<name>`, verifies MP4 video stream reconstruction with 100% container integrity.

---

## 🚀 How to Run

### Option A: Running on a Single Machine (Localhost)

1. Open **Terminal 1** (Server):
   ```bash
   javac ServerUDP.java ClientUDP.java
   java ServerUDP
   ```
2. Open **Terminal 2** (Client):
   ```bash
   java ClientUDP
   ```
3. Press Enter to use the default Server IP (`127.0.0.1`) and port (`9876`).
4. Select options `1` to `4` from the menu to transfer Script, Text, Audio, and Video files.

---

### Option B: Running Between Two Separate Machines (Wired / Wireless LAN)

1. **Find Server Machine IP**:
   - On Windows: Run `ipconfig` in Command Prompt (look for *IPv4 Address* under Ethernet or Wi-Fi, e.g. `192.168.1.15`).
   - On Linux/Mac: Run `ifconfig` or `ip a`.
2. **On Machine 1 (Server)**:
   ```bash
   java ServerUDP
   ```
   *(Ensure Windows Firewall allows incoming UDP traffic on port 9876 if prompted)*.
3. **On Machine 2 (Client)**:
   ```bash
   java ClientUDP
   ```
4. When prompted by the client:
   - Enter the Server Machine's IP (e.g. `192.168.1.15`).
   - Enter port `9876`.
5. Select any file from the menu to initiate UDP transfer across the network.
