from celery import shared_task


@shared_task
def send_welcome_notification(user_id: int, email: str) -> dict[str, str | int]:
    """Async welcome dispatch for newly registered Slicko customers."""
    return {"user_id": user_id, "email": email, "status": "queued"}
