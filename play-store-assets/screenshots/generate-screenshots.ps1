Add-Type -AssemblyName System.Drawing

$ErrorActionPreference = 'Stop'
$outputDir = $PSScriptRoot
$backgroundPath = Join-Path $PSScriptRoot 'background.png'
$iconPath = Join-Path (Split-Path $PSScriptRoot -Parent) 'app-icon.png'

$canvasWidth = 1080
$canvasHeight = 1920
$screenX = 84
$screenY = 296
$screenWidth = 912
$screenHeight = 1620
$navY = $screenY + 1514

function New-Brush([string]$hex) {
    return [System.Drawing.SolidBrush]::new([System.Drawing.ColorTranslator]::FromHtml($hex))
}

function New-Pen([string]$hex, [float]$width = 1) {
    return [System.Drawing.Pen]::new([System.Drawing.ColorTranslator]::FromHtml($hex), $width)
}

function Fill-RoundRect($g, [float]$x, [float]$y, [float]$w, [float]$h, [float]$radius, [string]$color) {
    if ($radius -le 0) {
        $b = New-Brush $color
        $g.FillRectangle($b, $x, $y, $w, $h)
        $b.Dispose()
        return
    }
    $d = $radius * 2
    $p = [System.Drawing.Drawing2D.GraphicsPath]::new()
    $p.AddArc($x, $y, $d, $d, 180, 90)
    $p.AddArc($x + $w - $d, $y, $d, $d, 270, 90)
    $p.AddArc($x + $w - $d, $y + $h - $d, $d, $d, 0, 90)
    $p.AddArc($x, $y + $h - $d, $d, $d, 90, 90)
    $p.CloseFigure()
    $b = New-Brush $color
    $g.FillPath($b, $p)
    $b.Dispose()
    $p.Dispose()
}

function Stroke-RoundRect($g, [float]$x, [float]$y, [float]$w, [float]$h, [float]$radius, [string]$color, [float]$thickness = 1) {
    $d = $radius * 2
    $p = [System.Drawing.Drawing2D.GraphicsPath]::new()
    $p.AddArc($x, $y, $d, $d, 180, 90)
    $p.AddArc($x + $w - $d, $y, $d, $d, 270, 90)
    $p.AddArc($x + $w - $d, $y + $h - $d, $d, $d, 0, 90)
    $p.AddArc($x, $y + $h - $d, $d, $d, 90, 90)
    $p.CloseFigure()
    $pen = New-Pen $color $thickness
    $g.DrawPath($pen, $p)
    $pen.Dispose()
    $p.Dispose()
}

function Draw-Text($g, [string]$text, [float]$x, [float]$y, [float]$w, [float]$h, [float]$size, [string]$color, [bool]$bold = $false, [System.Drawing.StringAlignment]$align = [System.Drawing.StringAlignment]::Near) {
    $style = if ($bold) { [System.Drawing.FontStyle]::Bold } else { [System.Drawing.FontStyle]::Regular }
    $font = [System.Drawing.Font]::new('Segoe UI', $size, $style, [System.Drawing.GraphicsUnit]::Pixel)
    $brush = New-Brush $color
    $format = [System.Drawing.StringFormat]::new()
    $format.Alignment = $align
    $format.LineAlignment = [System.Drawing.StringAlignment]::Near
    $format.Trimming = [System.Drawing.StringTrimming]::EllipsisWord
    $g.DrawString($text, $font, $brush, [System.Drawing.RectangleF]::new($x, $y, $w, $h), $format)
    $format.Dispose()
    $brush.Dispose()
    $font.Dispose()
}

function Draw-Line($g, [float]$x1, [float]$y1, [float]$x2, [float]$y2, [string]$color, [float]$width = 2) {
    $pen = New-Pen $color $width
    $g.DrawLine($pen, $x1, $y1, $x2, $y2)
    $pen.Dispose()
}

function Draw-Icon($g, [float]$x, [float]$y, [float]$size, [string]$kind, [string]$foreground, [string]$background) {
    Fill-RoundRect $g $x $y $size $size 13 $background
    $p = New-Pen $foreground 3
    $l = $x + $size * 0.25
    $t = $y + $size * 0.25
    $r = $x + $size * 0.75
    $b = $y + $size * 0.75
    switch ($kind) {
        'box' {
            $g.DrawRectangle($p, $l, $t + 3, $r - $l, $b - $t - 3)
            Draw-Line $g ($x + $size * 0.25) ($y + $size * 0.43) ($x + $size * 0.75) ($y + $size * 0.43) $foreground 2
            Draw-Line $g ($x + $size * 0.50) ($y + $size * 0.26) ($x + $size * 0.50) ($y + $size * 0.75) $foreground 2
        }
        'truck' {
            $g.DrawRectangle($p, $l, $t + 6, $size * 0.30, $size * 0.27)
            $g.DrawRectangle($p, $x + $size * 0.55, $t + 13, $size * 0.20, $size * 0.20)
            $g.DrawEllipse($p, $x + $size * 0.27, $y + $size * 0.65, 8, 8)
            $g.DrawEllipse($p, $x + $size * 0.61, $y + $size * 0.65, 8, 8)
        }
        'bag' {
            $g.DrawRectangle($p, $x + $size * 0.29, $y + $size * 0.40, $size * 0.42, $size * 0.35)
            $g.DrawArc($p, $x + $size * 0.37, $y + $size * 0.21, $size * 0.26, $size * 0.34, 180, 180)
        }
        'receipt' {
            $g.DrawRectangle($p, $x + $size * 0.32, $y + $size * 0.22, $size * 0.36, $size * 0.55)
            Draw-Line $g ($x + $size * 0.39) ($y + $size * 0.40) ($x + $size * 0.61) ($y + $size * 0.40) $foreground 2
            Draw-Line $g ($x + $size * 0.39) ($y + $size * 0.52) ($x + $size * 0.61) ($y + $size * 0.52) $foreground 2
            Draw-Line $g ($x + $size * 0.39) ($y + $size * 0.64) ($x + $size * 0.56) ($y + $size * 0.64) $foreground 2
        }
        'chart' {
            Draw-Line $g ($x + $size * 0.25) ($y + $size * 0.75) ($x + $size * 0.75) ($y + $size * 0.75) $foreground 2
            Draw-Line $g ($x + $size * 0.30) ($y + $size * 0.70) ($x + $size * 0.30) ($y + $size * 0.52) $foreground 4
            Draw-Line $g ($x + $size * 0.48) ($y + $size * 0.70) ($x + $size * 0.48) ($y + $size * 0.39) $foreground 4
            Draw-Line $g ($x + $size * 0.66) ($y + $size * 0.70) ($x + $size * 0.66) ($y + $size * 0.27) $foreground 4
        }
        'tag' {
            $points = [System.Drawing.PointF[]]@(
                [System.Drawing.PointF]::new($x + $size * 0.23, $y + $size * 0.36),
                [System.Drawing.PointF]::new($x + $size * 0.57, $y + $size * 0.22),
                [System.Drawing.PointF]::new($x + $size * 0.76, $y + $size * 0.41),
                [System.Drawing.PointF]::new($x + $size * 0.43, $y + $size * 0.76),
                [System.Drawing.PointF]::new($x + $size * 0.23, $y + $size * 0.36)
            )
            $g.DrawLines($p, $points)
            $g.DrawEllipse($p, $x + $size * 0.50, $y + $size * 0.34, 5, 5)
        }
        'wallet' {
            $g.DrawRectangle($p, $x + $size * 0.22, $y + $size * 0.33, $size * 0.55, $size * 0.40)
            $g.DrawRectangle($p, $x + $size * 0.49, $y + $size * 0.44, $size * 0.29, $size * 0.17)
            $g.FillEllipse((New-Brush $foreground), $x + $size * 0.58, $y + $size * 0.50, 4, 4)
        }
        'settings' {
            $g.DrawEllipse($p, $x + $size * 0.28, $y + $size * 0.28, $size * 0.44, $size * 0.44)
            $g.DrawEllipse($p, $x + $size * 0.43, $y + $size * 0.43, $size * 0.14, $size * 0.14)
            Draw-Line $g ($x + $size * 0.50) ($y + $size * 0.19) ($x + $size * 0.50) ($y + $size * 0.29) $foreground 3
            Draw-Line $g ($x + $size * 0.50) ($y + $size * 0.71) ($x + $size * 0.50) ($y + $size * 0.81) $foreground 3
            Draw-Line $g ($x + $size * 0.19) ($y + $size * 0.50) ($x + $size * 0.29) ($y + $size * 0.50) $foreground 3
            Draw-Line $g ($x + $size * 0.71) ($y + $size * 0.50) ($x + $size * 0.81) ($y + $size * 0.50) $foreground 3
        }
        default {
            $g.DrawEllipse($p, $x + $size * 0.28, $y + $size * 0.28, $size * 0.44, $size * 0.44)
        }
    }
    $p.Dispose()
}

