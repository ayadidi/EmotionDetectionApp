# Sentiment Analysis & Reddit Web Scraping 🚀

This project aims to automatically extract and analyze emotions in Reddit comments using Machine Learning.

## 📋 Project Overview
The goal is to provide a rapid, automated evaluation of public opinion by classifying comments into 27 emotional categories (e.g., joy, anger, sadness) plus a neutral class. The system utilizes Google's **GoEmotions** dataset for training.

## 🛠️ Technical Architecture
The project follows a **Client-Server** architecture:
* **Frontend (JavaFX):** A modern Java interface for user interaction, comment display, and statistical visualization.
* **Backend (Flask):** A Python micro-framework that handles text preprocessing and Machine Learning model inference.
* **Communication:** Data is exchanged between the frontend and backend via HTTP POST requests using JSON.

## 🧠 Machine Learning Models
Two distinct approaches were implemented and compared:
1.  **Classic Approach:** **TF-IDF** vectorization followed by a **Random Forest** classifier.
2.  **Deep Learning:** A sequential **Neural Network** (Keras/TensorFlow) using dense layers and Dropout for regularization.

### NLP Preprocessing:
To clean the data before analysis, the following steps are performed:
* Lowercasting.
* Removal of special characters and punctuation.
* Tokenization and Stop words removal.
* Lemmatization using NLTK.

## 🚀 Key Features
* **Web Scraping:** Real-time comment extraction from Reddit post URLs via the Reddit API.
* **Emotion Detection:** Predicts the dominant emotion with an associated confidence percentage.
* **Global Statistics:** * **Bar Charts:** Display the frequency of each detected emotion.
    * **Pie Charts:** Visualize the proportion of each emotion relative to the total.

## 💻 Installation & Usage

1.  **Backend Setup:**
    ```bash
    cd backend
    pip install flask tensorflow scikit-learn pandas nltk joblib
    python app.py
    ```
    *The Flask server runs on `http://localhost:5000`*.

2.  **Frontend Setup:**
    * Open the project in an IDE (IntelliJ or Eclipse).
    * Configure the Java SDK and JavaFX libraries.
    * Run the application to launch the **Reddit Comment Extractor** interface.

