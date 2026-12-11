import os

from django.contrib.auth import authenticate
from django.db import transaction
from rest_framework.exceptions import AuthenticationFailed, ValidationError
from rest_framework_simplejwt.tokens import RefreshToken

from modules.cart import services as cart_services

from .models import SavedAddress, User
from .selectors import get_user_by_email

DEMO_USER_EMAIL = "yuva.kishore@gmail.com"


def issue_jwt_pair(user: User) -> dict[str, str]:
    refresh = RefreshToken.for_user(user)
    return {
        "access": str(refresh.access_token),
        "refresh": str(refresh),
    }


@transaction.atomic
def register_user(
    *,
    email: str,
    password: str,
    full_name: str,
    phone: str = "",
    guest_session_key: str | None = None,
) -> tuple[User, dict[str, str]]:
    if get_user_by_email(email):
        raise ValidationError({"email": "An account with this email already exists."})
    user = User.objects.create_user(
        email=email,
        password=password,
        full_name=full_name.strip(),
        phone=phone.strip(),
        is_verified=True,
    )
    if guest_session_key:
        cart_services.merge_guest_cart_into_user(session_key=guest_session_key, user_id=user.id)
    return user, issue_jwt_pair(user)


def authenticate_user(
    *,
    email: str,
    password: str,
    guest_session_key: str | None = None,
) -> tuple[User, dict[str, str]]:
    user = authenticate(email=email.strip().lower(), password=password)
    if user is None or not user.is_active:
        raise AuthenticationFailed("Invalid email or password.")
    if guest_session_key:
        cart_services.merge_guest_cart_into_user(session_key=guest_session_key, user_id=user.id)
    return user, issue_jwt_pair(user)


@transaction.atomic
def demo_login(guest_session_key: str | None = None) -> tuple[User, dict[str, str]]:
    user = get_user_by_email(DEMO_USER_EMAIL)
    if user is None:
        user = User.objects.create_user(
            email=DEMO_USER_EMAIL,
            password=os.environ.get("SLICKO_DEMO_PASSWORD", "slicko1234"),
            full_name="Yuva Kishore",
            phone="+91 98765 43210",
            is_premium=True,
            is_verified=True,
        )
        ensure_default_bengaluru_addresses(user)
    if guest_session_key:
        cart_services.merge_guest_cart_into_user(session_key=guest_session_key, user_id=user.id)
    return user, issue_jwt_pair(user)


@transaction.atomic
def ensure_default_bengaluru_addresses(user: User) -> list[SavedAddress]:
    defaults = [
        {
            "label": "Home",
            "full_name": user.full_name,
            "street": "No. 42, 11th Main Road, 4th Block",
            "locality": "Jayanagar",
            "city": "Bengaluru",
            "state": "Karnataka",
            "pin_code": "560041",
            "phone": user.phone or "+91 98765 43210",
            "is_default": True,
        },
        {
            "label": "Work",
            "full_name": user.full_name,
            "street": "Prestige Meridian, MG Road",
            "locality": "Central Bengaluru",
            "city": "Bengaluru",
            "state": "Karnataka",
            "pin_code": "560001",
            "phone": user.phone or "+91 98765 43210",
            "is_default": False,
        },
    ]
    created_or_existing: list[SavedAddress] = []
    for data in defaults:
        addr, _ = SavedAddress.objects.get_or_create(
            user=user,
            pin_code=data["pin_code"],
            label=data["label"],
            defaults=data,
        )
        created_or_existing.append(addr)
    return created_or_existing


@transaction.atomic
def upsert_user(
    *,
    email: str,
    full_name: str,
    phone: str,
    password: str,
    is_staff: bool = False,
    is_superuser: bool = False,
    is_premium: bool = False,
) -> User:
    user = get_user_by_email(email)
    if user is None:
        user = User.objects.create_user(
            email=email,
            password=password,
            full_name=full_name,
            phone=phone,
            is_staff=is_staff,
            is_superuser=is_superuser,
            is_premium=is_premium,
            is_verified=True,
        )
    return user


@transaction.atomic
def create_address(*, user: User, payload: dict) -> SavedAddress:
    is_default = bool(payload.get("is_default", False))
    if is_default:
        SavedAddress.objects.filter(user=user, is_default=True).update(is_default=False)
    return SavedAddress.objects.create(user=user, **payload)


@transaction.atomic
def update_profile(*, user: User, full_name: str | None, phone: str | None) -> User:
    if full_name is not None:
        user.full_name = full_name.strip()
    if phone is not None:
        user.phone = phone.strip()
    user.save(update_fields=["full_name", "phone", "updated_at"])
    return user
