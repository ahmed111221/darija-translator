<?php
$apiUrl = getenv('TRANSLATOR_API_URL') ?: 'http://localhost:8080/darija-translator/api/translator';
$username = getenv('TRANSLATOR_USER') ?: 'admin';
$password = getenv('TRANSLATOR_PASSWORD') ?: 'admin123';

$source = $_POST['text'] ?? '';
$translation = null;
$error = null;

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $source = trim($source);
    if ($source === '') {
        $error = "Enter some text to translate.";
    } else {
        $url = $apiUrl . '?text=' . rawurlencode($source);
        $context = stream_context_create([
            'http' => [
                'method' => 'GET',
                'header' => 'Authorization: Basic ' . base64_encode($username . ':' . $password) . "\r\n",
                'ignore_errors' => true,
                'timeout' => 45,
            ],
        ]);
        $response = @file_get_contents($url, false, $context);
        if ($response === false) {
            $error = "Cannot reach the Java REST service on WildFly.";
        } else {
            $payload = json_decode($response, true);
            if (isset($payload['translation'])) {
                $translation = $payload['translation'];
            } else {
                $error = $payload['error'] ?? $response;
            }
        }
    }
}
?>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Darija Translator — PHP client</title>
    <style>
        body { font-family: Georgia, serif; background: #2b0a16; color: #f7f1e8; margin: 0; }
        .card { max-width: 560px; margin: 8vh auto; padding: 32px; background: rgba(255,255,255,0.06); border-radius: 18px; }
        h1 { color: #d4af37; margin-top: 0; }
        textarea, button { width: 100%; box-sizing: border-box; font: inherit; }
        textarea { min-height: 120px; border-radius: 10px; padding: 12px; }
        button { margin-top: 12px; padding: 12px; border: 0; border-radius: 999px; background: #d4af37; color: #2b0a16; font-weight: 700; cursor: pointer; }
        .result { margin-top: 20px; padding: 16px; background: rgba(0,0,0,0.25); border-radius: 12px; }
        .error { color: #ffb4b0; }
    </style>
</head>
<body>
<div class="card">
    <h1>Darija Translator</h1>
    <p>PHP client calling the Jakarta REST endpoint on WildFly.</p>
    <form method="post">
        <textarea name="text" placeholder="Type English text..."><?php echo htmlspecialchars($source, ENT_QUOTES, 'UTF-8'); ?></textarea>
        <button type="submit">Translate to Darija</button>
    </form>
    <?php if ($translation !== null): ?>
        <div class="result">
            <strong>Darija</strong>
            <p><?php echo htmlspecialchars($translation, ENT_QUOTES, 'UTF-8'); ?></p>
        </div>
    <?php endif; ?>
    <?php if ($error !== null): ?>
        <p class="error"><?php echo htmlspecialchars($error, ENT_QUOTES, 'UTF-8'); ?></p>
    <?php endif; ?>
</div>
</body>
</html>
