# Sentinel Guardian 2

An automated, life-saving application for the elderly. Its core mechanism detects when a user has fallen and automatically alerts emergency contacts, allowing for rapid medical response.

## Features & Core Functionality
*   **Automatic Fall Detection:** Uses computer vision (Google ML Kit Pose Detection) via the device camera to analyze body posture and identify falls in real-time.
*   **Emergency Alerts:** When a fall is detected, it triggers a countdown and automatically sends an SMS with the location to predefined emergency contacts if not canceled.
*   **Contact Management:** Users can add and manage emergency contacts securely.
*   **Event History:** Logs all detected fall events for future reference and medical consultation.

## Tech Stack
*   **Frontend (Android):** Kotlin, ViewBinding, CameraX, Google ML Kit Pose Detection, Retrofit.
*   **Backend (API):** Python 3.9+, Flask, Flask-SQLAlchemy (SQLite), Flask-JWT-Extended.

---

## ⚙️ Backend Setup (Python)

### 1. Prerequisites
- Install [Python 3.9+](https://www.python.org/downloads/)
- Make sure Python is added to your system PATH.

### 2. Setup Instructions
Open your terminal (PowerShell or Command Prompt) and run the following commands:

```powershell
cd sentinal_guardian2_backend

# 1. Create a fresh virtual environment
python -m venv venv

# 2. Activate the virtual environment
# On Windows:
.\venv\Scripts\activate
# On Mac/Linux:
# source venv/bin/activate

# 3. Install required packages
pip install -r requirements.txt

# 4. Run the server
python app.py
```
*The backend server will start on `http://0.0.0.0:5000` (Accessible on your local network)*

---

## 📱 Frontend Setup (Android Studio)

### 1. Prerequisites
- Install [Android Studio](https://developer.android.com/studio) (Latest stable version is recommended).

### 2. Networking Configuration (CRITICAL)
For the Android app to communicate with your local backend server, you **must** update the IP address.
1. Find your computer's local IPv4 address (e.g., `192.168.1.5`).
2. Open `sentinal_guardian2/app/src/main/java/com/simats/sentinal_guardian2/network/RetrofitClient.kt`.
3. Change the `BASE_URL` to match your IP address: `http://<YOUR-IP>:5000/`.

### 3. Setup Instructions
1. Open Android Studio.
2. Click **Open** and select the `sentinal_guardian2` folder.
3. Let Android Studio configure the project. If you see a banner that says **Gradle files have changed since last project sync**, click **Sync Now**.
4. If it prompts you to update the SDK location (`local.properties`), click **OK** to let Android Studio fix it.
5. In the top menu bar, click **Build > Clean Project**, followed by **Build > Rebuild Project**.

### 4. Running the App
- Connect a physical Android device to the **same WiFi network** as your laptop.
- Click the green **Run (▶)** button at the top of Android Studio (or press `Shift + F10`).

---

## 🧹 Exporting to Another Laptop (Important)
If you need to move this project via a USB drive or ZIP file in the future, **delete these folders first** to save massive amounts of space (they will be regenerated automatically on the new laptop):

- `sentinal_guardian2_backend/venv` (Usually ~50MB+)
- `sentinal_guardian2/.gradle` (Usually ~500MB+)
- `sentinal_guardian2/.idea`
- `sentinal_guardian2/build`
- `sentinal_guardian2/app/build`
