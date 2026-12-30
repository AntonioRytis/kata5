$jar = Join-Path $PSScriptRoot "..\target\kata5.jar"

$replicas = @(
    @{ Id = "v1-a"; Version = "v1"; Port = 8081 },
    @{ Id = "v1-b"; Version = "v1"; Port = 8082 },
    @{ Id = "v2-a"; Version = "v2"; Port = 8091 },
    @{ Id = "v2-b"; Version = "v2"; Port = 8092 }
)

foreach ($replica in $replicas) {
    $command = "`$Host.UI.RawUI.WindowTitle = '$($replica.Id)'; java -jar '$jar' $($replica.Id) $($replica.Version) $($replica.Port)"
    Start-Process powershell -ArgumentList "-NoExit", "-Command", $command
}