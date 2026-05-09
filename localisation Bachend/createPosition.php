<?php
ini_set('display_errors', 1);
error_reporting(E_ALL);

include_once __DIR__ . '/service/PositionService.php';

if ($_SERVER["REQUEST_METHOD"] == "POST") {

    $latitude = $_POST["latitude"] ?? null;
    $longitude = $_POST["longitude"] ?? null;
    $datePosition = $_POST["date_position"] ?? null;
    $imei = $_POST["imei"] ?? null;

    if ($latitude && $longitude && $datePosition && $imei) {

        try {
            $service = new PositionService();

            $position = new Position(
                null,
                $latitude,
                $longitude,
                $datePosition,
                $imei
            );

            $service->create($position);

            echo "Position enregistrée avec succès";

        } catch (Exception $e) {
            echo "Erreur serveur : " . $e->getMessage();
        }

    } else {
        echo "Paramètres manquants";
    }

} else {
    echo "Méthode non autorisée";
}
?>