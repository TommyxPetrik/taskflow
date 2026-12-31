import { useEffect, useState } from "react";
import { Link } from "react-router-dom";

import { notificationService } from "../../services/notificationService";
import { getErrorMessage } from "../../utils/errorUtils";

import { connectNotifications } from "../../services/websocketService";

const notificationTypes = {
  TASK_ASSIGNED: {
    title: "New task assigned",
    icon: "bi-clipboard-check",
    color: "primary",
  },

  DEADLINE_APPROACHING: {
    title: "Deadline approaching",
    icon: "bi-clock",
    color: "warning",
  },

  DEADLINE_OVERDUE: {
    title: "Overdue task",
    icon: "bi-exclamation-triangle",
    color: "danger",
  },

  TASK_STATUS_CHANGED: {
    title: "Task status changed",
    icon: "bi-arrow-repeat",
    color: "info",
  },

  NEW_COMMENT: {
    title: "New comment",
    icon: "bi-chat-dots",
    color: "success",
  },
};

export default function NotificationBell() {
  const [open, setOpen] = useState(false);

  const [data, setData] = useState({
    content: [],
    unreadCount: 0,
  });

  const [revision, setRevision] = useState(0);

  const [loading, setLoading] = useState(true);

  const [saving, setSaving] = useState(false);

  const [error, setError] = useState("");

  useEffect(() => {
    let active = true;

    const disconnect = connectNotifications(() => {
      if (active) {
        setRevision((value) => value + 1);
      }
    });

    return () => {
      active = false;

      disconnect();
    };
  }, []);

  useEffect(() => {
    let active = true;
    let inFlight = false;

    const loadNotifications = async () => {
      if (inFlight) {
        return;
      }

      inFlight = true;

      try {
        const response = await notificationService.getNotifications();

        if (active) {
          setData(response);
          setError("");
        }
      } catch (error) {
        if (active) {
          setError(getErrorMessage(error));
        }
      } finally {
        inFlight = false;

        if (active) {
          setLoading(false);
        }
      }
    };

    loadNotifications();

    const interval = setInterval(loadNotifications, 60000);

    return () => {
      active = false;
      clearInterval(interval);
    };
  }, [revision]);

  const markAsRead = async (id) => {
    setSaving(true);

    try {
      await notificationService.markAsRead(id);

      setRevision((value) => value + 1);
    } catch (error) {
      setError(getErrorMessage(error));
    } finally {
      setSaving(false);
    }
  };

  return (
    <div className="notification-wrapper">
      <button
        type="button"
        className="btn btn-light notification-button"
        aria-label="Notifications"
        aria-expanded={open}
        onClick={() => setOpen((value) => !value)}
      >
        <i className="bi bi-bell fs-5" />

        {data.unreadCount > 0 && (
          <span className="notification-badge">
            {data.unreadCount > 99 ? "99+" : data.unreadCount}
          </span>
        )}
      </button>

      {open && (
        <div className="notification-dropdown">
          <div className="notification-header">
            <h6 className="mb-0">Notifications</h6>

            <span className="text-secondary small">
              {data.unreadCount} unread
            </span>
          </div>

          {error && <div className="alert alert-danger m-2">{error}</div>}

          {loading && <div className="p-3 text-secondary">Loading...</div>}

          {!loading && data.content.length === 0 && (
            <div className="p-4 text-center text-secondary">
              <i className="bi bi-bell-slash fs-2" />

              <p className="mt-2 mb-0">No notifications yet.</p>
            </div>
          )}

          {data.content.map((notification) => (
            <div
              key={notification.id}
              className={
                "notification-item " +
                (!notification.read ? "notification-unread" : "")
              }
            >
              <div
                className={`notification-icon
     bg-${notificationTypes[notification.type]?.color || "secondary"}-subtle
     text-${notificationTypes[notification.type]?.color || "secondary"}`}
              >
                <i
                  className={`bi ${notificationTypes[notification.type]?.icon || "bi-bell"}`}
                />
              </div>

              <div className="flex-grow-1">
                <div className="fw-semibold">
                  {notificationTypes[notification.type]?.title ||
                    "Notification"}
                </div>

                <div className="small text-secondary">
                  {notification.message}
                </div>

                <div className="small text-secondary mt-1">
                  {new Date(notification.createdAt).toLocaleString()}
                </div>

                <div className="d-flex gap-2 mt-2 flex-wrap">
                  <Link
                    to={`/projects/${notification.projectId}`}
                    className="btn btn-primary btn-sm"
                    onClick={() => setOpen(false)}
                  >
                    Open project
                  </Link>

                  {!notification.read && (
                    <button
                      type="button"
                      className="btn btn-outline-secondary btn-sm"
                      disabled={saving}
                      onClick={() => markAsRead(notification.id)}
                    >
                      Mark as read
                    </button>
                  )}
                </div>
              </div>

              {!notification.read && <span className="notification-dot" />}
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
