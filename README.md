🛒 MINI STORE MANAGEMENT SYSTEM
Mini Store Management Project: An optimal software solution for operational processes, inventory management, HR, and revenue statistics. Built upon a robust 3-Layer Architecture.

✨ Overview
This project is a Desktop Application built with Java Swing, focusing on a smooth User Interface (UI/UX) and precise data processing. The system empowers store owners to effortlessly track cash flow, inventory status, and employee performance.

🚀 Key Features
📦 Product Management: Import, export, and update merchandise information.

🧾 Point of Sale (POS): Fast order processing, automatic change calculation, invoice printing.

👥 Staff & Customer Management: Role-based access control (RBAC), loyalty points, profile management.

📊 Statistics: Visual revenue reports by day, month, and year.

🔒 Security: Secure login and detailed permission settings (Admin, Staff, Warehouse Keeper...).

🛠️ Prerequisites & Tools
To run this project smoothly, you need the following "legendary" tools:

JDK (Java Development Kit): Version 8 or higher.

NetBeans IDE: ⚠️ Important Note: This project was developed and structured specifically for NetBeans. Please open it using NetBeans to avoid library conflicts or UI layout breakage (Swing).

XAMPP: To create a virtual localhost server running MySQL. Download XAMPP here.

HeidiSQL: A lightweight and powerful Database management tool (usually included with XAMPP). Highly recommended for easy .sql file import/export.

⚙️ Installation & Configuration
Step 1: Database Setup
Open XAMPP Control Panel -> Start Apache and MySQL.

Open HeidiSQL and connect to your localhost.

Create a new database named ministore (or any name you prefer).

Import the ministore.sql file (located in the project's database folder).

Step 2: Connection Configuration (Crucial 🔥)
This project uses a file named ConnectVariable.txt to store database connection credentials. You do not need to modify the Java source code; simply edit this text file to change configurations.

Open src/GUI/ConnectVariable.txt (or the corresponding file in the build folder) and edit it following this structure:

Plaintext

localhost      <-- Line 1: Hostname (Keep as is for local machine)
ministore      <-- Line 2: Database Name (Must match the DB name in HeidiSQL)
root           <-- Line 3: Username (Default XAMPP user is 'root')
               <-- Line 4: Password (Default XAMPP password is empty)
Note:

If you have set a password for your MySQL root user, enter it on Line 4.

If you named your database something other than ministore, update Line 2.

Step 3: Run the Application
Open NetBeans.

Go to File -> Open Project -> Select the source code folder.

Right-click the Project -> Clean and Build.

Press Run (or F6) to launch the application!

📂 Project Structure
The project strictly follows the 3-Layer Architecture:

GUI (Graphic User Interface): Handles Forms, Views, and Event Listeners.

BUS (Business Logic Layer): Handles logic, calculations, and data processing (Controller).

DTO (Data Transfer Object): Objects used to transfer data between subsystems (Model).

DAO (Data Access Object): Directly interacts with the Database (CRUD operations).

🤝 Contribution
Contributions, bug reports (issues), and Pull Requests are welcome. Let's make this source code even better together!

Made with ❤️ by [Your Name]
