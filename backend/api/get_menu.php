<?php
include_once '../config/database.php';

$database = new Database();
$db = $database->getConnection();

$category = isset($_GET['category']) ? $_GET['category'] : null;

try {
    $query = "SELECT * FROM menu_items WHERE is_available = 1";
    if ($category) {
        $query .= " AND category = :category";
    }
    $query .= " ORDER BY category, name";

    $stmt = $db->prepare($query);

    if ($category) {
        $stmt->bindParam(":category", $category);
    }

    $stmt->execute();

    $items = array();
    while ($row = $stmt->fetch(PDO::FETCH_ASSOC)) {
        array_push($items, $row);
    }

    http_response_code(200);
    echo json_encode(array(
        "success" => true,
        "data" => $items
    ));
} catch (Exception $e) {
    http_response_code(500);
    echo json_encode(array(
        "success" => false,
        "message" => "Error: " . $e->getMessage()
    ));
}
?>