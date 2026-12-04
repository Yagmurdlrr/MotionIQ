# MotionIQ - İlk deneme: Mac kamerasından canlı iskelet (RTMPose)
# Çalıştırma:  python ilk_deneme.py     Çıkmak için: pencere seçiliyken "q" tuşu

import time
import cv2
from rtmlib import Body, draw_skeleton

# 1) Modeli hazırla. İlk çalıştırmada model dosyaları internetten bir kez indirilir.
#    mode: 'lightweight' (hızlı) / 'balanced' (orta) / 'performance' (en doğru, en yavaş)
body = Body(mode='lightweight', backend='onnxruntime', device='cpu')

# 2) Mac'in kamerasını aç (0 = varsayılan kamera)
camera = cv2.VideoCapture(0)

while True:
    ok, frame = camera.read()           # kameradan bir kare al
    if not ok:
        break

    start = time.time()
    keypoints, scores = body(frame)      # 3) YAPAY ZEKÂ: karedeki kişilerin eklem noktaları
    fps = 1.0 / (time.time() - start)    # saniyede kaç kare işleyebiliyoruz?

    # 4) İskeleti karenin üstüne çiz (güveni 0.3'ten düşük noktaları çizme)
    frame = draw_skeleton(frame, keypoints, scores, kpt_thr=0.3)
    cv2.putText(frame, f"FPS: {fps:.1f}", (20, 40),
                cv2.FONT_HERSHEY_SIMPLEX, 1.0, (0, 255, 0), 2)

    cv2.imshow("MotionIQ - ilk deneme (cikmak icin q)", frame)
    if cv2.waitKey(1) & 0xFF == ord('q'):
        break

camera.release()
cv2.destroyAllWindows()
