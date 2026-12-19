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
- 🔑 **Password Reset by Email** (one-time links that expire after 30 minutes)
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
| Backend      | Spring Boot 4 (Java 21)         |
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
| `MAIL_USERNAME`, `MAIL_PASSWORD` | Gmail address and app password for the contact form and password reset |
| `CONTACT_RECIPIENT` | Where contact messages go (optional; defaults to `MAIL_USERNAME`) |
| `ADMIN_USERNAME`, `ADMIN_PASSWORD` | Admin login. There is no default password |
| `SITE_URL` | Public address used in password reset links. Required with the `prod` profile; defaults to `http://localhost:8080` otherwise |

> 💡 Use an [App Password](https://support.google.com/accounts/answer/185833?hl=en) for Gmail

### 🔹 4. Run the Application

```bash
./mvnw spring-boot:run
```
Open in browser: [http://localhost:8080](http://localhost:8080)

---

## 🌍 Deploying Publicly

You need a Linux server with at least 2 GB of memory, [Docker](https://docs.docker.com/engine/install/), and a domain whose DNS record points to the server. Open ports 80 and 443 in the server's firewall.

```bash
git clone https://github.com/halimAhtasham/Roktim_Utsorgo.git
cd Roktim_Utsorgo/BloodDonation
bash deploy.sh
```

The script asks for the domain, the Gmail address and its app password. It creates the database and admin passwords itself, saves everything in `.env` and starts the site.

| Port | Used for | Open to the internet |
|---|---|---|
| 443 | The site over HTTPS. Caddy gets and renews the certificate | Yes |
| 80 | Redirects to HTTPS | Yes |
| 8080 | The app | No |
| 3306 | MySQL. The app's user can only use its own database | No |

**Update the site:** `git pull && bash deploy.sh`

**Backups:** one a day is saved in `backups/`, named by day of the month, so about a month is kept. They contain private donor data. Copy them to another place regularly, because a lost server also loses these files.

**Restore a backup** (replaces the current donors):

```bash
gunzip -c backups/donors-day-19.sql.gz | docker compose exec -T db sh -c 'MYSQL_PWD=$MYSQL_PASSWORD mysql -u$MYSQL_USER blood_donation'
```

**See problems:** `docker compose logs --tail 100`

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
| email         | VARCHAR(200)  | Private; empty for older accounts |
| reset_token_hash    | VARCHAR(64) | Hash of the open password reset link |
| reset_token_expires | DATETIME(6) |                      |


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
