import api from "./api";

const taskUrl = (projectId) => `/projects/${projectId}/tasks`;

export const taskService = {
  getTasks: async (projectId, params = {}) => {
    const response = await api.get(taskUrl(projectId), { params });

    return response.data;
  },

  getAllTasks: async (projectId) => {
    const tasks = [];
    let page = 0;
    let result;

    do {
      result = await taskService.getTasks(projectId, {
        page,
        size: 100,
      });

      tasks.push(...result.content);

      page++;
    } while (page < result.totalPages);

    return tasks;
  },

  createTask: async (projectId, data) => {
    const response = await api.post(taskUrl(projectId), data);

    return response.data;
  },

  updateTask: async (projectId, taskId, data) => {
    const response = await api.put(`${taskUrl(projectId)}/${taskId}`, data);

    return response.data;
  },

  updateStatus: async (projectId, taskId, status, version) => {
    const response = await api.patch(`${taskUrl(projectId)}/${taskId}/status`, {
      status,
      version,
    });

    return response.data;
  },

  assignTask: async (projectId, taskId, assignedUserId, version) => {
    const response = await api.patch(
      `${taskUrl(projectId)}/${taskId}/assignee`,
      { assignedUserId, version },
    );

    return response.data;
  },

  deleteTask: async (projectId, taskId, version) => {
    await api.delete(`${taskUrl(projectId)}/${taskId}`, {
      params: { version },
    });
  },
};
