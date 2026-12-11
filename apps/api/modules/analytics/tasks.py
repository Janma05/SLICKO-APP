import logging

from celery import shared_task

from modules.analytics import services as analytics_services

logger = logging.getLogger(__name__)


@shared_task(name="modules.analytics.tasks.capture_hourly_kpi_snapshot")
def capture_hourly_kpi_snapshot() -> int:
    snapshot = analytics_services.record_kpi_snapshot()
    logger.info(
        "Captured analytics snapshot #%s (revenue=₹%s, active_orders=%s).",
        snapshot.id,
        snapshot.total_revenue_inr,
        snapshot.active_orders,
    )
    return snapshot.id
