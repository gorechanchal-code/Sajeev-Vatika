from django.db import models
from django.contrib.auth.models import User
from django.utils import timezone

# --- 1. PLANT LIBRARY MODEL ---
class Plant(models.Model):
    # Basic Info
    name = models.CharField(max_length=255)
    scientific_name = models.CharField(max_length=255, blank=True, null=True)
    local_name = models.CharField(max_length=255, blank=True, null=True)
    category = models.CharField(max_length=100, default="Tree")
    image_url = models.URLField(max_length=500, blank=True, null=True)

    # Environmental & Features
    soil_type = models.CharField(max_length=255, blank=True, null=True)
    climate_suitability = models.CharField(max_length=255, blank=True, null=True)
    region_state_in_india = models.CharField(max_length=255, blank=True, null=True)
    use_ecological_role = models.TextField(blank=True, null=True)
    
    # Numeric values
    max_height = models.CharField(max_length=100, default="0.0")
    carbon_sequestration_potential = models.CharField(max_length=100, default="0.0")
    
    # Care Info
    flowering_season = models.CharField(max_length=255, blank=True, null=True)
    pruning_frequency = models.CharField(max_length=255, blank=True, null=True)
    fertilizer_need = models.CharField(max_length=255, blank=True, null=True)
    plant_type = models.CharField(max_length=255, blank=True, null=True)

    def __str__(self):
        return self.name
    
    class Meta:
        ordering = ['id']

    def get_clean_filters(self):
        cat = str(self.category).lower()
        functional_cat = "General"
        if any(word in cat for word in ['medicinal', 'ayu', 'herb']): 
            functional_cat = "Medicinal"
        elif any(word in cat for word in ['fruit', 'edible', 'food']): 
            functional_cat = "Edible"
        elif any(word in cat for word in ['ornamental', 'garden', 'urban']): 
            functional_cat = "Ornamental"
        elif any(word in cat for word in ['native', 'indig']): 
            functional_cat = "Native"
        
        detected_region = self.region_state_in_india
        regions_list = ['himalayan', 'ghats', 'assam', 'bengal', 'coastal', 'andaman', 'maharashtra']
        for r in regions_list:
            if r in cat:
                detected_region = r.title() 
        
        return {
            "functional_category": functional_cat,
            "region": detected_region,
            "growth_type": self.plant_type
        }

# --- 2. COMMUNITY POST MODEL ---
class CommunityPost(models.Model):
    author = models.CharField(max_length=100)
    plant_name = models.CharField(max_length=100)
    description = models.TextField()
    image = models.ImageField(upload_to='community_posts/', null=True, blank=True)
    created_at = models.DateTimeField(auto_now_add=True)

    def __str__(self):
        return f"{self.plant_name} by {self.author}"

# --- 3. MY GARDEN MODEL (Final Fixed Version) ---
class MyGarden(models.Model):
    user = models.ForeignKey(User, on_delete=models.CASCADE)
    
    # ADD THIS LINE BACK:
    plant = models.ForeignKey(Plant, on_delete=models.SET_NULL, null=True, blank=True)
    
    custom_name = models.CharField(max_length=255)
    location = models.CharField(max_length=100, default='Indoor')
    image = models.ImageField(upload_to='garden_images/', null=True, blank=True)
    health_status = models.CharField(max_length=50, default='Healthy')
    
    # Tracking Timestamps
    last_watered = models.DateTimeField(default=timezone.now)
    last_pruned = models.DateTimeField(default=timezone.now)
    last_fertilized = models.DateTimeField(default=timezone.now)
    
    created_at = models.DateTimeField(auto_now_add=True)

    def __str__(self):
        return self.custom_name