function Draw-Button($g, [float]$x, [float]$y, [float]$w, [float]$h, [string]$label, [string]$fill = '#3B82F6', [string]$textColor = '#FFFFFF') {
    Fill-RoundRect $g $x $y $w $h 13 $fill
    Draw-Text $g $label ($x + 10) ($y + 13) ($w - 20) ($h - 18) 22 $textColor $true ([System.Drawing.StringAlignment]::Center)
}

function Draw-Search($g, [float]$x, [float]$y, [float]$w, [string]$hint) {
    Fill-RoundRect $g $x $y $w 58 14 '#F8FAFC'
    Stroke-RoundRect $g $x $y $w 58 14 '#E2E8F0' 2
    $pen = New-Pen '#64748B' 3
    $g.DrawEllipse($pen, $x + 23, $y + 17, 19, 19)
    $g.DrawLine($pen, $x + 40, $y + 36, $x + 49, $y + 45)
    $pen.Dispose()
    Draw-Text $g $hint ($x + 62) ($y + 16) ($w - 80) 32 20 '#94A3B8'
}

function Draw-StatCard($g, [float]$x, [float]$y, [float]$w, [float]$h, [string]$title, [string]$value, [string]$caption, [string]$kind, [string]$accent = '#2563EB', [string]$tint = '#DBEAFE') {
    Fill-RoundRect $g $x $y $w $h 17 '#FFFFFF'
    Stroke-RoundRect $g $x $y $w $h 17 '#E2E8F0' 2
    Draw-Icon $g ($x + 18) ($y + 16) 48 $kind $accent $tint
    Draw-Text $g $title ($x + 80) ($y + 17) ($w - 96) 25 17 '#64748B' $true
    Draw-Text $g $caption ($x + 80) ($y + 42) ($w - 96) 22 14 '#94A3B8'
    $valueSize = if ($h -lt 125) { 27 } else { 29 }
    Draw-Text $g $value ($x + 20) ($y + 72) ($w - 40) 39 $valueSize '#0F172A' $true
}

function Draw-PageHeader($g, [string]$title, [string]$subtitle) {
    Draw-Text $g $title ($screenX + 34) ($screenY + 137) ($screenWidth - 68) 52 39 '#0F172A' $true
    Draw-Text $g $subtitle ($screenX + 36) ($screenY + 187) ($screenWidth - 72) 36 21 '#64748B'
}

function Draw-ProductRow($g, [float]$y, [string]$name, [string]$meta, [string]$stock, [string]$status, [string]$statusColor = '#15803D', [string]$statusTint = '#DCFCE7') {
    $x = $screenX + 28
    $w = $screenWidth - 56
    Fill-RoundRect $g $x $y $w 140 17 '#FFFFFF'
    Stroke-RoundRect $g $x $y $w 140 17 '#E2E8F0' 1.5
    Draw-Icon $g ($x + 15) ($y + 17) 48 'box' '#334155' '#EEF2F7'
    Draw-Text $g $name ($x + 78) ($y + 16) 490 36 24 '#0F172A' $true
    Draw-Text $g $meta ($x + 78) ($y + 53) 500 30 16 '#64748B'
    Fill-RoundRect $g ($x + 78) ($y + 91) 115 30 12 $statusTint
    Draw-Text $g $status ($x + 87) ($y + 95) 100 22 14 $statusColor $true
    Draw-Text $g $stock ($x + $w - 132) ($y + 39) 105 28 23 '#0F172A' $true ([System.Drawing.StringAlignment]::Far)
    Draw-Text $g 'in stock' ($x + $w - 132) ($y + 71) 105 23 14 '#64748B' $false ([System.Drawing.StringAlignment]::Far)
}

