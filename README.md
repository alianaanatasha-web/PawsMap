# PawsMap - Server-Side Application

## 1. Project Description

PawsMap is a community-based stray animal reporting system. The server-side application allows users to submit animal reports and stores the submitted information in a MySQL database.

The application also provides a webpage to display all submitted animal reports and JSON APIs for communication with the Android application.

## 2. Technologies Used

- PHP
- MySQL
- XAMPP
- Visual Studio Code
- Postman

## 3. Project Structure

```text
PawsMap/
├── api/
│   ├── db_connect.example.php
│   ├── get_reports.php
│   └── submit_report.php
├── admin/
│   └── reports.php
├── database/
│   └── pawsmap_db.sql
├── index.php
├── .gitignore
└── README.md
```

## 4. Database Information

**Database Name:** pawsmap_db

**Table Name:** reports

The reports table stores the following information:

- Report ID
- Username
- Date and time
- User-agent / device information
- Location name
- Latitude
- Longitude
- Category
- Description

### Database Setup

1. Start Apache and MySQL using XAMPP Control Panel.
2. Open phpMyAdmin.
3. Import the `database/pawsmap_db.sql` file.
4. Create the database and reports table.

### Database Connection Setup

1. Open the `api` folder.
2. Copy `db_connect.example.php`.
3. Rename the copied file to `db_connect.php`.
4. Update the database credentials according to your local MySQL configuration.

**Note:** The actual `db_connect.php` file is excluded from GitHub to protect database credentials.

## 5. Animal Report Categories

PawsMap supports three report categories:

1. Needs Help
2. Feeding Spot
3. Up for Adoption

## 6. API Endpoints

### Submit Animal Report

**Method:** POST

**Endpoint:** `/PawsMap/api/submit_report.php`

**Content-Type:** `application/x-www-form-urlencoded`

**Parameters:**

- username
- category
- description
- latitude
- longitude
- location_name (optional)

The API validates the submitted information before storing the report in the database. User-agent information is automatically captured by the server.

**Successful Response:**

```json
{
    "success": true,
    "message": "Animal report submitted successfully.",
    "report_id": 1
}
```

### Retrieve Animal Reports

**Method:** GET

**Endpoint:** `/PawsMap/api/get_reports.php`

**Response Format:** JSON

The API retrieves all submitted reports from the database, ordered by the latest report first.

**Response Structure:**

```json
{
    "success": true,
    "reports": []
}
```

## 7. API Access

For local testing on the computer running XAMPP:

- GET: `http://localhost/PawsMap/api/get_reports.php`
- POST: `http://localhost/PawsMap/api/submit_report.php`

For Android testing within the same Wi-Fi network, replace `localhost` with the computer's IPv4 address.

Example:

`http://YOUR_COMPUTER_IP/PawsMap/api/get_reports.php`

**Note:** Apache and MySQL must be running while the Android application accesses the local server. The computer and Android device must be connected to the same network.

## 8. Admin Webpage

**Local URL:** `http://localhost/PawsMap/admin/reports.php`

The webpage displays all submitted animal reports, including:

- Username
- Date and time
- User-agent / device information
- Location name
- Latitude and longitude
- Category
- Description

## 9. Testing

The server-side application has been tested using Postman, a web browser and phpMyAdmin.

**Tested functionalities:**

- Database connection
- Retrieve reports API (GET)
- Submit reports API (POST)
- Successful report submission
- Category validation
- Latitude validation
- HTTP method validation
- Database data retrieval
- Admin reports webpage
- API access using the computer's IPv4 address
- API access using an Android phone browser

## 10. Development Environment

**Operating System:** Windows

**Local Server:** XAMPP

**Database Management:** phpMyAdmin

**Code Editor:** Visual Studio Code

**Version Control:** Git and GitHub