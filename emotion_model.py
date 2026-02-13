from datetime import timedelta
import matplotlib.pyplot as plt
import nltk
from nltk.corpus import stopwords
from nltk.stem import WordNetLemmatizer
import numpy as np
import pandas as pd
import pickle
import re
from sklearn.ensemble import RandomForestClassifier
from sklearn.feature_extraction.text import TfidfVectorizer
from sklearn.metrics import classification_report, accuracy_score
from sklearn.model_selection import train_test_split
from sklearn.multioutput import MultiOutputClassifier
from sklearn.pipeline import Pipeline
from tensorflow.keras.layers import Dense, Dropout
from tensorflow.keras.models import Sequential
from tensorflow.keras.optimizers import Adam
import time
from tqdm import tqdm


print("Téléchargement des ressources NLTK...")
start_time = time.time()
nltk.download('stopwords', quiet=True)
nltk.download('wordnet', quiet=True)
nltk.download('omw-1.4', quiet=True)
print(f"Terminé en {timedelta(seconds=time.time()-start_time)}\n")



print("="*50)
print("1. CHARGEMENT ET PRÉPARATION DES DONNÉES")
print("="*50)

start_time = time.time()

try:
    print("Chargement du fichier goemotions_1.csv...")
    df = pd.read_csv('goemotions_1.csv')
    print(f"Fichier chargé. Shape: {df.shape}")
except FileNotFoundError:
    print("Erreur: Fichier 'goemotions_1.csv' non trouvé.")
    exit()

emotion_columns = [
    'admiration', 'amusement', 'anger', 'annoyance', 'approval', 'caring', 
    'confusion', 'curiosity', 'desire', 'disappointment', 'disapproval', 
    'disgust', 'embarrassment', 'excitement', 'fear', 'gratitude', 'grief', 
    'joy', 'love', 'nervousness', 'optimism', 'pride', 'realization', 
    'relief', 'remorse', 'sadness', 'surprise', 'neutral'
]

print("\nVérification des colonnes d'émotions...")
missing_cols = [col for col in emotion_columns if col not in df.columns]
if missing_cols:
    print(f"Colonnes manquantes: {missing_cols}")
    exit()
else:
    print("Toutes les colonnes d'émotions sont présentes.")

print("\nFiltrage des exemples unclear...")
initial_count = len(df)
df = df[df['example_very_unclear'] == False]
filtered_count = len(df)
print(f"Exemples filtrés: {initial_count - filtered_count} ({filtered_count} restants)")

print("\nPréparation des textes et étiquettes...")
texts = df['text'].fillna('').values
emotions = df[emotion_columns].values
print(f"Terminé en {timedelta(seconds=time.time()-start_time)}\n")



print("="*50)
print("2. PRÉTRAITEMENT DU TEXTE")
print("="*50)

start_time = time.time()

def preprocess_text(text):
    if not isinstance(text, str):
        return ""
    
    text = text.lower()
    text = re.sub(r'[^a-z\s]', '', text)
    stop_words = set(stopwords.words('english'))
    words = text.split()
    words = [word for word in words if word not in stop_words]
    lemmatizer = WordNetLemmatizer()
    words = [lemmatizer.lemmatize(word) for word in words]
    return ' '.join(words)

print("Prétraitement des textes en cours...")
cleaned_texts = []
for text in tqdm(texts, desc="Prétraitement", unit="texte"):
    cleaned_texts.append(preprocess_text(text))

print(f"\nTerminé. Exemple de texte transformé:\nAvant: {texts[0][:50]}...\nAprès: {cleaned_texts[0][:50]}...")
print(f"Temps total: {timedelta(seconds=time.time()-start_time)}\n")



print("="*50)
print("3. MODÈLE RANDOM FOREST")
print("="*50)

start_time = time.time()

print("Séparation des données (train/test)...")
X_train, X_test, y_train, y_test = train_test_split(
    cleaned_texts, emotions, test_size=0.3, random_state=42
)
print(f"Train: {len(X_train)} | Test: {len(X_test)}")

print("\nCréation du pipeline TF-IDF + RandomForest...")
pipeline = Pipeline([
    ('tfidf', TfidfVectorizer(max_features=5000)),
    ('clf', MultiOutputClassifier(RandomForestClassifier(n_estimators=100, random_state=42, n_jobs=-1)))
])

