import api from "./api";

export const notificationService = {
  getNotifications: async () => {
    const response = await api.get("/notifications");

    return response.data;
  },

  markAsRead: async (notificationId) => {
    await api.patch(`/notifications/${notificationId}/read`);
  },
};
