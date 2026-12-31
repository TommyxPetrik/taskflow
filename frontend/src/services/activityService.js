import api from "./api";

const taskUrl = (projectId, taskId) => `/projects/${projectId}/tasks/${taskId}`;

export const activityService = {
  getComments: async (projectId, taskId) => {
    const response = await api.get(`${taskUrl(projectId, taskId)}/comments`);

    return response.data;
  },

  addComment: async (projectId, taskId, content) => {
    const response = await api.post(`${taskUrl(projectId, taskId)}/comments`, {
      content,
    });

    return response.data;
  },

  updateComment: async (projectId, taskId, commentId, content) => {
    const response = await api.put(
      `${taskUrl(projectId, taskId)}/comments/${commentId}`,
      { content },
    );

    return response.data;
  },

  deleteComment: async (projectId, taskId, commentId) => {
    await api.delete(`${taskUrl(projectId, taskId)}/comments/${commentId}`);
  },

  getHistory: async (projectId, taskId) => {
    const response = await api.get(`${taskUrl(projectId, taskId)}/history`);

    return response.data;
  },
};
