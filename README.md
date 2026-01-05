# 🧭 Lost & Found Android App

## 📱 Overview
**Lost & Found Connect** is an Android application that helps reunite people with their lost belongings through community cooperation. Users can report lost items or post found possessions, creating a digital network for property recovery.

## ✨ Features
- **User Authentication** - Secure login and registration system
- **Item Posting** - Report lost items or post found belongings
- **Search & Browse** - View all community listings in a feed
- **Local Storage** - SQLite database for offline accessibility
- **Profile Management** - User account customization

## 🛠️ Technical Stack
- **Language**: Java
- **Database**: SQLite
- **Architecture**: Activity-based with Model-View structure
- **UI**: Programmatic layouts

## 📁 Project Structure
```
app/
├── java/
│   ├── data/DBHelper.java         # Database operations
│   ├── model/                     # Data classes (Item, User)
│   └── activities/                # All activity classes
├── res/
│   ├── layout/                    # XML layouts
│   ├── values/                    # Strings, colors, styles
│   └── drawable/                  # Images and icons
```

## 🚀 Getting Started

### Prerequisites
- Android Studio
- Android SDK
- Java Development Kit

### Installation
1. Clone the repository
2. Open project in Android Studio
3. Build and run on emulator/device

## 🔧 Key Components
- **HomeActivity**: Main feed showing all items
- **PostLostItemActivity**: Post lost items
- **PostFoundItemActivity**: Post found items  
- **LoginActivity**: User authentication
- **DBHelper**: Database management class

## 📊 Database Schema
The app uses SQLite with tables for:
- Users (id, name, email, password)
- Items (id, title, description, type, contact, status)
- Messages (for user communication)
- Reports (for item reporting)

## 🤝 How It Works
1. **Register/Login** to create account
2. **Browse** existing lost/found items
3. **Post** new items with details
4. **Search** for specific items
5. **Connect** with other users

## 📝 License
This project is for educational purposes.

## 🙏 Acknowledgements
- Android Developer Documentation
- SQLite for local database management

---
*Help make communities stronger by returning lost items to their owners!*
