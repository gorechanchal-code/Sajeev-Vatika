from django.contrib import admin
from .models import Plant, CommunityPost, MyGarden

@admin.register(Plant)
class PlantAdmin(admin.ModelAdmin):
    list_display = ('name', 'scientific_name', 'category')
    search_fields = ('name', 'scientific_name')

@admin.register(CommunityPost)
class CommunityPostAdmin(admin.ModelAdmin):
    # Matches 'plant_name', 'author', and 'created_at' in your Community model
    list_display = ('plant_name', 'author', 'created_at')
    search_fields = ('plant_name', 'description')

@admin.register(MyGarden)
class MyGardenAdmin(admin.ModelAdmin):
    # FIXED: Using 'custom_name' instead of 'plant'
    # FIXED: Using 'created_at' instead of 'added_on'
    list_display = ('custom_name', 'user', 'created_at', 'health_status')
    # FIXED: Search should be on the field 'custom_name'
    search_fields = ('custom_name', 'user__username')