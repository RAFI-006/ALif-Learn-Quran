Copy these two small files here from Google Drive `MyDrive/alif/ml_outputs/` (they ship inside the app):

- alif_model_meta.json
- alif_letter_scorer.json

The big model (alif_phoneme_int8.onnx, ~299 MB) is NOT bundled: the app downloads it on first use
from AppConfig.MODEL_URL. Keep a copy in /ml/models for local testing.