function Draw-TransactionRow($g, [float]$y, [string]$title, [string]$meta, [string]$amount, [string]$note, [string]$kind, [string]$accent, [string]$tint, [string]$noteColor = '#15803D') {
    $x = $screenX + 28
    $w = $screenWidth - 56
    Fill-RoundRect $g $x $y $w 126 16 '#FFFFFF'
    Stroke-RoundRect $g $x $y $w 126 16 '#E2E8F0' 1.5
    Draw-Icon $g ($x + 16) ($y + 18) 48 $kind $accent $tint
    Draw-Text $g $title ($x + 80) ($y + 17) 450 32 22 '#0F172A' $true
    Draw-Text $g $meta ($x + 80) ($y + 55) 465 26 15 '#64748B'
    Draw-Text $g $amount ($x + $w - 210) ($y + 19) 184 31 22 '#0F172A' $true ([System.Drawing.StringAlignment]::Far)
    Draw-Text $g $note ($x + $w - 210) ($y + 57) 184 26 16 $noteColor $true ([System.Drawing.StringAlignment]::Far)
}

function Draw-TopBar($g) {
    $statusY = $screenY + 7
    Draw-Text $g '9:41' ($screenX + 31) $statusY 90 28 18 '#0F172A' $true
    Draw-Text $g 'LTE  100%' ($screenX + $screenWidth - 165) $statusY 128 28 15 '#0F172A' $true ([System.Drawing.StringAlignment]::Far)
    $barY = $screenY + 42
    Fill-RoundRect $g ($screenX + 34) ($barY + 21) 25 3 1 '#334155'
    Fill-RoundRect $g ($screenX + 34) ($barY + 30) 25 3 1 '#334155'
    Fill-RoundRect $g ($screenX + 34) ($barY + 39) 25 3 1 '#334155'
    Draw-Text $g 'LedgerMint' ($screenX + 78) ($barY + 15) 340 42 26 '#0F172A' $true
    Draw-Icon $g ($screenX + $screenWidth - 116) ($barY + 13) 43 'settings' '#475569' '#F1F5F9'
    Draw-Text $g 'o' ($screenX + $screenWidth - 57) ($barY + 14) 34 40 26 '#475569' $true ([System.Drawing.StringAlignment]::Center)
    Draw-Line $g ($screenX + 25) ($screenY + 119) ($screenX + $screenWidth - 25) ($screenY + 119) '#F1F5F9' 2
}

function Draw-Nav($g, [string]$active) {
    Fill-RoundRect $g $screenX $navY $screenWidth 106 25 '#FFFFFF'
    Draw-Line $g ($screenX + 20) $navY ($screenX + $screenWidth - 20) $navY '#E2E8F0' 2
    $labels = @('Home', 'Products', 'Purchases', 'Sales', 'More')
    $kinds = @('home', 'box', 'truck', 'bag', 'more')
    $cellW = $screenWidth / 5
    for ($i = 0; $i -lt 5; $i++) {
        $selected = $labels[$i] -eq $active
        $cx = $screenX + ($i * $cellW) + ($cellW / 2)
        $c = if ($selected) { '#2563EB' } else { '#94A3B8' }
        if ($kinds[$i] -eq 'more') {
            $b = New-Brush $c
            foreach ($j in 0..2) { $g.FillEllipse($b, $cx - 16 + ($j * 14), $navY + 26, 7, 7) }
            $b.Dispose()
        } elseif ($kinds[$i] -eq 'home') {
            $p = New-Pen $c 3
            $points = [System.Drawing.PointF[]]@(
                [System.Drawing.PointF]::new($cx - 15, $navY + 44),
                [System.Drawing.PointF]::new($cx, $navY + 28),
                [System.Drawing.PointF]::new($cx + 15, $navY + 44),
                [System.Drawing.PointF]::new($cx + 11, $navY + 44),
                [System.Drawing.PointF]::new($cx + 11, $navY + 57),
                [System.Drawing.PointF]::new($cx - 11, $navY + 57),
                [System.Drawing.PointF]::new($cx - 11, $navY + 44)
            )
            $g.DrawLines($p, $points)
            $p.Dispose()
        } else {
            Draw-Icon $g ($cx - 18) ($navY + 20) 36 $kinds[$i] $c '#FFFFFF'
        }
        Draw-Text $g $labels[$i] ($screenX + ($i * $cellW)) ($navY + 66) $cellW 25 14 $c $selected ([System.Drawing.StringAlignment]::Center)
    }
}

function Start-Page([string]$headline, [string]$subtitle) {
    $bitmap = [System.Drawing.Bitmap]::new($canvasWidth, $canvasHeight, [System.Drawing.Imaging.PixelFormat]::Format24bppRgb)
    $g = [System.Drawing.Graphics]::FromImage($bitmap)
    $g.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::AntiAlias
    $g.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
    $g.PixelOffsetMode = [System.Drawing.Drawing2D.PixelOffsetMode]::HighQuality
    $g.TextRenderingHint = [System.Drawing.Text.TextRenderingHint]::AntiAliasGridFit
    $background = [System.Drawing.Bitmap]::FromFile($backgroundPath)
    $g.DrawImage($background, 0, 0, $canvasWidth, $canvasHeight)
    $background.Dispose()
    $icon = [System.Drawing.Bitmap]::FromFile($iconPath)
    $g.DrawImage($icon, 73, 42, 62, 62)
    $icon.Dispose()
    Draw-Text $g 'LedgerMint' 153 45 260 36 29 '#103B2B' $true
    Draw-Text $g 'BUSINESS LEDGER' 155 80 260 25 16 '#316B54' $true
    Draw-Text $g $headline 72 125 936 70 54 '#10251D' $true
    Draw-Text $g $subtitle 75 199 930 45 25 '#315849'
    Fill-RoundRect $g ($screenX + 8) ($screenY + 14) $screenWidth $screenHeight 30 '#C5D8CF'
    Fill-RoundRect $g $screenX $screenY $screenWidth $screenHeight 30 '#FFFFFF'
    Stroke-RoundRect $g $screenX $screenY $screenWidth $screenHeight 30 '#D7E3DD' 2
    Draw-TopBar $g
    return @{ Bitmap = $bitmap; Graphics = $g }
}

function Save-Page($page, [string]$name, [string]$active) {
    Draw-Nav $page.Graphics $active
    $path = Join-Path $outputDir $name
    $page.Bitmap.Save($path, [System.Drawing.Imaging.ImageFormat]::Png)
    $page.Graphics.Dispose()
    $page.Bitmap.Dispose()
}

