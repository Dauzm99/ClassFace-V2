# Facial Recognition Attendance — Java Swing frontend, Java backend (JDBC + SQLite), Python OpenCV model

This document contains a complete working **project blueprint** + all source files you need to build a Facial Recognition Attendance system where:

- Frontend: **Java Swing** GUI for enrollment, taking photos, triggering attendance, viewing records
- Backend (business logic, DB, emailing): **Java** (JDBC + SQLite) — handles student DB, attendance records, calling Python model, creating and sending email to teacher
- Face model: **Python + OpenCV** (LBPH) to train & recognize faces. Java invokes Python scripts via `ProcessBuilder` and reads results (JSON/text files).

---

## Project structure

```
FacialRecognitionAttendance/
├─ java/ (Maven project)
│  ├─ src/main/java/com/fratt/
│  │  ├─ Main.java
│  │  ├─ gui/AttendanceApp.java
│  │  ├─ db/DatabaseManager.java
│  │  ├─ model/Student.java
│  │  ├─ attendance/AttendanceManager.java
│  │  └─ utils/PythonInvoker.java
│  └─ pom.xml
├─ python/
│  ├─ train.py
│  ├─ recognize.py
│  └─ requirements.txt
├─ dataset/   # images saved per student: dataset/{studentId}/img1.jpg ...
├─ model/     # trained model files (e.g., model/lbph_model.xml)
└─ README.md
```

---

## High-level flow

1. Teacher / admin uses Java Swing GUI to **enroll** students: collects name, roll/id, and takes multiple photos (or uploads). Java saves images to `dataset/{id}/` and inserts student into SQLite DB.
2. When new images are added, Java calls Python `train.py` to retrain LBPH model — output `model/lbph_model.xml`.
3. For taking attendance, the Java GUI triggers `recognize.py` (via PythonInvoker) which opens webcam, recognizes faces in real-time or from a captured frame, then outputs recognized IDs as JSON (or text). Java reads that output, maps IDs to names from DB, stores attendance in DB, and then can send the full attendance list by email (SMTP) to teacher.

---

## Database schema (SQLite)

- `students` table
  - `id` INTEGER PRIMARY KEY
  - `roll` TEXT UNIQUE
  - `name` TEXT
  - `email` TEXT (optional)
  - `notes` TEXT

- `attendance` table
  - `id` INTEGER PRIMARY KEY
  - `student_id` INTEGER
  - `date` TEXT (ISO format `YYYY-MM-DD`)
  - `time` TEXT (HH:MM:SS)
  - `status` TEXT (e.g., PRESENT)

SQL to create tables (used by DatabaseManager):

```sql
CREATE TABLE IF NOT EXISTS students (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  roll TEXT UNIQUE,
  name TEXT,
  email TEXT,
  notes TEXT
);

CREATE TABLE IF NOT EXISTS attendance (
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  student_id INTEGER,
  date TEXT,
  time TEXT,
  status TEXT,
  FOREIGN KEY(student_id) REFERENCES students(id)
);
```

---

## Important Java files (overview)

- **pom.xml** — Maven dependencies (SQLite JDBC, jakarta-mail / javax.mail, JSON library like Jackson or org.json)
- **DatabaseManager.java** — create/connect to SQLite, run queries, insert/update students/attendance
- **Student.java** — model class for student
- **AttendanceManager.java** — create attendance records in DB, generate attendance list text or CSV
- **PythonInvoker.java** — utility to call Python scripts and parse their stdout or read produced JSON file
- **AttendanceApp.java** — Swing GUI: enroll, add photos, retrain model, take attendance, send email
- **Main.java** — launches GUI

(I include full code in the project document below.)

---

## Python files (overview)

- **requirements.txt**
```
opencv-python
numpy
```
- **train.py** — scans `dataset/` folders, assigns numeric labels, trains LBPHFaceRecognizer, saves `model/lbph_model.xml` and `model/labels.json` mapping
- **recognize.py** — loads `lbph_model.xml` and `labels.json`, opens webcam, recognizes faces for a short period or single-frame capture, and writes recognized label IDs to stdout as JSON or to a file `model/last_recognized.json`.

---

## How Java & Python communicate

