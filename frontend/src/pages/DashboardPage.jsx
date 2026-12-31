import { useEffect, useState } from "react";
import { Link } from "react-router-dom";

import {
  PieChart,
  Pie,
  BarChart,
  Bar,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  ResponsiveContainer,
} from "recharts";

import { dashboardService } from "../services/dashboardService";
import { getErrorMessage } from "../utils/errorUtils";

const statusColors = {
  BACKLOG: "#94a3b8",
  TODO: "#6366f1",
  IN_PROGRESS: "#3b82f6",
  IN_REVIEW: "#f59e0b",
  DONE: "#22c55e",
  CANCELLED: "#ef4444",
};

const priorityColors = {
  LOW: "#22c55e",
  MEDIUM: "#3b82f6",
  HIGH: "#f59e0b",
  CRITICAL: "#ef4444",
};

const formatLabel = (value) => {
  return value
    .toLowerCase()
    .replaceAll("_", " ")
    .replace(/\b\w/g, (char) => char.toUpperCase());
};

function StatCard({ title, value, icon, color }) {
  return (
    <div className="card dashboard-stat-card h-100">
      <div className="card-body">
        <div
          className="d-flex
                        justify-content-between
                        align-items-center"
        >
          <div className="text-secondary">{title}</div>

          <div
            className={`dashboard-stat-icon bg-${color}-subtle text-${color}`}
          >
            <i className={`bi ${icon}`} />
          </div>
        </div>

        <h2 className="fw-bold mt-3 mb-0">{value}</h2>
      </div>
    </div>
  );
}

