#!/usr/bin/env python3
"""
Script to recreate database with correct student IDs matching labels.json
"""
import sqlite3
import os
import json

def recreate_database():
    # Remove old database
    if os.path.exists('attendance.db'):
        os.remove('attendance.db')
    
    # Connect to new database
    conn = sqlite3.connect('attendance.db')
    cursor = conn.cursor()
    
    # Create tables
    cursor.execute('''
        CREATE TABLE IF NOT EXISTS students (
            id INTEGER PRIMARY KEY AUTOINCREMENT, 
            roll TEXT UNIQUE, 
            name TEXT, 
            email TEXT, 
            notes TEXT
        )
    ''')
    
    cursor.execute('''
        CREATE TABLE IF NOT EXISTS attendance (
            id INTEGER PRIMARY KEY AUTOINCREMENT, 
            student_id INTEGER, 
            date TEXT, 
            time TEXT, 
            status TEXT, 
            FOREIGN KEY(student_id) REFERENCES students(id)
        )
    ''')
    
    # Read labels.json to get the correct mapping
    with open('model/labels.json', 'r') as f:
        labels = json.load(f)
    
    # Add students with correct IDs
    for label, student_id in labels.items():
        roll = f"ROLL_{student_id.zfill(3)}"
        name = f"Student {student_id}"
        email = f"student{student_id}@example.com"
        
        # Insert with specific ID
        cursor.execute('''
            INSERT INTO students (id, roll, name, email) 
            VALUES (?, ?, ?, ?)
        ''', (int(student_id), roll, name, email))
        
        print(f"Added student: ID={student_id}, Roll={roll}, Name={name}")
    
    conn.commit()
    conn.close()
    print("Database recreated with correct student IDs!")

if __name__ == "__main__":
    recreate_database()
