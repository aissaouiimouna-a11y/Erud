param(
    [string]$ReportDir = "target\site"
)

$projectDir = Resolve-Path (Join-Path $PSScriptRoot "..")
$reportDir = Join-Path $projectDir $ReportDir
$surefireDir = Join-Path $projectDir "target\surefire-reports"
New-Item -ItemType Directory -Force $reportDir | Out-Null

function EscapeHtml([string]$value) {
    if ($null -eq $value) { return "" }
    return [System.Security.SecurityElement]::Escape($value)
}

$suites = @()
$totalTests = 0
$totalFailures = 0
$totalErrors = 0
$totalSkipped = 0
$totalTime = 0.0

Get-ChildItem $surefireDir -Filter "TEST-*.xml" -ErrorAction SilentlyContinue | ForEach-Object {
    $doc = New-Object System.Xml.XmlDocument
    $doc.Load($_.FullName)
    $root = $doc.DocumentElement

    $tests = [int]$root.GetAttribute("tests")
    $failures = [int]$root.GetAttribute("failures")
    $errors = [int]$root.GetAttribute("errors")
    $skipped = [int]$root.GetAttribute("skipped")
    [double]$time = 0
    [void][double]::TryParse(
        $root.GetAttribute("time").Replace(',', '.'),
        [System.Globalization.NumberStyles]::Float,
        [System.Globalization.CultureInfo]::InvariantCulture,
        [ref]$time)

    $totalTests += $tests
    $totalFailures += $failures
    $totalErrors += $errors
    $totalSkipped += $skipped
    $totalTime += $time

    $cases = @()
    foreach ($case in $root.SelectNodes("testcase")) {
        $status = "PASS"
        $detail = ""
        $failureNode = $case.SelectSingleNode("failure")
        $errorNode = $case.SelectSingleNode("error")
        $skippedNode = $case.SelectSingleNode("skipped")
        if ($failureNode) {
            $status = "FAIL"
            $detail = $failureNode.InnerText
        } elseif ($errorNode) {
            $status = "ERROR"
            $detail = $errorNode.InnerText
        } elseif ($skippedNode) {
            $status = "SKIPPED"
            $detail = $skippedNode.InnerText
        }

        $systemOut = $case.SelectSingleNode("system-out")
        $systemErr = $case.SelectSingleNode("system-err")
        $cases += [PSCustomObject]@{
            Name = $case.GetAttribute("name")
            ClassName = $case.GetAttribute("classname")
            Time = $case.GetAttribute("time")
            Status = $status
            Detail = $detail
            Output = if ($systemOut) { $systemOut.InnerText } else { "" }
            ErrorOutput = if ($systemErr) { $systemErr.InnerText } else { "" }
        }
    }

    $suites += [PSCustomObject]@{
        Name = $root.GetAttribute("name")
        Tests = $tests
        Failures = $failures
        Errors = $errors
        Skipped = $skipped
        Time = $time
        Cases = $cases
    }
}

$passed = [Math]::Max(0, $totalTests - $totalFailures - $totalErrors - $totalSkipped)
$successRate = if ($totalTests -gt 0) { [Math]::Round(($passed * 100.0) / $totalTests, 1) } else { 0 }