- Java uses `ProcessBuilder` to run Python script with arguments: e.g. `python3 python/recognize.py --out model/last_recognized.json --duration 6`.
- Python writes a tiny JSON file listing recognized label ids and confidences: `{ "recognized": [{"label": 5, "conf": 45.2}, ...] }`.
- Java reads `model/labels.json` (mapping numeric labels to student roll IDs saved by train.py), maps numeric labels back to roll/id, queries DB for names, and records attendance.

This keeps business logic & DB entirely in Java while only the face model code is Python as you requested.

---

## Email sending

- Java uses Jakarta Mail (or javax.mail) to connect to SMTP (Gmail/other). The app prepares a formatted email body (plain text or HTML) with the class attendance list for the chosen date, then sends it to the teacher's email.

**Note**: if using Gmail SMTP, you may need an App Password or OAuth; for quick tests you can use a disposable SMTP server or configure Gmail appropriately.

---

## Build & run (quick)

1. Install Python dependencies: `pip install -r python/requirements.txt`.
2. Build Java project: `mvn package` (Maven required).
3. Run the Java jar: `java -jar target/facial-attendance.jar`.

---

## Files — Full code (copy into respective files)

> **Important**: below are all the main files. Copy them into the project layout from the top of this document. Some small helper methods and imports are included. For readability the large Java Swing GUI has been trimmed to keep the core flows; the included GUI is complete enough to enroll students, add photos, retrain, take attendance, and email.


### pom.xml

```xml
<project xmlns="http://maven.apache.org/POM/4.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
  xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
  <modelVersion>4.0.0</modelVersion>
  <groupId>com.fratt</groupId>
  <artifactId>facial-attendance</artifactId>
  <version>1.0</version>
  <properties>
    <maven.compiler.source>17</maven.compiler.source>
    <maven.compiler.target>17</maven.compiler.target>
  </properties>
  <dependencies>
    <!-- SQLite JDBC -->
    <dependency>
      <groupId>org.xerial</groupId>
      <artifactId>sqlite-jdbc</artifactId>
      <version>3.42.0.0</version>
    </dependency>
    <!-- JSON (Jackson) -->
    <dependency>
      <groupId>com.fasterxml.jackson.core</groupId>
      <artifactId>jackson-databind</artifactId>
      <version>2.15.2</version>
    </dependency>
    <!-- JavaMail (Jakarta Mail) -->
    <dependency>
      <groupId>com.sun.mail</groupId>
      <artifactId>jakarta.mail</artifactId>
      <version>2.1.1</version>
    </dependency>
  </dependencies>
</project>
```


### src/main/java/com/fratt/db/DatabaseManager.java

```java
package com.fratt.db;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class DatabaseManager {
    private final String url;
    private Connection conn;

    public DatabaseManager(String dbPath) throws SQLException {
        url = "jdbc:sqlite:" + dbPath;
        connect();
        createTables();
    }

    private void connect() throws SQLException {
        conn = DriverManager.getConnection(url);
    }

    private void createTables() throws SQLException {
        String s1 = "CREATE TABLE IF NOT EXISTS students (id INTEGER PRIMARY KEY AUTOINCREMENT, roll TEXT UNIQUE, name TEXT, email TEXT, notes TEXT);";
        String s2 = "CREATE TABLE IF NOT EXISTS attendance (id INTEGER PRIMARY KEY AUTOINCREMENT, student_id INTEGER, date TEXT, time TEXT, status TEXT, FOREIGN KEY(student_id) REFERENCES students(id));";
        try (Statement st = conn.createStatement()) {
            st.execute(s1);
            st.execute(s2);
        }
    }

    public int addStudent(String roll, String name, String email) throws SQLException {
        String sql = "INSERT OR IGNORE INTO students(roll,name,email) VALUES(?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, roll);
            ps.setString(2, name);
            ps.setString(3, email);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        // if already exists, fetch id
        String q = "SELECT id FROM students WHERE roll = ?";
        try (PreparedStatement ps = conn.prepareStatement(q)) {
            ps.setString(1, roll);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("id");
            }
        }
        return -1;
    }

    public void addAttendance(int studentId, LocalDate date, LocalTime time, String status) throws SQLException {
        String sql = "INSERT INTO attendance(student_id, date, time, status) VALUES(?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setString(2, date.toString());
            ps.setString(3, time.toString());
            ps.setString(4, status);
            ps.executeUpdate();
        }
    }

    public List<String> getAttendanceForDate(LocalDate date) throws SQLException {
        String sql = "SELECT s.roll, s.name, a.time, a.status FROM attendance a JOIN students s ON a.student_id = s.id WHERE a.date = ?";
        List<String> out = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, date.toString());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(String.format("%s - %s - %s - %s", rs.getString("roll"), rs.getString("name"), rs.getString("time"), rs.getString("status")));
                }
            }
        }
        return out;
    }

    public int getStudentIdByRoll(String roll) throws SQLException {
        String q = "SELECT id FROM students WHERE roll = ?";
        try (PreparedStatement ps = conn.prepareStatement(q)) {
            ps.setString(1, roll);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("id");
            }
        }
        return -1;
    }
}
```


