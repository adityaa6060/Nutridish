$file = 'c:\Users\adity\OneDrive\Desktop\nutridish\frontend\public\legacy\NutriDish_v2.html'
$content = Get-Content -Path $file -Raw -Encoding UTF8

$newRoot = ":root {
  --bg:       #FFFFFF;
  --surface:  #FEF2F2;
  --card:     #FFFFFF;
  --border:   #FECACA;
  --border2:  #FCA5A5;
  --accent:   #EF4444;
  --accent-d: #DC2626;
  --orange:   #FB923C;
  --blue:     #38BDF8;
  --yellow:   #FACC15;
  --purple:   #A78BFA;
  --red:      #F87171;
  --text:     #171717;
  --muted:    #525252;
  --faint:    #A3A3A3;
  --sidebar:  256px;
  --radius:   12px;
  --radius-sm: 8px;
}"
$content = $content -replace ':root\s*\{[^}]+\}', $newRoot

$replacements = @{
    'background: #1a3828;' = 'background: #FFFFFF;'
    '#2a0a0a' = '#FEE2E2'
    'rgba(46,90,64,0.5)' = 'var(--border)'
    'rgba(46,77,60,0.4)' = 'var(--border)'
    'rgba(46,90,64,0.15)' = 'var(--surface)'
    'rgba(46,90,64,0.4)' = 'var(--surface)'
    'color: #d4edde' = 'color: var(--text)'
    'color: #e8f7ee' = 'color: var(--text)'
    '74,222,128' = '239,68,68'
    'color: #a7f3c0' = 'color: var(--accent)'
    'color: #0a1f10' = 'color: #FFFFFF'
    'color: #0d1f0e' = 'color: #FFFFFF'
    'background: rgba(255,255,255,0.08)' = 'background: #E5E5E5'
}

foreach ($key in $replacements.Keys) {
    $content = $content.Replace($key, $replacements[$key])
}

Set-Content -Path $file -Value $content -Encoding UTF8