$html = @"
<!DOCTYPE html>
<html lang="fr">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>Rapport detaille des tests Selenium</title>
<style>
:root{--bg:#f4f7fb;--card:#fff;--text:#172033;--muted:#667085;--border:#e7eaf0;--indigo:#6558d3;--green:#12a150;--red:#dc3545;--orange:#f59e0b}
*{box-sizing:border-box} body{margin:0;background:var(--bg);color:var(--text);font-family:Inter,"Segoe UI",sans-serif} 
.wrap{max-width:1180px;margin:auto;padding:32px 20px}.top{display:flex;justify-content:space-between;align-items:center;margin-bottom:24px}.top h1{margin:0;font-size:28px}.date{color:var(--muted);font-size:13px}
.metrics{display:grid;grid-template-columns:repeat(5,minmax(0,1fr));gap:14px;margin-bottom:24px}.metric,.suite,.test{background:var(--card);border:1px solid var(--border);border-radius:14px;box-shadow:0 8px 24px rgba(23,32,51,.06)}.metric{padding:18px}.metric span{display:block;color:var(--muted);font-size:12px;text-transform:uppercase;letter-spacing:.08em}.metric strong{display:block;margin-top:4px;font-size:26px}.metric.pass strong{color:var(--green)}.metric.fail strong{color:var(--red)}.metric.rate strong{color:var(--indigo)}
.suite{margin-bottom:18px;overflow:hidden}.suite-head{display:flex;justify-content:space-between;align-items:center;padding:16px 18px;border-bottom:1px solid var(--border)}.suite-head h2{font-size:17px;margin:0}.suite-summary{color:var(--muted);font-size:13px}.test{border:0;border-bottom:1px solid var(--border);border-radius:0;box-shadow:none}.test:last-child{border-bottom:0}.test summary{cursor:pointer;list-style:none;padding:15px 18px}.test summary::-webkit-details-marker{display:none}.test-row{display:grid;grid-template-columns:90px 1fr 90px;align-items:center;gap:12px}.badge{justify-self:start;padding:4px 9px;border-radius:999px;font-size:11px;font-weight:800;letter-spacing:.04em}.badge.pass{background:#ecfdf3;color:#08783a}.badge.fail{background:#fff0f0;color:#b42318}.badge.error{background:#fff4ed;color:#c4320a}.badge.skipped{background:#fff7e6;color:#9a6700}.test-name{font-weight:650}.time{text-align:right;color:var(--muted);font-size:13px}.test-details{padding:0 18px 18px}.block{margin-top:12px}.block h3{font-size:12px;text-transform:uppercase;color:var(--muted);margin:0 0 6px}.block pre{max-height:280px;overflow:auto;margin:0;padding:12px;border-radius:8px;background:#111827;color:#e5e7eb;font-size:12px;white-space:pre-wrap}.block.error-pre pre{background:#2b1117;color:#fecaca}
.empty{background:var(--card);border:1px solid var(--border);border-radius:14px;padding:28px;text-align:center;color:var(--muted)}
@media(max-width:760px){.metrics{grid-template-columns:repeat(2,minmax(0,1fr))}.top{align-items:flex-start}.test-row{grid-template-columns:80px 1fr}.time{grid-column:2;text-align:left}}
</style>
</head>
<body><div class="wrap">
<div class="top"><h1>Rapport detaille Selenium</h1><div class="date">Genere le $(EscapeHtml((Get-Date).ToString("dd/MM/yyyy HH:mm:ss")))</div></div>
<div class="metrics">
<div class="metric"><span>Tests</span><strong>$totalTests</strong></div>
<div class="metric pass"><span>Reussis</span><strong>$passed</strong></div>
<div class="metric fail"><span>Echecs / erreurs</span><strong>$($totalFailures + $totalErrors)</strong></div>
<div class="metric"><span>Ignores</span><strong>$totalSkipped</strong></div>
<div class="metric rate"><span>Taux de reussite</span><strong>$successRate%</strong></div>
</div>
"@

if ($suites.Count -eq 0) {
    $html += "<div class=`"empty`">Aucun resultat Surefire trouve. Executez d'abord <strong>mvn test</strong>.</div>"
} else {
    foreach ($suite in ($suites | Sort-Object Name)) {
        $html += '<section class="suite"><div class="suite-head"><h2>' + (EscapeHtml($suite.Name)) + '</h2><div class="suite-summary">' + $suite.Tests + ' tests - ' + ([Math]::Round($suite.Time, 2)) + ' s</div></div>'
        foreach ($case in $suite.Cases) {
            $badgeClass = $case.Status.ToLower()
            $badgeText = if ($case.Status -eq "PASS") { "REUSSI" } elseif ($case.Status -eq "FAIL") { "ECHEC" } elseif ($case.Status -eq "ERROR") { "ERREUR" } else { "IGNORE" }
            $html += '<details class="test"><summary><div class="test-row"><span class="badge ' + $badgeClass + '">' + $badgeText + '</span><span class="test-name">' + (EscapeHtml($case.Name)) + '</span><span class="time">' + (EscapeHtml($case.Time)) + ' s</span></div></summary><div class="test-details">'
            if ($case.Detail) {
                $html += '<div class="block error-pre"><h3>Details</h3><pre>' + (EscapeHtml($case.Detail)) + '</pre></div>'
            }
            if ($case.Output) {
                $html += '<div class="block"><h3>Sortie console</h3><pre>' + (EscapeHtml($case.Output)) + '</pre></div>'
            }
            if ($case.ErrorOutput) {
                $html += '<div class="block error-pre"><h3>Sortie erreur</h3><pre>' + (EscapeHtml($case.ErrorOutput)) + '</pre></div>'
            }
            $html += '</div></details>'
        }
        $html += '</section>'
    }
}

$html += "</div></body></html>"
$output = Join-Path $reportDir "detailed-report.html"
[System.IO.File]::WriteAllText($output, $html, [System.Text.UTF8Encoding]::new($false))
Write-Host "Rapport detaille genere : $output"
