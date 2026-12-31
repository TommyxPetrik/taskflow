import { Link } from "react-router-dom";
import { useAuth } from "../../hooks/useAuth";
import NotificationBell from "../notifications/NotificationBell";

export default function Navbar() {
  const { user, logout } = useAuth();

  return (
    <nav className="app-navbar">
      <Link to="/projects" className="brand">
        <i className="bi bi-kanban-fill" />
        TaskFlow
      </Link>

      <div className="d-flex align-items-center gap-3">
        <div className="avatar">
          {user?.firstName?.[0]}
          {user?.lastName?.[0]}
        </div>

        <span className="d-none d-md-block">
          {user?.firstName} {user?.lastName}
        </span>

        <NotificationBell />

        <button className="btn btn-outline-secondary btn-sm" onClick={logout}>
          <i className="bi bi-box-arrow-right me-2" />
          Logout
        </button>
      </div>
    </nav>
  );
}
