import logging

from celery import shared_task
from django.utils import timezone

from modules.catalog.models import FlashDeal
from modules.catalog.services import recompute_product_rating

logger = logging.getLogger(__name__)


@shared_task(name="modules.catalog.tasks.expire_ended_flash_deals")
def expire_ended_flash_deals() -> int:
    expired_count = FlashDeal.objects.filter(
        is_active=True, ends_at__lte=timezone.now()
    ).update(is_active=False)
    if expired_count:
        logger.info("Deactivated %s expired flash deals.", expired_count)
    return expired_count


@shared_task(name="modules.catalog.tasks.recompute_product_rating_task")
def recompute_product_rating_task(product_id: int) -> None:
    recompute_product_rating(product_id=product_id)