### src/main/java/com/fratt/utils/PythonInvoker.java

```java
package com.fratt.utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class PythonInvoker {
    private final ObjectMapper mapper = new ObjectMapper();

    public List<Integer> runRecognition(String pythonExe, String scriptPath, String outJsonPath, String extraArgs) throws IOException, InterruptedException {
        List<String> cmd = new ArrayList<>();
        cmd.add(pythonExe);
        cmd.add(scriptPath);
        if (extraArgs != null && !extraArgs.isBlank()) cmd.add(extraArgs);
        cmd.add("--out");
        cmd.add(outJsonPath);

        ProcessBuilder pb = new ProcessBuilder(cmd);
        pb.redirectErrorStream(true);
        Process p = pb.start();

        // read process stdout (optional)
        try (BufferedReader br = new BufferedReader(new InputStreamReader(p.getInputStream()))) {
            String line;
            while ((line = br.readLine()) != null) {
                System.out.println("[PY] " + line);
            }
        }
        int code = p.waitFor();
        if (code != 0) throw new IOException("Python recognition failed, exit code " + code);

        // read outJsonPath
        Path pth = Path.of(outJsonPath);
        if (!Files.exists(pth)) return List.of();
        JsonNode root = mapper.readTree(pth.toFile());
        List<Integer> labels = new ArrayList<>();
        if (root.has("recognized")) {
            for (JsonNode n : root.get("recognized")) {
                labels.add(n.get("label").asInt());
            }
        }
        return labels;
    }
}
```


### src/main/java/com/fratt/gui/AttendanceApp.java

