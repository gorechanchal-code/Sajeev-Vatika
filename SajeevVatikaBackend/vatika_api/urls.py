from django.urls import path, include
from rest_framework.routers import DefaultRouter
from . import views

# Initialize the Router
router = DefaultRouter()

# Registering ViewSets
# IMPORTANT: No leading slashes here!
router.register(r'plants', views.PlantViewSet, basename='plant')
router.register(r'community-posts', views.CommunityPostViewSet, basename='community-post')
router.register(r'my-garden', views.MyGardenViewSet, basename='my-garden')

urlpatterns = [
    # 1. SPECIFIC PATHS (Checked first by Django)
    path('recommend-ai/', views.recommend_ai_nlp, name='recommend_ai'),
    path('register/', views.signup_view, name='signup'),
    path('login/', views.login_view, name='login'),

    # 2. VIEWSET PATHS (The Router handles the /api/my-garden/ logic)
    path('', include(router.urls)),
]