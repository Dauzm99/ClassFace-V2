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
    faces = face_cascade.detectMultiScale(gray, scaleFactor=1.05, minNeighbors=3, minSize=(50, 50))
    for (x,y,w,h) in faces:
        face = gray[y:y+h, x:x+w]
        face = cv2.resize(face, (200,200))
        label, conf = model.predict(face)
        # confidence threshold — lower is better for LBPH (optimized threshold for better recognition)
        if conf < 150:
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