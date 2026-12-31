import { useEffect, useState } from "react";

import { activityService } from "../../services/activityService";
import { getErrorMessage } from "../../utils/errorUtils";
import { useAuth } from "../../hooks/useAuth";

async function loadActivity(projectId, taskId) {
  const [comments, history] = await Promise.all([
    activityService.getComments(projectId, taskId),

    activityService.getHistory(projectId, taskId),
  ]);

  return { comments, history };
}

export default function TaskDetails({ projectId, task, canComment, onClose }) {
  const { user } = useAuth();

  const [activity, setActivity] = useState(null);

  const [text, setText] = useState("");

  const [editingId, setEditingId] = useState(null);

  const [saving, setSaving] = useState(false);

  const [error, setError] = useState("");

  const [tab, setTab] = useState("comments");

  const taskId = task.id;
  const taskVersion = task.version;

  useEffect(() => {
    let active = true;

    loadActivity(projectId, taskId)
      .then((result) => {
        if (active) {
          setActivity(result);
        }
      })
      .catch((error) => {
        if (active) {
          setError(getErrorMessage(error));
        }
      });

    return () => {
      active = false;
    };
  }, [projectId, taskId, taskVersion]);

  const submitComment = async (event) => {
    event.preventDefault();

    if (!text.trim() || saving) {
      return;
    }

    setSaving(true);
    setError("");

    try {
      if (editingId !== null) {
        await activityService.updateComment(
          projectId,
          taskId,
          editingId,
          text.trim(),
        );
      } else {
        await activityService.addComment(projectId, taskId, text.trim());
      }

      setText("");
      setEditingId(null);

      setActivity(await loadActivity(projectId, taskId));
    } catch (error) {
      setError(getErrorMessage(error));
    } finally {
      setSaving(false);
    }
  };

  const editComment = (comment) => {
    setEditingId(comment.id);
    setText(comment.content);
  };

  const deleteComment = async (commentId) => {
    if (!window.confirm("Delete this comment?")) {
      return;
    }

    setSaving(true);
    setError("");

    try {
      await activityService.deleteComment(projectId, taskId, commentId);

      if (editingId === commentId) {
        setEditingId(null);
        setText("");
      }

      setActivity(await loadActivity(projectId, taskId));
    } catch (error) {
      setError(getErrorMessage(error));
    } finally {
      setSaving(false);
    }
  };

  const formatDate = (date) => {
    return new Date(date).toLocaleString();
  };

  return (
    <section className="card card-body mb-4 task-details">
      <div
        className="d-flex
                            justify-content-between
                            align-items-start mb-3"
      >
        <div>
          <span className="text-secondary small">TF-{task.id}</span>

          <h4 className="mt-1">{task.title}</h4>
        </div>

        <button
          type="button"
          className="btn-close"
          aria-label="Close task details"
          onClick={onClose}
        />
      </div>

      <div className="d-flex gap-2 flex-wrap mb-3">
        <span className="badge text-bg-primary">{task.status}</span>

        <span className="badge text-bg-light">{task.priority}</span>

        <span className="badge text-bg-light">{task.type}</span>
      </div>

      <p className="text-secondary task-description">
        {task.description || "No description"}
      </p>

      <div className="small text-secondary mb-3">
        Assigned to: {task.assignedUsername || "Unassigned"}
      </div>

      <ul className="nav nav-tabs mb-3">
        <li className="nav-item">
          <button
            className={`nav-link ${tab === "comments" ? "active" : ""}`}
            onClick={() => setTab("comments")}
          >
            <i className="bi bi-chat-dots me-2" />
            Comments
          </button>
        </li>

        <li className="nav-item">
          <button
            className={`nav-link ${tab === "history" ? "active" : ""}`}
            onClick={() => setTab("history")}
          >
            <i className="bi bi-clock-history me-2" />
            History
          </button>
        </li>
      </ul>

      {error && <div className="alert alert-danger">{error}</div>}

      {!activity && !error && <div className="spinner-border text-primary" />}

      {activity && tab === "comments" && (
        <>
          {activity.comments.map((comment) => (
            <div key={comment.id} className="task-comment">
              <div className="d-flex gap-3">
                <div className="avatar">
                  {comment.authorFirstName?.[0]}

                  {comment.authorLastName?.[0]}
                </div>

                <div className="flex-grow-1">
                  <strong>{comment.authorUsername}</strong>

                  <div className="small text-secondary">
                    {formatDate(comment.createdAt)}

                    {comment.updatedAt !== comment.createdAt ? " · Edited" : ""}
                  </div>

                  <p className="mt-2 mb-2 comment-content">{comment.content}</p>

                  {canComment && user?.id === comment.authorId && (
                    <div className="d-flex gap-2">
                      <button
                        className="btn btn-light btn-sm"
                        disabled={saving}
                        onClick={() => editComment(comment)}
                      >
                        Edit
                      </button>

                      <button
                        className="btn btn-outline-danger btn-sm"
                        disabled={saving}
                        onClick={() => deleteComment(comment.id)}
                      >
                        Delete
                      </button>
                    </div>
                  )}
                </div>
              </div>
            </div>
          ))}

          {activity.comments.length === 0 && (
            <p className="text-secondary">No comments yet.</p>
          )}

          {canComment && (
            <form onSubmit={submitComment}>
              <textarea
                className="form-control mb-2"
                rows={3}
                maxLength={2000}
                placeholder={
                  editingId !== null
                    ? "Edit your comment..."
                    : "Write a comment..."
                }
                value={text}
                onChange={(event) => setText(event.target.value)}
                disabled={saving}
                required
              />

              <div className="d-flex gap-2">
                <button
                  className="btn btn-primary"
                  type="submit"
                  disabled={saving || !text.trim()}
                >
                  {editingId !== null ? "Save changes" : "Add comment"}
                </button>

                {editingId !== null && (
                  <button
                    type="button"
                    className="btn btn-light"
                    disabled={saving}
                    onClick={() => {
                      setEditingId(null);
                      setText("");
                    }}
                  >
                    Cancel
                  </button>
                )}
              </div>
            </form>
          )}
        </>
      )}

      {activity && tab === "history" && (
        <div className="activity-timeline">
          {activity.history.map((item) => (
            <div className="activity-item" key={item.id}>
              <div className="small text-secondary">
                {formatDate(item.createdAt)}
              </div>

              <strong>{item.changedByUsername}</strong>

              {item.action === "CREATED" ? (
                <span> created the task</span>
              ) : (
                <>
                  <span> changed {item.fieldName}</span>

                  <div className="activity-change mt-2">
                    <span className="text-secondary">
                      {item.oldValue ?? "None"}
                    </span>

                    <i className="bi bi-arrow-right mx-2" />

                    <strong>{item.newValue ?? "None"}</strong>
                  </div>
                </>
              )}
            </div>
          ))}

          {activity.history.length === 0 && (
            <p className="text-secondary">No history recorded yet.</p>
          )}
        </div>
      )}
    </section>
  );
}
