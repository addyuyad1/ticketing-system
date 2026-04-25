$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot\..

mvn clean package -DskipTests