# 1. Home dashboard
$p = Start-Page 'Run your business with clarity' 'Sales, stock and profit in one calm view.'
$g = $p.Graphics
$heroX = $screenX + 28; $heroY = $screenY + 139; $heroW = $screenWidth - 56; $heroH = 256
$heroPath = [System.Drawing.Drawing2D.GraphicsPath]::new()
$heroPath.AddArc($heroX, $heroY, 48, 48, 180, 90); $heroPath.AddArc($heroX + $heroW - 48, $heroY, 48, 48, 270, 90)
$heroPath.AddArc($heroX + $heroW - 48, $heroY + $heroH - 48, 48, 48, 0, 90); $heroPath.AddArc($heroX, $heroY + $heroH - 48, 48, 48, 90, 90); $heroPath.CloseFigure()
$heroBrush = [System.Drawing.Drawing2D.LinearGradientBrush]::new([System.Drawing.Rectangle]::new($heroX, $heroY, $heroW, $heroH), [System.Drawing.ColorTranslator]::FromHtml('#2563EB'), [System.Drawing.ColorTranslator]::FromHtml('#1E3A8A'), 0)
$g.FillPath($heroBrush, $heroPath); $heroBrush.Dispose(); $heroPath.Dispose()
Draw-Text $g 'BUSINESS PULSE' ($heroX + 28) ($heroY + 22) 320 24 15 '#DBEAFE' $true
Draw-Text $g 'Good morning' ($heroX + 28) ($heroY + 54) 440 48 35 '#FFFFFF' $true
Draw-Text $g 'Sunday, 28 Dec 2026' ($heroX + 28) ($heroY + 104) 370 32 18 '#DCEBFF'
Draw-Text $g 'Sales this month' ($heroX + 28) ($heroY + 150) 290 25 17 '#DBEAFE'
Draw-Text $g 'Rs 128,640' ($heroX + 28) ($heroY + 176) 375 51 38 '#FFFFFF' $true
Fill-RoundRect $g ($heroX + $heroW - 178) ($heroY + 180) 150 50 14 '#FFFFFF'
Draw-Text $g '+  New sale' ($heroX + $heroW - 169) ($heroY + 190) 132 30 18 '#1D4ED8' $true ([System.Drawing.StringAlignment]::Center)
Draw-Line $g ($heroX + 590) ($heroY + 122) ($heroX + 650) ($heroY + 93) '#93C5FD' 5
Draw-Line $g ($heroX + 650) ($heroY + 93) ($heroX + 713) ($heroY + 103) '#93C5FD' 5
Draw-Line $g ($heroX + 713) ($heroY + 103) ($heroX + 788) ($heroY + 54) '#93C5FD' 5
Draw-Text $g 'Quick actions' ($screenX + 32) ($screenY + 420) 420 36 27 '#0F172A' $true
Draw-Text $g 'Record activity in a tap' ($screenX + 34) ($screenY + 455) 450 28 16 '#64748B'
$qaY1 = $screenY + 496; $qaY2 = $screenY + 606; $qaW = 412
$quick = @(@('Add product','Inventory','box','#2563EB','#DBEAFE'), @('Add purchase','Stock in','truck','#334155','#EEF2F7'), @('New sale','Revenue','bag','#16A34A','#DCFCE7'), @('Add expense','Costs','receipt','#D97706','#FEF3C7'))
for ($i = 0; $i -lt 4; $i++) {
    $qx = $screenX + 28 + (($i % 2) * 428); $qy = if ($i -lt 2) { $qaY1 } else { $qaY2 }
    Fill-RoundRect $g $qx $qy $qaW 96 18 '#FFFFFF'; Stroke-RoundRect $g $qx $qy $qaW 96 18 '#E2E8F0' 2
    Draw-Icon $g ($qx + 17) ($qy + 19) 56 $quick[$i][2] $quick[$i][3] $quick[$i][4]
    Draw-Text $g $quick[$i][0] ($qx + 87) ($qy + 19) 295 32 20 '#0F172A' $true
    Draw-Text $g $quick[$i][1] ($qx + 87) ($qy + 53) 295 25 15 '#64748B'
}
Draw-Text $g 'Financial snapshot' ($screenX + 32) ($screenY + 728) 440 37 27 '#0F172A' $true
Draw-Text $g 'Today and this month' ($screenX + 34) ($screenY + 763) 440 25 16 '#64748B'
$cardW = 412; $cardH = 118
Draw-StatCard $g ($screenX + 28) ($screenY + 800) $cardW $cardH 'Today sales' 'Rs 6,450' 'Today so far' 'bag' '#D97706' '#FEF3C7'
Draw-StatCard $g ($screenX + 456) ($screenY + 800) $cardW $cardH 'Net profit' 'Rs 17,040' 'After expenses' 'wallet' '#16A34A' '#DCFCE7'
Draw-StatCard $g ($screenX + 28) ($screenY + 930) $cardW $cardH 'Gross profit' 'Rs 28,240' 'Before expenses' 'chart' '#16A34A' '#DCFCE7'
Draw-StatCard $g ($screenX + 456) ($screenY + 930) $cardW $cardH 'Monthly expenses' 'Rs 11,200' 'Current month' 'receipt' '#D97706' '#FEF3C7'
Draw-Text $g 'Sales and profit' ($screenX + 32) ($screenY + 1074) 440 36 26 '#0F172A' $true
Fill-RoundRect $g ($screenX + 28) ($screenY + 1116) ($screenWidth - 56) 238 20 '#FFFFFF'; Stroke-RoundRect $g ($screenX + 28) ($screenY + 1116) ($screenWidth - 56) 238 20 '#E2E8F0' 2
foreach ($gy in @(($screenY + 1180), ($screenY + 1238), ($screenY + 1296))) { Draw-Line $g ($screenX + 57) $gy ($screenX + $screenWidth - 55) $gy '#E8EEF4' 1 }
$bars = @(@(0,72),@(1,100),@(2,84),@(3,136),@(4,116),@(5,155))
for ($i=0; $i -lt 6; $i++) {
    $bx=$screenX+92+($i*117); $bh=$bars[$i][1]
    Fill-RoundRect $g $bx ($screenY+1328-$bh) 42 $bh 8 '#3B82F6'
    Fill-RoundRect $g ($bx+48) ($screenY+1328-[int]($bh*0.56)) 24 ([int]($bh*0.56)) 7 '#86EFAC'
}
Draw-Text $g 'Inventory at a glance' ($screenX + 32) ($screenY + 1374) 450 32 23 '#0F172A' $true
Draw-Text $g '7 products  |  4 categories  |  Rs 42,600 stock value' ($screenX + 34) ($screenY + 1410) 830 28 16 '#64748B'
Save-Page $p '01-home.png' 'Home'

