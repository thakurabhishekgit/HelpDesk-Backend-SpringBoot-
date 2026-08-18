# Start EHTS Spring Boot (LocalDB via .env — EHTS_LOCALDB=true) on port 5283.
$ErrorActionPreference = "Stop"

$env:JAVA_HOME = "C:\Users\AS162723\tools\jdk-21\jdk-21.0.11+10"
$env:Path = "$env:JAVA_HOME\bin;C:\Users\AS162723\tools\maven\apache-maven-3.9.9\bin;$env:Path"

Set-Location $PSScriptRoot
& mvn spring-boot:run
