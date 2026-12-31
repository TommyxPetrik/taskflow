import { useDroppable } from "@dnd-kit/core";
import TaskCard from "./TaskCard";

export default function KanbanColumn({ status, tasks, ...cardProps }) {
  const { setNodeRef, isOver } = useDroppable({
    id: status.value,
    disabled: !cardProps.canEdit || cardProps.busy,
  });

  return (
    <section
      ref={setNodeRef}
      className={`kanban-column ${isOver ? "column-over" : ""}`}
    >
      <div className="kanban-column-heading">
        <span
          className="status-dot"
          style={{ backgroundColor: status.color }}
        />

        <span>{status.label}</span>

        <span className="column-count">{tasks.length}</span>
      </div>

      {tasks.map((task) => (
        <TaskCard key={task.id} task={task} {...cardProps} />
      ))}

      {tasks.length === 0 && <div className="empty-column">No tasks</div>}
    </section>
  );
}
