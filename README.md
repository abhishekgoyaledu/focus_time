## Focus Timer (Java, macOS-friendly)

Simple desktop focus timer built with Java Swing. You can configure the minutes, start/stop the countdown, and get a beep + popup when it reaches zero.

### 1. Requirements

- **Java**: JDK 8 or later (`java -version` on macOS Terminal should work).

### 2. Compile and run directly

From the project root (`/Users/abhishekgoyal/Learning/Code/focus_time`), run:

```bash
javac -d out src/FocusTimer.java
java -cp out FocusTimer
```

This will open the Focus Timer window. Enter minutes, press **Start**, and the timer will count down to zero.

### 3. Create a runnable JAR (optional)

Still from the project root:

```bash
mkdir -p out
javac -d out src/FocusTimer.java
echo "Main-Class: FocusTimer" > manifest.txt
jar cfm FocusTimer.jar manifest.txt -C out .
```

Now you can run it with:

```bash
java -jar FocusTimer.jar
```

You can also double‑click `FocusTimer.jar` in Finder (depending on your macOS security settings).

### 4. Customizing your focus time

- In the app window, change the **Minutes** field to any positive number (e.g., `15`, `25`, `50`).
- Click **Start** to begin the countdown.
- Click **Stop** to pause/stop the current session.


