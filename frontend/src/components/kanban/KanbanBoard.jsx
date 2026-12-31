import { DndContext } from "@dnd-kit/core";
import KanbanColumn from "./KanbanColumn";

import { TASK_STATUSES } from "../../utils/constants";

export default function KanbanBoard({ tasks, onStatusChange, ...cardProps }) {
  const handleDragEnd = (event) => {
    const { active, over } = event;

    if (!over || cardProps.busy || !cardProps.canEdit) {
      return;
    }

    const task = tasks.find((item) => String(item.id) === String(active.id));

    if (!task || task.status === over.id) {
      return;
    }

    onStatusChange(task, String(over.id));
  };

  return (
    <DndContext onDragEnd={handleDragEnd}>
      <div className="kanban-board">
        {TASK_STATUSES.map((status) => (
          <KanbanColumn
            key={status.value}
            status={status}
            tasks={tasks.filter((task) => task.status === status.value)}
            onStatusChange={onStatusChange}
            {...cardProps}
          />
        ))}
      </div>
    </DndContext>
  );
}
