$listener = New-Object System.Net.HttpListener
$urlPrefix = "http://localhost:8080/"
$listener.Prefixes.Add($urlPrefix)

$projectDir = "c:\work1\WXCampus\WXCampus"
$webRoot = Join-Path $projectDir "WebRoot"
$demoDir = Join-Path $projectDir "demo"

Write-Host "========================================"
Write-Host "  校园跑腿服务 - 静态文件服务器"
Write-Host "========================================"
Write-Host ""
Write-Host "访问地址:"
Write-Host "  主页:      http://localhost:8080/index/index.html"
Write-Host "  跑腿主页:  http://localhost:8080/demo/index.html"
Write-Host "  发布订单:  http://localhost:8080/demo/publish.html"
Write-Host "  我的订单:  http://localhost:8080/demo/orders.html"
Write-Host "  订单详情:  http://localhost:8080/demo/orderDetail.html"
Write-Host "  接单大厅:  http://localhost:8080/demo/pendingOrders.html"
Write-Host ""
Write-Host "按 Ctrl+C 停止服务器"
Write-Host ""

try {
    $listener.Start()
    Write-Host "服务器已启动，监听端口 8080..."
    Write-Host ""
    
    while ($listener.IsListening) {
        $context = $listener.GetContext()
        $request = $context.Request
        $response = $context.Response
        
        $localPath = $request.Url.LocalPath
        if ($localPath -eq "/") {
            $localPath = "/demo/index.html"
        }
        
        $filePath = $null
        $contentType = "text/html"
        
        if ($localPath.StartsWith("/demo/")) {
            $filePath = Join-Path $projectDir $localPath.TrimStart("/")
        } else {
            $filePath = Join-Path $webRoot $localPath.TrimStart("/")
        }
        
        if ($localPath.EndsWith(".css")) {
            $contentType = "text/css"
        } elseif ($localPath.EndsWith(".js")) {
            $contentType = "application/javascript"
        } elseif ($localPath.EndsWith(".png")) {
            $contentType = "image/png"
        } elseif ($localPath.EndsWith(".jpg") -or $localPath.EndsWith(".jpeg")) {
            $contentType = "image/jpeg"
        } elseif ($localPath.EndsWith(".gif")) {
            $contentType = "image/gif"
        }
        
        if (Test-Path $filePath -PathType Leaf) {
            $bytes = [System.IO.File]::ReadAllBytes($filePath)
            $response.ContentLength64 = $bytes.Length
            $response.ContentType = $contentType
            $response.OutputStream.Write($bytes, 0, $bytes.Length)
            Write-Host "[200] $localPath"
        } else {
            $response.StatusCode = 404
            $responseContent = "<html><body><h1>404 - Not Found</h1><p>File: $localPath</p></body></html>"
            $bytes = [System.Text.Encoding]::UTF8.GetBytes($responseContent)
            $response.ContentLength64 = $bytes.Length
            $response.OutputStream.Write($bytes, 0, $bytes.Length)
            Write-Host "[404] $localPath"
        }
        
        $response.Close()
    }
} catch {
    Write-Host "错误: $_"
    Read-Host "按回车键退出"
} finally {
    $listener.Stop()
    $listener.Close()
}
