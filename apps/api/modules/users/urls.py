from django.urls import path
from rest_framework_simplejwt.views import TokenRefreshView

from .views import (
    AddressListCreateView,
    DemoLoginView,
    LoginView,
    ProfileMeView,
    RegisterView,
)

urlpatterns = [
    path("auth/login/", LoginView.as_view(), name="auth-login"),
    path("auth/register/", RegisterView.as_view(), name="auth-register"),
    path("auth/demo-login/", DemoLoginView.as_view(), name="auth-demo-login"),
    path("auth/token/refresh/", TokenRefreshView.as_view(), name="auth-token-refresh"),
    path("auth/me/", ProfileMeView.as_view(), name="auth-me"),
    path("users/addresses/", AddressListCreateView.as_view(), name="user-addresses"),
]
