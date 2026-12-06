# Face models

Both files run on-device through TensorFlow Lite. No network, no Play Services.

| File | Origin | Licence | Size | Contract |
| --- | --- | --- | --- | --- |
| `face_detector.tflite` | MediaPipe `blaze_face_short_range` (float32) | Apache-2.0 | 225 KB | input `[1,128,128,3]` float32, `(p-128)/128`; outputs `regressors [1,896,16]`, `classificators [1,896,1]`; 896 anchors from strides `[8,16,16,16]`, min_scale 0.1484375, max_scale 0.75, interpolated aspect 1.0 |
| `face_embedder.tflite` | MobileFaceNet (`syaringan357/Android-MobileFaceNet-MTCNN-FaceAntiSpoofing`) | MIT | 5.0 MB | input `[2,112,112,3]` float32, `(p-127.5)/128`; output `embeddings [2,192]` |

Both contracts were read from the model tensors directly, and the whole pipeline (detect → crop with
18 % margin → 112×112 → embed → cosine) was run before this code was written: the same portrait
re-embedded with brightness/scale jitter scored 0.968, two different people scored 0.54–0.57. Grouping
uses a 0.72 cosine threshold.