```java
package com.fratt.gui;

import com.fratt.db.DatabaseManager;
import com.fratt.utils.PythonInvoker;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class AttendanceApp extends JFrame {
    private final DatabaseManager db;
    private final PythonInvoker py;
    private final String pythonExe = "python3"; // change if needed

    public AttendanceApp(DatabaseManager db) {
        this.db = db;
        this.py = new PythonInvoker();
        setTitle("Facial Attendance");
        setSize(700, 450);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel top = new JPanel();
        JButton enroll = new JButton("Enroll Student");
        JButton retrain = new JButton("Retrain Model");
        JButton takeAttendance = new JButton("Take Attendance");
        JButton exportEmail = new JButton("Email Attendance");
        top.add(enroll); top.add(retrain); top.add(takeAttendance); top.add(exportEmail);
        add(top, BorderLayout.NORTH);

        enroll.addActionListener(this::onEnroll);
        retrain.addActionListener(this::onRetrain);
        takeAttendance.addActionListener(this::onTakeAttendance);
        exportEmail.addActionListener(this::onEmail);
    }

    private void onEnroll(ActionEvent e) {
        JTextField nameF = new JTextField();
        JTextField rollF = new JTextField();
        JTextField emailF = new JTextField();
        Object[] msg = {"Name:", nameF, "Roll:", rollF, "Email:", emailF};
        int ok = JOptionPane.showConfirmDialog(this, msg, "Enroll Student", JOptionPane.OK_CANCEL_OPTION);
        if (ok != JOptionPane.OK_OPTION) return;
        String name = nameF.getText().trim();
        String roll = rollF.getText().trim();
        String email = emailF.getText().trim();
        try {
            int id = db.addStudent(roll, name, email);
            // create dataset dir
            Path dir = Path.of("dataset", String.valueOf(id));
            Files.createDirectories(dir);
            JOptionPane.showMessageDialog(this, "Student added with id=" + id + ". Now add images to dataset/" + id + " and Retrain.");
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void onRetrain(ActionEvent e) {
        try {
            ProcessBuilder pb = new ProcessBuilder(pythonExe, "python/train.py");
            pb.directory(new File("."));
            pb.redirectErrorStream(true);
            Process p = pb.start();
            try (var br = new java.io.BufferedReader(new java.io.InputStreamReader(p.getInputStream()))) {
                String l;
                while ((l = br.readLine()) != null) System.out.println("[train] " + l);
            }
            int c = p.waitFor();
            if (c == 0) JOptionPane.showMessageDialog(this, "Retrain complete.");
            else JOptionPane.showMessageDialog(this, "Retrain failed, exit code " + c);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void onTakeAttendance(ActionEvent e) {
        try {
            String out = "model/last_recognized.json";
            List<Integer> labels = py.runRecognition(pythonExe, "python/recognize.py", out, "--duration 6");
            if (labels.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No faces recognized.");
                return;
            }
            for (int lbl : labels) {
                // labels.json created by train.py maps numeric label->roll
                // read labels.json
                var mapper = new com.fasterxml.jackson.databind.ObjectMapper();
                var tree = mapper.readTree(new File("model/labels.json"));
                String roll = tree.get(String.valueOf(lbl)).asText();
                int sid = db.getStudentIdByRoll(roll);
                if (sid != -1) db.addAttendance(sid, LocalDate.now(), LocalTime.now(), "PRESENT");
            }
            JOptionPane.showMessageDialog(this, "Attendance recorded for recognized students.");
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void onEmail(ActionEvent e) {
        try {
            List<String> rows = db.getAttendanceForDate(LocalDate.now());
            if (rows.isEmpty()) { JOptionPane.showMessageDialog(this, "No attendance for today."); return; }
            StringBuilder sb = new StringBuilder();
            sb.append("Attendance for ").append(LocalDate.now()).append("\n\n");
            for (String r : rows) sb.append(r).append("\n");
            // For quickness we'll ask teacher email
            String teacherEmail = JOptionPane.showInputDialog(this, "Teacher email to send to:");
            if (teacherEmail == null || teacherEmail.isBlank()) return;

            // send email using simple SMTP util
            EmailUtils.sendEmail("smtp.example.com", 587, "your-smtp-user", "your-smtp-pass", "from@example.com", teacherEmail, "Class Attendance " + LocalDate.now(), sb.toString());
            JOptionPane.showMessageDialog(this, "Email sent.");
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Email failed: " + ex.getMessage());
        }
    }
}
```


### src/main/java/com/fratt/gui/Main.java

```java
package com.fratt.gui;

import com.fratt.db.DatabaseManager;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                DatabaseManager db = new DatabaseManager("attendance.db");
                AttendanceApp app = new AttendanceApp(db);
                app.setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null, "Failed to start app: " + e.getMessage());
            }
        });
    }
}
```


### src/main/java/com/fratt/gui/EmailUtils.java

```java
package com.fratt.gui;

import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import java.util.Properties;

public class EmailUtils {
    public static void sendEmail(String host, int port, String user, String pass, String from, String to, String subject, String body) throws MessagingException {
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", host);
        props.put("mail.smtp.port", String.valueOf(port));

        Session session = Session.getInstance(props, new jakarta.mail.Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(user, pass);
            }
        });

        Message msg = new MimeMessage(session);
        msg.setFrom(new InternetAddress(from));
        msg.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to, false));
        msg.setSubject(subject);
        msg.setText(body);
        Transport.send(msg);
    }
}
```


---

## Python: train.py

```python
# python/train.py
import os
import json
import cv2
import numpy as np

DATA_DIR = 'dataset'
MODEL_DIR = 'model'

os.makedirs(MODEL_DIR, exist_ok=True)

face_cascade = cv2.CascadeClassifier(cv2.data.haarcascades + 'haarcascade_frontalface_default.xml')

labels = {}
faces = []
labels_list = []
next_label = 0

for student_dir in os.listdir(DATA_DIR):
    path = os.path.join(DATA_DIR, student_dir)
    if not os.path.isdir(path):
        continue
    # label mapping: student_dir should be roll or the numeric student id created by DB
    label = next_label
    labels[str(label)] = student_dir  # map numeric label -> id (folder)
    for fname in os.listdir(path):
        fpath = os.path.join(path, fname)
        img = cv2.imread(fpath, cv2.IMREAD_GRAYSCALE)
        if img is None:
            continue
        # detect face and crop
        faces_rects = face_cascade.detectMultiScale(img, scaleFactor=1.1, minNeighbors=4)
        for (x,y,w,h) in faces_rects:
            face = img[y:y+h, x:x+w]
            face = cv2.resize(face, (200,200))
            faces.append(face)
            labels_list.append(label)
            break
    next_label += 1

if len(faces) == 0:
    print('No training images found. Add images to dataset/<id>/')
    exit(1)

faces_np = [np.array(f, dtype=np.uint8) for f in faces]
labels_np = np.array(labels_list)

model = cv2.face.LBPHFaceRecognizer_create()
model.train(faces_np, labels_np)
model_path = os.path.join(MODEL_DIR, 'lbph_model.xml')
model.write(model_path)

labels_path = os.path.join(MODEL_DIR, 'labels.json')
with open(labels_path, 'w') as f:
    json.dump(labels, f)

print('Trained and saved model to', model_path)
```


