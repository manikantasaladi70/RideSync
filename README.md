# RideSync

Auto-manage Uber, Ola and Rapido driver apps



\# 🚗 RideSync



> Auto-manage your online status across Uber, Ola \& Rapido driver apps



\[!\[Android](https://img.shields.io/badge/Platform-Android-green.svg)](https://android.com)

\[!\[Kotlin](https://img.shields.io/badge/Language-Kotlin-blue.svg)](https://kotlinlang.org)

\[!\[License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

\[!\[Cost](https://img.shields.io/badge/Cost-Free-brightgreen.svg)]()



\---



\## 📱 What is RideSync?



RideSync is an Android background app that solves a real problem faced by drivers who use multiple ride-hailing apps simultaneously.



\*\*The Problem:\*\*

Drivers keep Uber, Ola, and Rapido all online at the same time to maximize earnings. When they accept a ride on one app, the other apps keep sending requests — forcing them to manually cancel those rides. This damages their rating and risks account suspension.



\*\*The Solution:\*\*

RideSync monitors all 3 apps in the background. The moment a ride is accepted on any app, RideSync automatically sets the other apps to offline. When the ride completes, all apps come back online automatically.



\---



\## ✨ Features



\- ✅ \*\*Auto offline\*\* — accepting a ride sets other apps offline in under 2 seconds

\- ✅ \*\*Auto online\*\* — completing a ride brings all apps back online automatically

\- ✅ \*\*Live dashboard\*\* — real-time status of all 3 apps

\- ✅ \*\*Activity log\*\* — timestamped log of all ride events

\- ✅ \*\*Background service\*\* — works with screen off

\- ✅ \*\*Boot safe\*\* — restarts automatically after phone reboot

\- ✅ \*\*Zero cost\*\* — built entirely with free tools



\---



\## 🎥 Demo



| IDLE — All apps online | RIDING — Others offline | COMPLETED — All back online |

|---|---|---|

| 🟢 UBER — Online | 🟢 UBER — Active ride | 🟢 UBER — Online |

| 🟢 OLA — Online | 🔴 OLA — Offline | 🟢 OLA — Online |

| 🟢 RAPIDO — Online | 🔴 RAPIDO — Offline | 🟢 RAPIDO — Online |



\---



\## 🛠️ Tech Stack



| Component | Technology |

|---|---|

| Language | Kotlin |

| UI | Jetpack Compose |

| Background service | ForegroundService |

| Ride detection | NotificationListenerService |

| App control | AccessibilityService |

| State management | StateFlow + Coroutines |

| Min SDK | Android 8.0 (API 26) |



\---



\## 🏗️ Architecture

ridesync/

├── service/

│   ├── RideAccessibilityService.kt    # Watches other apps UI

│   ├── RideNotificationService.kt     # Reads push notifications

│   └── RideForegroundService.kt       # Keeps app alive in background

├── controller/

│   ├── AppStateController.kt          # State machine (IDLE→RIDING→COMPLETED)

│   └── AppController.kt               # Taps offline button in other apps

├── model/

│   └── RideState.kt                   # Ride state enum

├── utils/

│   └── NotificationParser.kt          # Parses Uber/Ola/Rapido notifications

└── ui/

└── MainActivity.kt                # Live dashboard UI



\---



\## 🚀 How it works



1\. \*\*NotificationListenerService\*\* reads push notifications from Uber, Ola and Rapido in real time

2\. \*\*NotificationParser\*\* detects if the notification means a ride was accepted or completed

3\. \*\*AppStateController\*\* updates the state — IDLE → RIDING → COMPLETED

4\. \*\*AccessibilityService\*\* finds and taps the offline button in the other apps automatically

5\. \*\*Dashboard UI\*\* updates live showing which apps are online/offline



\---



\## 📲 Installation



\### Requirements

\- Android 8.0 or higher

\- Uber Driver, Ola Driver, or Rapido Captain installed



\### Steps

1\. Download the APK from \[Releases](../../releases)

2\. Install on your Android phone

3\. Open RideSync

4\. Grant \*\*Notification Access\*\* — Settings → Notification access → RideSync → ON

5\. Grant \*\*Accessibility\*\* — Settings → Accessibility → RideSync → ON

6\. Done — RideSync runs in the background automatically



\---



\## 🧪 Testing



For testing without driver accounts, use the included \*\*MockDriverApp\*\*:



```bash

\# Clone the repo

git clone https://github.com/manikantasaladi70/RideSync.git



\# Open RideSync in Android Studio

\# Run on emulator or device



\# Also run MockDriverApp

\# Tap Accept Ride → switch to RideSync → see others go offline

```



\---



\## 📋 Permissions Required



| Permission | Purpose |

|---|---|

| BIND\_NOTIFICATION\_LISTENER\_SERVICE | Read push notifications from driver apps |

| BIND\_ACCESSIBILITY\_SERVICE | Tap offline button in other apps |

| FOREGROUND\_SERVICE | Stay alive in background |

| RECEIVE\_BOOT\_COMPLETED | Auto-start on phone reboot |



> All permissions are user-granted. No root access required.



\---



\## 🗓️ Sprint Plan



| Sprint | Week | Deliverable |

|---|---|---|

| 1 | Foundation | Project setup, emulator, ADB, foreground service |

| 2 | Detection | NotificationListenerService detecting ride events |

| 3 | Control | AccessibilityService tapping offline buttons |

| 4 | Polish | Dashboard UI, testing, MockDriverApp |



\---



\## 🤝 Contributing



Pull requests are welcome! For major changes, open an issue first.



\---



\## 📄 License



MIT License — free to use, modify and distribute.



\---



\## 👨‍💻 Author



\*\*Manikanta Saladi\*\*

\- GitHub: \[@manikantasaladi70](https://github.com/manikantasaladi70)



\---



⭐ If this helped you, give it a star!

