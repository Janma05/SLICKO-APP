from rest_framework.permissions import BasePermission
from rest_framework.request import Request
from rest_framework.views import APIView


class IsStaffAdmin(BasePermission):
    """Strict RBAC permission restricting admin endpoints to authenticated staff."""

    message = "Staff administrator privileges are required."

    def has_permission(self, request: Request, view: APIView) -> bool:
        return bool(request.user and request.user.is_authenticated and request.user.is_staff)