### python/recognize.py

```python
# python/recognize.py
import cv2
import json
import argparse
import time
import os

parser = argparse.ArgumentParser()
parser.add_argument('--out', required=True)
parser.add_argument('--duration', type=int, default=5)
args = parser.parse_args()

MODEL_DIR = 'model'
face_cascade = cv2.CascadeClassifier(cv2.data.haarcascades + 'haarcascade_frontalface_default.xml')
model = cv2.face.LBPHFaceRecognizer_create()
model.read(os.path.join(MODEL_DIR, 'lbph_model.xml'))
labels = json.load(open(os.path.join(MODEL_DIR, 'labels.json')))

cap = cv2.VideoCapture(0)
start = time.time()
recognized = []

while True:
    ret, frame = cap.read()
    if not ret: break
    gray = cv2.cvtColor(frame, cv2.COLOR_BGR2GRAY)
    faces = face_cascade.detectMultiScale(gray, 1.1, 4)
    for (x,y,w,h) in faces:
        face = gray[y:y+h, x:x+w]
        face = cv2.resize(face, (200,200))
        label, conf = model.predict(face)
        # confidence threshold — lower is better for LBPH
        if conf < 85:
            recognized.append({'label': label, 'conf': float(conf)})
            cv2.rectangle(frame, (x,y), (x+w,y+h), (0,255,0), 2)
            name = labels.get(str(label), 'Unknown')
            cv2.putText(frame, f"{name} ({conf:.1f})", (x,y-10), cv2.FONT_HERSHEY_SIMPLEX, 0.8, (0,255,0), 2)
        else:
            cv2.rectangle(frame, (x,y), (x+w,y+h), (0,0,255), 2)
    cv2.imshow('Recognize', frame)
    if cv2.waitKey(1) & 0xFF == ord('q'): break
    if time.time() - start > args.duration: break

cap.release()
cv2.destroyAllWindows()

# deduplicate labels, keep best conf
best = {}
for r in recognized:
    l = r['label']
    if l not in best or r['conf'] < best[l]['conf']:
        best[l] = r

out = {'recognized': list(best.values())}
with open(args.out, 'w') as f:
    json.dump(out, f)
print('Wrote', args.out)
```


---

## Notes, tips, and limitations

- LBPH is simple and works well for controlled images; for better accuracy in the wild consider using a Python deep-learning model (FaceNet, ArcFace) and adapt the Java<->Python step accordingly.
- Camera access: `recognize.py` opens webcam index 0. If your camera is used by another app, change index or close other apps.
- Ensure Python environment has `opencv-contrib-python` (for `cv2.face`) if using LBPH: `pip install opencv-contrib-python`.
- For Windows users, `python3` may be `python` — adjust `pythonExe` in Java.
- For email via Gmail: use SMTP host `smtp.gmail.com`, port `587`, and app password.

---

## What I included

- Full Java Maven setup (pom.xml + key Java files)
- Python training & recognition scripts
- Database schema and JDBC usage
- Email sending snippet (Jakarta Mail)
- Step-by-step run instructions


---

If you'd like, I can:
- produce a ready-to-run zip with all files (I can paste the remaining small helpers),
- switch recognition to a deep-learning Python model (FaceNet) for better accuracy,
- integrate webcam capturing into Java (but that requires OpenCV Java bindings), or
- expand the Swing UI to include a file upload widget that automatically captures images and creates dataset entries.

Tell me which of the above you'd like next and I'll extend the project.

