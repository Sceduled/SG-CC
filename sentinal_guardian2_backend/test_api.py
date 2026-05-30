import requests
import json

base_url = "http://127.0.0.1:5000/api"

print("Starting tests...")
try:
    # 1. Signup
    res = requests.post(f"{base_url}/auth/signup", json={
        "name": "Test User",
        "email": "test@example.com",
        "password": "password123",
        "phone": "1234567890"
    })
    print("Signup:", res.status_code, res.json())
except Exception as e:
    print("Error connecting to server. Make sure it is running. Exception:", e)
    exit(1)

# 2. Login
res = requests.post(f"{base_url}/auth/login", json={
    "email": "test@example.com",
    "password": "password123"
})
print("Login:", res.status_code, res.json())
token = res.json().get('access_token')

headers = {"Authorization": f"Bearer {token}"}

# 3. Profile
res = requests.get(f"{base_url}/profile", headers=headers)
print("Profile:", res.status_code, res.json())

# 4. Contacts
res = requests.post(f"{base_url}/contacts", headers=headers, json={
    "name": "Emergency Contact",
    "phone": "0987654321",
    "relation": "Son"
})
print("Add Contact:", res.status_code, res.json())

res = requests.get(f"{base_url}/contacts", headers=headers)
print("Get Contacts:", res.status_code, res.json())

# 5. History / Alerts
res = requests.post(f"{base_url}/alert/send", headers=headers, json={
    "location_lat": 37.7749,
    "location_lng": -122.4194
})
print("Send Alert:", res.status_code, res.json())

res = requests.get(f"{base_url}/history", headers=headers)
print("Get History:", res.status_code, res.json())
