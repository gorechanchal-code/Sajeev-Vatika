import pickle
import os
from sklearn.neighbors import NearestNeighbors
from sklearn.preprocessing import StandardScaler

# Define paths (Make sure these match your project)
MODEL_PATH = 'ml_models/sajeev_vatika_model.pkl'
SCALER_PATH = 'ml_models/sajeev_vatika_scaler.pkl'

def refresh():
    # 1. Load the old files
    print("Loading old model and scaler...")
    with open(MODEL_PATH, 'rb') as f:
        knn_model = pickle.load(f)
    with open(SCALER_PATH, 'rb') as f:
        scaler = pickle.load(f)

    # 2. Re-save them immediately
    # This writes them using your current Scikit-Learn (1.8.0)
    print("Saving refreshed versions for Scikit-Learn 1.8.0...")
    with open(MODEL_PATH, 'wb') as f:
        pickle.dump(knn_model, f)
    with open(SCALER_PATH, 'wb') as f:
        pickle.dump(scaler, f)
    
    print("Done! Restart your Django server now.")

if __name__ == "__main__":
    refresh()