import logging

from celery import shared_task

from modules.payments import services as payments_services

logger = logging.getLogger(__name__)


@shared_task(
    name="modules.payments.tasks.reconcile_payment_intent",
    bind=True,
    max_retries=3,
    default_retry_delay=10,
)
def reconcile_payment_intent(self, intent_id: str) -> dict:
    """
    Confirm payment intent, move order to PROCESSING, and commit reserved stock.
    Retries transparently on transient DB lock errors.
    """
    try:
        intent = payments_services.reconcile_payment(
            intent_id=intent_id, actor="celery:reconcile_payment_intent"
        )
        logger.info(
            "Reconciled payment %s for order %s.",
            intent.gateway_reference,
            intent.order_number,
        )
        return {
            "intent_id": str(intent.id),
            "order_number": intent.order_number,
            "status": intent.status,
            "reconciled": intent.is_reconciled,
        }
    except Exception as exc:
        logger.warning("Retrying payment reconciliation for %s: %s", intent_id, exc)
        raise self.retry(exc=exc)
