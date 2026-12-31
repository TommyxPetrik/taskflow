ALTER TABLE notifications
    ADD COLUMN reminder_due_date DATE;

CREATE UNIQUE INDEX uq_deadline_reminder
    ON notifications (
                      recipient_id,
                      task_id,
                      type,
                      reminder_due_date
        )
    WHERE reminder_due_date IS NOT NULL;