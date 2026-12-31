import { useState } from "react";

import { TASK_PRIORITIES, TASK_TYPES } from "../../utils/constants";

export default function TaskForm({
  task,
  members,
  tasks,
  onSave,
  onCancel,
  busy,
}) {
  const [form, setForm] = useState({
    title: task?.title || "",
    description: task?.description || "",
    priority: task?.priority || "MEDIUM",
    type: task?.type || "TASK",
    dueDate: task?.dueDate || "",
    assignedUserId: task?.assignedUserId ?? "",
    parentTaskId: task?.parentTaskId ?? "",
  });

  const handleChange = (event) => {
    const { name, value } = event.target;

    setForm((previous) => ({
      ...previous,
      [name]: value,
    }));
  };

  const handleSubmit = (event) => {
    event.preventDefault();

    const data = {
      title: form.title,
      description: form.description,
      priority: form.priority,
      type: form.type,
      dueDate: form.dueDate || null,
    };

    if (task) {
      data.version = task.version;
    } else {
      data.assignedUserId = form.assignedUserId
        ? Number(form.assignedUserId)
        : null;

      data.parentTaskId = form.parentTaskId ? Number(form.parentTaskId) : null;
    }

    onSave(data);
  };

  return (
    <form className="card card-body mb-4" onSubmit={handleSubmit}>
      <h5 className="mb-3">{task ? "Edit task" : "Create task"}</h5>

      <fieldset disabled={busy}>
        <label className="form-label">Title</label>

        <input
          name="title"
          className="form-control mb-3"
          value={form.title}
          onChange={handleChange}
          maxLength={200}
          required
        />

        <label className="form-label">Description</label>

        <textarea
          name="description"
          className="form-control mb-3"
          rows={4}
          value={form.description}
          onChange={handleChange}
          maxLength={10000}
        />

        <div className="row g-3 mb-3">
          <div className="col-md-4">
            <label className="form-label">Priority</label>

            <select
              name="priority"
              className="form-select"
              value={form.priority}
              onChange={handleChange}
            >
              {TASK_PRIORITIES.map((priority) => (
                <option key={priority}>{priority}</option>
              ))}
            </select>
          </div>

          <div className="col-md-4">
            <label className="form-label">Type</label>

            <select
              name="type"
              className="form-select"
              value={form.type}
              onChange={handleChange}
            >
              {TASK_TYPES.map((type) => (
                <option key={type}>{type}</option>
              ))}
            </select>
          </div>

          <div className="col-md-4">
            <label className="form-label">Due date</label>

            <input
              type="date"
              name="dueDate"
              className="form-control"
              value={form.dueDate}
              onChange={handleChange}
            />
          </div>
        </div>

        {!task && (
          <div className="row g-3 mb-3">
            <div className="col-md-6">
              <label className="form-label">Assigned user</label>

              <select
                className="form-select"
                name="assignedUserId"
                value={form.assignedUserId}
                onChange={handleChange}
              >
                <option value="">Unassigned</option>

                {members.map((member) => (
                  <option key={member.userId} value={member.userId}>
                    {member.username}
                  </option>
                ))}
              </select>
            </div>

            <div className="col-md-6">
              <label className="form-label">Parent task</label>

              <select
                name="parentTaskId"
                className="form-select"
                value={form.parentTaskId}
                onChange={handleChange}
              >
                <option value="">No parent task</option>

                {tasks.map((item) => (
                  <option key={item.id} value={item.id}>
                    #{item.id} – {item.title}
                  </option>
                ))}
              </select>
            </div>
          </div>
        )}

        <div className="d-flex gap-2">
          <button type="submit" className="btn btn-primary">
            {busy ? "Saving..." : "Save task"}
          </button>

          <button type="button" className="btn btn-light" onClick={onCancel}>
            Cancel
          </button>
        </div>
      </fieldset>
    </form>
  );
}
