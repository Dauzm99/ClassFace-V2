#!/usr/bin/env python3
"""
Test script to verify database and recognition integration
"""
import sqlite3
import json
from datetime import datetime

# Test database connection
conn = sqlite3.connect('attendance.db')
cursor = conn.cursor()

# Read recognition results
with open('model/last_recognized.json', 'r') as f:
    recognition_data = json.load(f)

print("Recognition results:", recognition_data)

# Read labels mapping
with open('model/labels.json', 'r') as f:
    labels = json.load(f)

print("Labels mapping:", labels)

# Process each recognized face
for recognition in recognition_data['recognized']:
    label = recognition['label']
    confidence = recognition['conf']
    
    # Get student ID from labels
    student_id_str = labels[str(label)]
    student_id = int(student_id_str)
    
    print(f"Processing: label={label}, student_id={student_id}, confidence={confidence}")
    
    # Check if student exists
    cursor.execute("SELECT * FROM students WHERE id = ?", (student_id,))
    student = cursor.fetchone()
    
    if student:
        print(f"Student found: {student}")
        
        # Add attendance
        now = datetime.now()
        date_str = now.strftime("%Y-%m-%d")
        time_str = now.strftime("%H:%M:%S")
        
        cursor.execute("""
            INSERT INTO attendance (student_id, date, time, status) 
            VALUES (?, ?, ?, ?)
        """, (student_id, date_str, time_str, "PRESENT"))
        
        print(f"Attendance recorded for student {student_id}")
    else:
        print(f"Student {student_id} not found in database")

conn.commit()
conn.close()

print("Test completed!")
