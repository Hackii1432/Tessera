param([Parameter(Mandatory=$true)][string]$InputZip,[Parameter(Mandatory=$true)][string]$OutputZip)
$ErrorActionPreference='Stop'
Add-Type -AssemblyName System.IO.Compression.FileSystem
if((Get-FileHash -LiteralPath $InputZip -Algorithm SHA256).Hash.ToLowerInvariant() -ne '1934289d14879182cd8b772e7a6a3ec469de6e88d9d4292447d96e4bbed5ed5c'){throw 'Unexpected official Mache ZIP'}
if(Test-Path -LiteralPath $OutputZip){throw 'Output exists; refusing to overwrite'}
$portOffsets=Get-Content -Raw -LiteralPath (Join-Path $PSScriptRoot 'offsets.json') | ConvertFrom-Json -AsHashtable
$portSource=[IO.Compression.ZipFile]::OpenRead([IO.Path]::GetFullPath($InputZip))
$portOutput=[IO.Compression.ZipFile]::Open([IO.Path]::GetFullPath($OutputZip),[IO.Compression.ZipArchiveMode]::Create)
try {
 foreach($portEntry in ($portSource.Entries | Sort-Object FullName)) {
  $portNew=$portOutput.CreateEntry($portEntry.FullName,[IO.Compression.CompressionLevel]::Optimal)
  $portNew.LastWriteTime=[DateTimeOffset]::new(1980,1,1,0,0,0,[TimeSpan]::Zero)
  $portWrite=$portNew.Open()
  try {
   if($portOffsets.ContainsKey($portEntry.FullName)) {
    $portReader=[IO.StreamReader]::new($portEntry.Open())
    try {$portText=$portReader.ReadToEnd()} finally {$portReader.Dispose()}
    $portOld=$portOffsets[$portEntry.FullName].oldHeader
    $portNext=$portOffsets[$portEntry.FullName].newHeader
    if($portText.Split($portOld,[StringSplitOptions]::None).Count -ne 2){throw 'Expected one pinned patch header'}
    $portBytes=[Text.UTF8Encoding]::new($false).GetBytes($portText.Replace($portOld,$portNext))
    $portWrite.Write($portBytes,0,$portBytes.Length)
   } else {
    $portRead=$portEntry.Open()
    try {$portRead.CopyTo($portWrite)} finally {$portRead.Dispose()}
   }
  } finally {$portWrite.Dispose()}
 }
} finally {$portOutput.Dispose();$portSource.Dispose()}
Get-FileHash -LiteralPath $OutputZip -Algorithm SHA256 | Select-Object -ExpandProperty Hash
