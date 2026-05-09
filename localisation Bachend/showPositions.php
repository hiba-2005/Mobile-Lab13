<?php
header('Content-Type: application/json; charset=utf-8');

include_once __DIR__ . '/service/PositionService.php';

try {
    $ps = new PositionService();
    $positions = $ps->getAll();

    if ($positions == null) {
        $positions = [];
    }

    echo json_encode([
        "positions" => $positions
    ]);

} catch (Exception $e) {
    echo json_encode([
        "positions" => [],
        "error" => $e->getMessage()
    ]);
}