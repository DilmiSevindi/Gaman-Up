# 🚌 GamanUp – Smart Bus Booking & Fleet Management System

<p align="center">   <strong>Making Bus Travel Smarter, Easier, and More Connected.</strong> </p>

<p align="center">   A smart transportation solution featuring two native Android applications designed to simplify passenger travel and empower bus operators. </p>

<p align="center">
&#x20; <img src="screenshots/system-architecture.png" alt="GamanUp System Architecture" width="100%">
</p>

---

## 🌟 About the Project

**GamanUp** is a smart bus transportation management system developed to modernize public transportation through digital technology.

The project consists of two interconnected native Android applications that connect passengers and bus operators through a centralized digital platform.

The system aims to make bus travel more convenient by providing digital ticket reservations, route discovery, online payments, and real-time information synchronization.

### 📱 Applications

1. **GamanUp – Passenger Application:** Allows passengers to search for bus routes, explore available trips, reserve seats, track buses, and purchase tickets online.

2. **GamanUp – Bus Owner Application:** Enables bus operators to manage their fleets, publish schedules, monitor passenger reservations, and manage bus information.

---

## 📸 Application Screenshots

Explore the user interfaces and features of the GamanUp Android applications.

### 1. Passenger Mobile Application

A user-friendly application designed to provide passengers with a convenient digital bus booking experience.

| Home Screen                                                                    | Related Routes                                                                  |
|<img src="screenshots/home-screen.png" width="250" alt="Passenger Home Screen"> | <img src="screenshots/home-screen.png" width="250" alt="Passenger Home Screen"> |
|             |              |

| Bus Details | Seat Selection |
| :---------: | :------------: |
|             |                |

| Payment Screen | Booking Confirmation |
| :------------: | :------------------: |
|                |                      |

### 2. Bus Owner Mobile Application

An application that helps bus operators manage their transportation services efficiently.

| Owner Dashboard | Bus Management |
| :-------------: | :------------: |
|                 |                |

| Schedule Management | Booking Management |
| :-----------------: | :----------------: |
|                     |                    |

| Bus Image Management |
| :------------------: |
|                      |

---

## ✨ Key Features

### 👤 Passenger Application

- **User Authentication:** Secure registration, login, and session management using Firebase Authentication.
- **Route Discovery:** Search and explore available bus routes.
- **Google Maps Integration:** Visualize routes and directions using Google Maps SDK and Directions API.
- **Digital Seat Reservation:** Select and reserve available seats.
- **Online Payments:** Purchase bus tickets through the PayHere Payment Gateway.
- **Booking Management:** Access booking information and reservation details.
- **Real-Time Notifications:** Receive booking confirmations and trip-related notifications through Firebase Cloud Messaging.
- **Modern UI:** Enjoy a user-friendly interface built with Material Design 3.

### 🚌 Bus Owner Application

- **Owner Authentication:** Secure bus owner login and access management.
- **Fleet Management:** Register, update, and manage bus information.
- **Schedule Management:** Create and manage bus schedules and timetables.
- **Trip Management:** Manage available routes and active trips.
- **Passenger Booking Management:** View and monitor passenger reservations.
- **Real-Time Synchronization:** Synchronize booking information using Cloud Firestore.
- **Image Uploading:** Upload bus images and related media using Firebase Storage.
- **Image Optimization:** Load and cache images efficiently using Glide.

---

## 🏗️ System Architecture

GamanUp uses a centralized Firebase-based architecture to connect both Android applications with shared cloud services and external integrations.

<p align="center">
&#x20; \<img src="screenshots/system-architecture.png" alt="GamanUp Android System Architecture Diagram" width="100%">
</p>

### Architecture Components

