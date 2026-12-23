@param String title
@param String customerId
@param int port
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${title}</title>
    <style>
        body { font-family: system-ui, sans-serif; margin: 3rem auto; max-width: 48rem; padding: 0 1rem; }
        code { background: #f4f4f4; padding: 0.15rem 0.35rem; border-radius: 4px; }
        a { color: #2563eb; }
    </style>
</head>
<body>
    <h1>${title}</h1>
    <p>Banking customer aggregation service with Resilience4j retries for downstream APIs.</p>
    <p>
        Try the example endpoint:
        <a href="/api/banking/customers/${customerId}/summary">/api/banking/customers/${customerId}/summary</a>
    </p>
    <p>Service is running on port <code>${port}</code>.</p>
</body>
</html>
