import os
import django
import pandas as pd

# 1. Setup Django
os.environ.setdefault('DJANGO_SETTINGS_MODULE', 'core.settings')
django.setup()

from vatika_api.models import Plant

def run_import():
    print("Loading CSV files...")
    # Read both tables
    p_table = pd.read_csv('data/Ptable - Sheet1.csv')
    img_table = pd.read_csv('data/SajeevVatika_Final_Corrected.csv')
    
    # Merge them on PlantID
    merged = pd.merge(p_table, img_table[['PlantID', 'Primary_Image_URL']], on='PlantID', how='left')

    print(f"Merged successfully. Found {len(merged)} plants. Starting import...")

    plants_to_create = []
    
    # Clear old data to avoid duplicates
    Plant.objects.all().delete()

    for index, row in merged.iterrows():
        plants_to_create.append(
            Plant(
                name=str(row['CommonName']),
                scientific_name=str(row['ScientificName']),
                local_name=str(row['Local_Regional_Name']),
                category=str(row['Category']),
                image_url=str(row['Primary_Image_URL']), # Link from table 2
                soil_type=str(row['SoilTypePreference']),
                climate_suitability=str(row['Climate Suitability']),
                region_state_in_india=str(row['Region/State in India']),
                use_ecological_role=str(row['Use/EcologicalRole']),
                max_height=str(row['MaxHeight_m']),
                carbon_sequestration_potential=str(row['CarbonSequestrationPotential (kg/year)']),
                flowering_season=str(row['Flowering Season']),
                pruning_frequency=str(row['Pruning Frequency (per month)']),
                fertilizer_need=str(row['Fertilizer Need (per month)']),
                plant_type=str(row['PlantType'])
            )
        )

    # Bulk create for 2000+ records (takes ~5 seconds)
    Plant.objects.bulk_create(plants_to_create)
    print("DONE! All plants imported successfully.")

if __name__ == '__main__':
    run_import()