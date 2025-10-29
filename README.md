# ClassFace: Facial Recognition Attendance System

A Java Swing application with a Python OpenCV backend for automated attendance tracking using facial recognition.

## Overview

This project provides a complete system for managing student attendance. It consists of a Java-based GUI for administration and a Python backend that handles the core facial recognition tasks. The system allows for student enrollment, real-time face recognition to mark attendance, and database management to store all relevant data.

## Features

- **Student Enrollment**: Register new students with their photos for facial recognition.
- **Face Recognition**: Utilizes OpenCV's LBPH algorithm for real-time face detection and identification.
- **Automated Attendance**: Automatically marks students as "PRESENT" when their face is recognized.
- **Database Management**: Uses SQLite to store student profiles and attendance records.
- **Cross-Platform**: Combines Java for the frontend and Python for the machine learning backend, allowing different components to be run and developed independently.

## Project Structure

The repository is organized into distinct modules for the Java application, Python scripts, and shared data:

```
/
├── java/                     # Java Maven project for the main application GUI
│   ├── src/main/java/com/fratt/
│   │   ├── Main.java
│   │   ├── gui/AttendanceApp.java
│   │   ├── db/DatabaseManager.java
│   │   ├── model/Student.java
│   │   └── utils/PythonInvoker.java
│   ├── pom.xml
│   └── target/facial-attendance-1.0.jar
│
├── python/                   # Python scripts for training and recognition
│   ├── train.py              # Script to train the face recognition model
│   ├── recognize.py          # Script to perform face recognition
│   └── requirements.txt
│
├── dataset/                  # Stores images for training (e.g., dataset/001/face1.jpg)
│
├── model/                    # Stores the trained LBPH model and labels
│   ├── lbph_model.xml
│   └── labels.json
│
├── attendance.db             # SQLite database file
├── setup_database.py         # Script to initialize the database schema and data
├── fix_database.py           # Script to fix database issues
├── recreate_database.py      # Script to recreate the database
├── test_integration.py       # Integration tests
└── README.md
```

## Prerequisites

Make sure you have the following software installed on your system:

- **Java**: Version 17 or higher
- **Maven**: Version 3.6 or higher (for building the Java project)
- **Python**: Version 3.7 or higher
- **pip**: For managing Python packages

## Setup and Installation

1.  **Clone the Repository**
    ```bash
    git clone <repository-url>
    cd FacialRecognitionAttendance
    ```

2.  **Set Up the Database**
    Run the setup script to create the `attendance.db` file and populate it with initial student data based on the `dataset` folders.
    ```bash
    python3 setup_database.py
    ```

3.  **Install Python Dependencies**
    Install the required Python libraries using the `requirements.txt` file.
    ```bash
    pip install -r python/requirements.txt
    ```

4.  **Build the Java Application**
    Navigate to the `java` directory and use Maven to build the project. This will generate a runnable `.jar` file in the `java/target/` directory.
    ```bash
    cd java
    mvn clean package
    ```

## Usage

### 1. Prepare the Dataset

- For each student you want to enroll, create a subdirectory in the `dataset/` folder. The folder name should be a unique identifier for the student (e.g., `001`, `002`).
- Place several clear photos of the student's face in their respective folder.

### 2. Train the Recognition Model

- Run the training script. This will process the images in the `dataset/` directory and create a `lbph_model.xml` file in the `model/` directory.
    ```bash
    python3 python/train.py
    ```

### 3. Run the Application

- Once the Java project is built, you can run the application from the `java` directory.
    ```bash
    java -jar target/facial-attendance-1.0.jar
    ```
- From the application GUI, you can now start the camera to take attendance. The system will invoke the Python recognition script in the background.

## Database Schema

The project uses an SQLite database with two main tables:

### `students` Table
| Column  | Type          | Description                               |
|---------|---------------|-------------------------------------------|
| `id`    | INTEGER       | Primary Key, Auto-incrementing            |
| `roll`  | TEXT          | Unique identifier for the student         |
| `name`  | TEXT          | The student's full name                   |
| `email` | TEXT          | The student's email address (optional)    |
| `notes` | TEXT          | Additional notes (optional)               |

### `attendance` Table
| Column     | Type    | Description                               |
|------------|---------|-------------------------------------------|
| `id`       | INTEGER | Primary Key, Auto-incrementing            |
| `student_id`| INTEGER | Foreign Key referencing `students.id`     |
| `date`     | TEXT    | Date of attendance (YYYY-MM-DD)           |
| `time`     | TEXT    | Time of attendance (HH:MM:SS)             |
| `status`   | TEXT    | Attendance status (e.g., "PRESENT")       |

## Key Dependencies

### Python
- `opencv-contrib-python`: For LBPH face recognition.
- `opencv-python`: Core OpenCV library.
- `numpy`: For numerical operations on image data.

### Java (via Maven)
- `org.xerial:sqlite-jdbc`: For SQLite database connectivity.
- `com.fasterxml.jackson.core:jackson-databind`: For JSON processing.
- `jakarta.mail:jakarta.mail-api` & `org.eclipse.angus:angus-mail`: For sending email notifications.
