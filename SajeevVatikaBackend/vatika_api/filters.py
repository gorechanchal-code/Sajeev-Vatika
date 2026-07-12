import django_filters
from .models import Plant

class PlantFilter(django_filters.FilterSet):
    # 1. Search by name (Search Bar)
    name = django_filters.CharFilter(field_name='name', lookup_expr='icontains')
    
    # 2. Functional Category (The Green Chips)
    # We keep this here, but our get_queryset logic in views.py handles the "Clean" keywords
    category = django_filters.CharFilter(field_name='category', lookup_expr='icontains')
    
    # 3. Growth Type (The Spinner - maps to plant_type in model)
    plant_type = django_filters.CharFilter(field_name='plant_type', lookup_expr='iexact')
    
    # 4. Regional filter (The Origin Spinner)
    region = django_filters.CharFilter(field_name='region_state_in_india', lookup_expr='icontains')

    # 5. Advanced Specs (The Sliders)
    # Note: Use 'gte' (Greater than or equal) so if a user slides to 10m, they see big trees.
    max_height = django_filters.NumberFilter(field_name='max_height', lookup_expr='gte')

    class Meta:
        model = Plant
        fields = ['category', 'plant_type', 'region_state_in_india', 'max_height']