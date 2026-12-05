@echo off
set DIR=%~dp0
set CLASSPATH=%DIR%gradle\wrapper\gradle-wrapper.jar
if not exist "%CLASSPATH%" (
  echo Gradle wrapper JAR is missing: %CLASSPATH%
  echo Generate the wrapper by running 'gradle wrapper' on a computer with Gradle installed.
  exit /b 1
)
if not defined JAVA_HOME goto findJavaFromPath
set JAVACMD=%JAVA_HOME%\bin\java.exe
goto execute
:findJavaFromPath
set JAVACMD=java.exe
:execute
"%JAVACMD%" %JAVA_OPTS% %GRADLE_OPTS% -Dorg.gradle.appname=Gradle -classpath "%CLASSPATH%" org.gradle.wrapper.GradleWrapperMain %*