print("\nEntraînement du modèle en cours...")
pipeline.fit(X_train, y_train)
print("Entraînement terminé.")

print("\nÉvaluation sur l'ensemble de test...")
y_pred = pipeline.predict(X_test)

print("\nPerformance par émotion:\n")
for i, emotion in enumerate(emotion_columns):
    print(f"--- {emotion} ---")
    print(classification_report(y_test[:, i], y_pred[:, i], zero_division=0))
    print(f"Accuracy: {accuracy_score(y_test[:, i], y_pred[:, i]):.2f}\n")

print(f"Temps total pour Random Forest: {timedelta(seconds=time.time()-start_time)}\n")



print("="*50)
print("4. RÉSEAU DE NEURONES")
print("="*50)

start_time = time.time()

print("Vectorisation TF-IDF...")
tfidf = TfidfVectorizer(max_features=5000)
X_train_tfidf = tfidf.fit_transform(X_train).toarray()
X_test_tfidf = tfidf.transform(X_test).toarray()
print(f"Shape: {X_train_tfidf.shape}")

print("\nConstruction du modèle...")
model_nn = Sequential([
    Dense(512, activation='relu', input_shape=(X_train_tfidf.shape[1],)),
    Dropout(0.5),
    Dense(256, activation='relu'),
    Dropout(0.3),
    Dense(len(emotion_columns), activation='sigmoid')
])

model_nn.compile(
    optimizer=Adam(learning_rate=0.001),
    loss='binary_crossentropy',
    metrics=['accuracy']
)

print("\nEntraînement du réseau de neurones...")
history = model_nn.fit(
    X_train_tfidf, y_train,
    epochs=10,
    batch_size=32,
    validation_data=(X_test_tfidf, y_test),
    verbose=1
)

plt.figure(figsize=(10, 5))
plt.plot(history.history['accuracy'], label='Train Accuracy')
plt.plot(history.history['val_accuracy'], label='Validation Accuracy')
plt.title('Performance du modèle')
plt.ylabel('Accuracy')
plt.xlabel('Epoch')
plt.legend()
plt.show()

print("\nÉvaluation du réseau de neurones...")
y_pred_nn = (model_nn.predict(X_test_tfidf) > 0.5).astype(int)

print("\nPerformance par émotion:\n")
for i, emotion in enumerate(emotion_columns):
    print(f"--- {emotion} ---")
    print(classification_report(y_test[:, i], y_pred_nn[:, i], zero_division=0))
    print(f"Accuracy: {accuracy_score(y_test[:, i], y_pred_nn[:, i]):.2f}\n")

print(f"Temps total pour le réseau de neurones: {timedelta(seconds=time.time()-start_time)}\n")

model_nn.save('model/AnalyseEmotion_model.h5')
print("Modèle de réseau de neurones sauvegardé sous 'AnalyseEmotion_model.h5'")

with open('model/tfidf_vectorizer.pkl', 'wb') as f:
    pickle.dump(tfidf, f)
print("Vectoriseur TF-IDF sauvegardé sous 'tfidf_vectorizer.pkl'")


print("="*50)
print("5. EXEMPLES DE PRÉDICTION")
print("="*50)

sample_texts = [
    "I'm so excited about this wonderful opportunity!",
    "This makes me really angry and disappointed",
    "I feel scared and nervous about the future"
]

print("\nPrédictions sur des exemples:")
for text in sample_texts:
    start_time = time.time()
    cleaned_sample = preprocess_text(text)
    
    sample_pred_rf = pipeline.predict([cleaned_sample])[0]
    
    sample_tfidf = tfidf.transform([cleaned_sample]).toarray()
    sample_pred_nn = (model_nn.predict(sample_tfidf) > 0.5).astype(int)[0]
    
    print(f"\nTexte: '{text}'")
    print("="*len(text))
    
    print("\nRandom Forest Prediction:")
    for emotion, pred in zip(emotion_columns, sample_pred_rf):
        if pred == 1:
            print(f"- {emotion}")
    
    print("\nNeural Network Prediction:")
    for emotion, pred in zip(emotion_columns, sample_pred_nn):
        if pred == 1:
            print(f"- {emotion}")
    
    print(f"\nTemps de prédiction: {timedelta(seconds=time.time()-start_time)}")

print("\n" + "="*50)
print("PROCESSUS TERMINÉ AVEC SUCCÈS")
print("="*50)
