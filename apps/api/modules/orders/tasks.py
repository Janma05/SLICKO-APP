from datetime import timedelta
import logging

from celery import shared_task
from django.utils import timezone

from modules.orders.models import Order
from modules.orders.services import transition_order_status

logger = logging.getLogger(__name__)


@shared_task(name="modules.orders.tasks.cancel_expired_pending_orders")
def cancel_expired_pending_orders(timeout_minutes: int = 30) -> int:
    """Cancel unpaid orders older than timeout_minutes and release reserved inventory."""
    cutoff = timezone.now() - timedelta(minutes=timeout_minutes)
    stale_numbers = list(
        Order.objects.filter(
            status=Order.Status.PENDING_PAYMENT, created_at__lt=cutoff
        ).values_list("order_number", flat=True)
    )
    cancelled = 0
    for order_number in stale_numbers:
        try:
            transition_order_status(
                order_number=order_number,
                new_status=Order.Status.CANCELLED,
                note="Payment window expired automatically.",
                actor="celery:order_timeout",
            )
            cancelled += 1
        except ValueError:
            continue
    if cancelled:
        logger.info("Cancelled %s expired unpaid order(s).", cancelled)
    return cancelled
