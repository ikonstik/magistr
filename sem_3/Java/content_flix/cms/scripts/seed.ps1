# Заполняет локальный API тестовыми данными.
# Запуск из папки cms:  powershell -ExecutionPolicy Bypass -File .\scripts\seed.ps1
# Повторный запуск создаст ещё один такой же набор.

param(
	[string]$BaseUrl = "http://localhost:8080"
)

$ErrorActionPreference = "Stop"
Add-Type -AssemblyName System.Net.Http

$client = [System.Net.Http.HttpClient]::new()
$client.Timeout = [TimeSpan]::FromMinutes(2)

function Send-Api {
	param(
		[string]$Method,
		[string]$Path,
		[object]$Body,
		[string]$Token,
		[int[]]$Allowed = @()
	)

	$json = $null
	if ($null -ne $Body) {
		$json = $Body | ConvertTo-Json -Compress -Depth 6
	}

	for ($attempt = 1; $attempt -le 8; $attempt++) {
		$request = [System.Net.Http.HttpRequestMessage]::new(
			[System.Net.Http.HttpMethod]::new($Method),
			"$BaseUrl$Path")
		if ($Token) {
			[void]$request.Headers.TryAddWithoutValidation("Authorization", "Bearer $Token")
		}
		if ($null -ne $json) {
			$request.Content = [System.Net.Http.StringContent]::new(
				$json,
				[System.Text.Encoding]::UTF8,
				"application/json")
		}

		$response = $client.SendAsync($request).GetAwaiter().GetResult()
		try {
			$text = $response.Content.ReadAsStringAsync().GetAwaiter().GetResult()
			$status = [int]$response.StatusCode
		} finally {
			$response.Dispose()
			$request.Dispose()
		}

		if ($status -eq 429) {
			Write-Host "Лимит входа, жду 60 секунд"
			Start-Sleep -Seconds 60
			continue
		}
		if ($Allowed -contains $status) {
			return $null
		}
		if ($status -lt 200 -or $status -ge 300) {
			throw "$Method $Path -> $status $text"
		}
		if ([string]::IsNullOrWhiteSpace($text)) {
			return $null
		}
		return $text | ConvertFrom-Json
	}

	throw "Слишком много ответов 429 для $Method $Path"
}

function New-Content {
	param($Type, $Path, $Body, $Token)
	$created = Send-Api -Method POST -Path $Path -Body $Body -Token $Token
	return [pscustomobject]@{
		Type = $Type
		Id = [long]$created.id
		Title = $Body.title
	}
}

Write-Host "Проверяю $BaseUrl"
Send-Api -Method GET -Path "/api/articles" | Out-Null

$accounts = @()
foreach ($number in 1..10) {
	$name = "user{0:D2}" -f $number
	$email = "$name@example.com"
	$author = "Автор $number"
	Send-Api -Method POST -Path "/api/auth/register" -Allowed 409 -Body @{
		username = $name
		email = $email
		password = "password1"
	} | Out-Null
	$login = Send-Api -Method POST -Path "/api/auth/login" -Body @{
		username = $name
		password = "password1"
	}
	$accounts += [pscustomobject]@{
		Name = $name
		Author = $author
		Token = $login.token
	}
	Write-Host "Пользователь $name готов"
}

$catalog = @()
foreach ($account in $accounts) {
	foreach ($index in 1..2) {
		$catalog += New-Content -Type "ARTICLE" -Path "/api/articles" -Token $account.Token -Body @{
			title = "Статья $index пользователя $($account.Name)"
			text = "Текст статьи $index. Автор записи $($account.Author)."
			author = $account.Author
			publishedAt = "2026-12-08"
		}
	}
	foreach ($index in 1..3) {
		$catalog += New-Content -Type "VIDEO" -Path "/api/videos" -Token $account.Token -Body @{
			title = "Видео $index пользователя $($account.Name)"
			url = "https://example.com/$($account.Name)/video-$index.mp4"
			durationSeconds = 60 * $index
			author = $account.Author
		}
	}
	foreach ($index in 1..5) {
		$catalog += New-Content -Type "PODCAST" -Path "/api/podcasts" -Token $account.Token -Body @{
			title = "Подкаст $index пользователя $($account.Name)"
			audioUrl = "https://example.com/$($account.Name)/podcast-$index.mp3"
			author = $account.Author
		}
	}
	Write-Host "Контент $($account.Name) создан"
}

$commentCount = 0
$replyCount = 0
for ($itemIndex = 0; $itemIndex -lt $catalog.Count; $itemIndex++) {
	$item = $catalog[$itemIndex]
	foreach ($commentIndex in 1..4) {
		$commenter = $accounts[($itemIndex + $commentIndex) % $accounts.Count]
		$comment = Send-Api -Method POST -Path "/api/comments" -Token $commenter.Token -Body @{
			contentId = $item.Id
			contentType = $item.Type
			text = "Комментарий $commentIndex к «$($item.Title)»"
		}
		$commentCount++
		if ($commentIndex -le 2) {
			foreach ($replyIndex in 1..2) {
				$replier = $accounts[($itemIndex + $commentIndex + $replyIndex) % $accounts.Count]
				Send-Api -Method POST -Path "/api/comments/$($comment.id)/replies" -Token $replier.Token -Body @{
					text = "Ответ $replyIndex на комментарий $commentIndex"
				} | Out-Null
				$replyCount++
			}
		}
	}
}

$client.Dispose()
Write-Host "Готово: пользователей $($accounts.Count), материалов $($catalog.Count), комментариев $commentCount, ответов $replyCount"
