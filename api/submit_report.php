
<?php
header('Content-Type: application/json; charset=UTF-8');

// Allow POST requests only
if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    http_response_code(405);

    echo json_encode([
        "success" => false,
        "message" => "POST method required."
    ]);
    exit;
}

require_once 'db_connect.php';

// Retrieve input safely
$username = $_POST['username'] ?? '';
$category = $_POST['category'] ?? '';
$description = $_POST['description'] ?? '';
$latitude = $_POST['latitude'] ?? '';
$longitude = $_POST['longitude'] ?? '';
$location_name = $_POST['location_name'] ?? '';

// Check input types
$inputs = [
    $username,
    $category,
    $description,
    $latitude,
    $longitude,
    $location_name
];

foreach ($inputs as $input) {
    if (!is_string($input)) {
        http_response_code(400);

        echo json_encode([
            "success" => false,
            "message" => "Invalid input format."
        ]);
        exit;
    }
}

// Clean text inputs
$username = trim($username);
$category = trim($category);
$description = trim($description);
$latitude = trim($latitude);
$longitude = trim($longitude);
$location_name = trim($location_name);

// Capture device information
$user_agent = $_SERVER['HTTP_USER_AGENT'] ?? 'Unknown';

// Allowed categories
$allowed_categories = [
    'Needs Help',
    'Feeding Spot',
    'Up for Adoption'
];

// Validate report information
if (
    $username === '' ||
    $description === '' ||
    $latitude === '' ||
    $longitude === '' ||
    strlen($username) > 100 ||
    strlen($location_name) > 255 ||
    !in_array($category, $allowed_categories, true) ||
    !is_numeric($latitude) ||
    !is_numeric($longitude) ||
    (float)$latitude < -90 ||
    (float)$latitude > 90 ||
    (float)$longitude < -180 ||
    (float)$longitude > 180
) {
    http_response_code(400);

    echo json_encode([
        "success" => false,
        "message" => "Invalid or incomplete report information."
    ]);
    exit;
}

// Convert coordinates to numeric values
$latitude = (float)$latitude;
$longitude = (float)$longitude;

// Insert report into database
try {
    $sql = "INSERT INTO reports
    (username, user_agent, location_name, latitude, longitude, category, description)
    VALUES (?, ?, ?, ?, ?, ?, ?)";

    $stmt = $conn->prepare($sql);

    $stmt->bind_param(
        "sssddss",
        $username,
        $user_agent,
        $location_name,
        $latitude,
        $longitude,
        $category,
        $description
    );

    $stmt->execute();

    echo json_encode([
        "success" => true,
        "message" => "Animal report submitted successfully.",
        "report_id" => $stmt->insert_id
    ]);

    $stmt->close();

} catch (mysqli_sql_exception $e) {
    http_response_code(500);

    echo json_encode([
        "success" => false,
        "message" => "Failed to submit report."
    ]);
}

$conn->close();
?>
