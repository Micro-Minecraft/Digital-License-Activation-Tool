
echo "在开始之前请先确认您已关闭所有杀毒软件"
pause
echo "Program Version 1.0.0"
echo "Made by Micro"
echo "【免责声明】"
echo "（1）本程序仅用于学习与研究Windows 10 / 11 的数字激活原理。如果使用Windows 10 / 11，请前往 Microsoft 购买正版。"
echo "（2）本程序完全免费，已开源至GitHub，任何人不得用于商业用途，且下载后请务必于24小时内删除。任何违规使用造成的法律后果与本人无关。"
pause
slmgr -upk
slmgr -ipk VK7JG-NPHTM-C97JM-9MPGT-3V66T
$url = "https://download.microsoft.com/download/9/A/E/9AE69DD5-BA93-44E0-864E-180F5E700AB4/adk/Installers/14f4df8a2a7fc82a4f415cf6a341415d.cab"
$saveDir = "C:\temp\"
$cabExpDIR = "C:\temp\14f4df8a2a7fc82a4f415cf6a341415d\"
$fileName = "14f4df8a2a7fc82a4f415cf6a341415d.cab"
if (-not (Test-Path $saveDir)) {
    New-Item -ItemType Directory -Path $saveDir | Out-Null
}
$output = Join-Path $saveDir $fileName
$wc = New-Object System.Net.WebClient
$wc.DownloadFile($url, $output)
Write-Host "下载完成！文件保存到：$output"
if (-not (Test-Path $cabExpDIR)) {
    New-Item -ItemType Directory -Path $cabExpDIR | Out-Null
}
expand C:\temp\14f4df8a2a7fc82a4f415cf6a341415d.cab C:\temp\14f4df8a2a7fc82a4f415cf6a341415d\ /f:*
$source = "C:\temp\14f4df8a2a7fc82a4f415cf6a341415d\filf8377e82b29deadca67bc4858ed3fba9"
$dest = "C:\Files\gatherosstate.exe"
New-Item -Path "C:\Files" -ItemType Directory -Force | Out-Null
Copy-Item -Path $source -Destination $dest -Force
Write-Host "复制成功！文件已保存到：$dest"
$bytes = [System.IO.File]::ReadAllBytes("C:\Files\gatherosstate.exe")
$bytes[320] = 0xf8
$bytes[321] = 0xfb
$bytes[322] = 0x05
$bytes[324] = 0x03
$bytes[13672] = 0x25
$bytes[13674] = 0x73
$bytes[13676] = 0x3b
$bytes[13678] = 0x00
$bytes[13680] = 0x00
$bytes[13682] = 0x00
$bytes[13684] = 0x00
$bytes[32748] = 0xe9
$bytes[32749] = 0x9e
$bytes[32750] = 0x00
$bytes[32751] = 0x00
$bytes[32752] = 0x00
$bytes[32894] = 0x8b
$bytes[32895] = 0x44
$bytes[32897] = 0x64
$bytes[32898] = 0x85
$bytes[32899] = 0xc0
$bytes[32900] = 0x0f
$bytes[32901] = 0x85
$bytes[32902] = 0x1c
$bytes[32903] = 0x02
$bytes[32904] = 0x00
$bytes[32906] = 0xe9
$bytes[32907] = 0x3c
$bytes[32908] = 0x01
$bytes[32909] = 0x00
$bytes[32910] = 0x00
$bytes[32911] = 0x85
$bytes[32912] = 0xdb
$bytes[32913] = 0x75
$bytes[32914] = 0xeb
$bytes[32915] = 0xe9
$bytes[32916] = 0x69
$bytes[32917] = 0xff
$bytes[32918] = 0xff
$bytes[32919] = 0xff
$bytes[33094] = 0xe9
$bytes[33095] = 0x80
$bytes[33096] = 0x00
$bytes[33097] = 0x00
$bytes[33098] = 0x00
$bytes[33449] = 0x64
$bytes[33576] = 0x8d
$bytes[33577] = 0x54
$bytes[33579] = 0x24
$bytes[33580] = 0xe9
$bytes[33581] = 0x55
$bytes[33582] = 0x01
$bytes[33583] = 0x00
$bytes[33584] = 0x00
$bytes[33978] = 0xc3
$bytes[34189] = 0x59
$bytes[34190] = 0xeb
$bytes[34191] = 0x28
$bytes[34238] = 0xe9
$bytes[34239] = 0x4f
$bytes[34240] = 0x00
$bytes[34241] = 0x00
$bytes[34242] = 0x00
$bytes[34346] = 0x24
$bytes[34376] = 0xeb
$bytes[34377] = 0x63
[System.IO.File]::WriteAllBytes("C:\Files\gatherosstatemodified.exe", $bytes)
$appPath = "C:\Files\gatherosstatemodified.exe"
reg add 'HKLM\SOFTWARE\Microsoft\Windows NT\CurrentVersion\AppCompatFlags\Layers' /v `"$appPath`" /d "WinXPSP3 RUNASADMIN" /f
$value = (Get-ItemProperty HKLM:\SYSTEM\CurrentControlSet\Control\ProductOptions).OSProductPfn
C:\Files\gatherosstatemodified.exe /c Pfn=$value`;PKeyIID=465145217131314304264339481117862266242033457260311819664735280
clipup -v -o -altto C:\Files\
$appPath = "C:\Files\gatherosstatemodified.exe"
reg delete 'HKLM\SOFTWARE\Microsoft\Windows NT\CurrentVersion\AppCompatFlags\Layers' /v `"$appPath`" /f
