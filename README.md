# Sajeev-Vatika 🌿
### Intelligent Green Space Planning & Native Plant Recommendation System

**Sajeev-Vatika** is a unified intelligent ecosystem designed to bridge the gap between traditional ecological wisdom and modern technology. It empowers users to plan sustainable green spaces through AI-driven plant recommendations, geospatial nursery discovery, and community-driven biodiversity tracking.

---

## 🚀 Key Features

- **Hybrid AI Recommendation Engine:** A sophisticated dual-layer search system combining **SQL Keyword Indexing** for nomenclature precision and **NLP-based Semantic Matching** (TF-IDF & Cosine Similarity) to process natural language user intent.
- **Geospatial Nursery Finder:** Integrated GIS logic using the **Haversine Formula** to bridge the gap between digital advice and physical procurement by locating nurseries in the Durg-Bhilai region.
- **Active Garden Tracker:** Real-time health monitoring for home gardens, featuring dynamic hydration progress bars and automated care-log timestamps.
- **Community Eco-system:** A role-based social platform (RBAC) allowing users to spot local biodiversity and organize regional plantation drives.
- **Ecological Data Insights:** Quantified metrics for 2,024+ species including **Carbon Sequestration Potential**, climate suitability, and soil pH requirements.

---

## 🛠️ Tech Stack

### **Backend (Data Science & API)**
- **Framework:** Django, Django REST Framework (DRF)
- **Database:** MySQL (Relational storage for 2,000+ botanical records)
- **AI/ML:** Scikit-learn (Vectorization & Similarity metrics), Pandas (Data cleaning)
- **Architecture:** RESTful API with Token-based Authentication

### **Frontend (Mobile App)**
- **Language:** Kotlin (Native Android)
- **UI:** Material Design 3, Jetpack components
- **Networking:** Retrofit & OkHttp
- **Image Processing:** Glide

---

## 📂 Project Structure

```text
Sajeev-Vatika-Project/
│
├── SajeevVatikaBackend/    # Django Server & NLP Engine
│   ├── manage.py
│   ├── Ptable.csv          # Dataset (2,024 species)
│   └── ...
│
└── SajeevVatikaFrontend/   # Android Application (Kotlin)
    ├── app/
    ├── build.gradle
    └── ...