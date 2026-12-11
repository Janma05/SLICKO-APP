import logging

from celery import shared_task

from modules.inventory import services as inventory_services

logger = logging.getLogger(__name__)


@shared_task(name="modules.inventory.tasks.flag_low_stock_alerts")
def flag_low_stock_alerts() -> int:
    """Periodic Celery task scanning stock items <= threshold (default 5)."""
    alert_count = inventory_services.scan_and_flag_low_stock_alerts()
    logger.info("Low stock scan complete: %s SKU(s) flagged.", alert_count)
    return alert_count
