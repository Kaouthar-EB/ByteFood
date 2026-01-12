<?php
header("Access-Control-Allow-Origin: *");
header("Content-Type: application/json; charset=UTF-8");

// Since API is stateless (managed by client), just return success
http_response_code(200);
echo json_encode(array("success" => true, "message" => "Logged out successfully"));
?>