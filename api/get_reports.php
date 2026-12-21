<?php
header('Content-Type: application/json; charset=UTF-8');

// Allow GET requests only
if ($_SERVER['REQUEST_METHOD'] !== 'GET') {
    http_response_code(405);

    echo json_encode([
        "success" => false,
        "message" => "Method not allowed. Use GET."
    ]);

    exit;
}

require_once 'db_connect.php';

try {
    $sql = "SELECT * FROM reports ORDER BY created_at DESC";

    $result = $conn->query($sql);

    $reports = [];

    while ($row = $result->fetch_assoc()) {
        $reports[] = $row;
    }

    echo json_encode([
        "success" => true,
        "reports" => $reports
    ], JSON_PRETTY_PRINT);

} catch (mysqli_sql_exception $e) {
    http_response_code(500);

    echo json_encode([
        "success" => false,
        "message" => "Failed to retrieve reports."
    ]);
}
?>
