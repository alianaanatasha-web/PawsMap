
<?php
header('Content-Type: application/json');

require_once 'db_connect.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    http_response_code(405);
    echo json_encode([
        "success" => false,
        "message" => "POST method required."
    ]);
    exit;
}

$username = trim($_POST['username'] ?? '');
$category = trim($_POST['category'] ?? '');
$description = trim($_POST['description'] ?? '');
$latitude = $_POST['latitude'] ?? '';
$longitude = $_POST['longitude'] ?? '';
$location_name = trim($_POST['location_name'] ?? '');

$user_agent = $_SERVER['HTTP_USER_AGENT'] ?? 'Unknown';

$allowed_categories = [
    'Needs Help',
    'Feeding Spot',
    'Up for Adoption'
];

if (
    $username === '' ||
    $description === '' ||
    $latitude === '' ||
    $longitude === '' ||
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

if ($stmt->execute()) {
    echo json_encode([
        "success" => true,
        "message" => "Animal report submitted successfully.",
        "report_id" => $stmt->insert_id
    ]);
} else {
    http_response_code(500);
    echo json_encode([
        "success" => false,
        "message" => "Failed to submit report."
    ]);
}

$stmt->close();
$conn->close();
?>
