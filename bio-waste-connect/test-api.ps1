param(
    [switch]$SkipStart,
    [string]$BaseUrl = "http://localhost:8080"
)

$adminToken = $null
$userToken = $null
$vendorToken = $null
$requestId = $null
$stateId = $null
$districtId = $null
$cityId = $null
$categoryId = $null

function Test-Endpoint {
    param($Name, $Method, $Url, $Body, $Token, $ExpectedStatus = 200)
    
    $headers = @{"Content-Type" = "application/json"}
    if ($Token) { $headers["Authorization"] = "Bearer $Token" }
    
    try {
        if ($Body) {
            $resp = Invoke-RestMethod -Uri $Url -Method $Method -Headers $headers -Body ($Body | ConvertTo-Json -Depth 10 -Compress) -ContentType "application/json"
        } else {
            $resp = Invoke-RestMethod -Uri $Url -Method $Method -Headers $headers
        }
        Write-Host "[PASS] $Name" -ForegroundColor Green
        return $resp
    } catch {
        Write-Host "[FAIL] $Name" -ForegroundColor Red
        Write-Host "  Status: $($_.Exception.Response.StatusCode.value__)" -ForegroundColor Red
        try {
            $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
            $body = $reader.ReadToEnd()
            Write-Host "  Body: $body" -ForegroundColor Red
        } catch {}
        return $null
    }
}

# 1. Start server if needed
if (-not $SkipStart) {
    Write-Host "`n=== Starting Server ===" -ForegroundColor Cyan
    $job = Start-Job -ScriptBlock {
        Set-Location "C:\Users\plmpl\Downloads\piaansu\bio-waste-connect"
        mvn spring-boot:run 2>&1 | Out-Null
    }
    
    Write-Host "Waiting for server to start..." -ForegroundColor Yellow
    $timeout = 60
    $started = $false
    while ($timeout -gt 0 -and -not $started) {
        try {
            $resp = Invoke-WebRequest -Uri "$BaseUrl/api/auth/login" -Method Post -ContentType "application/json" -Body '{"email":"test","password":"test","role":"USER"}' -UseBasicParsing -TimeoutSec 2
            $started = $true
        } catch {
            Start-Sleep 3
            $timeout -= 3
        }
    }
    if (-not $started) {
        Write-Host "Server failed to start within 60s" -ForegroundColor Red
        exit 1
    }
    Write-Host "Server is running!" -ForegroundColor Green
}

Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "  API Integration Tests" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan

# 2. Master Data (public)
Write-Host "`n--- Master Data APIs ---" -ForegroundColor Cyan
$statesResp = Test-Endpoint -Name "GET /api/master/states" -Method Get -Url "$BaseUrl/api/master/states"
if ($statesResp -and $statesResp.data) {
    $stateId = $statesResp.data[0].id
    Write-Host "  State ID: $stateId" -ForegroundColor Gray
}

$categoriesResp = Test-Endpoint -Name "GET /api/master/waste-categories" -Method Get -Url "$BaseUrl/api/master/waste-categories"
if ($categoriesResp -and $categoriesResp.data) {
    $categoryId = $categoriesResp.data[0].id
    Write-Host "  Category ID: $categoryId" -ForegroundColor Gray
}

if ($stateId) {
    $districtsResp = Test-Endpoint -Name "GET /api/master/districts?stateId=$stateId" -Method Get -Url "$BaseUrl/api/master/districts?stateId=$stateId"
    if ($districtsResp -and $districtsResp.data -and $districtsResp.data.Count -gt 0) {
        $districtId = $districtsResp.data[0].id
        Write-Host "  District ID: $districtId" -ForegroundColor Gray
    }
}

if ($districtId) {
    $citiesResp = Test-Endpoint -Name "GET /api/master/cities?districtId=$districtId" -Method Get -Url "$BaseUrl/api/master/cities?districtId=$districtId"
    if ($citiesResp -and $citiesResp.data -and $citiesResp.data.Count -gt 0) {
        $cityId = $citiesResp.data[0].id
        Write-Host "  City ID: $cityId" -ForegroundColor Gray
    }
}

# 3. Auth APIs
Write-Host "`n--- Auth APIs ---" -ForegroundColor Cyan
$loginResp = Test-Endpoint -Name "POST /api/auth/login (ADMIN)" -Method Post -Url "$BaseUrl/api/auth/login" -Body @{email="admin@biowaste.com";password="admin123";role="ADMIN"}
if ($loginResp -and $loginResp.data) { $adminToken = $loginResp.data.token }

$loginResp2 = Test-Endpoint -Name "POST /api/auth/login (USER)" -Method Post -Url "$BaseUrl/api/auth/login" -Body @{email="admin@biowaste.com";password="admin123";role="USER"}
# This should fail because admin is not a USER

# Register user
$userEmail = "testuser$(Get-Random -Minimum 1000 -Maximum 9999)@example.com"
$registerResp = Test-Endpoint -Name "POST /api/auth/register/user" -Method Post -Url "$BaseUrl/api/auth/register/user" -Body @{
    name="Test User"
    mobile="9876543210"
    email=$userEmail
    company="Test Corp"
    stateId=$stateId
    districtId=$districtId
    cityId=$cityId
    pincode="123456"
    password="password123"
}
if ($registerResp -and $registerResp.data) {
    $userToken = $registerResp.data.token
    Write-Host "  User Email: $userEmail" -ForegroundColor Gray
    Write-Host "  User Token received" -ForegroundColor Gray
}