| Component                | Responsibility                               |
| :----------------------- | :------------------------------------------- |
| Passenger Android App    | Route discovery, reservations, and payments  |
| Bus Owner Android App    | Fleet, schedule, and booking management      |
| Firebase Authentication  | User authentication                          |
| Cloud Firestore          | Cloud database and real-time synchronization |
| Firebase Storage         | Bus images and media storage                 |
| Firebase Cloud Messaging | Push notifications                           |
| Google Maps SDK          | Map visualization                            |
| Google Directions API    | Route and direction information              |
| PayHere                  | Online payment processing                    |

---

## 🛠️ Technology Stack

### Android Development

<p>
&#x20; <img src="https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white">
&#x20; <img src="https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white">
&#x20; <img src="https://img.shields.io/badge/Material%20Design%203-757575?style=for-the-badge&logo=materialdesign&logoColor=white">
</p>

- Java
- Android SDK
- Material Design 3
- Android View Binding
- Project Lombok

### Firebase & Cloud Services

<p>
&#x20; <img src="https://img.shields.io/badge/Firebase-FFCA28?style=for-the-badge&logo=firebase&logoColor=black">
&#x20; <img src="https://img.shields.io/badge/Cloud%20Firestore-FFCA28?style=for-the-badge&logo=firebase&logoColor=black">
</p>

- Firebase Authentication
- Cloud Firestore
- Firebase Cloud Messaging (FCM)
- Firebase Cloud Storage

### APIs & Third-Party Integrations

<p>
&#x20; <img src="https://img.shields.io/badge/Google%20Maps-4285F4?style=for-the-badge&logo=googlemaps&logoColor=white">
&#x20; <img src="https://img.shields.io/badge/PayHere-0055AA?style=for-the-badge">
</p>

- Google Maps SDK
- Google Directions API
- PayHere Payment Gateway
- Payment Webhook Verification

### Libraries & Tools

- Glide – Image loading and caching.
- Project Lombok – Reducing boilerplate code.
- Android View Binding – Simplifying UI component access.

---

## 🔐 Security & Reliability

GamanUp incorporates several security and reliability measures:

- Firebase Authentication for user access management.
- Secure session handling.
- Payment webhook verification for transaction validation.
- Cloud Firestore for synchronized application data.
- Firebase Cloud Messaging for notification delivery.

---

## 🎯 Project Objectives

- Simplify the bus ticket booking process.
- Improve access to bus routes and schedules.
- Reduce manual fleet management activities.
- Provide convenient digital payment facilities.
- Improve communication between passengers and bus operators.
- Introduce a modern digital solution for transportation management.

---

## 💡 Technical Highlights

This project demonstrates practical experience in:

- Native Android application development using Java.
- Mobile application UI development using Material Design 3.
- Firebase Authentication implementation.
- Real-time cloud database integration.
- Google Maps and Directions API integration.
- Third-party payment gateway integration.
- Payment transaction verification using webhooks.
- Firebase Cloud Messaging implementation.
- Cloud-based image uploading and management.
- Image loading and caching using Glide.

---

## 🚀 Future Enhancements

- Enhanced real-time GPS bus tracking.
- QR-code-based digital ticket verification.
- Advanced route recommendation features.
- Passenger ratings and feedback.
- Improved booking analytics and reporting.

---

## 👩‍💻 Developer

**Developed by: Keembiya Hettige Dilmi Sevindi**

Software Engineering Student | Aspiring Software Engineer

Interested in Android Development, Java, Full-Stack Development, and Software Engineering.

---

## 📄 License & Copyright

Copyright © 2026 **Keembiya Hettige Dilmi Sevindi**.

All rights reserved.

This project is developed for educational and software engineering purposes. Unauthorized copying, redistribution, or commercial use of this project's source code and associated materials is not permitted without prior permission from the copyright owner.

---

<p align="center">
&#x20; <strong>🚌 GamanUp – Connecting People, Routes, and Smarter Journeys.</strong>
</p>

<p align="center">
&#x20; Built with ❤️ using Java, Android SDK, Firebase, and modern technologies.
</p>
