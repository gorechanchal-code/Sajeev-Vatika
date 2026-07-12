from django.db.models import Q 
from django.contrib.auth import authenticate, login
from django.contrib.auth.models import User
from django.http import JsonResponse
from django.views.decorators.csrf import csrf_exempt
from django.utils import timezone

from rest_framework import viewsets, filters, parsers, permissions
from rest_framework.decorators import api_view, action
from rest_framework.response import Response
from django_filters.rest_framework import DjangoFilterBackend

# NLP Imports for AI Recommendation
from sklearn.feature_extraction.text import TfidfVectorizer
from sklearn.metrics.pairwise import cosine_similarity

from .models import Plant, CommunityPost, MyGarden
from .serializers import PlantSerializer, CommunityPostSerializer, MyGardenSerializer 

from django.utils.decorators import method_decorator
from django.views.decorators.csrf import csrf_exempt

# --- 1. COMMUNITY POST VIEWSET ---
@method_decorator(csrf_exempt, name='dispatch')
class CommunityPostViewSet(viewsets.ModelViewSet):
    queryset = CommunityPost.objects.all().order_by('-created_at')
    serializer_class = CommunityPostSerializer
    parser_classes = [parsers.MultiPartParser, parsers.FormParser, parsers.JSONParser]
    permission_classes = [permissions.AllowAny]

    def perform_create(self, serializer):
        serializer.save()

# --- 2. PLANT LIBRARY VIEWSET ---
class PlantViewSet(viewsets.ReadOnlyModelViewSet):
    queryset = Plant.objects.all().order_by('id')
    serializer_class = PlantSerializer
    filter_backends = [DjangoFilterBackend, filters.SearchFilter]
    
    # THESE MUST MATCH YOUR MODELS.PY EXACTLY
    filterset_fields = {
        'category': ['exact'],
        'plant_type': ['exact'],
        'soil_type': ['exact'],                 # Correct model field
        'climate_suitability': ['exact'],       # Correct model field
        'region_state_in_india': ['exact'],    # Correct model field
    }
    
    search_fields = ['name', 'scientific_name', 'category']

# --- 3. AUTHENTICATION VIEWS ---
@csrf_exempt
@api_view(['POST'])
def signup_view(request):
    try:
        data = request.data
        User.objects.create_user(
            username=data.get('username'), 
            email=data.get('email'), 
            password=data.get('password')
        )
        return JsonResponse({'status': 'success', 'message': 'Account created!'})
    except Exception as e:
        return JsonResponse({'status': 'error', 'message': str(e)}, status=500)

@csrf_exempt
@api_view(['POST'])
def login_view(request):
    data = request.data
    user = authenticate(username=data.get('username'), password=data.get('password'))
    if user:
        login(request, user)
        return JsonResponse({'status': 'success', 'message': 'Logged in', 'username': user.username})
    return JsonResponse({'status': 'error', 'message': 'Invalid credentials'}, status=401)

