$imageDir = "C:\Users\Fazal\Downloads\Food-Order-Management-System-master\food-order-frontend\public\images\menu-items"

$items = @(
    "chicken-wings", "french-fries", "onion-rings", "mozzarella-sticks",
    "bruschetta", "nachos", "stuffed-mushrooms", "shrimp-cocktail",
    "caesar-salad", "mini-tacos",
    "chicken-alfredo", "beef-burger", "grilled-salmon", "vegetable-stir-fry",
    "bbq-ribs", "chicken-curry", "beef-stroganoff", "mushroom-risotto",
    "grilled-lamb-chops", "pasta-primavera",
    "tiramisu", "cheesecake", "apple-pie", "brownie",
    "creme-brulee", "chocolate-mousse", "fruit-tart", "pancakes",
    "waffles", "baklava",
    "lemonade", "iced-tea", "coffee", "milkshake",
    "smoothie", "green-tea", "mango-juice", "watermelon-juice",
    "hot-chocolate", "mint-lemonade"
)

$origWorked = 0
$total = $items.Count

foreach ($item in $items) {
    $outputPath = Join-Path $imageDir "$item.jpg"
    
    # Skip if already exists and seems valid
    if ((Test-Path $outputPath) -and ((Get-Item $outputPath).Length -gt 15000)) {
        Write-Host "SKIP (exists): $item.jpg"
        $origWorked++
        continue
    }
    
    try {
        $searchUrl = "https://unsplash.com/s/photos/$item"
        $html = curl.exe -L -k -s $searchUrl
        
        # Find all src URLs from images.unsplash.com (free/non-premium photos)
        # These are the CDN URLs for actual Unsplash-hosted images
        $pattern = 'src="(https://images\.unsplash\.com/photo-[^?"]+)'
        $matches = [regex]::Matches($html, $pattern)
        
        $downloaded = $false
        foreach ($match in $matches) {
            $cdnBase = $match.Groups[1].Value
            # Build high-res URL
            $cdnUrl = "$cdnBase`?fm=jpg&q=85&w=2000&fit=max"
            
            $tempOut = Join-Path $imageDir "$item.tmp"
            Remove-Item $tempOut -ErrorAction Ignore
            
            curl.exe -L -k -s -o $tempOut $cdnUrl
            
            if ((Test-Path $tempOut) -and ((Get-Item $tempOut).Length -gt 15000)) {
                Move-Item -Force $tempOut $outputPath
                $sizeKB = [math]::Round((Get-Item $outputPath).Length / 1KB)
                Write-Host "OK: $item.jpg ($sizeKB KB)"
                $origWorked++
                $downloaded = $true
                break
            }
            Remove-Item $tempOut -ErrorAction Ignore
        }
        
        if (-not $downloaded) {
            Write-Host "FAIL: $item.jpg - no valid image found"
        }
    } catch {
        Write-Host "ERROR: $item.jpg - $_"
    }
}

Write-Host "`n=== DONE: $origWorked/$total ==="
