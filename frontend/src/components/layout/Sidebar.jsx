import { NavLink } from "react-router-dom";

export default function Sidebar() {
  return (
    <aside className="app-sidebar">
      <div className="sidebar-heading">Workspace</div>

      <NavLink to="/dashboard" className="nav-link">
        <i className="bi bi-speedometer2 me-2" />
        Dashboard
      </NavLink>

      <NavLink
        to="/projects"
        className={({ isActive }) => `sidebar-link ${isActive ? "active" : ""}`}
      >
        <i className="bi bi-grid" />

        <span>Projects</span>
      </NavLink>
    </aside>
  );
}
