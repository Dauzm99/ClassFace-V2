#!/usr/bin/env python3
"""
Script to fix the database with correct student IDs matching the labels.json
"""
import sqlite3
import os
import json

def fix_database():
    # Connect to database
    conn = sqlite3.connect('attendance.db')
    cursor = conn.cursor()
    
    # Clear existing students
    cursor.execute('DELETE FROM students')
    cursor.execute('DELETE FROM attendance')
    
    # Read labels.json to get the correct mapping
    with open('model/labels.json', 'r') as f:
        labels = json.load(f)
    
    # Add students based on labels.json
    for label, student_id in labels.items():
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
    print("Database fixed with correct student IDs!")

if __name__ == "__main__":
    fix_database()
