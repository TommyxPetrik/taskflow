import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { projectService } from "../services/projectService";
import { getErrorMessage } from "../utils/errorUtils";

const emptyForm = {
  name: "",
  description: "",
  dueDate: "",
};

export default function ProjectsPage() {
  const [projects, setProjects] = useState([]);

  const [form, setForm] = useState(emptyForm);

  const [showForm, setShowForm] = useState(false);
  const [editingId, setEditingId] = useState(null);

  const [search, setSearch] = useState("");
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);

  const [revision, setRevision] = useState(0);

  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState("");

  useEffect(() => {
    let active = true;

    projectService
      .getProjects({
        search,
        page,
        size: 12,
      })
      .then((data) => {
        if (active) {
          setProjects(data.content);
          setTotalPages(data.totalPages);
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
  }, [search, page, revision]);

  const openCreateForm = () => {
    setEditingId(null);
    setForm(emptyForm);
    setShowForm(true);
  };

  const openEditForm = (project) => {
    setEditingId(project.id);

    setForm({
      name: project.name,
      description: project.description || "",
      dueDate: project.dueDate || "",
    });

    setShowForm(true);
  };

  const handleSubmit = async (event) => {
    event.preventDefault();

    setSaving(true);
    setError("");

    const request = {
      ...form,
      dueDate: form.dueDate || null,
    };

    try {
      if (editingId !== null) {
        await projectService.updateProject(editingId, request);
      } else {
        await projectService.createProject(request);

        setSearch("");
        setPage(0);
      }

      setShowForm(false);
      setRevision((value) => value + 1);
    } catch (error) {
      setError(getErrorMessage(error));
    } finally {
      setSaving(false);
    }
  };

  const deleteProject = async (id) => {
    if (!window.confirm("Delete this project and its tasks?")) {
      return;
    }

    setSaving(true);
    setError("");

    try {
      await projectService.deleteProject(id);

      setPage(0);
      setRevision((value) => value + 1);
    } catch (error) {
      setError(getErrorMessage(error));
    } finally {
      setSaving(false);
    }
  };

  return (
    <div>
      <div
        className="d-flex justify-content-between
                            align-items-center mb-4"
      >
        <h2 className="mb-0">My projects</h2>

        <button
          className="btn btn-primary"
          onClick={openCreateForm}
          disabled={saving}
        >
          <i className="bi bi-plus-lg me-2" />
          New project
        </button>
      </div>

      {error && <div className="alert alert-danger">{error}</div>}

      <input
        className="form-control mb-4"
        placeholder="Search projects..."
        value={search}
        onChange={(event) => {
          setSearch(event.target.value);
          setPage(0);
        }}
      />

      {showForm && (
        <form className="card card-body mb-4" onSubmit={handleSubmit}>
          <h5>{editingId ? "Edit project" : "New project"}</h5>

          <input
            className="form-control mb-3"
            placeholder="Project name"
            value={form.name}
            onChange={(e) =>
              setForm({
                ...form,
                name: e.target.value,
              })
            }
            maxLength={150}
            required
          />

          <textarea
            className="form-control mb-3"
            placeholder="Description"
            value={form.description}
            onChange={(e) =>
              setForm({
                ...form,
                description: e.target.value,
              })
            }
            maxLength={5000}
          />

          <label className="form-label">Due date</label>

          <input
            type="date"
            className="form-control mb-3"
            value={form.dueDate}
            onChange={(e) =>
              setForm({
                ...form,
                dueDate: e.target.value,
              })
            }
          />

          <div className="d-flex gap-2">
            <button className="btn btn-primary" disabled={saving}>
              Save
            </button>

            <button
              type="button"
              className="btn btn-light"
              disabled={saving}
              onClick={() => setShowForm(false)}
            >
              Cancel
            </button>
          </div>
        </form>
      )}

      {loading ? (
        <div className="spinner-border text-primary" />
      ) : (
        <div className="row g-3">
          {projects.map((project) => (
            <div key={project.id} className="col-md-6 col-xl-4">
              <div className="card project-card h-100">
                <div className="card-body">
                  <div
                    className="d-flex
                                                    justify-content-between
                                                    mb-3"
                  >
                    <div className="project-icon">
                      <i className="bi bi-folder" />
                    </div>

                    <span
                      className="badge
                                                         bg-primary-subtle
                                                         text-primary"
                    >
                      {project.currentUserRole}
                    </span>
                  </div>

                  <h5>{project.name}</h5>

                  <p className="text-secondary">
                    {project.description || "No description"}
                  </p>

                  <p className="small text-secondary">
                    <i className="bi bi-calendar me-2" />

                    {project.dueDate || "No due date"}
                  </p>

                  <div className="d-flex gap-2 flex-wrap">
                    <Link
                      to={`/projects/${project.id}`}
                      className="btn btn-primary btn-sm"
                    >
                      Open project
                    </Link>

                    {["OWNER", "MANAGER"].includes(project.currentUserRole) && (
                      <button
                        className="btn
                                                           btn-light btn-sm"
                        onClick={() => openEditForm(project)}
                        disabled={saving}
                      >
                        Edit
                      </button>
                    )}

                    {project.currentUserRole === "OWNER" && (
                      <button
                        className="btn
                                                           btn-outline-danger
                                                           btn-sm"
                        onClick={() => deleteProject(project.id)}
                        disabled={saving}
                      >
                        Delete
                      </button>
                    )}
                  </div>
                </div>
              </div>
            </div>
          ))}

          {projects.length === 0 && (
            <p className="text-secondary">No projects found.</p>
          )}
        </div>
      )}

      {totalPages > 1 && (
        <div className="d-flex gap-3 align-items-center mt-4">
          <button
            className="btn btn-outline-secondary"
            disabled={page === 0}
            onClick={() => setPage((p) => p - 1)}
          >
            Previous
          </button>

          <span>
            {page + 1} / {totalPages}
          </span>

          <button
            className="btn btn-outline-secondary"
            disabled={page + 1 >= totalPages}
            onClick={() => setPage((p) => p + 1)}
          >
            Next
          </button>
        </div>
      )}
    </div>
  );
}
