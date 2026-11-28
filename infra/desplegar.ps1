# Compila, prueba y sube una version nueva de StudyBuddy a AWS (us-east-2).
# Uso, desde la carpeta studybuddy:
#   powershell -ExecutionPolicy Bypass -File infra\desplegar.ps1
# Despues: invalidar CloudFront y actualizar las instancias del ASG (desde CloudShell).

$ErrorActionPreference = 'Stop'
$Region   = 'us-east-2'
$BucketJar = 's3://studybuddy-adjuntos-099021515119/releases/studybuddy.jar'
$BucketWeb = 's3://studybuddy-frontend-099021515119'
$Raiz = Split-Path -Parent $PSScriptRoot

function Paso($texto) { Write-Host "`n== $texto" -ForegroundColor Cyan }
function Revisar($que) { if ($LASTEXITCODE -ne 0) { throw "Fallo: $que (codigo $LASTEXITCODE)" } }

Paso 'Backend: pruebas y .jar'
Set-Location "$Raiz\backend"
.\mvnw.cmd -q clean package
Revisar 'mvnw package'
$Jar = Get-ChildItem target\studybuddy-*.jar | Where-Object { $_.Name -notlike '*.original' } | Select-Object -First 1
Write-Host "Jar: $($Jar.Name) ($([math]::Round($Jar.Length / 1MB, 1)) MB)"

Paso 'Backend: subir .jar a S3'
aws s3 cp $Jar.FullName $BucketJar --region $Region
Revisar 'aws s3 cp'

Paso 'Frontend: build'
Set-Location "$Raiz\frontend"
npm run build
Revisar 'npm run build'

Paso 'Frontend: sincronizar con S3'
aws s3 sync dist $BucketWeb --delete --region $Region
Revisar 'aws s3 sync'

Set-Location $Raiz
Paso 'Listo. Falta invalidar CloudFront y actualizar las instancias.'
