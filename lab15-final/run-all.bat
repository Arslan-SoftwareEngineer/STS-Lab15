@echo off
rem Runs 3 baseline runs and 1 release-candidate run, and keeps every report
if not exist results mkdir results
for %%i in (1 2 3) do (
  call mvn -B clean test > results\baseline%%i.txt 2>&1
  xcopy /e /i /y target\surefire-reports results\baseline%%i >nul
  echo Baseline run %%i done
)
call mvn -B clean test -Dapp.user=problem_user > results\rc.txt 2>&1
xcopy /e /i /y target\surefire-reports results\rc >nul
echo RC run done. Send the results folder.
