import { useState } from "react";

const ROLE_CLASSES = {
  OWNER: "bg-warning-subtle text-warning-emphasis",

  MANAGER: "bg-primary-subtle text-primary",

  DEVELOPER: "bg-success-subtle text-success",

  VIEWER: "bg-secondary-subtle text-secondary",
};

export default function TeamMembers({
  members,
  currentUserRole,
  busy,
  onAdd,
  onRoleChange,
  onRemove,
}) {
  const [email, setEmail] = useState("");

  const [role, setRole] = useState("DEVELOPER");

  const canManageMembers = ["OWNER", "MANAGER"].includes(currentUserRole);

  const availableRoles =
    currentUserRole === "OWNER"
      ? ["MANAGER", "DEVELOPER", "VIEWER"]
      : ["DEVELOPER", "VIEWER"];

  const canManageMember = (member) => {
    if (member.role === "OWNER") {
      return false;
    }

    if (currentUserRole === "OWNER") {
      return true;
    }

    if (currentUserRole === "MANAGER") {
      return ["DEVELOPER", "VIEWER"].includes(member.role);
    }

    return false;
  };

  const handleSubmit = async (event) => {
    event.preventDefault();

    const success = await onAdd({
      email: email.trim(),
      role,
    });

    if (success) {
      setEmail("");
      setRole("DEVELOPER");
    }
  };

  return (
    <section className="card card-body mb-4">
      <div className="d-flex align-items-center gap-2 mb-4">
        <i className="bi bi-people-fill text-primary" />

        <h5 className="mb-0">Team Members ({members.length})</h5>
      </div>

      {canManageMembers && (
        <form className="row g-2 mb-4" onSubmit={handleSubmit}>
          <div className="col-md-6">
            <input
              type="email"
              className="form-control"
              placeholder="User email address"
              aria-label="User email address"
              value={email}
              onChange={(event) => setEmail(event.target.value)}
              disabled={busy}
              required
            />
          </div>

          <div className="col-md-3">
            <select
              className="form-select"
              aria-label="New member role"
              value={role}
              disabled={busy}
              onChange={(event) => setRole(event.target.value)}
            >
              {availableRoles.map((item) => (
                <option key={item} value={item}>
                  {item}
                </option>
              ))}
            </select>
          </div>

          <div className="col-md-3">
            <button
              type="submit"
              className="btn btn-primary w-100"
              disabled={busy}
            >
              <i className="bi bi-person-plus me-2" />
              Add member
            </button>
          </div>
        </form>
      )}

      <div className="table-responsive">
        <table className="table align-middle mb-0">
          <thead>
            <tr>
              <th>Member</th>
              <th>Role</th>
              <th className="text-end">Actions</th>
            </tr>
          </thead>

          <tbody>
            {members.map((member) => (
              <tr key={member.userId}>
                <td>
                  <div
                    className="d-flex
                                                    align-items-center
                                                    gap-3"
                  >
                    <div className="avatar">
                      {member.firstName?.[0]}
                      {member.lastName?.[0]}
                    </div>

                    <div>
                      <div className="fw-medium">
                        {member.firstName} {member.lastName}
                      </div>

                      <div className="small text-secondary">
                        {member.username}
                      </div>
                    </div>
                  </div>
                </td>

                <td>
                  {canManageMember(member) ? (
                    <select
                      className="form-select form-select-sm"
                      aria-label={`Role of ${member.username}`}
                      value={member.role}
                      disabled={busy}
                      onChange={(event) =>
                        onRoleChange(member.userId, event.target.value)
                      }
                    >
                      {availableRoles.map((item) => (
                        <option key={item} value={item}>
                          {item}
                        </option>
                      ))}
                    </select>
                  ) : (
                    <span className={`badge ${ROLE_CLASSES[member.role]}`}>
                      {member.role}
                    </span>
                  )}
                </td>

                <td className="text-end">
                  {canManageMember(member) && (
                    <button
                      className="btn btn-outline-danger btn-sm"
                      aria-label={`Remove ${member.username}`}
                      disabled={busy}
                      onClick={() => onRemove(member)}
                    >
                      <i className="bi bi-trash" />
                    </button>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </section>
  );
}
