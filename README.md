# PokéExplorer: Advanced Pokémon Search & Filter

A high-performance Pokémon explorer built with **Spring Boot 4.x**, **Tailwind CSS**, and **Docker**. This project demonstrates a robust integration of a Java backend with an adaptive, modern frontend, featuring an automated data synchronization system.

---

## 🚀 Quick Start (Automated Deployment)

The project is fully containerized for easy deployment. Ensure you have **Docker** and **Docker Compose** installed.

### Deploy in "Server Mode"
Run the following command in the project root:

```bash
docker compose up --build -d
```

The application will be available at: **[http://localhost:8080](http://localhost:8080)**

---

## 🏗️ Project Architecture & Integration

This project follows a decoupled monolithic architecture where each layer serves a specific purpose in the data lifecycle.

### 1. Data Flow (The "Sync Engine")
- **Source**: We consume data from the external [PokeAPI](https://pokeapi.co/).
- **Cache/Background Task**: A backend service (`CacheSyncTask`) periodically fetches data and synchronizes it with our local **H2 Database**. 
- **Persistence**: This ensures high performance, as the application serves data from local storage rather than making external calls for every search.

### 2. Backend (Spring Boot 4)
- **RESTful API**: Exposes endpoints for filtered search, pagination, and Pokémon details.
- **Dynamic Specifications**: Uses `JpaSpecification` to build complex database queries on the fly based on user filters (Type, Region, Height, Weight).
- **XML/JSON Support**: The API is designed to handle multiple formats, specifically optimized for XML data exchange as requested.

### 3. Frontend (Modern Vanilla UI)
- **Framework-less**: Built with standard HTML5 and Vanilla JavaScript for maximum speed and zero dependencies.
- **Tailwind CSS**: A custom design system including glassmorphism, slide-out drawers, and responsive grids.
- **Golden Ratio Geometry**: Cards are mathematically bounded by the **Golden Ratio (1.618)**, ensuring aesthetic balance regardless of content volume.

---

## 🔍 Key Features

### 🛠️ Advanced Filters
- **Dual-Range "Cordon" Sliders**: A unified control system for height and weight where min/max sliders intelligently interact on a single track.
- **Precise Inputs**: Direct numeric entry with support for both `.` and `,` decimal separators.
- **Slide-out Drawer**: A dedicated filtering sidebar that offers a clean, distraction-free search experience.

### 📱 Responsive Layout
- **Dynamic Grid**: Automatically adjusts the layout:
  - **Mobile**: 1 column
  - **Tablet**: 2 columns
  - **Desktop**: 4 columns
  - **4K Screens**: 8 columns
- **Adapative Cards**: Cards grow organically with their content but snap to Golden Ratio bounds if they exceed aesthetic limits.

---

## 📂 Project Structure

```text
├── src/main/java          # Spring Boot Backend (Controllers, Services, Models)
├── src/main/resources
│   ├── static/home        # Frontend (index.html, Vanilla JS, Tailwind)
│   └── application.properties # Server & DB Configuration
├── data/                  # Persistent H2 Database storage
├── Dockerfile             # Multi-stage CI/CD build configuration
└── docker-compose.yml     # Orchestration for "one-click" deployment
```

---

## 🛠️ Requirements
- Docker & Docker Compose
- (Optional) Java 21 & Maven 3.9+ (if running without Docker)