# 2. Products and stock
$p = Start-Page 'Keep every product in view' 'Inventory, prices and low-stock status together.'; $g = $p.Graphics
Draw-PageHeader $g 'Products' '7 products in inventory'
Draw-Button $g ($screenX + 28) ($screenY + 228) 232 54 'Add product'
Draw-Search $g ($screenX + 28) ($screenY + 300) ($screenWidth - 56) 'Search products'
Fill-RoundRect $g ($screenX + 28) ($screenY + 374) 397 52 14 '#FFFFFF'; Stroke-RoundRect $g ($screenX + 28) ($screenY + 374) 397 52 14 '#E2E8F0' 2
Draw-Text $g 'All stock statuses' ($screenX + 48) ($screenY + 386) 340 28 17 '#475569'
Fill-RoundRect $g ($screenX + 443) ($screenY + 374) 397 52 14 '#FFFFFF'; Stroke-RoundRect $g ($screenX + 443) ($screenY + 374) 397 52 14 '#E2E8F0' 2
Draw-Text $g 'All categories' ($screenX + 463) ($screenY + 386) 340 28 17 '#475569'
Draw-Text $g 'INVENTORY' ($screenX + 34) ($screenY + 449) 220 24 15 '#64748B' $true
Draw-ProductRow $g ($screenY + 481) 'Basmati rice - 5 kg' 'Groceries  |  Buy Rs 1,380  |  Sell Rs 1,590' '18' 'In stock'
Draw-ProductRow $g ($screenY + 632) 'Cooking oil - 1 L' 'Groceries  |  Buy Rs 510  |  Sell Rs 570' '24' 'In stock'
Draw-ProductRow $g ($screenY + 783) 'Green tea - 250 g' 'Beverages  |  Buy Rs 420  |  Sell Rs 540' '9' 'Low stock' '#B45309' '#FEF3C7'
Draw-ProductRow $g ($screenY + 934) 'Sugar - 1 kg' 'Groceries  |  Buy Rs 190  |  Sell Rs 230' '35' 'In stock'
Draw-ProductRow $g ($screenY + 1085) 'Coffee - 200 g' 'Beverages  |  Buy Rs 690  |  Sell Rs 820' '7' 'Low stock' '#B45309' '#FEF3C7'
Fill-RoundRect $g ($screenX + 28) ($screenY + 1244) ($screenWidth - 56) 155 20 '#EFF6FF'
Draw-Icon $g ($screenX + 50) ($screenY + 1268) 52 'box' '#2563EB' '#DBEAFE'
Draw-Text $g 'Stock check' ($screenX + 120) ($screenY + 1262) 340 33 22 '#1E3A8A' $true
Draw-Text $g '2 products may need a restock soon.' ($screenX + 120) ($screenY + 1300) 600 34 18 '#475569'
Save-Page $p '02-products.png' 'Products'

# 3. Purchases
$p = Start-Page 'Purchases, neatly tracked' 'Keep incoming stock and supplier records together.'; $g = $p.Graphics
Draw-PageHeader $g 'Purchases' 'Stock coming into your business'
Draw-Button $g ($screenX + 28) ($screenY + 228) 250 54 'Add purchase'
Draw-StatCard $g ($screenX + 28) ($screenY + 300) 412 132 'Purchase total' 'Rs 68,400' 'Recorded purchases' 'wallet' '#2563EB' '#DBEAFE'
Draw-StatCard $g ($screenX + 456) ($screenY + 300) 412 132 'Transactions' '4' 'Purchase records' 'receipt' '#475569' '#EEF2F7'
Draw-StatCard $g ($screenX + 28) ($screenY + 445) 412 132 'Units purchased' '61' 'Total quantities' 'truck' '#475569' '#EEF2F7'
Draw-Search $g ($screenX + 28) ($screenY + 600) ($screenWidth - 56) 'Search purchases or supplier'
Draw-Text $g 'RECENT PURCHASES' ($screenX + 34) ($screenY + 675) 360 25 15 '#64748B' $true
Draw-TransactionRow $g ($screenY + 711) 'Cooking oil - 1 L' '28 Dec 2026  |  10 units' 'Rs 5,100' 'Rs 510 / unit' 'truck' '#2563EB' '#DBEAFE' '#64748B'
Draw-TransactionRow $g ($screenY + 847) 'Basmati rice - 5 kg' '27 Dec 2026  |  12 units' 'Rs 16,560' 'Rs 1,380 / unit' 'truck' '#2563EB' '#DBEAFE' '#64748B'
Draw-TransactionRow $g ($screenY + 983) 'Green tea - 250 g' '26 Dec 2026  |  8 units' 'Rs 3,360' 'Rs 420 / unit' 'truck' '#2563EB' '#DBEAFE' '#64748B'
Draw-TransactionRow $g ($screenY + 1119) 'Sugar - 1 kg' '24 Dec 2026  |  20 units' 'Rs 3,800' 'Rs 190 / unit' 'truck' '#2563EB' '#DBEAFE' '#64748B'
Fill-RoundRect $g ($screenX + 28) ($screenY + 1270) ($screenWidth - 56) 118 18 '#F8FAFC'; Stroke-RoundRect $g ($screenX + 28) ($screenY + 1270) ($screenWidth - 56) 118 18 '#E2E8F0' 1.5
Draw-Text $g 'Purchases update your stock on hand.' ($screenX + 52) ($screenY + 1294) 760 32 20 '#334155' $true
Draw-Text $g 'Review each recorded item and unit cost.' ($screenX + 52) ($screenY + 1330) 760 28 16 '#64748B'
Save-Page $p '03-purchases.png' 'Purchases'

