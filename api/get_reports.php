
<?php
header('Content-Type: application/json');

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

} catch (Exception $e) {
    http_response_code(500);

    echo json_encode([
        "success" => false,
        "message" => "Failed to retrieve reports."
    ]);
}
?>
