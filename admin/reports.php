
<?php
require_once "../api/db_connect.php";

$sql = "SELECT * FROM reports ORDER BY created_at DESC";
$result = $conn->query($sql);
?>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>PawsMap - Animal Reports</title>

    <style>
        body {
            font-family: Arial, sans-serif;
            background: #f4f7f5;
            margin: 0;
            padding: 30px;
        }

        h1 {
            color: #315c45;
        }

        .container {
            background: white;
            padding: 25px;
            border-radius: 10px;
            overflow-x: auto;
        }

        table {
            width: 100%;
            border-collapse: collapse;
            margin-top: 20px;
        }

        th, td {
            border: 1px solid #ddd;
            padding: 12px;
            text-align: left;
        }

        th {
            background: #315c45;
            color: white;
        }

        tr:nth-child(even) {
            background: #f2f2f2;
        }
    </style>
</head>

<body>

<div class="container">

    <h1>PawsMap - Animal Reports</h1>
    <p>Community Stray Animal Reports</p>

    <table>
        <tr>
            <th>ID</th>
            <th>Username</th>
            <th>Date & Time</th>
            <th>Device Information</th>
            <th>Location</th>
            <th>Latitude</th>
            <th>Longitude</th>
            <th>Category</th>
            <th>Description</th>
        </tr>

        <?php if ($result && $result->num_rows > 0): ?>

            <?php while ($row = $result->fetch_assoc()): ?>

                <tr>
                    <td><?= htmlspecialchars($row['id']) ?></td>
                    <td><?= htmlspecialchars($row['username']) ?></td>
                    <td><?= htmlspecialchars($row['created_at']) ?></td>
                    <td><?= htmlspecialchars($row['user_agent']) ?></td>
                    <td><?= htmlspecialchars($row['location_name'] ?? '') ?></td>
                    <td><?= htmlspecialchars($row['latitude']) ?></td>
                    <td><?= htmlspecialchars($row['longitude']) ?></td>
                    <td><?= htmlspecialchars($row['category']) ?></td>
                    <td><?= htmlspecialchars($row['description']) ?></td>
                </tr>

            <?php endwhile; ?>

        <?php else: ?>

            <tr>
                <td colspan="9">No animal reports found.</td>
            </tr>

        <?php endif; ?>

    </table>

</div>

</body>
</html>

<?php
$conn->close();
?>
