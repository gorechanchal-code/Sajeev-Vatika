import pandas as pd
import os
import django

# 1. Setup Django Environment
os.environ.setdefault('DJANGO_SETTINGS_MODULE', 'core.settings') # Replace with your actual project name
django.setup()

from vatika_api.models import Plant # Replace 'your_app_name' with your actual app name

def import_csv():
    file_path = r'D:\SajeevVatikaBackend\data\Ptable - Sheet1.csv' 
    df = pd.read_csv(file_path)
    
    print(f"Starting import of {len(df)} plants...")
    
    plants_to_create = []

    for index, row in df.iterrows():
        # Map CSV columns to Model fields
        plant = Plant(
            name=row.get('name', ''),
            scientific_name=row.get('scientific_name', ''),
            local_name=row.get('local_name', ''),
            category=row.get('category', 'General'),
            image_url=row.get('image_url', ''),
            soil_type=row.get('soil_type', ''),
            climate_suitability=row.get('climate_suitability', ''),
            region_state_in_india=row.get('region_state_in_india', ''),
            use_ecological_role=row.get('use_ecological_role', ''),
            max_height=str(row.get('max_height', '0.0')),
            carbon_sequestration_potential=str(row.get('carbon_sequestration_potential', '0.0')),
            flowering_season=row.get('flowering_season', ''),
            pruning_frequency=row.get('pruning_frequency', ''),
            fertilizer_need=row.get('fertilizer_need', ''),
            plant_type=row.get('plant_type', '')
        )
        plants_to_create.append(plant)

        # Bulk create in batches of 500 for speed
        if len(plants_to_create) >= 500:
            Plant.objects.bulk_create(plants_to_create)
            plants_to_create = []
            print(f"Imported {index + 1} plants...")

    # Final batch
    if plants_to_create:
        Plant.objects.bulk_create(plants_to_create)
    
    print("Import Complete! Your AI is now ready to search 2000+ plants.")

if __name__ == "__main__":
    import_csv()