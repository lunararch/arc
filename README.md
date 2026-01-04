<div align="center">

# 🎮 Arc - Board Game Platform

**A modern, scalable platform for playing web-based board games**

[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x-brightgreen?logo=springboot)](https://spring.io/projects/spring-boot)
[![React](https://img.shields.io/badge/React-18.x-blue?logo=react)](https://reactjs.org/)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-17-blue?logo=postgresql)](https://www.postgresql.org/)
[![Docker](https://img.shields.io/badge/Docker-Ready-blue?logo=docker)](https://www.docker.com/)
[![Keycloak](https://img.shields.io/badge/Keycloak-SSO-orange?logo=keycloak)](https://www.keycloak.org/)

*Team BadKikkers - KdG Integration Project 2025-2026*

</div>

---

## 📋 Table of Contents

- [Overview](#-overview)
- [Available Games](#-available-games)
- [Features](#-features)
- [Architecture](#-architecture)
- [Tech Stack](#-tech-stack)
- [Getting Started](#-getting-started)
- [Project Structure](#-project-structure)
- [Wireframes](#-wireframes)
- [Class Diagrams](#-class-diagrams)
- [API Documentation](#-api-documentation)
- [Team](#-team)

---

## 🎯 Overview

**Arc** is a digital platform where players can discover and play various web-based board games. The platform emphasizes user-friendliness and stimulates social interaction between players through features like lobbies, chat, achievements, and friend systems.

Arc serves as a central hub for board game enthusiasts, providing a seamless experience from browsing available games to playing with friends or strangers online. The platform handles all the complex infrastructure—authentication, matchmaking, social features, and game management—so game developers can focus on creating great gameplay experiences.

### Key Highlights

- 🎲 **Open Architecture** - Easily integrate new games into the platform
- 🤖 **AI Integration** - AI-powered NPCs and chatbot assistance
- ☁️ **Cloud Ready** - Scalable, secure, and reliable cloud deployment
- 🔗 **Unified Experience** - Single sign-on, cross-game achievements, and social features

---

## 🎮 Available Games

Arc supports multiple board games, each running as an independent microservice. Here's what's available:

### ⚫ Go (Showcase Game) ⚪

**Go** is our flagship showcase game, demonstrating the full integration capabilities of the Arc platform. This ancient strategy game is one of the oldest board games still played today, originating in China over 4,000 years ago.

| Feature | Description |
|---------|-------------|
| **Board Sizes** | 9×9, 13×13, and 19×19 grids |
| **Scoring Systems** | Chinese and Japanese rules supported |
| **Handicap System** | Configurable handicap stones for balanced play |
| **Time Controls** | Multiple time control options for competitive play |
| **Komi Settings** | Adjustable komi (compensation for white) |
| **Real-time Play** | WebSocket-based live game updates |
| **Scoring Phase** | Interactive dead stone marking with both players' agreement |

👉 **[Go](../go/README.md)**

### ❌ Tic-Tac-Toe ⭕

The classic game of noughts and crosses, perfect for quick matches and demonstrating basic platform integration.

| Feature | Description |
|---------|-------------|
| **Simple Rules** | Easy to learn, quick to play |
| **AI Opponent** | Play against computer with adjustable difficulty |
| **Platform Integration** | Full lobby and achievement support |

👉 **[Tic-Tac-Toe](../tic-tac-toe/README.md)**

### 🔴 Connect Four 🟡

The popular vertical strategy game where players try to connect four pieces in a row.

👉  **[Connect Four](../showcase-game/README.md)**

### 🟢 Blokus 🔵

A territory-based puzzle game where players place Tetris-like pieces on the board.

👉  **[Blokus](../blokus/README.md)**

### 🎲 Rolit

A multiplayer strategy game similar to Reversi/Othello but supporting up to 4 players.

👉  **[README.md](../rolit/README.md)**

### ♟️ Chess

The timeless classic strategy game of kings and queens

---

## ✨ Features

| Feature | Description |
|---------|-------------|
| **🎮 Game Catalog** | Browse and discover available board games |
| **🚪 Lobby System** | Create or join game lobbies with matchmaking |
| **💬 Chat** | Real-time chat within games and on the platform |
| **🏆 Achievements** | Earn achievements and collect points across games |
| **👤 User Profiles** | Manage personal data, preferences, and statistics |
| **👥 Social Features** | Add friends, send invites, compare stats |
| **🔔 Notifications** | Configurable alerts for game events and activities |
| **🔐 Single Sign-On** | One login for platform and all games via Keycloak |

---

## 🏗 Architecture

Arc follows a **Monolithic Bounded Context** for the platform with **independently deployable game services**.

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                           nginx-proxy (Port 80)                             │
│                        Reverse Proxy for Development                        │
└─────────────────────────────────────────────────────────────────────────────┘
                                      │
        ┌──────────────┬──────────────┼──────────────┬──────────────┐
        │              │              │              │              │
        ▼              ▼              ▼              ▼              ▼
┌──────────────┐ ┌──────────────┐ ┌──────────────┐ ┌──────────────┐ ┌──────────────┐
│   Platform   │ │  Tic-Tac-Toe │ │      Go      │ │    Blokus    │ │     ...      │
│   Frontend   │ │   Frontend   │ │   Frontend   │ │   Frontend   │ │   Frontend   │
└──────────────┘ └──────────────┘ └──────────────┘ └──────────────┘ └──────────────┘
        │              │              │              │              │
        ▼              ▼              ▼              ▼              ▼
┌──────────────┐ ┌──────────────┐ ┌──────────────┐ ┌──────────────┐ ┌──────────────┐
│   Platform   │ │  Tic-Tac-Toe │ │      Go      │ │    Blokus    │ │     ...      │
│   Backend    │ │   Backend    │ │   Backend    │ │   Backend    │ │   Backend    │
└──────────────┘ └──────────────┘ └──────────────┘ └──────────────┘ └──────────────┘
        │              │              │              │              │
        ▼              ▼              ▼              ▼              ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│                              Shared Services                                │
│     PostgreSQL  │  Redis  │  RabbitMQ  │  Keycloak (SSO)                    │
└─────────────────────────────────────────────────────────────────────────────┘
```

### Core Principles

- **Platform**: Monolithic application handling user management, lobby, achievements, chat, notifications
- **Games**: Independently deployable microservices (Go, Tic-Tac-Toe, Blokus, etc.)
- **Resilience**: Games continue working if platform goes down
- **Communication**: Hybrid approach - REST (sync) + RabbitMQ (async events)
- **Authentication**: Centralized SSO via Keycloak

---

## 🛠 Tech Stack

### Frontend
| Technology | Purpose |
|------------|---------|
| React 18 | UI Framework |
| TypeScript | Type-safe JavaScript |
| Vite | Build tool & dev server |
| Keycloak JS | Authentication |

### Backend
| Technology | Purpose |
|------------|---------|
| Spring Boot 3 | Backend framework |
| PostgreSQL 17 | Primary database |
| Redis 7 | Caching layer |
| RabbitMQ | Message broker |
| Keycloak 26 | Identity management |

### Infrastructure
| Technology | Purpose |
|------------|---------|
| Docker | Containerization |
| Nginx | Reverse proxy |
| Kubernetes | Production orchestration |
| GitLab CI/CD | Continuous integration |

---

## 🚀 Getting Started

### Prerequisites

- **Docker** & **Docker Compose** installed
- **Node.js 20+** (for local frontend development)
- **Java 21+** (for local backend development)
- **Git**

### Quick Start with Docker

1. **Clone the repository**
   ```bash
   git clone https://gitlab.com/kdg-ti/integratieproject-j3/teams-25-26/team19/arc.git
   cd arc
   ```

2. **Configure subdomains** (for local development)
   
   Add to your hosts file (`C:\Windows\System32\drivers\etc\hosts` on Windows, `/etc/hosts` on Linux/Mac):
   ```
   127.0.0.1 localhost tictactoe.localhost showcase.localhost
   ```

3. **Start all services**
   ```bash
   docker-compose up -d
   ```

4. **Access the applications**
   
   | Application | URL |
   |-------------|-----|
   | Platform | http://localhost |
   | Tic-Tac-Toe | http://tictactoe.localhost |
   | Showcase | http://showcase.localhost |
   | Keycloak Admin | http://localhost:8080 (admin/admin) |
   | RabbitMQ | http://localhost:15672 (user/password) |

### Local Development

For frontend development with hot-reload:
```bash
cd frontend
npm install
npm run dev
```

For backend development:
```bash
cd backend
./gradlew bootRun
```

---

## 📁 Project Structure

```
arc/
├── backend/                    # Spring Boot Platform Backend
│   ├── src/main/java/
│   │   └── be/kdg/platform/
│   │       ├── achievement/    # Achievement system
│   │       ├── auth/           # Authentication
│   │       ├── chat/           # Chat system
│   │       ├── gamecatalog/    # Game registration
│   │       ├── lobby/          # Lobby & matchmaking
│   │       ├── notification/   # Notifications
│   │       ├── profile/        # User profiles
│   │       ├── social/         # Friends system
│   │       └── statistics/     # Stats & analytics
│   └── build.gradle
│
├── frontend/                   # React Platform Frontend
│   ├── src/
│   │   ├── components/         # Reusable UI components
│   │   ├── pages/              # Page components
│   │   ├── services/           # API clients
│   │   ├── hooks/              # Custom React hooks
│   │   └── context/            # React Context providers
│   ├── wireframes/             # UI mockups & diagrams
│   └── package.json
│
├── docker-compose.yml          # Local development setup
├── nginx-proxy.conf            # Reverse proxy config
└── README.md
```

---

## 🎨 Wireframes

Visual mockups of the platform's user interface:

### Authentication Flow

<table>
<tr>
<td width="50%">

#### Login Screen
![Login](frontend/wireframes/login1.png)

</td>
<td width="50%">

#### Login Confirmation
![Login Confirmation](frontend/wireframes/login2.png)

</td>
</tr>
</table>

### Game Catalog

<table>
<tr>
<td width="50%">

#### Game Overview
![Game Catalog](frontend/wireframes/gamecatalog1.png)

</td>
<td width="50%">

#### Game Details
![Game Details](frontend/wireframes/gamecatalog2.png)

</td>
</tr>
</table>

### Lobby System

<table>
<tr>
<td width="33%">

#### Create Lobby
![Create Lobby](frontend/wireframes/createLobby.png)

</td>
<td width="33%">

#### Lobby In Progress
![Lobby In Progress](frontend/wireframes/lobbyInProgress.png)

</td>
<td width="33%">

#### Lobby Closed
![Lobby Closed](frontend/wireframes/lobbyClosed.png)

</td>
</tr>
</table>

### User Profile & Game Over

<table>
<tr>
<td width="50%">

#### User Profile
![Profile](frontend/wireframes/profile.png)

</td>
<td width="50%">

#### Game Over View
![Game Over](frontend/wireframes/completedGameOverView.png)

</td>
</tr>
</table>

### Technical Flows

<table>
<tr>
<td width="50%">

#### Game Registration Flow
![Game Registration](frontend/wireframes/gameRegistrationFlow.png)

</td>
<td width="50%">

#### Technical Flow
![Technical Flow](frontend/wireframes/technical_flow.png)

</td>
</tr>
</table>

---

## 📊 Class Diagrams

### Arc Platform Classes

Overview of the main domain classes in the Arc platform:

![Arc Platform Classes](frontend/wireframes/classes_arc.png)

### Tic-Tac-Toe Game Classes

Class diagram for the Tic-Tac-Toe game service:

![Tic-Tac-Toe Classes](frontend/wireframes/classes_tictactoe.png)

---

## 📚 API Documentation (The swagger documentation is a work in progress)

API documentation is available via Swagger/OpenAPI when running the services:

- **Platform API**: http://localhost:8081/swagger-ui.html
- **Tic-Tac-Toe API**: http://localhost:8082/swagger-ui.html
- **Showcase API**: http://localhost:8083/swagger-ui.html

### Key Endpoints

| Endpoint | Method | Description |
|----------|--------|-------------|
| `/api/games/register` | POST | Register a new game |
| `/api/lobby/available` | GET | List available lobbies |
| `/api/lobby/join` | POST | Join a lobby |
| `/api/profile/{userId}` | GET | Get user profile |
| `/api/achievements/{gameId}` | GET | Get game achievements |

---

## 👥 Team

**Team BadKikkers** - KdG Integration Project J3 (2025-2026)

### Team Members
- **Member 1:** Hofman Tim — IAO
- **Member 2:** Colman Thibeau — IAO
- **Member 3:** Kiliç Sara — IAO
- **Member 4:** Francis Laura — IAO

---

<div align="center">

**Made with ❤️ by Team BadKikkers**

*KdG - Karel de Grote Hogeschool*

</div>
