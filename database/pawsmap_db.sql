
CREATE DATABASE IF NOT EXISTS pawsmap_db;

USE pawsmap_db;

CREATE TABLE IF NOT EXISTS reports (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(100) NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    user_agent TEXT,
    location_name VARCHAR(255),
    latitude DECIMAL(10,7) NOT NULL,
    longitude DECIMAL(10,7) NOT NULL,
    category ENUM(
        'Needs Help',
        'Feeding Spot',
        'Up for Adoption'
    ) NOT NULL,
    description TEXT NOT NULL
);
