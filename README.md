
# PawsMap - Server-Side Application

## 1. Project Description

PawsMap is a community-based stray animal reporting system. 
The server-side application allows users to submit animal reports 
and stores the submitted information in a MySQL database.

The application also provides a webpage to display all submitted 
animal reports and a JSON API for the Android application.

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
│   ├── db_connect.php
│   ├── test_connection.php
│   ├── get_reports.php
│   └── submit_report.php
├── admin/
│   └── reports.php
├── database/
├── index.php
└── README.md
```

## 4. Database Information

Database Name: pawsmap_db

Table Name: reports

The reports table stores:

- Report ID
- Username
- Date and time
- User-agent / device information
- Location name
- Latitude
- Longitude
- Category
- Description

## 5. Animal Report Categories

PawsMap supports three report categories:

1. Needs Help
2. Feeding Spot
3. Up for Adoption

## 6. API Endpoints

### Submit Animal Report

Method: POST

Endpoint:
`/PawsMap/api/submit_report.php`

Parameters:

- username
- category
- description
- latitude
- longitude
- location_name

Content-Type: application/x-www-form-urlencoded

### Retrieve Animal Reports

Method: GET

Endpoint:
`/PawsMap/api/get_reports.php`

Response Format: JSON

## 7. Admin Webpage

URL:
`http://localhost/PawsMap/admin/reports.php`

The webpage displays all submitted animal reports, 
including user information, device information, 
location coordinates, category and description.

## 8. Testing

The server-side application has been tested using Postman 
and phpMyAdmin.

Tested functionalities:

- Database connection
- Retrieve reports API
- Submit reports API
- Needs Help category
- Feeding Spot category
- Up for Adoption category
- Admin reports webpage

## 9. Development Environment

Operating System: Windows

Local Server: XAMPP

Database Management: phpMyAdmin
