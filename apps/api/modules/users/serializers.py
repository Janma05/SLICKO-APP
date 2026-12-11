from rest_framework import serializers

from .models import SavedAddress, User


class UserSerializer(serializers.ModelSerializer):
    class Meta:
        model = User
        fields = [
            "id",
            "email",
            "phone",
            "full_name",
            "is_premium",
            "is_verified",
            "slicko_cash_inr",
            "is_staff",
        ]
        read_only_fields = ["id", "email", "is_premium", "is_verified", "slicko_cash_inr", "is_staff"]


class LoginRequestSerializer(serializers.Serializer):
    email = serializers.EmailField()
    password = serializers.CharField(write_only=True, min_length=4)


class RegisterRequestSerializer(serializers.Serializer):
    email = serializers.EmailField()
    password = serializers.CharField(write_only=True, min_length=6)
    full_name = serializers.CharField(max_length=120)
    phone = serializers.CharField(max_length=20, required=False, allow_blank=True, default="")


class AuthResponseSerializer(serializers.Serializer):
    access = serializers.CharField()
    refresh = serializers.CharField()
    user = UserSerializer()


class SavedAddressSerializer(serializers.ModelSerializer):
    class Meta:
        model = SavedAddress
        fields = [
            "id",
            "label",
            "full_name",
            "street",
            "locality",
            "city",
            "state",
            "pin_code",
            "phone",
            "is_default",
        ]
        read_only_fields = ["id"]

    def validate_pin_code(self, value: str) -> str:
        clean = value.strip()
        if len(clean) != 6 or not clean.isdigit():
            raise serializers.ValidationError("Enter a valid 6-digit Indian PIN code.")
        return clean
