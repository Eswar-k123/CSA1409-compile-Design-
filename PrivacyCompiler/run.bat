@echo off
REM Windows Batch Script for Privacy Expression Compiler & Visualizer GUI

echo ============================================================
echo PRIVACY EXPRESSION COMPILER & VISUALIZER - BUILD SCRIPT
echo ============================================================

IF NOT EXIST bin MKDIR bin

echo [1/3] Compiling Java source files with UTF-8 encoding...
javac -encoding UTF-8 -d bin -sourcepath src src/lexer/*.java src/grammar/*.java src/tree/*.java src/parser/*.java src/tests/*.java src/visualization/*.java src/VisualizerMain.java src/Main.java

IF ERRORLEVEL 1 (
    echo [ERROR] Compilation failed!
    exit /b 1
)

echo [2/3] Running Automated Tests...
java -cp bin tests.ParserTest

IF ERRORLEVEL 1 (
    echo [ERROR] Test Suite failed!
    exit /b 1
)

IF "%1"=="gui" GOTO RUN_GUI
IF "%1"=="--gui" GOTO RUN_GUI

echo [3/3] Executing Main CLI Compiler Pipeline...
java -cp bin Main
GOTO END

:RUN_GUI
echo [3/3] Launching Privacy Compiler Visualizer GUI...
start java -cp bin VisualizerMain

:END
echo ============================================================
echo EXECUTION COMPLETED SUCCESSFULLY!
echo ============================================================
