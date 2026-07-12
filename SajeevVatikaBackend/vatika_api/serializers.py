from rest_framework import serializers
from .models import Plant, CommunityPost, MyGarden 

# --- 1. COMMUNITY POST SERIALIZER ---
class CommunityPostSerializer(serializers.ModelSerializer):
    class Meta:
        model = CommunityPost
        fields = '__all__'

# --- 2. PLANT SERIALIZER ---
class PlantSerializer(serializers.ModelSerializer):
    class Meta:
        model = Plant
        fields = '__all__'

    def to_representation(self, instance):
        representation = super().to_representation(instance)
        cat = representation.get('category')
        if cat and isinstance(cat, str):
            representation['category'] = cat.capitalize()
        return representation

# --- 3. MY GARDEN SERIALIZER (Fixed for 400 Bad Request) ---
class MyGardenSerializer(serializers.ModelSerializer):
    # This allows us to see full plant info in GET requests
    plant_details = PlantSerializer(source='plant', read_only=True)

    # FIX: Explicitly handle the 'plant' ID field as optional for Updates
    # This prevents the 400 error when you only send custom_name and location
    plant = serializers.PrimaryKeyRelatedField(
        queryset=Plant.objects.all(),
        required=False, 
        allow_null=True
    )
    
    # Optional: Make user optional too if handled by the ViewSet
    user = serializers.PrimaryKeyRelatedField(
        read_only=True,
        required=False
    )

    class Meta:
        model = MyGarden
        fields = [
            'id', 'user', 'plant', 'plant_details', 'custom_name',
            'location', 'image', 'health_status', 
            'last_watered', 'last_pruned', 'last_fertilized', 'created_at'
        ]

    def update(self, instance, validated_data):
        # Ensure that if image isn't provided in the PUT request, 
        # it doesn't overwrite the existing image with null
        if 'image' not in validated_data:
            validated_data.pop('image', None)
        return super().update(instance, validated_data)