# Register vendor
$vendorEmail = "testvendor$(Get-Random -Minimum 1000 -Maximum 9999)@example.com"
$registerVendorResp = Test-Endpoint -Name "POST /api/auth/register/vendor" -Method Post -Url "$BaseUrl/api/auth/register/vendor" -Body @{
    name="Test Vendor"
    contact="9876543211"
    company="Vendor Corp"
    email=$vendorEmail
    stateId=$stateId
    districtId=$districtId
    cityId=$cityId
    pincode="123456"
    password="password123"
    preferredCategoryIds=@($categoryId)
}
if ($registerVendorResp -and $registerVendorResp.data) {
    $vendorToken = $registerVendorResp.data.token
    Write-Host "  Vendor Email: $vendorEmail" -ForegroundColor Gray
    Write-Host "  Vendor Token received" -ForegroundColor Gray
}

# Login as the new user
$loginUserResp = Test-Endpoint -Name "POST /api/auth/login (new USER)" -Method Post -Url "$BaseUrl/api/auth/login" -Body @{email=$userEmail;password="password123";role="USER"}
if ($loginUserResp -and $loginUserResp.data) { $userToken = $loginUserResp.data.token }

# Login as the new vendor
$loginVendorResp = Test-Endpoint -Name "POST /api/auth/login (new VENDOR)" -Method Post -Url "$BaseUrl/api/auth/login" -Body @{email=$vendorEmail;password="password123";role="VENDOR"}
if ($loginVendorResp -and $loginVendorResp.data) { $vendorToken = $loginVendorResp.data.token }

# 4. User APIs
Write-Host "`n--- User APIs ---" -ForegroundColor Cyan
if ($userToken) {
    Test-Endpoint -Name "GET /api/users/profile" -Method Get -Url "$BaseUrl/api/users/profile" -Token $userToken
    
    $createReqResp = Test-Endpoint -Name "POST /api/users/requests" -Method Post -Url "$BaseUrl/api/users/requests" -Token $userToken -Body @{
        categoryId=$categoryId
        quantity=50.0
        unit="kilograms"
        pickupLocation="123 Main St, City"
        pickupDate="2026-06-25"
        pickupTime="10:00:00"
        vendorId=1
        hazardous=$false
        contactPerson="Test Contact"
        specialInstructions="Handle with care"
    }
    if ($createReqResp -and $createReqResp.data) {
        $requestId = $createReqResp.data.id
        Write-Host "  Request ID: $requestId" -ForegroundColor Gray
    }
    
    if ($requestId) {
        Test-Endpoint -Name "GET /api/users/requests" -Method Get -Url "$BaseUrl/api/users/requests" -Token $userToken
        Test-Endpoint -Name "GET /api/users/requests/$requestId" -Method Get -Url "$BaseUrl/api/users/requests/$requestId" -Token $userToken
    }
}

# 5. Vendor APIs
Write-Host "`n--- Vendor APIs ---" -ForegroundColor Cyan
if ($vendorToken) {
    Test-Endpoint -Name "GET /api/vendors/profile" -Method Get -Url "$BaseUrl/api/vendors/profile" -Token $vendorToken
    
    if ($requestId) {
        $vendorAcceptResp = Test-Endpoint -Name "POST /api/vendors/requests/$requestId/accept" -Method Post -Url "$BaseUrl/api/vendors/requests/$requestId/accept" -Token $vendorToken -Body @{
            pickupCost=500.00
            disposalMethod="Incineration"
        }
    }
    
    Test-Endpoint -Name "GET /api/vendors/dashboard/kpis" -Method Get -Url "$BaseUrl/api/vendors/dashboard/kpis" -Token $vendorToken
}

# 6. Admin APIs
Write-Host "`n--- Admin APIs ---" -ForegroundColor Cyan
if ($adminToken) {
    Test-Endpoint -Name "GET /api/admin/users" -Method Get -Url "$BaseUrl/api/admin/users" -Token $adminToken
    Test-Endpoint -Name "GET /api/admin/vendors" -Method Get -Url "$BaseUrl/api/admin/vendors" -Token $adminToken
    Test-Endpoint -Name "GET /api/admin/payments/pending" -Method Get -Url "$BaseUrl/api/admin/payments/pending" -Token $adminToken
    Test-Endpoint -Name "GET /api/admin/subscriptions/pending" -Method Get -Url "$BaseUrl/api/admin/subscriptions/pending" -Token $adminToken
}

Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "  Tests Complete" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Summary:" -ForegroundColor Yellow
Write-Host "  Admin Token: $(if($adminToken){'OK'}else{'FAIL'})" -ForegroundColor $(if($adminToken){'Green'}else{'Red'})
Write-Host "  User Token: $(if($userToken){'OK'}else{'FAIL'})" -ForegroundColor $(if($userToken){'Green'}else{'Red'})
Write-Host "  Vendor Token: $(if($vendorToken){'OK'}else{'FAIL'})" -ForegroundColor $(if($vendorToken){'Green'}else{'Red'})
Write-Host "  Request Created: $(if($requestId){'OK (ID: '+$requestId+')'}else{'FAIL'})" -ForegroundColor $(if($requestId){'Green'}else{'Red'})
Write-Host ""
Write-Host "User Email: $userEmail" -ForegroundColor Gray
Write-Host "Vendor Email: $vendorEmail" -ForegroundColor Gray
Write-Host "Password: password123" -ForegroundColor Gray