# 4. Sales entry sheet
$p = Start-Page 'Record sales in seconds' 'A clear sale flow keeps every item accounted for.'; $g = $p.Graphics
Draw-PageHeader $g 'Sales' 'Review totals and recent activity'
Draw-Button $g ($screenX + 28) ($screenY + 228) 210 54 'New sale'
Draw-StatCard $g ($screenX + 28) ($screenY + 300) 412 132 'Total sales' 'Rs 128,640' 'Recorded sales' 'bag' '#2563EB' '#DBEAFE'
Draw-StatCard $g ($screenX + 456) ($screenY + 300) 412 132 'Gross profit' 'Rs 28,240' 'Before expenses' 'chart' '#16A34A' '#DCFCE7'
Draw-Search $g ($screenX + 28) ($screenY + 448) ($screenWidth - 56) 'Search sales or customer'
Draw-TransactionRow $g ($screenY + 526) 'Green tea - 250 g' '2 sold  |  Walk-in customer' 'Rs 1,080' '+ Rs 240' 'bag' '#16A34A' '#DCFCE7'
Draw-TransactionRow $g ($screenY + 662) 'Basmati rice - 5 kg' '1 sold  |  Walk-in customer' 'Rs 1,590' '+ Rs 210' 'bag' '#16A34A' '#DCFCE7'
Fill-RoundRect $g $screenX ($screenY + 490) $screenWidth 1024 0 '#A60F172A'
$sheetX = $screenX + 20; $sheetY = $screenY + 505; $sheetW = $screenWidth - 40; $sheetH = 994
Fill-RoundRect $g $sheetX $sheetY $sheetW $sheetH 26 '#FFFFFF'
Fill-RoundRect $g ($screenX + 405) ($sheetY + 13) 102 7 4 '#CBD5E1'
Draw-Text $g 'New sale' ($sheetX + 30) ($sheetY + 37) 540 44 31 '#0F172A' $true
Draw-Text $g 'Add products and review the sale total.' ($sheetX + 32) ($sheetY + 81) 730 30 17 '#64748B'
Draw-Text $g 'SALE DATE' ($sheetX + 30) ($sheetY + 131) 240 23 14 '#64748B' $true
Fill-RoundRect $g ($sheetX + 30) ($sheetY + 157) ($sheetW - 60) 56 12 '#F8FAFC'; Stroke-RoundRect $g ($sheetX + 30) ($sheetY + 157) ($sheetW - 60) 56 12 '#E2E8F0' 1.5
Draw-Text $g '28 Dec 2026' ($sheetX + 50) ($sheetY + 171) 480 30 18 '#334155'
Draw-Text $g 'ITEMS' ($sheetX + 30) ($sheetY + 232) 240 23 14 '#64748B' $true
Fill-RoundRect $g ($sheetX + 30) ($sheetY + 260) ($sheetW - 60) 102 15 '#FFFFFF'; Stroke-RoundRect $g ($sheetX + 30) ($sheetY + 260) ($sheetW - 60) 102 15 '#E2E8F0' 1.5
Draw-Icon $g ($sheetX + 48) ($sheetY + 280) 58 'box' '#2563EB' '#DBEAFE'
Draw-Text $g 'Green tea - 250 g' ($sheetX + 122) ($sheetY + 275) 450 30 20 '#0F172A' $true
Draw-Text $g 'Qty 2  x  Rs 540' ($sheetX + 122) ($sheetY + 310) 430 27 16 '#64748B'
Draw-Text $g 'Rs 1,080' ($sheetX + $sheetW - 220) ($sheetY + 290) 175 30 20 '#0F172A' $true ([System.Drawing.StringAlignment]::Far)
Draw-Text $g '+ Add another product' ($sheetX + 32) ($sheetY + 378) 340 32 18 '#2563EB' $true
Draw-Text $g 'CUSTOMER (OPTIONAL)' ($sheetX + 30) ($sheetY + 430) 330 23 14 '#64748B' $true
Fill-RoundRect $g ($sheetX + 30) ($sheetY + 456) ($sheetW - 60) 56 12 '#F8FAFC'; Stroke-RoundRect $g ($sheetX + 30) ($sheetY + 456) ($sheetW - 60) 56 12 '#E2E8F0' 1.5
Draw-Text $g 'Walk-in customer' ($sheetX + 50) ($sheetY + 470) 500 30 18 '#334155'
Draw-Text $g 'Sale note (optional)' ($sheetX + 30) ($sheetY + 528) 350 23 14 '#64748B' $true
Fill-RoundRect $g ($sheetX + 30) ($sheetY + 554) ($sheetW - 60) 56 12 '#F8FAFC'; Stroke-RoundRect $g ($sheetX + 30) ($sheetY + 554) ($sheetW - 60) 56 12 '#E2E8F0' 1.5
Draw-Text $g 'Add a note' ($sheetX + 50) ($sheetY + 568) 500 30 18 '#94A3B8'
Fill-RoundRect $g ($sheetX + 30) ($sheetY + 628) ($sheetW - 60) 126 16 '#F8FAFC'
Draw-Text $g 'Total items' ($sheetX + 50) ($sheetY + 646) 260 25 16 '#64748B'; Draw-Text $g '1' ($sheetX + $sheetW - 130) ($sheetY + 646) 70 25 16 '#0F172A' $true ([System.Drawing.StringAlignment]::Far)
Draw-Text $g 'Total quantity' ($sheetX + 50) ($sheetY + 678) 260 25 16 '#64748B'; Draw-Text $g '2' ($sheetX + $sheetW - 130) ($sheetY + 678) 70 25 16 '#0F172A' $true ([System.Drawing.StringAlignment]::Far)
Draw-Text $g 'Sale total' ($sheetX + 50) ($sheetY + 711) 260 28 18 '#0F172A' $true; Draw-Text $g 'Rs 1,080' ($sheetX + $sheetW - 210) ($sheetY + 711) 150 28 18 '#0F172A' $true ([System.Drawing.StringAlignment]::Far)
Draw-Button $g ($sheetX + 30) ($sheetY + 790) 248 60 'Cancel' '#F1F5F9' '#334155'
Draw-Button $g ($sheetX + 300) ($sheetY + 790) ($sheetW - 330) 60 'Complete sale'
Save-Page $p '04-new-sale.png' 'Sales'

# 5. Expenses
$p = Start-Page 'Keep costs organized' 'See the outflow that shapes your net profit.'; $g = $p.Graphics
Draw-PageHeader $g 'Expenses' 'Track costs that affect your net profit'
Draw-Button $g ($screenX + 28) ($screenY + 228) 250 54 'Add expense'
Draw-StatCard $g ($screenX + 28) ($screenY + 300) 412 132 'Total expenses' 'Rs 11,200' 'Current month' 'receipt' '#D97706' '#FEF3C7'
Draw-StatCard $g ($screenX + 456) ($screenY + 300) 412 132 'Transactions' '8' 'Expense records' 'wallet' '#475569' '#EEF2F7'
Draw-Search $g ($screenX + 28) ($screenY + 455) ($screenWidth - 56) 'Search expenses'
Draw-Text $g 'RECENT EXPENSES' ($screenX + 34) ($screenY + 532) 360 25 15 '#64748B' $true
Draw-TransactionRow $g ($screenY + 570) 'Shop rent' '28 Dec 2026  |  Monthly' 'Rs 7,500' 'Business cost' 'receipt' '#D97706' '#FEF3C7' '#64748B'
Draw-TransactionRow $g ($screenY + 706) 'Delivery fuel' '26 Dec 2026  |  Transport' 'Rs 2,200' 'Business cost' 'receipt' '#D97706' '#FEF3C7' '#64748B'
Draw-TransactionRow $g ($screenY + 842) 'Packaging' '24 Dec 2026  |  Supplies' 'Rs 1,500' 'Business cost' 'receipt' '#D97706' '#FEF3C7' '#64748B'
Fill-RoundRect $g ($screenX + 28) ($screenY + 1010) ($screenWidth - 56) 265 20 '#FFF7ED'
Draw-Icon $g ($screenX + 52) ($screenY + 1040) 58 'chart' '#C2410C' '#FFEDD5'
Draw-Text $g 'Profit stays clear' ($screenX + 128) ($screenY + 1038) 560 36 23 '#7C2D12' $true
Draw-Text $g 'Expenses are reflected in your net profit view.' ($screenX + 128) ($screenY + 1084) 650 60 18 '#7C2D12'
Draw-Line $g ($screenX + 52) ($screenY + 1171) ($screenX + 842) ($screenY + 1171) '#FED7AA' 2
Draw-Text $g 'This month' ($screenX + 52) ($screenY + 1193) 260 30 17 '#9A3412'
Draw-Text $g 'Rs 11,200' ($screenX + 570) ($screenY + 1185) 260 42 28 '#9A3412' $true ([System.Drawing.StringAlignment]::Far)
Save-Page $p '05-expenses.png' 'More'

