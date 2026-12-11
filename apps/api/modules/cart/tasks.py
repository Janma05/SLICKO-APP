from datetime import timedelta
import logging

from celery import shared_task
from django.utils import timezone

from modules.cart.models import Cart

logger = logging.getLogger(__name__)


@shared_task(name="modules.cart.tasks.purge_stale_guest_carts")
def purge_stale_guest_carts(days: int = 14) -> int:
    cutoff = timezone.now() - timedelta(days=days)
    deleted_count, _ = Cart.objects.filter(
        user_id__isnull=True, updated_at__lt=cutoff
    ).delete()
    if deleted_count:
        logger.info("Purged %s stale guest cart records.", deleted_count)
    return deleted_count
