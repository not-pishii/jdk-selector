#define MyAppName "JDK Selector"
#define MyAppExeName "jdk.exe"
#define MyAppPublisher "Egor Pishii"
#define MyAppUrl "https://github.com/not-pishii/jdk-selector"

#ifndef MyAppVersion
  #define MyAppVersion "0.0.0"
#endif

#ifndef MyAppVersionNumeric
  #define MyAppVersionNumeric "0.0.0.0"
#endif

[Setup]
AppId={{8E0E4C3A-6F2B-4A55-9C1E-2F3B7D9A1C44}
AppName={#MyAppName}
AppVersion={#MyAppVersion}
AppVerName={#MyAppName} {#MyAppVersion}
AppPublisher={#MyAppPublisher}
AppPublisherURL={#MyAppUrl}
AppSupportURL={#MyAppUrl}/issues
AppUpdatesURL={#MyAppUrl}/releases
DefaultDirName={localappdata}\Programs\jdk-selector
DefaultGroupName={#MyAppName}
DisableProgramGroupPage=yes
LicenseFile=..\LICENSE
OutputDir=..\build\dist
OutputBaseFilename=jdk-selector-{#MyAppVersion}-setup
Compression=lzma2/max
SolidCompression=yes
WizardStyle=modern
PrivilegesRequired=lowest
ArchitecturesAllowed=x64compatible
ChangesEnvironment=yes
MinVersion=10.0
UninstallDisplayName={#MyAppName}
UninstallDisplayIcon={app}\{#MyAppExeName}
VersionInfoVersion={#MyAppVersionNumeric}
VersionInfoProductVersion={#MyAppVersion}
VersionInfoProductName={#MyAppName}
VersionInfoCompany={#MyAppPublisher}
VersionInfoDescription={#MyAppName} Setup
VersionInfoCopyright=Copyright (c) 2026 Egor Pishii

[Languages]
Name: "english"; MessagesFile: "compiler:Default.isl"

[Tasks]
Name: "addtopath"; Description: "Add {#MyAppName} to the user PATH"; GroupDescription: "Additional tasks:"; Flags: checkedonce

[Files]
Source: "..\build\dist\{#MyAppExeName}"; DestDir: "{app}"; Flags: ignoreversion

[Code]
const
  EnvironmentKey = 'Environment';
  PathValueName = 'Path';

function IsInPath(const Paths, Entry: String): Boolean;
begin
  Result := Pos(';' + Uppercase(Entry) + ';', ';' + Uppercase(Paths) + ';') > 0;
end;

procedure AddToPath(const Entry: String);
var
  Paths: String;
begin
  if not RegQueryStringValue(HKCU, EnvironmentKey, PathValueName, Paths) then
    Paths := '';
  if IsInPath(Paths, Entry) then
    Exit;
  if Paths = '' then
    Paths := Entry
  else
    Paths := Paths + ';' + Entry;
  RegWriteExpandStringValue(HKCU, EnvironmentKey, PathValueName, Paths);
end;

procedure RemoveFromPath(const Entry: String);
var
  Paths: String;
  Position: Integer;
begin
  if not RegQueryStringValue(HKCU, EnvironmentKey, PathValueName, Paths) then
    Exit;
  Position := Pos(';' + Uppercase(Entry) + ';', ';' + Uppercase(Paths) + ';');
  if Position = 0 then
    Exit;
  Delete(Paths, Position - 1, Length(Entry) + 1);
  RegWriteExpandStringValue(HKCU, EnvironmentKey, PathValueName, Paths);
end;

procedure CurStepChanged(CurStep: TSetupStep);
begin
  if CurStep = ssPostInstall then
  begin
    ForceDirectories(ExpandConstant('{userpf}\.jdks'));
    if WizardIsTaskSelected('addtopath') then
      AddToPath(ExpandConstant('{app}'));
  end;
end;

procedure CurUninstallStepChanged(CurUninstallStep: TUninstallStep);
begin
  if CurUninstallStep = usPostUninstall then
    RemoveFromPath(ExpandConstant('{app}'));
end;