# 6. Reports
$p = Start-Page 'Know where profit goes' 'A readable view of sales, costs and stock value.'; $g = $p.Graphics
Draw-PageHeader $g 'Reports' 'Understand sales, stock and profit'
$chipLabels = @('Today', 'This week', 'This month', 'Previous')
$chipX = $screenX + 28
for ($i=0; $i -lt 4; $i++) {
    $cw = @(112, 154, 164, 165)[$i]
    $fill = if ($i -eq 2) { '#DBEAFE' } else { '#FFFFFF' }
    $stroke = if ($i -eq 2) { '#93C5FD' } else { '#E2E8F0' }
    Fill-RoundRect $g $chipX ($screenY + 230) $cw 48 20 $fill; Stroke-RoundRect $g $chipX ($screenY + 230) $cw 48 20 $stroke 1.5
    Draw-Text $g $chipLabels[$i] ($chipX + 4) ($screenY + 241) ($cw - 8) 25 15 $(if ($i -eq 2) { '#1D4ED8' } else { '#475569' }) ($i -eq 2) ([System.Drawing.StringAlignment]::Center)
    $chipX += $cw + 10
}
Draw-StatCard $g ($screenX + 28) ($screenY + 296) 412 116 'Sales' 'Rs 128,640' 'This month' 'bag' '#2563EB' '#DBEAFE'
Draw-StatCard $g ($screenX + 456) ($screenY + 296) 412 116 'Cost of goods' 'Rs 100,400' 'This month' 'box' '#475569' '#EEF2F7'
Draw-StatCard $g ($screenX + 28) ($screenY + 424) 412 116 'Gross profit' 'Rs 28,240' 'Before expenses' 'chart' '#16A34A' '#DCFCE7'
Draw-StatCard $g ($screenX + 456) ($screenY + 424) 412 116 'Expenses' 'Rs 11,200' 'This month' 'receipt' '#D97706' '#FEF3C7'
Draw-StatCard $g ($screenX + 28) ($screenY + 552) 412 116 'Net profit' 'Rs 17,040' 'After expenses' 'wallet' '#16A34A' '#DCFCE7'
Draw-Text $g 'Monthly performance' ($screenX + 32) ($screenY + 689) 510 34 26 '#0F172A' $true
Draw-Text $g 'Sales compared with gross profit' ($screenX + 34) ($screenY + 724) 600 28 16 '#64748B'
Fill-RoundRect $g ($screenX + 28) ($screenY + 760) ($screenWidth - 56) 330 20 '#FFFFFF'; Stroke-RoundRect $g ($screenX + 28) ($screenY + 760) ($screenWidth - 56) 330 20 '#E2E8F0' 2
foreach ($gy in @(($screenY + 828), ($screenY + 892), ($screenY + 956), ($screenY + 1020))) { Draw-Line $g ($screenX + 70) $gy ($screenX + 830) $gy '#E8EEF4' 1.5 }
$months = @('Jul','Aug','Sep','Oct','Nov','Dec'); $salesBars = @(92,130,118,178,154,214); $profitBars = @(44,62,57,84,73,104)
for ($i=0; $i -lt 6; $i++) {
    $bx = $screenX + 105 + ($i * 122); $bh = $salesBars[$i]
    Fill-RoundRect $g $bx ($screenY + 1036 - $bh) 42 $bh 7 '#3B82F6'
    Fill-RoundRect $g ($bx + 46) ($screenY + 1036 - $profitBars[$i]) 25 $profitBars[$i] 6 '#86EFAC'
    Draw-Text $g $months[$i] ($bx - 12) ($screenY + 1044) 90 22 14 '#64748B' $false ([System.Drawing.StringAlignment]::Center)
}
Draw-Text $g 'BEST SELLERS' ($screenX + 34) ($screenY + 1112) 350 24 15 '#64748B' $true
Draw-TransactionRow $g ($screenY + 1148) 'Green tea - 250 g' '24 units sold' 'Rs 12,960' 'Top item' 'chart' '#16A34A' '#DCFCE7'
Draw-TransactionRow $g ($screenY + 1284) 'Basmati rice - 5 kg' '18 units sold' 'Rs 28,620' 'Top item' 'chart' '#16A34A' '#DCFCE7'
Save-Page $p '06-reports.png' 'More'