export default function DashboardPage() {
  const [data, setData] = useState(null);

  const [loading, setLoading] = useState(true);

  const [error, setError] = useState("");

  const [revision, setRevision] = useState(0);

  useEffect(() => {
    let active = true;

    dashboardService
      .getDashboard()

      .then((response) => {
        if (active) {
          setData(response);
          setError("");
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
  }, [revision]);

  const refreshDashboard = () => {
    setLoading(true);

    setError("");

    setRevision((value) => value + 1);
  };

  if (loading) {
    return (
      <div className="text-center p-5">
        <div className="spinner-border text-primary" />

        <p className="mt-3 text-secondary">Loading dashboard...</p>
      </div>
    );
  }

  if (error || !data) {
    return (
      <div className="alert alert-danger">
        <p>{error || "Could not load dashboard."}</p>

        <button className="btn btn-outline-danger" onClick={refreshDashboard}>
          Try again
        </button>
      </div>
    );
  }

  const statusData = data.tasksByStatus

    .filter((item) => item.count > 0)

    .map((item) => ({
      ...item,

      label: formatLabel(item.name),

      fill: statusColors[item.name] || "#94a3b8",
    }));

  const priorityData = data.tasksByPriority.map((item) => ({
    ...item,

    label: formatLabel(item.name),

    fill: priorityColors[item.name] || "#94a3b8",
  }));

  return (
    <div className="dashboard-page">
      {/* Dashboard header */}

      <div
        className="d-flex
                      justify-content-between
                      align-items-center
                      flex-wrap gap-3 mb-4"
      >
        <div>
          <h2 className="fw-bold mb-1">Dashboard</h2>

          <p className="text-secondary mb-0">
            Overview of your projects and tasks.
          </p>
        </div>

        <button className="btn btn-light" onClick={refreshDashboard}>
          <i className="bi bi-arrow-clockwise me-2" />
          Refresh
        </button>
      </div>

      {/* Statistics cards */}

      <div className="row g-3 mb-4">
        <div className="col-sm-6 col-xl-3">
          <StatCard
            title="Total projects"
            value={data.totalProjects}
            icon="bi-folder"
            color="primary"
          />
        </div>

        <div className="col-sm-6 col-xl-3">
          <StatCard
            title="Total tasks"
            value={data.totalTasks}
            icon="bi-list-task"
            color="info"
          />
        </div>

        <div className="col-sm-6 col-xl-3">
          <StatCard
            title="Completed tasks"
            value={data.completedTasks}
            icon="bi-check-circle"
            color="success"
          />
        </div>

        <div className="col-sm-6 col-xl-3">
          <StatCard
            title="Overdue tasks"
            value={data.overdueTasks}
            icon="bi-clock-history"
            color="danger"
          />
        </div>
      </div>

      {/* Charts */}

      <div className="row g-3 mb-4">
        <div className="col-lg-6">
          <div className="card dashboard-card h-100">
            <div className="card-body">
              <h5 className="fw-semibold mb-4">Tasks by status</h5>

              {data.totalTasks === 0 ? (
                <div className="dashboard-empty">No tasks available.</div>
              ) : (
                <>
                  <div className="dashboard-chart">
                    <ResponsiveContainer width="100%" height="100%">
                      <PieChart>
                        <Pie
                          data={statusData}
                          dataKey="count"
                          nameKey="label"
                          innerRadius="55%"
                          outerRadius="80%"
                          paddingAngle={3}
                          stroke="none"
                        />

                        <Tooltip />
                      </PieChart>
                    </ResponsiveContainer>
                  </div>

                  <div className="dashboard-legend">
                    {statusData.map((item) => (
                      <div key={item.name} className="dashboard-legend-item">
                        <span
                          className="dashboard-legend-dot"
                          style={{
                            backgroundColor: item.fill,
                          }}
                        />

                        <span>{item.label}</span>

                        <strong className="ms-auto">{item.count}</strong>
                      </div>
                    ))}
                  </div>
                </>
              )}
            </div>
          </div>
        </div>

        <div className="col-lg-6">
          <div className="card dashboard-card h-100">
            <div className="card-body">
              <h5 className="fw-semibold mb-4">Tasks by priority</h5>

              {data.totalTasks === 0 ? (
                <div className="dashboard-empty">No tasks available.</div>
              ) : (
                <div className="dashboard-chart">
                  <ResponsiveContainer width="100%" height="100%">
                    <BarChart data={priorityData}>
                      <CartesianGrid strokeDasharray="3 3" vertical={false} />

                      <XAxis
                        dataKey="label"
                        tickLine={false}
                        axisLine={false}
                      />

                      <YAxis
                        allowDecimals={false}
                        tickLine={false}
                        axisLine={false}
                        width={35}
                      />

                      <Tooltip />

                      <Bar
                        dataKey="count"
                        name="Tasks"
                        fill="#6366f1"
                        radius={[6, 6, 0, 0]}
                        maxBarSize={60}
                      />
                    </BarChart>
                  </ResponsiveContainer>
                </div>
              )}
            </div>
          </div>
        </div>
      </div>

      {/* Project progress */}

      <div className="card dashboard-card">
        <div className="card-body">
          <h5 className="fw-semibold mb-4">Project progress</h5>

          {data.projects.length === 0 && (
            <div className="dashboard-empty">
              <i className="bi bi-folder2-open fs-2" />

              <p className="mt-2">No projects available.</p>

              <Link to="/projects" className="btn btn-primary">
                Open projects
              </Link>
            </div>
          )}

          {data.projects.map((project) => (
            <div key={project.projectId} className="dashboard-project-progress">
              <div
                className="d-flex
                              justify-content-between
                              align-items-center mb-2"
              >
                <Link
                  to={`/projects/${project.projectId}`}
                  className="text-decoration-none fw-semibold"
                >
                  {project.projectName}
                </Link>

                <span className="fw-semibold">{project.progress}%</span>
              </div>

              <div
                className="progress"
                role="progressbar"
                aria-label={project.projectName}
                aria-valuenow={project.progress}
                aria-valuemin={0}
                aria-valuemax={100}
              >
                <div
                  className="progress-bar"
                  style={{
                    width: `${project.progress}%`,
                  }}
                />
              </div>

              <div className="small text-secondary mt-2">
                {project.completedTasks}
                {" / "}
                {project.totalTasks}
                {" tasks completed"}
              </div>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}
