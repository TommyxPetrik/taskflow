import { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";

import { projectService } from "../services/projectService";
import { taskService } from "../services/taskService";
import { getErrorMessage } from "../utils/errorUtils";

import TaskForm from "../components/tasks/TaskForm";
import KanbanBoard from "../components/kanban/KanbanBoard";

import TeamMembers from "../components/projects/TeamMembers";

import TaskDetails from "../components/tasks/TaskDetails";

async function loadBoard(projectId) {
  const [project, tasks, members] = await Promise.all([
    projectService.getProject(projectId),

    taskService.getAllTasks(projectId),

    projectService.getMembers(projectId),
  ]);

  return { project, tasks, members };
}

export default function ProjectDetailPage() {
  const { projectId } = useParams();

  return <ProjectBoard key={projectId} projectId={projectId} />;
}

function ProjectBoard({ projectId }) {
  const [data, setData] = useState(null);

  const [loading, setLoading] = useState(true);

  const [busy, setBusy] = useState(false);

  const [error, setError] = useState("");

  const [editor, setEditor] = useState(undefined);

  const [search, setSearch] = useState("");

  const [showMembers, setShowMembers] = useState(false);

  const [detailTaskId, setDetailTaskId] = useState(null);

  useEffect(() => {
    let active = true;

    loadBoard(projectId)
      .then((result) => {
        if (active) {
          setData(result);
        }
      })
      .catch((error) => {
        if (active) {
          setError(getErrorMessage(error));
        }
      })
      .finally(() => {
        if (active) {
          setLoading(false);
        }
      });

    return () => {
      active = false;
    };
  }, [projectId]);

  const runMutation = async (action, closeEditor = false) => {
    if (busy) {
      return false;
    }

    setBusy(true);
    setError("");

    try {
      await action();

      if (closeEditor) {
        setEditor(undefined);
      }

      setData(await loadBoard(projectId));

      return true;
    } catch (error) {
      setError(getErrorMessage(error));

      if (error.response?.status === 409) {
        if (closeEditor) {
          setEditor(undefined);
        }

        try {
          setData(await loadBoard(projectId));
        } catch (refreshError) {
          setError((message) => `${message}. ${getErrorMessage(refreshError)}`);
        }
      }

      return false;
    } finally {
      setBusy(false);
    }
  };
  ("");

  const saveTask = (request) => {
    if (editor) {
      return runMutation(
        () => taskService.updateTask(projectId, editor.id, request),
        true,
      );
    }

    return runMutation(() => taskService.createTask(projectId, request), true);
  };

  const updateStatus = (task, status) => {
    if (task.status === status) {
      return;
    }

    return runMutation(() =>
      taskService.updateStatus(projectId, task.id, status, task.version),
    );
  };

  const assignTask = (task, assignedUserId) => {
    return runMutation(() =>
      taskService.assignTask(projectId, task.id, assignedUserId, task.version),
    );
  };

  const deleteTask = (task) => {
    if (!window.confirm(`Delete "${task.title}"?`)) {
      return;
    }

    return runMutation(() =>
      taskService.deleteTask(projectId, task.id, task.version),
    );
  };

  const addMember = (request) => {
    return runMutation(() => projectService.addMember(projectId, request));
  };

  const updateMemberRole = (userId, role) => {
    return runMutation(() =>
      projectService.updateMemberRole(projectId, userId, role),
    );
  };

  const removeMember = (member) => {
    const confirmed = window.confirm(
      `Remove ${member.username} from this project?`,
    );

    if (!confirmed) {
      return false;
    }

    return runMutation(() =>
      projectService.removeMember(projectId, member.userId),
    );
  };

  if (loading) {
    return <div className="spinner-border text-primary" />;
  }

  if (!data) {
    return (
      <div className="alert alert-danger">
        {error || "Project could not be loaded."}

        <div className="mt-3">
          <Link to="/projects">Back to projects</Link>
        </div>
      </div>
    );
  }

  const { project, tasks, members } = data;

  const selectedTask = tasks.find((task) => task.id === detailTaskId);

  const canEdit = ["OWNER", "MANAGER", "DEVELOPER"].includes(
    project.currentUserRole,
  );

  const canDelete = ["OWNER", "MANAGER"].includes(project.currentUserRole);

  const filteredTasks = tasks.filter((task) =>
    task.title.toLowerCase().includes(search.toLowerCase()),
  );

  const completedCount = tasks.filter((task) => task.status === "DONE").length;

  return (
    <div>
      <Link to="/projects" className="text-decoration-none text-secondary">
        <i className="bi bi-arrow-left me-2" />
        Projects
      </Link>

      <div
        className="d-flex justify-content-between
                            align-items-center my-3 flex-wrap gap-2"
      >
        <div>
          <h2>{project.name}</h2>

          <p className="text-secondary mb-0">{project.description}</p>
        </div>

        <div className="d-flex gap-2 flex-wrap">
          <button
            className={
              showMembers ? "btn btn-secondary" : "btn btn-outline-secondary"
            }
            onClick={() => setShowMembers((value) => !value)}
            aria-expanded={showMembers}
          >
            <i className="bi bi-people me-2" />

            {showMembers ? "Hide members" : "Team Members"}
          </button>

          {canEdit && (
            <button
              className="btn btn-primary"
              disabled={busy}
              onClick={() => setEditor(null)}
            >
              <i className="bi bi-plus-lg me-2" />
              New task
            </button>
          )}
        </div>
      </div>

      <div className="row g-3 mb-4">
        <div className="col-sm-4">
          <div className="card card-body">
            <span className="text-secondary">Total tasks</span>

            <h3 className="mb-0">{tasks.length}</h3>
          </div>
        </div>

        <div className="col-sm-4">
          <div className="card card-body">
            <span className="text-secondary">Completed</span>

            <h3 className="text-success mb-0">{completedCount}</h3>
          </div>
        </div>

        <div className="col-sm-4">
          <div className="card card-body">
            <span className="text-secondary">Team members</span>

            <h3 className="mb-0">{members.length}</h3>
          </div>
        </div>
      </div>

      {error && (
        <div className="alert alert-danger">
          {error}

          <button
            type="button"
            className="btn-close float-end"
            aria-label="Close error"
            onClick={() => setError("")}
          />
        </div>
      )}

      {showMembers && (
        <TeamMembers
          members={members}
          currentUserRole={project.currentUserRole}
          busy={busy}
          onAdd={addMember}
          onRoleChange={updateMemberRole}
          onRemove={removeMember}
        />
      )}

      {selectedTask && (
        <TaskDetails
          key={selectedTask.id}
          projectId={projectId}
          task={selectedTask}
          canComment={canEdit}
          onClose={() => setDetailTaskId(null)}
        />
      )}

      {editor !== undefined && canEdit && (
        <TaskForm
          key={editor?.id ?? "new"}
          task={editor}
          members={members}
          tasks={tasks}
          busy={busy}
          onSave={saveTask}
          onCancel={() => setEditor(undefined)}
        />
      )}

      <div className="d-flex align-items-center gap-3 mb-3">
        <input
          className="form-control"
          placeholder="Search tasks..."
          value={search}
          onChange={(event) => setSearch(event.target.value)}
        />

        <span className="badge bg-primary-subtle text-primary">
          {project.currentUserRole}
        </span>
      </div>

      <KanbanBoard
        tasks={filteredTasks}
        members={members}
        canEdit={canEdit}
        canDelete={canDelete}
        busy={busy}
        onEdit={setEditor}
        onDelete={deleteTask}
        onAssign={assignTask}
        onStatusChange={updateStatus}
        onOpenDetails={setDetailTaskId}
      />
    </div>
  );
}
