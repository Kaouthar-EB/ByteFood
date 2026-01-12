<?php
include_once '../config/database.php';

$database = new Database();
$db = $database->getConnection();

$user_id = isset($_GET['user_id']) ? $_GET['user_id'] : null;

if (!$user_id) {
    http_response_code(400);
    echo json_encode(array("success" => false, "message" => "User ID required"));
    exit;
}

try {
    $query = "SELECT * FROM orders WHERE user_id = :user_id ORDER BY created_at DESC";
    $stmt = $db->prepare($query);
    $stmt->bindParam(":user_id", $user_id);
    $stmt->execute();

    $orders = array();

    while ($row = $stmt->fetch(PDO::FETCH_ASSOC)) {
        $order_id = $row['order_id'];

        // Fetch items for this order
        $item_query = "SELECT oi.*, mi.name, mi.image_url 
                       FROM order_items oi 
                       JOIN menu_items mi ON oi.item_id = mi.item_id 
                       WHERE oi.order_id = :order_id";
        $item_stmt = $db->prepare($item_query);
        $item_stmt->bindParam(":order_id", $order_id);
        $item_stmt->execute();

        $row['items'] = $item_stmt->fetchAll(PDO::FETCH_ASSOC);
        array_push($orders, $row);
    }

    http_response_code(200);
    echo json_encode(array(
        "success" => true,
        "data" => $orders
    ));
} catch (Exception $e) {
    http_response_code(500);
    echo json_encode(array(
        "success" => false,
        "message" => "Error: " . $e->getMessage()
    ));
}
?>