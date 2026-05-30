# Sentinel Guardian 2

This project contains both the backend API and the frontend Android application for Sentinel Guardian 2.

## Project Structure
- `sentinal_guardian2/` - Android App (Kotlin & Jetpack Compose)
- `sentinal_guardian2_backend/` - Backend API (Python Flask)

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
*The backend server will start on `http://127.0.0.1:5000`*

---

## 📱 Frontend Setup (Android Studio)

### 1. Prerequisites
- Install [Android Studio](https://developer.android.com/studio) (Latest stable version is recommended).

### 2. Setup Instructions
1. Open Android Studio.
2. Click **Open** and select the `sentinal_guardian2` folder.
3. Let Android Studio configure the project. If you see a banner that says **Gradle files have changed since last project sync**, click **Sync Now**.
4. If it prompts you to update the SDK location (`local.properties`), click **OK** to let Android Studio fix it.
5. In the top menu bar, click **Build > Clean Project**, followed by **Build > Rebuild Project**.

### 3. Running the App
- Connect a physical Android device or start an Android Emulator.
- Click the green **Run (▶)** button at the top of Android Studio (or press `Shift + F10`).

---

## 🧹 Exporting to Another Laptop (Important)
If you need to move this project via a USB drive or ZIP file in the future, **delete these folders first** to save massive amounts of space (they will be regenerated automatically on the new laptop):

- `sentinal_guardian2_backend/venv` (Usually ~50MB+)
- `sentinal_guardian2/.gradle` (Usually ~500MB+)
- `sentinal_guardian2/.idea`
- `sentinal_guardian2/build`
- `sentinal_guardian2/app/build`
