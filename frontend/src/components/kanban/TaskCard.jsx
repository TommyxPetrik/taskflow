import { useDraggable } from "@dnd-kit/core";

import { PRIORITY_CLASSES, TASK_STATUSES } from "../../utils/constants";

export default function TaskCard({
  task,
  members,
  canEdit,
  canDelete,
  busy,
  onEdit,
  onDelete,
  onAssign,
  onStatusChange,
  onOpenDetails,
}) {
  const { attributes, listeners, setNodeRef, transform, isDragging } =
    useDraggable({
      id: String(task.id),
      disabled: !canEdit || busy,
    });

  const style = {
    transform: transform
      ? `translate3d(${transform.x}px, ${transform.y}px, 0)`
      : undefined,

    opacity: isDragging ? 0.85 : 1,
    zIndex: isDragging ? 100 : 1,
  };

  return (
    <article ref={setNodeRef} style={style} className="task-card">
      <div
        className="d-flex justify-content-between
                            align-items-center mb-2"
      >
        <span className="text-secondary small">TF-{task.id}</span>

        {canEdit && (
          <button
            className="btn btn-sm drag-handle"
            type="button"
            aria-label={`Move task ${task.title}`}
            disabled={busy}
            {...listeners}
            {...attributes}
          >
            <i className="bi bi-grip-vertical" />
          </button>
        )}
      </div>

      <h6>
        <button
          type="button"
          className="btn btn-link task-title-button"
          onClick={() => onOpenDetails(task.id)}
        >
          {task.title}
        </button>
      </h6>

      <div className="d-flex flex-wrap gap-1 mb-3">
        <span className={`badge ${PRIORITY_CLASSES[task.priority] || ""}`}>
          {task.priority}
        </span>

        <span className="badge text-bg-light">{task.type}</span>
      </div>

      {task.dueDate && (
        <div className="small text-secondary mb-2">
          <i className="bi bi-calendar3 me-2" />
          {task.dueDate}
        </div>
      )}

      {task.parentTaskId && (
        <div className="small text-secondary mb-2">
          Subtask of TF-{task.parentTaskId}
        </div>
      )}

      {canEdit ? (
        <>
          <select
            className="form-select form-select-sm mb-2"
            aria-label="Assigned user"
            value={task.assignedUserId ?? ""}
            disabled={busy}
            onChange={(event) =>
              onAssign(
                task,
                event.target.value ? Number(event.target.value) : null,
              )
            }
          >
            <option value="">Unassigned</option>

            {members.map((member) => (
              <option key={member.userId} value={member.userId}>
                {member.username}
              </option>
            ))}
          </select>

          <select
            className="form-select form-select-sm mb-2"
            aria-label="Task status"
            value={task.status}
            disabled={busy}
            onChange={(event) => onStatusChange(task, event.target.value)}
          >
            {TASK_STATUSES.map((status) => (
              <option key={status.value} value={status.value}>
                {status.label}
              </option>
            ))}
          </select>
        </>
      ) : (
        <p className="small text-secondary">
          {task.assignedUsername || "Unassigned"}
        </p>
      )}

      <div className="d-flex justify-content-end gap-1">
        {canEdit && (
          <button
            className="btn btn-light btn-sm"
            aria-label="Edit task"
            disabled={busy}
            onClick={() => onEdit(task)}
          >
            <i className="bi bi-pencil" />
          </button>
        )}

        {canDelete && (
          <button
            className="btn btn-outline-danger btn-sm"
            aria-label="Delete task"
            disabled={busy}
            onClick={() => onDelete(task)}
          >
            <i className="bi bi-trash" />
          </button>
        )}
      </div>
    </article>
  );
}
