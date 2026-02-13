from flask import Flask, request, jsonify
import numpy as np
import joblib
from sklearn.feature_extraction.text import TfidfVectorizer
from keras.models import load_model
import json

app = Flask(__name__)

model = load_model('model/AnalyseEmotion_model.h5')
vectorizer = joblib.load('model/tfidf_vectorizer.pkl')

labels = [
'admiration', 'amusement', 'anger', 'annoyance', 'approval', 'caring', 
    'confusion', 'curiosity', 'desire', 'disappointment', 'disapproval', 
    'disgust', 'embarrassment', 'excitement', 'fear', 'gratitude', 'grief', 
    'joy', 'love', 'nervousness', 'optimism', 'pride', 'realization', 
    'relief', 'remorse', 'sadness', 'surprise', 'neutral'
    ]
@app.route('/analyze', methods=['POST'])
def analyze():
    try:
        data = request.get_json()
        text = data.get('text', '').strip()
        
        if not text:
            return jsonify({'error': 'Texte vide'}), 400

        vectorized = vectorizer.transform([text]).toarray()
        
        prediction = model.predict(vectorized)[0]

        if len(prediction) != len(labels):
            return jsonify({'error': f'Prediction length ({len(prediction)}) does not match labels ({len(labels)})'}), 500

        max_index = int(np.argmax(prediction))
        emotion = labels[max_index]
        confidence = float(prediction[max_index]) * 100  

        confidence = round(confidence, 2)

        return jsonify({'emotion': emotion, 'confidence': confidence})

    except Exception as e:
        return jsonify({'error': str(e)}), 500

if __name__ == '__main__':
    app.run(debug=True, host='localhost', port=5000)
