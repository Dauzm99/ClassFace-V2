# python/train.py
import os
import json
import cv2
import numpy as np

DATA_DIR = 'dataset'
MODEL_DIR = 'model'

os.makedirs(MODEL_DIR, exist_ok=True)
os.makedirs(DATA_DIR, exist_ok=True)

face_cascade = cv2.CascadeClassifier(cv2.data.haarcascades + 'haarcascade_frontalface_default.xml')

labels = {}
faces = []
labels_list = []
next_label = 0

# Check if dataset directory exists and has content
if not os.path.exists(DATA_DIR) or not os.listdir(DATA_DIR):
    print('No training images found. Add images to dataset/<id>/')
    exit(1)

for student_dir in os.listdir(DATA_DIR):
    path = os.path.join(DATA_DIR, student_dir)
    if not os.path.isdir(path):
        continue
    # Extract student ID from folder name (e.g., "student_001" -> "001")
    if student_dir.startswith('student_'):
        student_id = student_dir.replace('student_', '')
    else:
        student_id = student_dir
    
    label = next_label
    labels[str(label)] = student_id  # map numeric label -> student_id
    for fname in os.listdir(path):
        fpath = os.path.join(path, fname)
        img = cv2.imread(fpath, cv2.IMREAD_GRAYSCALE)
        if img is None:
            continue
        # detect face and crop (improved parameters for better detection)
        faces_rects = face_cascade.detectMultiScale(img, scaleFactor=1.05, minNeighbors=3, minSize=(50, 50))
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