from dataclasses import dataclass

from .models import SavedAddress, User


@dataclass(frozen=True)
class AddressSnapshot:
    id: int
    label: str
    full_name: str
    street: str
    locality: str
    city: str
    state: str
    pin_code: str
    phone: str

    def to_dict(self) -> dict:
        return {
            "id": self.id,
            "label": self.label,
            "full_name": self.full_name,
            "street": self.street,
            "locality": self.locality,
            "city": self.city,
            "state": self.state,
            "pin_code": self.pin_code,
            "phone": self.phone,
        }


def get_user_by_id(user_id: int) -> User | None:
    return User.objects.filter(id=user_id).first()


def get_user_by_email(email: str) -> User | None:
    return User.objects.filter(email__iexact=email.strip()).first()


def list_user_addresses(user_id: int) -> list[SavedAddress]:
    return list(SavedAddress.objects.filter(user_id=user_id))


def get_address_snapshot(user_id: int, address_id: int | None = None) -> AddressSnapshot | None:
    qs = SavedAddress.objects.filter(user_id=user_id)
    address = qs.filter(id=address_id).first() if address_id else qs.first()
    if not address:
        return None
    return AddressSnapshot(
        id=address.id,
        label=address.label,
        full_name=address.full_name,
        street=address.street,
        locality=address.locality,
        city=address.city,
        state=address.state,
        pin_code=address.pin_code,
        phone=address.phone,
    )


def count_registered_users() -> int:
    return User.objects.filter(is_active=True).count()
