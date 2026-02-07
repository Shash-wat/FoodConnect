# FoodConnect 🍎
**A Full-Stack Android Solution for Surplus Food Redistribution**

FoodConnect is a specialized logistics and social-impact application built to bridge the gap between surplus food providers (**Donors**) and food-insecure individuals or organizations (**Recipients**). The system manages a complex transactional lifecycle—from initial posting to a multi-party approval handshake.

---

## 🚀 Key Feature: Asynchronous Request-Approval Loop
The project’s core innovation is a robust "Handshake" protocol that manages real-time state transitions across a relational database:

1. **Discovery:** Recipients query the global `Available` state via a reactive `RecyclerView` with optimized `CardView` layouts.
2. **Negotiation:** A Recipient initiates a `Request` entity, which triggers an atomic status transition of the `Donation` from `Available` to `Pending`.
3. **Resolution:** Donors use a dedicated **Management Dashboard** to evaluate pending requests. Upon approval, the system executes a **Batch Update Transaction**:
    * Selected request is marked **Approved**.
    * The Donation status is hard-locked to **Claimed**.
    * Competing requests for that specific item are automatically transitioned to **Rejected**.

---

## 🛠 Technical Stack & Metrics
* **Architecture:** Single-Activity, Multi-Fragment Architecture using the **Android Navigation Component**.
* **Persistence:** **Room RDBMS** (SQLite) utilizing Foreign Key constraints to maintain **100% Referential Integrity**.
* **Concurrency:** Offloaded all I/O operations to a **Fixed Thread Pool Executor**, ensuring 0ms main-thread latency during database writes.
* **Image Pipeline:** Integrated **Glide 4.x** for bitmap memory management and persistent URI mapping for donation media.
* **UI/UX:** Adhered to **Material Design 3 (M3)** standards, featuring real-time form validation and reactive UI updates via `LiveData`.

---

## 📊 Local-First "API" Architecture
The app implements a **DAO (Data Access Object) Pattern** to handle 5 primary relational endpoints:

| Endpoint | Action | Logic |
| :--- | :--- | :--- |
| `POST /donations` | Create | Captures multipart data (image paths, quantity, pickup strings). |
| `GET /available` | Query | A reactive stream pushing updates to the UI when the SQLite table changes. |
| `POST /requests` | Link | Establishes a relational bridge between `user_id` and `donation_id`. |
| `PUT /status` | Update | Executes the State Machine logic for Approve/Reject workflows. |
| `GET /user/profile` | Join | Orchestrates a join between user metadata and transaction history. |

---

## 💡 Engineering Challenges Solved
* **State Deadlocks:** Engineered a locking mechanism to prevent multiple recipients from claiming the same perishable resource simultaneously.
* **Persistent Media Mapping:** Developed a solution to map local gallery URIs to database entities, ensuring image persistence across app restarts without bloating the SQLite file.
* **Role-Based Access Control (RBAC):** Implemented session-based filtering to ensure Donors and Recipients access distinct functional logic and dashboards.

---

## ⚙️ Installation & Usage
1. Clone the repository:
   ```bash
   git clone [https://github.com/shash-wat/FoodConnect.git](https://github.com/shash-wat/FoodConnect.git)
