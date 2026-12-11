from celery import shared_task
from django.utils import timezone


@shared_task
def heartbeat_sync() -> dict[str, str]:
    """Periodic Celery Beat heartbeat task verifying Redis worker health."""
    return {
        "status": "ok",
        "synced_at": timezone.now().isoformat(),
    }
