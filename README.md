# 🩸 Blood Donation Web Application

A full-featured blood donation campaign website built with **Spring Boot**, **Thymeleaf**, and **MySQL**.  
Supports user registration, admin login, dashboard management, email notifications, and more — all wrapped in a blood-donation-themed UI.

---

## 📸 Screenshots

<h3>🏠 Home</h3>
<img src="images/Home Page.png" alt="Home Page" width="800"/>

<h2>🏠 After Login</h2>
<img src="images/After Login.png" alt="After Login" width="800"/>

<h2>👥 About Us</h2>
<img src="images/About Us.png" alt="About Us Page" width="800"/>

<h2>📋 User List</h2>
<img src="images/Users.png" alt="User List Page" width="800"/>

<h2>🛠️ Admin Dashboard</h2>
<img src="images/Admin.png" alt="Admin Dashboard Page" width="800"/>


---

## ⚙️ Features

- 🧾 **User Registration & Login**
- 🔐 **Separate Admin Login**
- 🔄 **Role-Based Redirects After Login**
- 🛡️ **Validated Forms, CSRF Protection and Rate Limiting**
- ✏️ **Admin Dashboard (View, Edit, Delete Users)**
- 🔍 **Live Search by Blood Group & City**
- 📬 **Contact Form with Email Notifications**
- 📁 **Responsive Design & Theme Styling**
- 🔓 **Public Pages** – Gallery, FAQ, About Us, Contact

---

## 🏗️ Tech Stack

| Layer        | Technology                      |
|--------------|----------------------------------|
| Backend      | Spring Boot (Java)              |
| Frontend     | Thymeleaf, HTML5, CSS3, JS      |
| Security     | Spring Security (BCrypt Auth)   |
| Database     | MySQL                           |
| Email        | Spring Mail + Gmail SMTP        |
| Theme        | Bootstrap + Custom UI Styling   |

---

## 🚀 Getting Started

### 🔹 1. Clone the Repository

```bash
git clone https://github.com/halimAhtasham/Roktim_Utsorgo.git
cd Roktim_Utsorgo/BloodDonation
```

### 🔹 2. Set Up MySQL Database

- Create a database named `blood_donation`
- The app creates the table on first run (schema below)

### 🔹 3. Add your private settings

Copy `local.properties.example` to `local.properties` and fill in your own values.
Git ignores `local.properties`; never commit real passwords.

| Setting | Purpose |
|---|---|
| `DB_URL` | Database address (optional; defaults to `blood_donation` on localhost) |
| `DB_USERNAME`, `DB_PASSWORD` | MySQL login |
| `MAIL_USERNAME`, `MAIL_PASSWORD` | Gmail address and app password for the contact form |
| `CONTACT_RECIPIENT` | Where contact messages go (optional; defaults to `MAIL_USERNAME`) |
| `ADMIN_USERNAME`, `ADMIN_PASSWORD` | Admin login. There is no default password |

> 💡 Use an [App Password](https://support.google.com/accounts/answer/185833?hl=en) for Gmail

### 🔹 4. Run the Application

```bash
./mvnw spring-boot:run
```
Open in browser: [http://localhost:8080](http://localhost:8080)

---

## 🌍 Deploying Publicly

1. Create a MySQL database and a MySQL user that can only use that database (not `root`).
2. Set the settings above as environment variables on your host, with new passwords.
3. Set `SPRING_PROFILES_ACTIVE=prod` and serve the site over HTTPS.
4. Run the included `Dockerfile` from the `BloodDonation` folder, or build with `./mvnw package` and run the jar in `target/`.

`BloodDonation v1` and `BloodDonation v2` are kept for history only. They have known security problems; do not deploy them.

---

## 🧑‍💻 Developer Setup

- Java 21+
- Maven (included through `./mvnw`)
- MySQL Workbench
- IDE (IntelliJ IDE Ultimate Version Recommended)

---


---

## 🗂️ Database Schema

Table: `user`

| Column Name   | Type          | Constraints             |
|---------------|---------------|--------------------------|
| id            | INT           | Primary Key, Auto-Increment |
| user_name     | VARCHAR(255)  | Unique                   |
| password      | VARCHAR(255)  |                          |
| city          | VARCHAR(255)  |                          |
| age           | FLOAT         |                          |
| phone         | VARCHAR(255)  |                          |
| blood_group   | VARCHAR(255)  |                          |


## 📌 Future Enhancements

- 🩸 Track last donation date and availability
- 🗺️ Filter donors by distance
- 🔔 SMS/email reminder for donors
- 🖼️ Donor profile with image uploads
- 📆 Appointment booking system
- 📊 Admin dashboard with stats

---

## 🙌 Contributing

Pull requests welcome! Please open an issue first to discuss major changes.

---

## 🧾 License

Licensed under the [MIT License](LICENSE). Third-party theme files, fonts, libraries and images keep their own licenses.

---

## 👤 Author

**Ahtasham Halim Rifat**  
[GitHub Profile](https://github.com/halimAhtasham)
