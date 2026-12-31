export const TASK_STATUSES = [
  { value: "BACKLOG", label: "Backlog", color: "#64748b" },
  { value: "TODO", label: "To do", color: "#3b82f6" },
  { value: "IN_PROGRESS", label: "In progress", color: "#f59e0b" },
  { value: "IN_REVIEW", label: "In review", color: "#8b5cf6" },
  { value: "DONE", label: "Done", color: "#16a34a" },
  { value: "CANCELLED", label: "Cancelled", color: "#ef4444" },
];

export const TASK_PRIORITIES = ["LOW", "MEDIUM", "HIGH", "CRITICAL"];

export const TASK_TYPES = ["TASK", "BUG", "FEATURE", "IMPROVEMENT"];

export const PRIORITY_CLASSES = {
  LOW: "bg-secondary-subtle text-secondary",
  MEDIUM: "bg-primary-subtle text-primary",
  HIGH: "bg-warning-subtle text-warning-emphasis",
  CRITICAL: "bg-danger-subtle text-danger",
};
