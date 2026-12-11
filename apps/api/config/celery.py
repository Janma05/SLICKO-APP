import os

from celery import Celery
from celery.schedules import crontab

os.environ.setdefault("DJANGO_SETTINGS_MODULE", "config.settings.local")

app = Celery("slicko")
app.config_from_object("django.conf:settings", namespace="CELERY")
app.autodiscover_tasks()

app.conf.beat_schedule = {
    "refresh-deal-countdown-metrics": {
        "task": "apps.core.tasks.heartbeat_sync",
        "schedule": crontab(minute="*/15"),
    },
    "flag-low-stock-alerts": {
        "task": "modules.inventory.tasks.flag_low_stock_alerts",
        "schedule": crontab(minute="*/10"),
    },
    "expire-ended-flash-deals": {
        "task": "modules.catalog.tasks.expire_ended_flash_deals",
        "schedule": crontab(minute="*/5"),
    },
    "cancel-expired-pending-orders": {
        "task": "modules.orders.tasks.cancel_expired_pending_orders",
        "schedule": crontab(minute="*/15"),
    },
    "capture-hourly-kpi-snapshot": {
        "task": "modules.analytics.tasks.capture_hourly_kpi_snapshot",
        "schedule": crontab(minute=0),
    },
}
