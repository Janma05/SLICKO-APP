from drf_spectacular.utils import extend_schema
from rest_framework import status
from rest_framework.permissions import AllowAny, IsAuthenticated
from rest_framework.request import Request
from rest_framework.response import Response
from rest_framework.views import APIView

from . import selectors, services
from .serializers import (
    AuthResponseSerializer,
    LoginRequestSerializer,
    RegisterRequestSerializer,
    SavedAddressSerializer,
    UserSerializer,
)


class LoginView(APIView):
    permission_classes = [AllowAny]

    @extend_schema(
        tags=["Auth"],
        summary="Authenticate user with email and password",
        request=LoginRequestSerializer,
        responses={200: AuthResponseSerializer},
    )
    def post(self, request: Request) -> Response:
        serializer = LoginRequestSerializer(data=request.data)
        serializer.is_valid(raise_exception=True)
        guest_key = request.headers.get("X-Cart-Session")
        user, tokens = services.authenticate_user(
            email=serializer.validated_data["email"],
            password=serializer.validated_data["password"],
            guest_session_key=guest_key,
        )
        return Response({**tokens, "user": UserSerializer(user).data})


class RegisterView(APIView):
    permission_classes = [AllowAny]

    @extend_schema(
        tags=["Auth"],
        summary="Register a new Slicko customer account",
        request=RegisterRequestSerializer,
        responses={201: AuthResponseSerializer},
    )
    def post(self, request: Request) -> Response:
        serializer = RegisterRequestSerializer(data=request.data)
        serializer.is_valid(raise_exception=True)
        guest_key = request.headers.get("X-Cart-Session")
        user, tokens = services.register_user(
            email=serializer.validated_data["email"],
            password=serializer.validated_data["password"],
            full_name=serializer.validated_data["full_name"],
            phone=serializer.validated_data["phone"],
            guest_session_key=guest_key,
        )
        return Response({**tokens, "user": UserSerializer(user).data}, status=status.HTTP_201_CREATED)


class DemoLoginView(APIView):
    permission_classes = [AllowAny]

    @extend_schema(
        tags=["Auth"],
        summary="1-Tap Demo Login as Yuva Kishore (Bengaluru 560041)",
        request=None,
        responses={200: AuthResponseSerializer},
    )
    def post(self, request: Request) -> Response:
        guest_key = request.headers.get("X-Cart-Session")
        user, tokens = services.demo_login(guest_session_key=guest_key)
        return Response({**tokens, "user": UserSerializer(user).data})


class ProfileMeView(APIView):
    permission_classes = [IsAuthenticated]

    @extend_schema(
        tags=["Users"],
        summary="Get authenticated customer profile",
        responses={200: UserSerializer},
    )
    def get(self, request: Request) -> Response:
        return Response(UserSerializer(request.user).data)

    @extend_schema(
        tags=["Users"],
        summary="Update customer profile name or phone",
        request=UserSerializer,
        responses={200: UserSerializer},
    )
    def patch(self, request: Request) -> Response:
        serializer = UserSerializer(request.user, data=request.data, partial=True)
        serializer.is_valid(raise_exception=True)
        updated = services.update_profile(
            user=request.user,
            full_name=serializer.validated_data.get("full_name"),
            phone=serializer.validated_data.get("phone"),
        )
        return Response(UserSerializer(updated).data)


class AddressListCreateView(APIView):
    permission_classes = [IsAuthenticated]

    @extend_schema(
        tags=["Users"],
        summary="List saved Bengaluru/India delivery addresses",
        responses={200: SavedAddressSerializer(many=True)},
    )
    def get(self, request: Request) -> Response:
        addresses = selectors.list_user_addresses(request.user.id)
        return Response(SavedAddressSerializer(addresses, many=True).data)

    @extend_schema(
        tags=["Users"],
        summary="Create a new saved delivery address",
        request=SavedAddressSerializer,
        responses={201: SavedAddressSerializer},
    )
    def post(self, request: Request) -> Response:
        serializer = SavedAddressSerializer(data=request.data)
        serializer.is_valid(raise_exception=True)
        address = services.create_address(user=request.user, payload=serializer.validated_data)
        return Response(SavedAddressSerializer(address).data, status=status.HTTP_201_CREATED)
