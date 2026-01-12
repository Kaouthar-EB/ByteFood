<?php
include_once '../config/database.php';

$database = new Database();
$db = $database->getConnection();

$data = json_decode(file_get_contents("php://input"));

if (
    !empty($data->user_id) && !empty($data->items) && !empty($data->total_amount)
    && !empty($data->delivery_address) && !empty($data->phone)
) {

    try {
        $db->beginTransaction();

        // Insert order
        $query = "INSERT INTO orders (user_id, total_amount, delivery_address, phone, notes) 
                  VALUES (:user_id, :total_amount, :delivery_address, :phone, :notes)";

        $stmt = $db->prepare($query);

        $stmt->bindParam(":user_id", $data->user_id);
        $stmt->bindParam(":total_amount", $data->total_amount);
        $stmt->bindParam(":delivery_address", $data->delivery_address);
        $stmt->bindParam(":phone", $data->phone);
        $notes = isset($data->notes) ? $data->notes : null;
        $stmt->bindParam(":notes", $notes);

        $stmt->execute();
        $order_id = $db->lastInsertId();

        // Insert order items
        $item_query = "INSERT INTO order_items (order_id, item_id, quantity, price) 
                       VALUES (:order_id, :item_id, :quantity, :price)";
        $item_stmt = $db->prepare($item_query);

        foreach ($data->items as $item) {
            $item_stmt->bindParam(":order_id", $order_id);
            $item_stmt->bindParam(":item_id", $item->item_id);
            $item_stmt->bindParam(":quantity", $item->quantity);
            $item_stmt->bindParam(":price", $item->price);
            $item_stmt->execute();
        }

        // Clear cart
        $clear_cart = "DELETE FROM cart WHERE user_id = :user_id";
        $clear_stmt = $db->prepare($clear_cart);
        $clear_stmt->bindParam(":user_id", $data->user_id);
        $clear_stmt->execute();

        $db->commit();

        http_response_code(201);
        echo json_encode(array(
            "success" => true,
            "message" => "Order placed successfully",
            "order_id" => $order_id
        ));
    } catch (Exception $e) {
        $db->rollBack();
        http_response_code(503);
        echo json_encode(array(
            "success" => false,
            "message" => "Unable to place order: " . $e->getMessage()
        ));
    }
} else {
    http_response_code(400);
    echo json_encode(array(
        "success" => false,
        "message" => "Unable to place order. Data is incomplete"
    ));
}
?>