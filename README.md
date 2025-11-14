# Player Communication (Pure Java)

This project demonstrates a very small, clear design for two communicating “Player” entities.  
You can run them:
- In the SAME Java process (in‑memory queue based exchange).
- In SEPARATE Java processes (TCP socket based exchange).

The goal is clarity of design, minimal dependencies (pure core Java), and easy execution for technical and non‑technical users.





---

## Prerequisites

| Tool | Minimum Version    | Why Needed |
|------|--------------------|------------|
| Java JDK | 17+                | Compile and run source (language level 17) |
| Maven | 3.0+               | Build project (compile sources) |
| Bash Shell (Linux/macOS) | Any modern version | To run `start.sh` script |
| Free TCP Port | Default: 6000      | For separate-process server |

### Check Installation

```bash
 java -version
mvn -v
```

Expected: Java shows version 17 or higher, Maven shows version 3.8.x or higher.

### If You Do Not Have Java / Maven

- Install Java 17 (for example, using homebrew on macOS):  
  `brew install openjdk@17`
- Install Maven (macOS):  
  `brew install maven`



---

## 5. Build the Project


### 5.1. Full Build (Produces a JAR, though running uses classes)
```bash
 mvn clean package
```

If successful, you’ll see `target/classes` created.


---

## Execution Modes (macOS / Linux)

Make script executable once:
```bash
 chmod +x ./start.sh (If permission error occures use sudo command)
```

Then choose one mode:

| Mode | Command | What Happens |
|------|---------|--------------|
| Same process | `./start.sh same` | Both players run in one JVM, exchanging via queues |
| Separate server | `./start.sh separate-server` | Starts responder, waits for client |
| Separate client | `./start.sh separate-client` | Starts initiator, connects to server |
| Convenience both | `./start.sh separate-both` | Launches server in background, then client |



Check this video for your reference
[Watch Demo Video](https://drive.google.com/file/d/1VrPjlTp1uKtLmrA4PUpI6y0ifQSJ0-dn/view)
---
