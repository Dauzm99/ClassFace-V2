#!/usr/bin/env python3
"""
Script to populate the database with students that match the dataset folders
"""
import sqlite3
import os

def setup_database():
    # Connect to database
    conn = sqlite3.connect('attendance.db')
    cursor = conn.cursor()
    
    # Create tables if they don't exist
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
    
    # Clear existing students
    cursor.execute('DELETE FROM students')
    
    # Add students based on dataset folders
    dataset_folders = [f for f in os.listdir('dataset') if os.path.isdir(os.path.join('dataset', f))]
    
    for folder in sorted(dataset_folders):
        if folder.startswith('student_'):
            student_id = folder.replace('student_', '')
            roll = f"ROLL_{student_id.zfill(3)}"
            name = f"Student {student_id}"
            email = f"student{student_id}@example.com"
            
            cursor.execute('''
                INSERT INTO students (id, roll, name, email) 
                VALUES (?, ?, ?, ?)
            ''', (int(student_id), roll, name, email))
            
            print(f"Added student: ID={student_id}, Roll={roll}, Name={name}")
    
    conn.commit()
    conn.close()
    print("Database setup complete!")

if __name__ == "__main__":
    setup_database()