# --- 4. REAL AI RECOMMENDATION VIEW (NLP) ---
@api_view(['POST'])
def recommend_ai_nlp(request):
    """
    Hybrid AI Engine for Sajeev-Vatika.
    1. Direct Keyword Check (Precision)
    2. NLP Semantic Match (Intelligence)
    """
    user_prompt = request.data.get('prompt', '').strip()
    
    if not user_prompt:
        return Response({'status': 'error', 'message': 'Please provide a description'}, status=400)

    # --- STEP 1: KEYWORD MATCH (THE "WINNER" LOGIC) ---
    # We check if the user typed an exact plant name or scientific name first.
    keyword_matches = Plant.objects.filter(
        Q(name__icontains=user_prompt) | 
        Q(scientific_name__icontains=user_prompt) |
        Q(local_name__icontains=user_prompt)
    )[:3]

    if keyword_matches.exists():
        recommendations = []
        for p in keyword_matches:
            recommendations.append({
                "id": p.id,
                "name": p.name,
                "scientific_name": p.scientific_name,
                "category": p.category,
                "match_score": "100% (Direct Match)",
                "image": p.image_url if p.image_url else None
            })
        return Response({'status': 'success', 'recommendations': recommendations})

    # --- STEP 2: NLP SEMANTIC MATCH (FALLBACK) ---
    # If no direct keyword is found, we use the TF-IDF math.
    plants = list(Plant.objects.all())
    if not plants:
        return Response({'status': 'error', 'message': 'Database is empty.'}, status=404)
    
    plant_knowledge_base = []
    for p in plants:
        # Weights: We repeat the name 3 times so the NLP values it higher
        weighted_text = (f"{p.name} " * 3) + f"{p.category} {p.plant_type} {p.soil_type} " \
                        f"{p.climate_suitability} {p.use_ecological_role} {p.region_state_in_india}"
        plant_knowledge_base.append(weighted_text)
    
    try:
        vectorizer = TfidfVectorizer(stop_words='english')
        tfidf_matrix = vectorizer.fit_transform(plant_knowledge_base + [user_prompt])
        similarity_scores = cosine_similarity(tfidf_matrix[-1], tfidf_matrix[:-1])[0]
        
        # Get top 3
        top_indices = similarity_scores.argsort()[-3:][::-1]
        
        recommendations = []
        for i in top_indices:
            if similarity_scores[i] > 0.1: # Confidence threshold
                p = plants[i]
                recommendations.append({
                    "id": p.id,
                    "name": p.name,
                    "scientific_name": p.scientific_name,
                    "category": p.category,
                    "match_score": f"{int(similarity_scores[i] * 100)}%",
                    "image": p.image_url if p.image_url else None
                })

        return Response({
            'status': 'success', 
            'recommendations': recommendations
        })

    except Exception as e:
        return Response({'status': 'error', 'message': str(e)}, status=500)
    
# --- 5. MY GARDEN VIEWSET (Smart Tracking) ---
class MyGardenViewSet(viewsets.ModelViewSet):
    serializer_class = MyGardenSerializer
    permission_classes = [permissions.AllowAny]
    parser_classes = [parsers.MultiPartParser, parsers.FormParser, parsers.JSONParser]

    def get_queryset(self):
        # Fallback: If for some reason request.user is anonymous, 
        # return all plants so the app doesn't show an empty screen or error.
        if self.request.user.is_authenticated:
            return MyGarden.objects.filter(user=self.request.user).order_by('-id')
        return MyGarden.objects.all().order_by('-id') # This ensures an ARRAY is always returned

    def list(self, request, *args, **kwargs):
        """
        Explicitly ensuring we return a List (Array) to fix the 
        'Expected BEGIN_ARRAY' error in Android.
        """
        queryset = self.get_queryset()
        serializer = self.get_serializer(queryset, many=True) # many=True ensures [ ]
        return Response(serializer.data)

    @action(detail=False, methods=['post'], url_path='add-custom')
    def add_custom(self, request):
        # Fallback to the first admin user for the demo if no one is logged in
        user = request.user if request.user.is_authenticated else User.objects.filter(is_superuser=True).first()
        
        # If no superuser exists yet, just use the first user in the DB
        if not user:
            user = User.objects.first()

        new_plant = MyGarden.objects.create(
            user=user,
            custom_name=request.data.get('custom_name'),
            location=request.data.get('location', 'Indoor'),
            image=request.FILES.get('image'),
            last_watered=timezone.now(),
            last_pruned=timezone.now(),
            last_fertilized=timezone.now(),
            health_status='Healthy'
        )
        return Response(self.get_serializer(new_plant).data, status=201)

    # ... keep your water, prune, and fertilize actions as they are ...

    @action(detail=True, methods=['post'])
    def water(self, request, pk=None):
        plant = self.get_object()
        plant.last_watered = timezone.now()
        plant.save()
        return Response({'status': 'watered'})

    @action(detail=True, methods=['post'])
    def prune(self, request, pk=None):
        plant = self.get_object()
        plant.last_pruned = timezone.now()
        plant.save()
        return Response({'status': 'pruned'})

    @action(detail=True, methods=['post'])
    def fertilize(self, request, pk=None):
        plant = self.get_object()
        plant.last_fertilized = timezone.now()
        plant.save()
        return Response({'status': 'fertilized'})