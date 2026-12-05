<?php

function errorResponse($status, $message)
{
    http_response_code($status);
    header('Content-Type: application/xml; charset=UTF-8');
    echo '<error><message>' . htmlspecialchars($message, ENT_XML1, 'UTF-8') . '</message></error>';
    exit;
}

$service = $_GET['service'] ?? '';
$endpoint = $_GET['path'] ?? '';
$method = $_SERVER['REQUEST_METHOD'];
$override = $_SERVER['HTTP_X_HTTP_METHOD_OVERRIDE'] ?? '';
if ($override !== '') {
    if ($method !== 'POST' || !in_array($override, ['PATCH', 'DELETE'], true)) {
        errorResponse(400, 'Недопустимый метод запроса.');
    }
    $method = $override;
}
if (!is_string($endpoint) || strlen($endpoint) > 2048) {
    errorResponse(400, 'Некорректный адрес запроса.');
}

if ($service === 'org') {
    $base = 'https://127.0.0.1:32481';
    $routes = [
        'GET' => '~\A/organizations/(?:-?[0-9]+|count-annual-turnover)\z~',
        'POST' => '~\A/organizations(?:/search)?\z~',
        'PATCH' => '~\A/organizations/-?[0-9]+\z~',
        'DELETE' => '~\A/organizations/(?:-?[0-9]+|type/[A-Za-z_]+)\z~',
    ];
} elseif ($service === 'people') {
    $base = 'https://127.0.0.1:32484/orgmanager';
    $routes = [
        'GET' => '~\A/persons(?:/-?[0-9]+)?\z~',
        'POST' => '~\A/(?:persons|fire/all/-?[0-9]+|merge/-?[0-9]+/-?[0-9]+/new-name/new-address)\z~',
        'PATCH' => '~\A/persons/-?[0-9]+\z~',
        'DELETE' => '~\A/persons/-?[0-9]+\z~',
    ];
} else {
    errorResponse(404, 'Сервис не найден.');
}

[$path, $query] = array_pad(explode('?', $endpoint, 2), 2, '');
if (!isset($routes[$method]) || !preg_match($routes[$method], $path)) {
    errorResponse(404, 'Операция не найдена.');
}

if ($query !== '' && ($path !== '/organizations/count-annual-turnover'
        || !preg_match('~\AannualTurnover=[a-zA-Z0-9._+%\~-]*\z~', $query))) {
    errorResponse(400, 'Некорректные параметры запроса.');
}

$http = [
    'method' => $method,
    'header' => 'Accept: application/xml',
    'follow_location' => 0,
    'ignore_errors' => true,
    'timeout' => 35,
];

if ($method === 'POST' || $method === 'PATCH') {
    $contentType = explode(';', $_SERVER['CONTENT_TYPE'] ?? '', 2)[0];
    $body = file_get_contents('php://input');
    if ($body !== '' || $method === 'PATCH') {
        if (strtolower(trim($contentType)) !== 'application/xml') {
            errorResponse(415, 'Ожидается application/xml.');
        }
        $http['header'] .= "\r\nContent-Type: application/xml";
        $http['content'] = $body;
    }
}

$context = stream_context_create([
    'http' => $http,
    'ssl' => ['cafile' => __DIR__ . '/server-cert.pem'],
]);
$response = @file_get_contents($base . $endpoint, false, $context);
if ($response === false || !preg_match('~^HTTP/\S+ ([2-5][0-9]{2})(?:\s|$)~', $http_response_header[0] ?? '', $status)) {
    errorResponse(502, 'Сервис временно недоступен.');
}

http_response_code((int) $status[1]);
header('Content-Type: application/xml; charset=UTF-8');
echo $response;