# 7. Categories
$p = Start-Page 'Sort stock by category' 'Find products quickly with a structure that fits.'; $g = $p.Graphics
Draw-PageHeader $g 'Categories' 'Keep products organized by type'
Draw-Button $g ($screenX + 28) ($screenY + 228) 252 54 'Add category'
Draw-Search $g ($screenX + 28) ($screenY + 303) ($screenWidth - 56) 'Search categories'
Draw-Text $g 'YOUR CATEGORIES' ($screenX + 34) ($screenY + 386) 350 25 15 '#64748B' $true
$categories = @(
    @('Groceries','Everyday pantry and essentials','12 products','#2563EB','#DBEAFE','box'),
    @('Beverages','Tea, coffee and cold drinks','6 products','#0F766E','#CCFBF1','bag'),
    @('Household','Home care and supplies','4 products','#7C3AED','#EDE9FE','tag'),
    @('Personal care','Daily care and wellness','3 products','#C2410C','#FFEDD5','receipt')
)
for ($i=0; $i -lt $categories.Count; $i++) {
    $cy = $screenY + 425 + ($i * 165); $x = $screenX + 28; $w = $screenWidth - 56
    Fill-RoundRect $g $x $cy $w 148 18 '#FFFFFF'; Stroke-RoundRect $g $x $cy $w 148 18 '#E2E8F0' 1.5
    Draw-Icon $g ($x + 18) ($cy + 19) 54 $categories[$i][5] $categories[$i][3] $categories[$i][4]
    Draw-Text $g $categories[$i][0] ($x + 92) ($cy + 18) 520 34 24 '#0F172A' $true
    Draw-Text $g $categories[$i][1] ($x + 92) ($cy + 57) 560 30 16 '#64748B'
    Draw-Text $g $categories[$i][2] ($x + 92) ($cy + 101) 400 27 16 $categories[$i][3] $true
    Draw-Text $g 'EDIT' ($x + $w - 150) ($cy + 31) 92 25 14 '#64748B' $true ([System.Drawing.StringAlignment]::Center)
    Draw-Text $g '...' ($x + $w - 88) ($cy + 29) 48 28 22 '#64748B' $true ([System.Drawing.StringAlignment]::Center)
}
Save-Page $p '07-categories.png' 'More'

# 8. Settings, local storage and privacy
$p = Start-Page 'Your workspace, your way' 'Simple preferences with local data control.'; $g = $p.Graphics
Draw-PageHeader $g 'Settings' 'Make your workspace feel like yours'
$hx = $screenX + 28; $hy = $screenY + 238; $hw = $screenWidth - 56; $hh = 272
$hero = [System.Drawing.Drawing2D.LinearGradientBrush]::new([System.Drawing.Rectangle]::new($hx,$hy,$hw,$hh), [System.Drawing.ColorTranslator]::FromHtml('#3B82F6'), [System.Drawing.ColorTranslator]::FromHtml('#1D4ED8'), 0)
Fill-RoundRect $g $hx $hy $hw $hh 24 '#1D4ED8'
$heroPath = [System.Drawing.Drawing2D.GraphicsPath]::new(); $heroPath.AddArc($hx,$hy,48,48,180,90); $heroPath.AddArc($hx+$hw-48,$hy,48,48,270,90); $heroPath.AddArc($hx+$hw-48,$hy+$hh-48,48,48,0,90); $heroPath.AddArc($hx,$hy+$hh-48,48,48,90,90); $heroPath.CloseFigure(); $g.FillPath($hero,$heroPath); $hero.Dispose(); $heroPath.Dispose()
Draw-Text $g 'YOUR WORKSPACE' ($hx + 30) ($hy + 25) 330 24 15 '#DBEAFE' $true
Draw-Text $g 'City Mart' ($hx + 30) ($hy + 64) 470 51 39 '#FFFFFF' $true
Draw-Text $g 'Your business, organized in one place' ($hx + 30) ($hy + 121) 600 34 18 '#E0E7FF'
Draw-Button $g ($hx + 30) ($hy + 178) 230 55 'Edit business name' '#FFFFFF' '#1D4ED8'
Draw-Text $g 'BUSINESS PROFILE' ($screenX + 34) ($screenY + 540) 400 24 15 '#64748B' $true
Fill-RoundRect $g ($screenX + 28) ($screenY + 575) ($screenWidth - 56) 112 17 '#FFFFFF'; Stroke-RoundRect $g ($screenX + 28) ($screenY + 575) ($screenWidth - 56) 112 17 '#E2E8F0' 1.5
Draw-Icon $g ($screenX + 47) ($screenY + 594) 52 'wallet' '#2563EB' '#DBEAFE'
Draw-Text $g 'Local storage' ($screenX + 115) ($screenY + 591) 430 31 21 '#0F172A' $true
Draw-Text $g 'Your records stay on this device' ($screenX + 115) ($screenY + 626) 600 28 16 '#64748B'
Draw-Text $g 'PREFERENCES' ($screenX + 34) ($screenY + 714) 400 24 15 '#64748B' $true
$prefRows = @(@('Dark mode','Use a darker, low-glare theme','settings'), @('App language','English','tag'))
for ($i=0; $i -lt 2; $i++) {
    $py = $screenY + 748 + ($i * 112)
    Fill-RoundRect $g ($screenX + 28) $py ($screenWidth - 56) 98 16 '#FFFFFF'; Stroke-RoundRect $g ($screenX + 28) $py ($screenWidth - 56) 98 16 '#E2E8F0' 1.5
    Draw-Icon $g ($screenX + 47) ($py + 20) 52 $prefRows[$i][2] '#475569' '#EEF2F7'
    Draw-Text $g $prefRows[$i][0] ($screenX + 115) ($py + 16) 420 30 20 '#0F172A' $true
    Draw-Text $g $prefRows[$i][1] ($screenX + 115) ($py + 49) 510 28 16 '#64748B'
    if ($i -eq 0) { Fill-RoundRect $g ($screenX + $screenWidth - 112) ($py + 34) 57 29 15 '#CBD5E1'; Fill-RoundRect $g ($screenX + $screenWidth - 106) ($py + 39) 19 19 10 '#FFFFFF' }
    else { Draw-Text $g '>' ($screenX + $screenWidth - 100) ($py + 28) 40 35 25 '#94A3B8' $true ([System.Drawing.StringAlignment]::Center) }
}
Draw-Text $g 'ABOUT' ($screenX + 34) ($screenY + 994) 400 24 15 '#64748B' $true
Fill-RoundRect $g ($screenX + 28) ($screenY + 1028) ($screenWidth - 56) 124 17 '#FFFFFF'; Stroke-RoundRect $g ($screenX + 28) ($screenY + 1028) ($screenWidth - 56) 124 17 '#E2E8F0' 1.5
Draw-Icon $g ($screenX + 47) ($screenY + 1064) 52 'settings' '#2563EB' '#DBEAFE'
Draw-Text $g 'Privacy policy' ($screenX + 115) ($screenY + 1048) 420 31 20 '#0F172A' $true
Draw-Text $g 'Learn how on-device records are handled' ($screenX + 115) ($screenY + 1084) 610 27 16 '#64748B'
Draw-Text $g 'Your business data stays on this device.' ($screenX + 38) ($screenY + 1193) 820 42 18 '#316B54' $true ([System.Drawing.StringAlignment]::Center)
Save-Page $p '08-settings.png' 'More'

Write-Host "Created eight 1080x1920 PNG screenshots in $outputDir"
