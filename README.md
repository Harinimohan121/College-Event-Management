# College Event Management System

A full-stack application designed to streamline the management of college events. The system allows students to browse and register for events, while organizers can create and manage events efficiently.

## Features

### Student Module
- View upcoming events
- Search and filter events
- Register for events
- View registered events
- Receive event details and schedules

### Organizer Module
- Create new events
- Update event information
- Delete events
- View participant lists
- Manage event registrations

### Android Frontend
- Built using Java and Android Studio
- Fragment-based UI architecture
- Explicit and Implicit Intents
- RecyclerView and Adapters
- CalendarView for event date selection
- Fragment-to-Fragment communication using interfaces
- Dynamic UI using LayoutInflater
- Event listeners and callbacks

### Backend
- Built with Spring Boot
- RESTful API architecture
- CRUD operations for events and registrations
- Layered architecture (Controller → Service → Repository)
- Exception handling
- Data validation

## Tech Stack

### Frontend
- Java
- Android Studio
- XML
- RecyclerView
- Fragments
- Intents

### Backend
- Spring Boot
- Spring Web
- Spring Data JPA
- Hibernate

### Database
- MySQL

## Project Structure

```
Android Application
│
├── Activities
├── Fragments
├── Adapters
├── Models
└── XML Layouts

Spring Boot Backend
│
├── Controller Layer
├── Service Layer
├── Repository Layer
├── Entity Classes
└── REST APIs

Database
│
└── MySQL
```

## Architecture

```
Android App
      ↓
REST API Calls
      ↓
Spring Boot Backend
      ↓
Service Layer
      ↓
Repository Layer
      ↓
MySQL Database
```

## API Endpoints

### Event APIs

| Method | Endpoint | Description |
|----------|----------|-------------|
| GET | /events | Get all events |
| GET | /events/{id} | Get event by ID |
| POST | /events | Create event |
| PUT | /events/{id} | Update event |
| DELETE | /events/{id} | Delete event |

### Registration APIs

| Method | Endpoint | Description |
|----------|----------|-------------|
| POST | /registrations | Register for an event |
| GET | /registrations | View registrations |

## Key Concepts Implemented

- Activity Lifecycle
- Fragment Lifecycle
- Explicit Intents
- Implicit Intents
- Bundle and Extras
- Listeners and Callback Methods
- Fragment Communication via Interfaces
- RecyclerView and Adapter Pattern
- LayoutInflater
- REST API Integration
- Spring Boot Layered Architecture
- CRUD Operations
- Data Persistence using JPA and Hibernate

## Future Enhancements

- User Authentication and Authorization
- Firebase Notifications
- Email Notifications
- QR Code-based Event Check-in
- Event Analytics Dashboard
- Admin Panel
- Attendance Tracking

## Screens

- Login Screen
- Home Screen
- Event List Screen
- Event Details Screen
- Registration Screen
- Profile Screen
- Organizer Dashboard

## Getting Started

### Backend

1. Clone the repository
```bash
git clone <repository-url>
```

2. Configure MySQL database in `application.properties`

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/event_management
spring.datasource.username=root
spring.datasource.password=your_password
```

3. Run the Spring Boot application

```bash
mvn spring-boot:run
```

### Android Application

1. Open the project in Android Studio.
2. Configure the API base URL.
3. Build and run the application on an emulator or physical device.

## Author

Harini Mohan
