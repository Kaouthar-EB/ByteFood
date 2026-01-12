<?php
include_once '../config/database.php';

$database = new Database();
$db = $database->getConnection();

$data = json_decode(file_get_contents("php://input"));

if (
    !empty($data->username) && !empty($data->email) && !empty($data->password)
    && !empty($data->full_name)
) {

    try {
        $query = "INSERT INTO users (username, email, password, full_name, phone, address) 
                  VALUES (:username, :email, :password, :full_name, :phone, :address)";

        $stmt = $db->prepare($query);

        $password_hash = password_hash($data->password, PASSWORD_BCRYPT);

        $stmt->bindParam(":username", $data->username);
        $stmt->bindParam(":email", $data->email);
        $stmt->bindParam(":password", $password_hash);
        $stmt->bindParam(":full_name", $data->full_name);
        $phone = isset($data->phone) ? $data->phone : null;
        $stmt->bindParam(":phone", $phone);
        $address = isset($data->address) ? $data->address : null;
        $stmt->bindParam(":address", $address);

        if ($stmt->execute()) {
            http_response_code(201);
            echo json_encode(array(
                "success" => true,
                "message" => "User registered successfully"
            ));
        } else {
            http_response_code(503);
            echo json_encode(array(
                "success" => false,
                "message" => "Unable to register user"
            ));
        }
    } catch (PDOException $e) {
        if ($e->errorInfo[1] == 1062) { // Duplicate entry
            http_response_code(409);
            echo json_encode(array(
                "success" => false,
                "message" => "Username or email already exists"
            ));
        } else {
            http_response_code(500);
            echo json_encode(array(
                "success" => false,
                "message" => "Error: " . $e->getMessage()
            ));
        }
    }
} else {
    http_response_code(400);
    echo json_encode(array(
        "success" => false,
        "message" => "Incomplete data"
    ));
}
?>